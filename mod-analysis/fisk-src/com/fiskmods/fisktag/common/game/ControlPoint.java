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
import cpw.mods.fml.common.network.simpleimpl.IMessage;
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
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

public class ControlPoint implements IDispatchContext {
   private final Map<UUID, ControlPoint.Entry> players = new HashMap<>();
   private final List<Integer> playerIds = new ArrayList<>();
   public final ChunkCoordinates coords;
   public final ObjectiveLocation.ObjectiveType type;
   public final ControlPointInfo info;
   public final int index;
   private CaptureState state;
   private AxisAlignedBB bounds;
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

   public ControlPoint(NBTTagCompound nbt, int index) {
      this.coords = new ChunkCoordinates(nbt.func_74762_e("x"), nbt.func_74762_e("y"), nbt.func_74762_e("z"));
      this.type = ObjectiveLocation.ObjectiveType.fromOrdinal(nbt.func_74771_c("Type"));
      this.info = new ControlPointInfo(nbt.func_74775_l("Info"));
      this.index = index;
      if (nbt.func_150297_b("State", 10)) {
         this.setState(new CaptureState(nbt.func_74775_l("State")));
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

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      nbt.func_74768_a("x", this.coords.field_71574_a);
      nbt.func_74768_a("y", this.coords.field_71572_b);
      nbt.func_74768_a("z", this.coords.field_71573_c);
      nbt.func_74774_a("Type", (byte)this.type.ordinal());
      nbt.func_74782_a("Info", this.info.writeToNBT(new NBTTagCompound()));
      nbt.func_74782_a("State", this.state.writeToNBT(new NBTTagCompound()));
      return nbt;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.coords.field_71574_a);
      buf.writeInt(this.coords.field_71572_b);
      buf.writeInt(this.coords.field_71573_c);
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

   public Stream<EntityPlayer> getPlayers() {
      return this.players.values().stream().filter(ControlPoint.Entry::isInside).map(ControlPoint.Entry::getPlayer);
   }

   public boolean contains(Entity entity) {
      return this.playerIds.contains(entity.func_145782_y());
   }

   public String getLocalizedName() {
      return this.info.getUnlocalizedName() != null ? this.info.getLocalizedName() : this.type.getLocalizedName();
   }

   public int getColor(World world, ScoreTeam team) {
      return FTMapData.get(world)
         .config()
         .map(config -> Optional.ofNullable(team).map(config::getTeam).map(FTTeam::getGameColor).orElse(config.controlPointColor))
         .orElse(-1);
   }

   public int getColor(World world) {
      return this.getColor(world, this.state.getCaptureTeam());
   }

   public AxisAlignedBB getBounds() {
      return this.bounds != null
         ? this.bounds
         : (
            this.bounds = AxisAlignedBB.func_72330_a(
                  this.coords.field_71574_a + 0.5,
                  this.coords.field_71572_b,
                  this.coords.field_71573_c + 0.5,
                  this.coords.field_71574_a + 0.5,
                  this.coords.field_71572_b + this.info.getHeight(),
                  this.coords.field_71573_c + 0.5
               )
               .func_72314_b(this.info.getRange(), 0.0, this.info.getRange())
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
      this.players.values().stream().map(ControlPoint.Entry::getPlayer).forEach(t -> FTNetworkManager.wrapper.sendTo(message, (EntityPlayerMP)t));
   }

   public void startWatching(EntityPlayer player) {
      this.players.put(player.func_110124_au(), new ControlPoint.Entry(player));
   }

   public void stopWatching(EntityPlayer player) {
      this.players.remove(player.func_110124_au());
   }

   public void updatePlayers(int[] ids) {
      this.playerIds.clear();
      IntStream.of(ids).forEach(this.playerIds::add);
   }

   public void tick(World world, FiskTagMatch match) {
      if (world.field_72995_K) {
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
         List<EntityPlayer> list = world.func_72872_a(EntityPlayer.class, this.getBounds());
         int balance = 0;

         for (EntityPlayer player : list) {
            ScoreTeam team = ScoreTeam.get(player);
            if (team != null) {
               if (this.info.getEdges() != 4) {
                  double dist = player.func_70092_e(this.coords.field_71574_a + 0.5, player.field_70163_u, this.coords.field_71573_c + 0.5);
                  double d = this.info.getRange() + player.field_70130_N / 2.0F;
                  if (dist > d * d) {
                     continue;
                  }
               }

               ControlPoint.Entry e = this.players.get(player.func_110124_au());
               if (e != null) {
                  e.keepAlive();
               } else {
                  this.players.put(player.func_110124_au(), e = new ControlPoint.Entry(player));
                  e.keepAlive();
                  FTNetworkManager.wrapper.sendTo(new MessageControlPoint.StartWatching(this.index, this.state), (EntityPlayerMP)player);
               }

               balance += team.getBias();
            }
         }

         this.players.values().removeIf(ControlPoint.Entry::tryRemove);
         int playerHash = this.playerIds.hashCode();
         int[] newIds = this.getPlayers().mapToInt(Entity::func_145782_y).toArray();
         if (this.state.getBalance() != balance || this.playerIds.hashCode() != playerHash) {
            FTNetworkManager.wrapper.sendToDimension(new MessageControlPoint.SyncBalance(this.index, balance, newIds), world.field_73011_w.field_76574_g);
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

   protected Optional<SoundDispatchData> makeDispatchData(World world, SoundTrigger trigger) {
      return FTMapData.get(world).config().map(trigger::data).map(t -> t.contextualize(this));
   }

   protected void dispatchSoundAt(Entity entity, SoundTrigger trigger) {
      this.makeDispatchData(entity.field_70170_p, trigger).ifPresent(t -> t.dispatch(entity));
   }

   protected void dispatchSoundAt(World world, SoundTrigger trigger) {
      this.makeDispatchData(world, trigger)
         .ifPresent(t -> t.dispatch(world, this.coords.field_71574_a + 0.5, this.coords.field_71572_b + 0.5, this.coords.field_71573_c + 0.5));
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

   public static Function<World, ?> fromBytes(ByteBuf buf) {
      int index = buf.readByte() & 255;
      return world -> FiskTagSession.get(world).map(FiskTagSession::getMatch).map(t -> t.getControlPoint(index)).map(JSControlPoint::wrap).orElse(null);
   }

   private class Entry {
      private final EntityPlayer player;
      private int ticksOutside;
      private int ticksInside;

      public Entry(EntityPlayer player) {
         this.player = player;
      }

      public EntityPlayer getPlayer() {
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
            FTNetworkManager.wrapper.sendTo(new MessageControlPoint.StopWatching(ControlPoint.this.index), (EntityPlayerMP)this.player);
            return true;
         } else {
            return false;
         }
      }
   }
}
