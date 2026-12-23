package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.MovingSound;
import net.minecraft.resources.ResourceLocation;

@SideOnly(Side.CLIENT)
public class MovingSoundCreetleFly extends MovingSound implements IDistantSound {
   public final EntityCreetle creetle;
   private final float defPitch;

   public MovingSoundCreetleFly(EntityCreetle entity, boolean bosnia, float vol, float pitch) {
      super(new ResourceLocation((bosnia ? SHSounds.MOB_CREETLE_FLY_BOSNIA : SHSounds.MOB_CREETLE_FLY).toString()));
      this.creetle = entity;
      this.volume = vol;
      this.defPitch = this.pitch = pitch;
      this.repeat = true;
   }

   @Override
   public float getSoundRange() {
      return 16 * this.creetle.getSize();
   }

   public void update() {
      if (!this.creetle.isDead && this.creetle.flying()) {
         this.xPosF = (float)this.creetle.getX();
         this.yPosF = (float)this.creetle.getY();
         this.zPosF = (float)this.creetle.getZ();
         this.pitch = this.creetle.getSoundPitch() * this.defPitch * TickrateHandler.clientTickrate / 20.0F;
      } else {
         this.donePlaying = true;
      }
   }
}
