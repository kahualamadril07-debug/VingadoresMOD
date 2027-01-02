package com.fiskmods.fisktag.common.game.match;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.ControlPoint;
import com.fiskmods.fisktag.common.game.EliminationMap;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.FTScoreObjective;
import com.fiskmods.fisktag.common.game.setup.ScoreEvent;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageFTScoreboard;
import com.fiskmods.fisktag.common.network.MessageFTSession;
import com.fiskmods.fisktag.common.network.MessageOverlayMessage;
import com.fiskmods.fisktag.common.network.MessageReloadChunks;
import com.fiskmods.fisktag.common.network.MessageSyncBiomes;
import com.fiskmods.fisktag.common.network.MessageSyncMatchInfo;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.schematic.Schematic;
import com.fiskmods.fisktag.schematic.SchematicAgent;
import com.fiskmods.fisktag.schematic.SchematicOperation;
import com.fiskmods.fisktag.schematic.ThrottledSchematicExecutor;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.fisktag.util.ScoreboardHelper;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.DisplaySlot;

/** Port fiel de ServerFiskTagMatch (fisktag 1.7.10): partida no servidor (tempo, vitória, respawn).
 *  NOTA (1.21.1): os índices do scoreboard 1.7 viram DisplaySlot.values()[slot]; o int do
 *  func_71053_j (closeScreen) vira closeContainer; as armaduras 4-i do 1.7 viram os slots
 *  36..39 do inventário moderno (39-i = cabeça→botas). */
public class ServerFiskTagMatch extends FiskTagMatch {
   private final FTMap map;
   private final AtomicBoolean started = new AtomicBoolean();
   private boolean firstUpdate = true;
   private int redPointTime;
   private int bluePointTime;
   private int nextShieldId;

   private ServerFiskTagMatch(FiskTagSession session, FTMap map, Gamemode gamemode, EliminationMap eliminations, int time) {
      super(session, gamemode, eliminations, time);
      this.map = map;
   }

   public static ServerFiskTagMatch readFromNBT(FiskTagSession session, FTMapData data, CompoundTag nbt) {
      FTMap map = data.maps.get(nbt.getString("Map"));
      if (map == null) {
         return null;
      }

      Gamemode gamemode = Gamemode.get(nbt.getByte("GameType"));
      int time = nbt.getInt("Time");
      EliminationMap eliminations;
      if (nbt.contains("Eliminations", Tag.TAG_LIST)) {
         eliminations = new EliminationMap(nbt.getList("Eliminations", Tag.TAG_COMPOUND));
      } else {
         eliminations = new EliminationMap();
      }

      ServerFiskTagMatch match = new ServerFiskTagMatch(session, map, gamemode, eliminations, time);
      match.nextShieldId = nbt.getByte("NextShieldId");
      match.redPointTime = nbt.getInt("RedControlTime");
      match.bluePointTime = nbt.getInt("BlueControlTime");
      if (nbt.contains("ControlPoints", Tag.TAG_LIST)) {
         ListTag list = nbt.getList("ControlPoints", Tag.TAG_COMPOUND);

         for (int i = 0; i < list.size(); i++) {
            match.controlPoints.add(new ControlPoint(list.getCompound(i), match.controlPoints.size()));
         }
      }

      if (nbt.contains("Shields", Tag.TAG_LIST)) {
         ListTag list = nbt.getList("Shields", Tag.TAG_COMPOUND);

         for (int i = 0; i < list.size(); i++) {
            match.shields.add(new ShieldBarrier(list.getCompound(i)));
         }
      }

      match.score.readFromNBT(nbt.getList("Score", Tag.TAG_COMPOUND));
      match.started.set(true);
      return match;
   }

   public Tag writeToNBT(CompoundTag nbt) {
      nbt.putByte("GameType", (byte)this.gamemode.id);
      nbt.putInt("Time", this.timeRemaining);
      nbt.putInt("RedControlTime", this.redPointTime);
      nbt.putInt("BlueControlTime", this.bluePointTime);
      nbt.putByte("NextShieldId", (byte)this.nextShieldId);
      if (!this.controlPoints.isEmpty()) {
         ListTag list = new ListTag();

         for (ControlPoint point : this.controlPoints) {
            list.add(point.writeToNBT(new CompoundTag()));
         }

         nbt.put("ControlPoints", list);
      }

      if (!this.shields.isEmpty()) {
         ListTag list = new ListTag();

         for (ShieldBarrier shield : this.shields) {
            list.add(shield.writeToNBT(new CompoundTag()));
         }

         nbt.put("Shields", list);
      }

      nbt.putString("Map", this.map.identifier);
      nbt.put("Score", this.score.writeToNBT());
      nbt.put("Eliminations", this.eliminations.writeToNBT());
      return nbt;
   }

