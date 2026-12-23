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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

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

   public static ServerFiskTagMatch readFromNBT(FiskTagSession session, FTMapData data, NBTTagCompound nbt) {
      FTMap map = data.maps.get(nbt.func_74779_i("Map"));
      if (map == null) {
         return null;
      }

      Gamemode gamemode = Gamemode.get(nbt.func_74771_c("GameType"));
      int time = nbt.func_74762_e("Time");
      EliminationMap eliminations;
      if (nbt.func_150297_b("Eliminations", 9)) {
         eliminations = new EliminationMap(nbt.func_150295_c("Eliminations", 10));
      } else {
         eliminations = new EliminationMap();
      }

      ServerFiskTagMatch match = new ServerFiskTagMatch(session, map, gamemode, eliminations, time);
      match.nextShieldId = nbt.func_74771_c("NextShieldId");
      match.redPointTime = nbt.func_74762_e("RedControlTime");
      match.bluePointTime = nbt.func_74762_e("BlueControlTime");
      if (nbt.func_150297_b("ControlPoints", 9)) {
         NBTTagList list = nbt.func_150295_c("ControlPoints", 10);

         for (int i = 0; i < list.func_74745_c(); i++) {
            match.controlPoints.add(new ControlPoint(list.func_150305_b(i), match.controlPoints.size()));
         }
      }

      if (nbt.func_150297_b("Shields", 9)) {
         NBTTagList list = nbt.func_150295_c("Shields", 10);

         for (int i = 0; i < list.func_74745_c(); i++) {
            match.shields.add(new ShieldBarrier(list.func_150305_b(i)));
         }
      }

      match.score.readFromNBT(nbt.func_150295_c("Score", 10));
      match.started.set(true);
      return match;
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      nbt.func_74774_a("GameType", (byte)this.gamemode.id);
      nbt.func_74768_a("Time", this.timeRemaining);
      nbt.func_74768_a("RedControlTime", this.redPointTime);
      nbt.func_74768_a("BlueControlTime", this.bluePointTime);
      nbt.func_74774_a("NextShieldId", (byte)this.nextShieldId);
      if (!this.controlPoints.isEmpty()) {
         NBTTagList list = new NBTTagList();

         for (ControlPoint point : this.controlPoints) {
            list.func_74742_a(point.writeToNBT(new NBTTagCompound()));
         }

         nbt.func_74782_a("ControlPoints", list);
      }

      if (!this.shields.isEmpty()) {
         NBTTagList list = new NBTTagList();

         for (ShieldBarrier shield : this.shields) {
            list.func_74742_a(shield.writeToNBT(new NBTTagCompound()));
         }

         nbt.func_74782_a("Shields", list);
      }

      nbt.func_74778_a("Map", this.map.identifier);
      nbt.func_74782_a("Score", this.score.writeToNBT());
      nbt.func_74782_a("Eliminations", this.eliminations.writeToNBT());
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
   public FiskTagMatch.Result update(World world) {
      if (!this.started.get()) {
         return FiskTagMatch.Result.CONTINUE;
      }

      if (--this.timeRemaining <= 0) {
         return FiskTagMatch.Result.STOP;
      }

      int red = this.gamemode.winCondition.eval(world, this, ScoreTeam.RED);
      int blue = this.gamemode.winCondition.eval(world, this, ScoreTeam.BLUE);
      if (!world.field_72995_K) {
         this.eliminations.update(world);
         this.controlPoints.forEach(t -> t.tick(world, this));
         this.shields.removeIf(t -> t.tick(world));
         if (this.firstUpdate || this.timeRemaining % 20 == 0 || red != this.redScore || blue != this.blueScore) {
            this.redScore = red;
            this.blueScore = blue;
            FTNetworkManager.wrapper
               .sendToDimension(new MessageSyncMatchInfo(this.timeRemaining, this.redScore, this.blueScore), world.field_73011_w.field_76574_g);
         }

         this.scoreboard.update(world);
      }

      this.firstUpdate = false;
      if (this.gamemode.onUpdateMatch(this, world, red, blue) == FiskTagMatch.Result.STOP) {
         return FiskTagMatch.Result.STOP;
      }

      if (MinecraftServer.func_71276_C().func_71262_S()) {
         if (!this.gamemode.isTeamBased()) {
            if (world.field_73010_i.isEmpty()) {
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

   private void start(World world) {
      FTMapData data = FTMapData.get(world);
      Schematic s = this.map.getSchematic();
      world.func_72877_b(this.map.getTime());
      data.projectMap(null);
      ThrottledSchematicExecutor.create(
            agent -> {
               int minX = data.mapCoords.field_71574_a - s.width / 2 >> 4;
               int maxX = data.mapCoords.field_71574_a + s.width / 2 >> 4;
               int minZ = data.mapCoords.field_71573_c - s.length / 2 >> 4;
               int maxZ = data.mapCoords.field_71573_c + s.length / 2 >> 4;
               FTNetworkManager.wrapper
                  .sendToDimension(new MessageSyncBiomes(minX, minZ, maxX, maxZ, this.map.getBiome().field_76756_M), world.field_73011_w.field_76574_g);
               MessageSyncBiomes.set(world, minX, minZ, maxX, maxZ, this.map.getBiome().field_76756_M);
               this.eliminations.reset();
               this.scoreboard.update(world);
               this.gamemode.onStartMatch(this, data.mapCoords, this.map);
               if (this.gamemode.isTeamBased()) {
                  for (ScoreTeam team : ScoreTeam.values()) {
                     for (EntityPlayer player : team.getMembers(world)) {
                        this.session.respawn(player, team, FiskTagMatch.MatchState.START);
                        FTScoreObjective.DEATHS.reset(player);
                        FTScoreObjective.KILLS.reset(player);
                        FTNetworkManager.wrapper.sendTo(new MessageReloadChunks(), (EntityPlayerMP)player);
                     }
                  }
               } else {
                  for (EntityPlayer player : world.field_73010_i) {
                     this.session.respawn(player, null, FiskTagMatch.MatchState.START);
                     FTScoreObjective.DEATHS.reset(player);
                     FTScoreObjective.KILLS.reset(player);
                     FTNetworkManager.wrapper.sendTo(new MessageReloadChunks(), (EntityPlayerMP)player);
                  }
               }

               FTScoreObjective.KILLS.setDisplay(world, 0);
               FTNetworkManager.wrapper
                  .sendToDimension(
                     new MessageFTSession.SyncGame(this.gamemode, this.eliminations, this.timeRemaining, this.controlPoints, this.shields),
                     world.field_73011_w.field_76574_g
                  );
               FTNetworkManager.wrapper.sendToDimension(new MessageFTScoreboard.Sync(this.scoreboard), world.field_73011_w.field_76574_g);
               this.started.set(true);
            }
         )
         .execute(s.agent(world, data.mapCoords).centered(), SchematicOperation.LOAD);
   }

   @Override
   void stop(World world, Consumer<SchematicAgent> onFinished) {
      if (this.gamemode.isTeamBased()) {
         this.teamVictory(world);
      } else {
         this.soloVictory(world);
      }

      FTMapData data = FTMapData.get(world);
      ThrottledSchematicExecutor.create(agent -> {
         onFinished.accept(agent);
         FTNetworkManager.wrapper.sendToDimension(new MessageReloadChunks(), world.field_73011_w.field_76574_g);
      }).execute(this.map.getSchematic().agent(world, data.mapCoords).centered(), SchematicOperation.CLEAR);
      world.func_72877_b(6000L);
      world.func_96441_U().func_96530_a(0, null);
      FTNetworkManager.wrapper.sendToDimension(new MessageFTSession.StopGame(), world.field_73011_w.field_76574_g);
   }

   private void teamVictory(World world) {
      IChatComponent message = null;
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
         message = new ChatComponentTranslation("fisktag.ingame.win.draw", new Object[0]);
      }

      if (winners != null) {
         IChatComponent c = new ChatComponentTranslation(winners.getUnlocalizedName(), new Object[0]);
         c.func_150256_b().func_150238_a(winners.formatting);
         message = new ChatComponentTranslation("fisktag.ingame.win", new Object[]{c});
      }

      message.func_150255_a(new ChatStyle().func_150227_a(true).func_150238_a(EnumChatFormatting.GOLD));
      FTHelper.broadcastChatMessage(world, message);

      for (EntityPlayer player : world.field_73010_i) {
         ScoreTeam team = ScoreTeam.get(player);
         boolean victory = winners != null && team == winners;
         if (victory) {
            ScoreEvent.ScoreReason.VICTORY.get(this.gamemode).add(player, 100);
         }

         this.session.respawn(player, team, FiskTagMatch.MatchState.END);
         FiskTagConfig.dispatchSound(player, victory ? SoundTrigger.MATCH_VICTORY : (red == blue ? SoundTrigger.MATCH_DRAW : SoundTrigger.MATCH_DEFEAT));
         if (player instanceof EntityPlayerMP) {
            IChatComponent var10 = new ChatComponentTranslation("fisktag.ingame.win." + (victory ? "victory" : "defeat"), new Object[0]);
            var10.func_150256_b().func_150227_a(true).func_150238_a(victory ? EnumChatFormatting.GREEN : EnumChatFormatting.DARK_RED);
            FTNetworkManager.wrapper.sendTo(new MessageOverlayMessage(0, var10, 80), (EntityPlayerMP)player);
         }
      }

      for (String name : (List)Stream.of(ScoreTeam.values()).flatMap(t -> t.get(world).func_96670_d().stream()).collect(Collectors.toList())) {
         ScoreboardHelper.removeFromTeams(world, name);
      }
   }

   public Comparator<EntityPlayer> compareWinning() {
      return this.gamemode
         .winCondition
         .comparator(this)
         .thenComparing(Comparator.comparingInt(ScoreTeam.KILLS))
         .thenComparing(Comparator.comparingInt(t -> ScoreTeam.POINTS.applyAsInt(t, this)))
         .reversed()
         .thenComparing(Comparator.comparingInt(ScoreTeam.DEATHS));
   }

   private void soloVictory(World world) {
      List<EntityPlayer> players = world.field_73010_i
         .stream()
         .filter(t -> FTPlayerData.PlayerState.get(t).isPlaying())
         .sorted(this.compareWinning())
         .collect(Collectors.toList());

      for (int i = 0; i < players.size(); i++) {
         EntityPlayer player = players.get(i);
         boolean victory = i == 0;
         if (victory) {
            IChatComponent c = new ChatComponentText(player.func_70005_c_());
            c = new ChatComponentTranslation("fisktag.ingame.win.player", new Object[]{c});
            c.func_150255_a(new ChatStyle().func_150227_a(true).func_150238_a(EnumChatFormatting.GOLD));
            FTHelper.broadcastChatMessage(world, c);
            ScoreEvent.ScoreReason.VICTORY.get(this.gamemode).add(player, 100);
         }

         this.session.respawn(player, null, FiskTagMatch.MatchState.END);
         FiskTagConfig.dispatchSound(player, victory ? SoundTrigger.MATCH_VICTORY : SoundTrigger.MATCH_DEFEAT);
         if (player instanceof EntityPlayerMP) {
            IChatComponent message = new ChatComponentTranslation("fisktag.ingame.win." + (victory ? "victory" : "defeat"), new Object[0]);
            message.func_150256_b().func_150227_a(true).func_150238_a(victory ? EnumChatFormatting.GREEN : EnumChatFormatting.DARK_RED);
            FTNetworkManager.wrapper.sendTo(new MessageOverlayMessage(0, message, 80), (EntityPlayerMP)player);
         }
      }
   }

   @Override
   public FiskTagMatch.RespawnResult respawnPlayer(EntityPlayer player, ScoreTeam team, FiskTagMatch.MatchState state) {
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
         if (player instanceof EntityPlayerMP) {
            this.gamemode.selectSpawnLocation(this, player, team, state).setToLocation((EntityPlayerMP)player);
         }

         this.resetPlayer(player, team);
         player.func_71053_j();
         return FiskTagMatch.RespawnResult.RESPAWN;
      } else {
         return FiskTagMatch.RespawnResult.SPECTATE;
      }
   }

   @Override
   public void resetPlayer(EntityPlayer player, ScoreTeam team) {
      FTPlayerData data = FTPlayerData.getData(player);
      Pair<HeroIteration, ItemStack> equipment = this.gamemode.getEquipment(this, player, team, data);
      if (data.ammoUsed > 0) {
         ItemStack stack = player.func_70694_bm();
         FiskTagWeapon.get(stack)
            .filter(FiskTagWeapon::usesAmmo)
            .ifPresent(t -> IReloadableWeapon.setAmmo(stack, Math.max(IReloadableWeapon.getAmmo(stack) - data.ammoUsed, 0)));
         data.ammoUsed = 0;
      }

      Vars.WEAPON_ANIMATION_TIMER.set(player, 0.0F);
      Vars.WEAPON_ANIMATION_SPIN_TIMER.set(player, 0.0F);
      player.field_71071_by.func_70299_a(0, equipment.getValue());
      player.field_71071_by.field_70461_c = 0;
      player.field_71071_by.func_70296_d();
      if (equipment.getKey() != null) {
         for (int i = 0; i < 4; i++) {
            player.func_70062_b(4 - i, equipment.getKey().createArmor(i));
         }
      }

      player.func_70606_j(player.func_110138_aP());
      data.heal();
   }

   public static ServerFiskTagMatch start(FiskTagSession session, World world, FTMap map, Gamemode gamemode, int time) {
      ServerFiskTagMatch match = new ServerFiskTagMatch(session, map, gamemode, new EliminationMap(), time);
      match.start(world);
      return match;
   }
}
