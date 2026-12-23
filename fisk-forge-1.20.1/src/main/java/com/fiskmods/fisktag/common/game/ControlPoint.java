package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageControlPoint;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.sound.DispatchContextType;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchContext;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatchData;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.pack.accessor.JSControlPoint;
import com.fiskmods.heroes.common.network.IMessage;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import net.minecraft.world.level.level.Level;

public class ControlPoint implements IDispatchContext {
   private final Map<UUID, ControlPoint.Entry> players = new HashMap<>();
   private final List<Integer> playerIds = new ArrayList<>();
   public final ChunkCoordinates coords;
   public final ObjectiveLocation.ObjectiveType type;
   public final ControlPointInfo info;
   public final int index;
   private CaptureState state;
   private AABB bounds;
   public ScoreTeam prevCaptured;
   public float captureFade;
   public float prevCaptureFade;
   private boolean needsInit;
   private boolean isValid = true;

   public ControlPoint(ChunkCoordinates coords, ObjectiveLocation.ObjectiveType type, ControlPointInfo info, int index) {
      this.coords = coords;
      this.type = type;
      this.info = info;
      this.index = index;
      this.setState(new CaptureState());
   }

   public ControlPoint(CompoundTag nbt, int index) {
      this.coords = new ChunkCoordinates(nbt.getInteger("x"), nbt.getInteger("y"), nbt.getInteger("z"));
      this.type = ObjectiveLocation.ObjectiveType.fromOrdinal(nbt.getByte("Type"));
      this.info = new ControlPointInfo(nbt.getCompoundTag("Info"));
      this.index = index;
      if (nbt.hasKey("State", 10)) {
         this.setState(new CaptureState(nbt.getCompoundTag("State")));
      } else {
         this.setState(new CaptureState());
      }
   }