   @Override
   public FTMap getMap() {
      return this.map;
   }

   @Override
   public int getUniqueShieldId() {
      return ++this.nextShieldId;
   }

   @Override
   public void updateCaptureTime(ScoreTeam team) {
      switch (team) {
         case RED:
            this.redPointTime++;
            break;
         case BLUE:
            this.bluePointTime++;
      }
   }

   public int getControlTime(ScoreTeam team) {
      return team == ScoreTeam.RED ? this.redPointTime : this.bluePointTime;
   }

   @Override
   public FiskTagMatch.Result update(Level world) {
      if (!this.started.get()) {
         return FiskTagMatch.Result.CONTINUE;
      }

      if (--this.timeRemaining <= 0) {
         return FiskTagMatch.Result.STOP;
      }

      int red = this.gamemode.winCondition.eval(world, this, ScoreTeam.RED);
      int blue = this.gamemode.winCondition.eval(world, this, ScoreTeam.BLUE);
      if (!world.isClientSide()) {
         this.eliminations.update(world);
         this.controlPoints.forEach(t -> t.tick(world, this));
         this.shields.removeIf(t -> t.tick(world));
         if (this.firstUpdate || this.timeRemaining % 20 == 0 || red != this.redScore || blue != this.blueScore) {
            this.redScore = red;
            this.blueScore = blue;
            FTNetworkManager.wrapper
               .sendToDimension(new MessageSyncMatchInfo(this.timeRemaining, this.redScore, this.blueScore), world.dimension());
         }

         this.scoreboard.update(world);
      }

      this.firstUpdate = false;
      if (this.gamemode.onUpdateMatch(this, world, red, blue) == FiskTagMatch.Result.STOP) {
         return FiskTagMatch.Result.STOP;
      }

      if (world.getServer() != null && world.getServer().isSingleplayer()) {
         if (!this.gamemode.isTeamBased()) {
            if (world.players().isEmpty()) {
               return FiskTagMatch.Result.STOP;
            }

            return FiskTagMatch.Result.CONTINUE;
         }

         for (ScoreTeam team : ScoreTeam.values()) {
            if (team.getMembers(world).isEmpty()) {
               return FiskTagMatch.Result.STOP;
            }
         }
      }

      return FiskTagMatch.Result.CONTINUE;
   }

   private void start(Level world) {
      FTMapData data = FTMapData.get(world);
      Schematic s = this.map.getSchematic();
      // NOTA (1.21.1): func_72877_b (setDayTime do Level 1.7) vive no ServerLevelData neste port
      ((net.minecraft.world.level.storage.ServerLevelData)world.getLevelData()).setDayTime(this.map.getTime());
      data.projectMap(null);
      ThrottledSchematicExecutor.create(
            agent -> {
               int minX = data.mapCoords.getX() - s.width / 2 >> 4;
               int maxX = data.mapCoords.getX() + s.width / 2 >> 4;
               int minZ = data.mapCoords.getZ() - s.length / 2 >> 4;
               int maxZ = data.mapCoords.getZ() + s.length / 2 >> 4;
               FTNetworkManager.wrapper
                  .sendToDimension(new MessageSyncBiomes(minX, minZ, maxX, maxZ, this.map.getBiomeKey()), world.dimension());
               MessageSyncBiomes.set(world, minX, minZ, maxX, maxZ, this.map.getBiomeKey());
               this.eliminations.reset();
               this.scoreboard.update(world);
               this.gamemode.onStartMatch(this, data.mapCoords, this.map);
               if (this.gamemode.isTeamBased()) {
                  for (ScoreTeam team : ScoreTeam.values()) {
                     for (Player player : team.getMembers(world)) {
                        this.session.respawn(player, team, FiskTagMatch.MatchState.START);
                        FTScoreObjective.DEATHS.reset(player);
                        FTScoreObjective.KILLS.reset(player);
                        FTNetworkManager.wrapper.sendTo(new MessageReloadChunks(), (ServerPlayer)player);
                     }
                  }
               } else {
                  for (Player player : world.players()) {
                     this.session.respawn(player, null, FiskTagMatch.MatchState.START);
                     FTScoreObjective.DEATHS.reset(player);
                     FTScoreObjective.KILLS.reset(player);
                     FTNetworkManager.wrapper.sendTo(new MessageReloadChunks(), (ServerPlayer)player);
                  }
               }

               FTScoreObjective.KILLS.setDisplay(world, 0);
               FTNetworkManager.wrapper
                  .sendToDimension(
                     new MessageFTSession.SyncGame(this.gamemode, this.eliminations, this.timeRemaining, this.controlPoints, this.shields),
                     world.dimension()
                  );
               FTNetworkManager.wrapper.sendToDimension(new MessageFTScoreboard.Sync(this.scoreboard), world.dimension());
               this.started.set(true);
            }
         )
         .execute(s.agent(world, data.mapCoords).centered(), SchematicOperation.LOAD);
   }

