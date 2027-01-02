package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.CaptureState;
import com.fiskmods.fisktag.common.game.ControlPoint;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

/**
 * Port fiel de MessageControlPoint (fisktag 1.7.10): mensagens de ponto de controle.
 * NOTA (1.21.1): o alerta visual de captura (HudElementAlerts) fica adiado com o HUD do fisktag.
 */
public abstract class MessageControlPoint<T extends MessageControlPoint<T>> extends AbstractMessage<T> {
   private int index;

   private MessageControlPoint() {
   }

   private MessageControlPoint(int index) {
      this.index = index;
   }

   public void fromBytes(ByteBuf buf) {
      this.index = buf.readByte() & 255;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.index);
   }

   @Override
   public void receive() {
      Level world = this.getWorld();
      FiskTagSession.get(world).map(FiskTagSession::getMatch).map(t -> t.getControlPoint(this.index)).ifPresent(t -> this.receive(world, t));
   }

   public abstract void receive(Level var1, ControlPoint var2);

   public static class Capture extends MessageControlPoint<MessageControlPoint.Capture> {
      private ScoreTeam team;

      public Capture() {
      }

      public Capture(int index, ScoreTeam team) {
         super(index);
         this.team = team;
      }

      @Override
      public void fromBytes(ByteBuf buf) {
         super.fromBytes(buf);
         this.team = ScoreTeam.fromBias(buf.readByte());
      }

      @Override
      public void toBytes(ByteBuf buf) {
         super.toBytes(buf);
         buf.writeByte(this.team != null ? this.team.getBias() : 0);
      }

      @Override
      public void receive(Level world, ControlPoint point) {
         ScoreTeam prev = point.getState().getCaptureTeam();
         point.getState().capture(world, this.team);
         int color = (prev == null ? this.team : prev.swap()).getTeam(world).map(FTTeam::getUIColor).orElse(-1);
         // NOTA (1.21.1): HudElementAlerts.addAlert(color, point.getLocalizedName(),
         // Component.translatable("gui.ingame.controlPoint." + (prev == null ? "captured" : "contested")).getString())
         // adiado com o HUD do fisktag
      }
   }

   public static class StartWatching extends MessageControlPoint<MessageControlPoint.StartWatching> {
      private CaptureState state;

      public StartWatching() {
      }

      public StartWatching(int index, CaptureState state) {
         super(index);
         this.state = state;
      }

      @Override
      public void fromBytes(ByteBuf buf) {
         super.fromBytes(buf);
         this.state = new CaptureState(buf);
      }

      @Override
      public void toBytes(ByteBuf buf) {
         super.toBytes(buf);
         this.state.toBytes(buf);
      }

      @Override
      public void receive(Level world, ControlPoint point) {
         point.startWatching(this.getPlayer());
         point.setState(this.state);
      }
   }

   public static class StopWatching extends MessageControlPoint<MessageControlPoint.StopWatching> {
      public StopWatching() {
      }

      public StopWatching(int index) {
         super(index);
      }

      @Override
      public void receive(Level world, ControlPoint point) {
         point.stopWatching(this.getPlayer());
      }
   }

   public static class SyncBalance extends MessageControlPoint<MessageControlPoint.SyncBalance> {
      private int balance;
      private int[] ids;

      public SyncBalance() {
      }

      public SyncBalance(int index, int balance, int[] ids) {
         super(index);
         this.balance = balance;
         this.ids = ids;
      }

      @Override
      public void fromBytes(ByteBuf buf) {
         super.fromBytes(buf);
         this.balance = buf.readByte();
         this.ids = new int[buf.readByte() & 0xFF];

         for (int i = 0; i < this.ids.length; i++) {
            this.ids[i] = buf.readInt();
         }
      }

      @Override
      public void toBytes(ByteBuf buf) {
         super.toBytes(buf);
         buf.writeByte(this.balance);
         buf.writeByte(this.ids.length);

         for (int id : this.ids) {
            buf.writeInt(id);
         }
      }

      @Override
      public void receive(Level world, ControlPoint point) {
         point.getState().setBalance(this.balance);
         point.updatePlayers(this.ids);
      }
   }

   public static class SyncProgress extends MessageControlPoint<MessageControlPoint.SyncProgress> {
      private float progress;

      public SyncProgress() {
      }

      public SyncProgress(int id, float progress) {
         super(id);
         this.progress = progress;
      }

      @Override
      public void fromBytes(ByteBuf buf) {
         super.fromBytes(buf);
         this.progress = buf.readShort() / 32767.0F;
      }

      @Override
      public void toBytes(ByteBuf buf) {
         super.toBytes(buf);
         buf.writeShort((short)(this.progress * 32767.0F));
      }

      @Override
      public void receive(Level world, ControlPoint point) {
         point.getState().setProgress(this.progress);
      }
   }
}
