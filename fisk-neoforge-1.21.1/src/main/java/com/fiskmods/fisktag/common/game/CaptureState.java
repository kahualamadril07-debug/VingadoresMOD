package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.ScoreEvent;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageControlPoint;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/** Port fiel de CaptureState (fisktag 1.7.10): progresso de captura de um ponto de controle. */
public class CaptureState {
   private ScoreTeam captureTeam;
   private float progress;
   private int balance;
   ControlPoint point;

   public CaptureState() {
   }

   public CaptureState(CompoundTag nbt) {
      this.progress = nbt.getFloat("Progress");
      if (nbt.contains("CaptureTeam", Tag.TAG_ANY_NUMERIC)) {
         this.captureTeam = ScoreTeam.fromBias(nbt.getByte("CaptureTeam"));
      }
   }

   public CaptureState(ByteBuf buf) {
      this.captureTeam = ScoreTeam.fromBias(buf.readByte());
      this.progress = buf.readShort() / 32767.0F;
      this.balance = buf.readByte();
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.putFloat("Progress", this.progress);
      if (this.captureTeam != null) {
         nbt.putByte("CaptureTeam", (byte)this.captureTeam.getBias());
      }

      return nbt;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.captureTeam != null ? this.captureTeam.getBias() : 0);
      buf.writeShort((short)(this.progress * 32767.0F));
      buf.writeByte(this.balance);
   }

   public ScoreTeam getCaptureTeam() {
      return this.captureTeam;
   }

   public Optional<ScoreTeam> captured() {
      return Optional.ofNullable(this.captureTeam);
   }

   public int getBalance() {
      return this.balance;
   }

   public void setBalance(int balance) {
      this.balance = balance;
   }

   public float getProgress() {
      return this.progress;
   }

   public void setProgress(float progress) {
      this.progress = progress;
   }

   public void tick(Level world, FiskTagMatch match) {
      if (!world.isClientSide && this.captureTeam != null) {
         match.updateCaptureTime(this.captureTeam);
      }

      int capTicks = FTMapData.get(world).config().map(match.getGamemode()::getCaptureTime).orElse(200);
      if (this.balance == 0) {
         if (this.point.isEmpty()) {
            int target = this.captureTeam != null ? this.captureTeam.getBias() : 0;
            if (this.progress != target) {
               this.progress = this.progress + (this.progress < target ? 1.0F : -1.0F) / capTicks;
            }
         }
      } else {
         float i = this.progress;
         this.progress = Mth.clamp(this.progress + (float)this.balance / capTicks, -1.0F, 1.0F);
         if (!world.isClientSide) {
            if (this.captureTeam != null) {
               if (i * this.progress <= 0.0F) {
                  this.capture(world, null);
               }
            } else if (Math.abs(this.progress) == 1.0F) {
               this.capture(world, ScoreTeam.fromBias(this.progress));
            }
         }
      }
   }

   public void capture(Level world, ScoreTeam team) {
      if (!world.isClientSide) {
         FTNetworkManager.wrapper.sendToDimension(new MessageControlPoint.Capture(this.point.index, team), world.dimension());
         this.point.getPlayers().filter(t -> team == ScoreTeam.get(t)).forEach(t -> ScoreEvent.CAPTURE.add(t, 60));
      } else {
         FiskTagConfig.dispatchSound(
            world,
            this.point.coords.getX() + 0.5,
            this.point.coords.getY() + 0.5,
            this.point.coords.getZ() + 0.5,
            this.captureTeam != null ? SoundTrigger.POINT_CONTEST : SoundTrigger.POINT_CAPTURE
         );
      }

      this.captureTeam = team;
   }
}