   @Override
   void stop(Level world, Consumer<SchematicAgent> onFinished) {
      if (this.gamemode.isTeamBased()) {
         this.teamVictory(world);
      } else {
         this.soloVictory(world);
      }

      FTMapData data = FTMapData.get(world);
      ThrottledSchematicExecutor.create(agent -> {
         onFinished.accept(agent);
         FTNetworkManager.wrapper.sendToDimension(new MessageReloadChunks(), world.dimension());
      }).execute(this.map.getSchematic().agent(world, data.mapCoords).centered(), SchematicOperation.CLEAR);
      ((net.minecraft.world.level.storage.ServerLevelData)world.getLevelData()).setDayTime(6000L);
      world.getScoreboard().setDisplayObjective(DisplaySlot.values()[0], null);
      FTNetworkManager.wrapper.sendToDimension(new MessageFTSession.StopGame(), world.dimension());
   }

   private void teamVictory(Level world) {
      MutableComponent message = null;
      ScoreTeam winners = null;
      int red = this.gamemode.winCondition.eval(world, this, ScoreTeam.RED);
      int blue = this.gamemode.winCondition.eval(world, this, ScoreTeam.BLUE);
      if (red == blue && this.gamemode.winCondition != WinCondition.KILLS) {
         red = ScoreTeam.RED.sum(world, ScoreTeam.KILLS);
         blue = ScoreTeam.BLUE.sum(world, ScoreTeam.KILLS);
      }

      if (red > blue) {
         winners = ScoreTeam.RED;
      } else if (blue > red) {
         winners = ScoreTeam.BLUE;
      } else {
         message = Component.translatable("fisktag.ingame.win.draw");
      }

      if (winners != null) {
         MutableComponent c = Component.translatable(winners.getUnlocalizedName()).withStyle(winners.formatting);
         message = Component.translatable("fisktag.ingame.win", c);
      }

      message.withStyle(s -> s.withColor(ChatFormatting.GOLD).withBold(true));
      FTHelper.broadcastChatMessage(world, message);

      for (Player player : world.players()) {
         ScoreTeam team = ScoreTeam.get(player);
         boolean victory = winners != null && team == winners;
         if (victory) {
            ScoreEvent.ScoreReason.VICTORY.get(this.gamemode).add(player, 100);
         }

         this.session.respawn(player, team, FiskTagMatch.MatchState.END);
         FiskTagConfig.dispatchSound(player, victory ? SoundTrigger.MATCH_VICTORY : (red == blue ? SoundTrigger.MATCH_DRAW : SoundTrigger.MATCH_DEFEAT));
         if (player instanceof ServerPlayer) {
            MutableComponent var10 = Component.translatable("fisktag.ingame.win." + (victory ? "victory" : "defeat"));
            var10.withStyle(s -> s.withColor(victory ? ChatFormatting.GREEN : ChatFormatting.DARK_RED).withBold(true));
            FTNetworkManager.wrapper.sendTo(new MessageOverlayMessage(0, var10, 80), (ServerPlayer)player);
         }
      }

      for (String name : (List<String>)Stream.of(ScoreTeam.values()).flatMap(t -> t.get(world).getPlayers().stream()).collect(Collectors.toList())) {
         ScoreboardHelper.removeFromTeams(world, name);
      }
   }