   public ControlPoint(ByteBuf buf) {
      this(
         new ChunkCoordinates(buf.readInt(), buf.readInt(), buf.readInt()),
         ObjectiveLocation.ObjectiveType.fromOrdinal(buf.readByte()),
         new ControlPointInfo(buf),
         buf.readByte() & 255
      );
      this.setState(new CaptureState(buf));
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.setInteger("x", this.coords.posX);
      nbt.setInteger("y", this.coords.posY);
      nbt.setInteger("z", this.coords.posZ);
      nbt.setByte("Type", (byte)this.type.ordinal());
      nbt.setTag("Info", this.info.writeToNBT(new CompoundTag()));
      nbt.setTag("State", this.state.writeToNBT(new CompoundTag()));
      return nbt;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.coords.posX);
      buf.writeInt(this.coords.posY);
      buf.writeInt(this.coords.posZ);
      buf.writeByte(this.type.ordinal());
      this.info.toBytes(buf);
      buf.writeByte(this.index);
      this.state.toBytes(buf);
   }

   public boolean isValid() {
      return this.isValid;
   }

   public void invalidate() {
      this.isValid = false;
   }

   public boolean isEmpty() {
      return this.playerIds.isEmpty();
   }

   public Stream<Player> getPlayers() {
      return this.players.values().stream().filter(ControlPoint.Entry::isInside).map(ControlPoint.Entry::getPlayer);
   }

   public boolean contains(Entity entity) {
      return this.playerIds.contains(entity.getEntityId());
   }

   public String getLocalizedName() {
      return this.info.getUnlocalizedName() != null ? this.info.getLocalizedName() : this.type.getLocalizedName();
   }

   public int getColor(Level world, ScoreTeam team) {
      return FTMapData.get(world)
         .config()
         .map(config -> Optional.ofNullable(team).map(config::getTeam).map(FTTeam::getGameColor).orElse(config.controlPointColor))
         .orElse(-1);
   }

   public int getColor(Level world) {
      return this.getColor(world, this.state.getCaptureTeam());
   }

   public AABB getBounds() {
      return this.bounds != null
         ? this.bounds
         : (
            this.bounds = AABB.getBoundingBox(
                  this.coords.posX + 0.5,
                  this.coords.posY,
                  this.coords.posZ + 0.5,
                  this.coords.posX + 0.5,
                  this.coords.posY + this.info.getHeight(),
                  this.coords.posZ + 0.5
               )
               .expand(this.info.getRange(), 0.0, this.info.getRange())
         );
   }

   public CaptureState getState() {
      return this.state;
   }

   public void setState(CaptureState state) {
      state.point = this;
      this.state = state;
   }

   private void sendToAllWatching(IMessage message) {
      this.players.values().stream().map(ControlPoint.Entry::getPlayer).forEach(t -> FTNetworkManager.wrapper.sendTo(message, (ServerPlayer)t));
   }

   public void startWatching(Player player) {
      this.players.put(player.getUniqueID(), new ControlPoint.Entry(player));
   }

   public void stopWatching(Player player) {
      this.players.remove(player.getUniqueID());
   }

   public void updatePlayers(int[] ids) {
      this.playerIds.clear();
      IntStream.of(ids).forEach(this.playerIds::add);
   }

   public void tick(Level world, FiskTagMatch match) {
      if (world.isRemote) {
         if (!this.contains(FiskHeroes.proxy.getPlayer())) {
            this.state.tick(world, match);
         }

         if (this.needsInit && FTMapData.get(world).getConfig() != null) {
            this.dispatchSoundAt(world, SoundTrigger.POINT_AMBIENT);
            this.needsInit = false;
         }

         this.prevCaptureFade = this.captureFade;
         if (this.prevCaptured != this.state.getCaptureTeam()) {
            if (this.captureFade >= 1.0F) {
               this.prevCaptured = this.state.getCaptureTeam();
               this.captureFade = this.prevCaptureFade = 0.0F;
               return;
            }

            this.captureFade += 0.16666667F;
         }
      } else {
         List<Player> list = world.getEntitiesWithinAABB(Player.class, this.getBounds());
         int balance = 0;

         for (Player player : list) {
            ScoreTeam team = ScoreTeam.get(player);
            if (team != null) {
               if (this.info.getEdges() != 4) {
                  double dist = player.getDistanceSq(this.coords.posX + 0.5, player.posY, this.coords.posZ + 0.5);
                  double d = this.info.getRange() + player.width / 2.0F;
                  if (dist > d * d) {
                     continue;
                  }
               }

               ControlPoint.Entry e = this.players.get(player.getUniqueID());
               if (e != null) {
                  e.keepAlive();
               } else {
                  this.players.put(player.getUniqueID(), e = new ControlPoint.Entry(player));
                  e.keepAlive();
                  FTNetworkManager.wrapper.sendTo(new MessageControlPoint.StartWatching(this.index, this.state), (ServerPlayer)player);
               }

               balance += team.getBias();
            }
         }

         this.players.values().removeIf(ControlPoint.Entry::tryRemove);
         int playerHash = this.playerIds.hashCode();
         int[] newIds = this.getPlayers().mapToInt(Entity::getEntityId).toArray();
         if (this.state.getBalance() != balance || this.playerIds.hashCode() != playerHash) {
            FTNetworkManager.wrapper.sendToDimension(new MessageControlPoint.SyncBalance(this.index, balance, newIds), world.provider.dimensionId);
            this.state.setBalance(balance);
            this.updatePlayers(newIds);
         }

         float progress = this.state.getProgress();
         this.state.tick(world, match);
         if (this.state.getProgress() != progress) {
            this.sendToAllWatching(new MessageControlPoint.SyncProgress(this.index, this.state.getProgress()));
         }
      }
   }

   public void initClient() {
      this.needsInit = true;
   }

   protected Optional<SoundDispatchData> makeDispatchData(Level world, SoundTrigger trigger) {
      return FTMapData.get(world).config().map(trigger::data).map(t -> t.contextualize(this));
   }

   protected void dispatchSoundAt(Entity entity, SoundTrigger trigger) {
      this.makeDispatchData(entity.worldObj, trigger).ifPresent(t -> t.dispatch(entity));
   }

   protected void dispatchSoundAt(Level world, SoundTrigger trigger) {
      this.makeDispatchData(world, trigger)
         .ifPresent(t -> t.dispatch(world, this.coords.posX + 0.5, this.coords.posY + 0.5, this.coords.posZ + 0.5));
   }

   @Override
   public DispatchContextType getContextType() {
      return DispatchContextType.CONTROL_POINT;
   }

   @Override
   public Object createContext() {
      return JSControlPoint.wrap(this);
   }

   @Override
   public void serializeContext(ByteBuf buf) {
      buf.writeByte(this.index);
   }

   public static Function<Level, ?> fromBytes(ByteBuf buf) {
      int index = buf.readByte() & 255;
      return world -> FiskTagSession.get(world).map(FiskTagSession::getMatch).map(t -> t.getControlPoint(index)).map(JSControlPoint::wrap).orElse(null);
   }

   private class Entry {
      private final Player player;
      private int ticksOutside;
      private int ticksInside;

      public Entry(Player player) {
         this.player = player;
      }

      public Player getPlayer() {
         return this.player;
      }

      public boolean isInside() {
         return this.ticksInside > 0;
      }

      public void keepAlive() {
         if (this.ticksInside == 0 && (this.ticksOutside == 0 || this.ticksOutside > 8)) {
            ControlPoint.this.dispatchSoundAt(this.player, SoundTrigger.POINT_ENTER);
         }

         this.ticksOutside = 0;
         this.ticksInside++;
      }

      public boolean tryRemove() {
         if (this.ticksOutside == 1) {
            if (this.ticksInside > 8) {
               ControlPoint.this.dispatchSoundAt(this.player, SoundTrigger.POINT_EXIT);
            }

            this.ticksInside = 0;
         }

         if (++this.ticksOutside > 100) {
            FTNetworkManager.wrapper.sendTo(new MessageControlPoint.StopWatching(ControlPoint.this.index), (ServerPlayer)this.player);
            return true;
         } else {
            return false;
         }
      }
   }
}
