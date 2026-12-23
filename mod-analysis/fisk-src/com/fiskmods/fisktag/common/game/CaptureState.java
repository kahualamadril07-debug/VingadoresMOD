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
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class CaptureState {
   private ScoreTeam captureTeam;
   private float progress;
   private int balance;
   ControlPoint point;

   public CaptureState() {
   }

   public CaptureState(NBTTagCompound nbt) {
      this.progress = nbt.func_74760_g("Progress");
      if (nbt.func_150297_b("CaptureTeam", 99)) {
         this.captureTeam = ScoreTeam.fromBias(nbt.func_74771_c("CaptureTeam"));
      }
   }

   public CaptureState(ByteBuf buf) {
      this.captureTeam = ScoreTeam.fromBias(buf.readByte());
      this.progress = buf.readShort() / 32767.0F;
      this.balance = buf.readByte();
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      nbt.func_74776_a("Progress", this.progress);
      if (this.captureTeam != null) {
         nbt.func_74774_a("CaptureTeam", (byte)this.captureTeam.getBias());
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

   public void tick(World world, FiskTagMatch match) {
      if (!world.field_72995_K && this.captureTeam != null) {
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
         this.progress = MathHelper.func_76131_a(this.progress + (float)this.balance / capTicks, -1.0F, 1.0F);
         if (!world.field_72995_K) {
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

   public void capture(World world, ScoreTeam team) {
      if (!world.field_72995_K) {
         FTNetworkManager.wrapper.sendToDimension(new MessageControlPoint.Capture(this.point.index, team), world.field_73011_w.field_76574_g);
         this.point.getPlayers().filter(t -> team == ScoreTeam.get(t)).forEach(t -> ScoreEvent.CAPTURE.add(t, 60));
      } else {
         FiskTagConfig.dispatchSound(
            world,
            this.point.coords.field_71574_a + 0.5,
            this.point.coords.field_71572_b + 0.5,
            this.point.coords.field_71573_c + 0.5,
            this.captureTeam != null ? SoundTrigger.POINT_CONTEST : SoundTrigger.POINT_CAPTURE
         );
      }

      this.captureTeam = team;
   }
}