   public Comparator<Player> compareWinning() {
      return this.gamemode
         .winCondition
         .comparator(this)
         .thenComparing(Comparator.comparingInt(ScoreTeam.KILLS))
         .thenComparing(Comparator.comparingInt(t -> ScoreTeam.POINTS.applyAsInt(t, this)))
         .reversed()
         .thenComparing(Comparator.comparingInt(ScoreTeam.DEATHS));
   }

   private void soloVictory(Level world) {
      List<Player> players = world.players()
         .stream()
         .filter(t -> FTPlayerData.PlayerState.get(t).isPlaying())
         .sorted(this.compareWinning())
         .collect(Collectors.toList());

      for (int i = 0; i < players.size(); i++) {
         Player player = players.get(i);
         boolean victory = i == 0;
         if (victory) {
            MutableComponent c = Component.translatable("fisktag.ingame.win.player", Component.literal(player.getName().getString()));
            c.withStyle(s -> s.withColor(ChatFormatting.GOLD).withBold(true));
            FTHelper.broadcastChatMessage(world, c);
            ScoreEvent.ScoreReason.VICTORY.get(this.gamemode).add(player, 100);
         }

         this.session.respawn(player, null, FiskTagMatch.MatchState.END);
         FiskTagConfig.dispatchSound(player, victory ? SoundTrigger.MATCH_VICTORY : SoundTrigger.MATCH_DEFEAT);
         if (player instanceof ServerPlayer) {
            MutableComponent message = Component.translatable("fisktag.ingame.win." + (victory ? "victory" : "defeat"));
            message.withStyle(s -> s.withColor(victory ? ChatFormatting.GREEN : ChatFormatting.DARK_RED).withBold(true));
            FTNetworkManager.wrapper.sendTo(new MessageOverlayMessage(0, message, 80), (ServerPlayer)player);
         }
      }
   }

   @Override
   public FiskTagMatch.RespawnResult respawnPlayer(Player player, ScoreTeam team, FiskTagMatch.MatchState state) {
      if ((team != null || !this.gamemode.isTeamBased()) && FTPlayerData.PlayerState.get(player) != FTPlayerData.PlayerState.SPECTATING) {
         if (!this.gamemode.isTeamBased() && team != null) {
            ScoreboardHelper.removeFromTeams(player);
            team = null;
         }

         AtomicReference<ScoreTeam> teamRef = new AtomicReference<>(team);
         FiskTagMatch.RespawnResult res = this.gamemode.onPlayerRespawn(this, player, teamRef, state);
         if (res != FiskTagMatch.RespawnResult.NONE) {
            return res;
         }

         team = teamRef.get();
         FTHelper.prepareRespawn(player);
         if (player instanceof ServerPlayer) {
            this.gamemode.selectSpawnLocation(this, player, team, state).setToLocation((ServerPlayer)player);
         }

         this.resetPlayer(player, team);
         player.closeContainer();
         return FiskTagMatch.RespawnResult.RESPAWN;
      } else {
         return FiskTagMatch.RespawnResult.SPECTATE;
      }
   }

   @Override
   public void resetPlayer(Player player, ScoreTeam team) {
      FTPlayerData data = FTPlayerData.getData(player);
      Pair<HeroIteration, ItemStack> equipment = this.gamemode.getEquipment(this, player, team, data);
      if (data.ammoUsed > 0) {
         ItemStack stack = player.getMainHandItem();
         FiskTagWeapon.get(stack)
            .filter(FiskTagWeapon::usesAmmo)
            .ifPresent(t -> IReloadableWeapon.setAmmo(stack, Math.max(IReloadableWeapon.getAmmo(stack) - data.ammoUsed, 0)));
         data.ammoUsed = 0;
      }

      Vars.WEAPON_ANIMATION_TIMER.set(player, 0.0F);
      Vars.WEAPON_ANIMATION_SPIN_TIMER.set(player, 0.0F);
      player.getInventory().setItem(0, equipment.getValue());
      player.getInventory().selected = 0;
      player.getInventory().setChanged();
      if (equipment.getKey() != null) {
         for (int i = 0; i < 4; i++) {
            player.getInventory().setItem(39 - i, equipment.getKey().createArmor(i));
         }
      }

      player.setHealth(player.getMaxHealth());
      data.heal();
   }

   public static ServerFiskTagMatch start(FiskTagSession session, Level world, FTMap map, Gamemode gamemode, int time) {
      ServerFiskTagMatch match = new ServerFiskTagMatch(session, map, gamemode, new EliminationMap(), time);
      match.start(world);
      return match;
   }
}
