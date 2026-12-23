package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.common.event.TickrateHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public class MovingSoundCreetleFly extends MovingSound implements IDistantSound {
   public final EntityCreetle creetle;
   private final float defPitch;

   public MovingSoundCreetleFly(EntityCreetle entity, boolean bosnia, float vol, float pitch) {
      super(new ResourceLocation((bosnia ? SHSounds.MOB_CREETLE_FLY_BOSNIA : SHSounds.MOB_CREETLE_FLY).toString()));
      this.creetle = entity;
      this.field_147662_b = vol;
      this.defPitch = this.field_147663_c = pitch;
      this.field_147659_g = true;
   }

   @Override
   public float getSoundRange() {
      return 16 * this.creetle.getSize();
   }

   public void func_73660_a() {
      if (!this.creetle.field_70128_L && this.creetle.isFlying()) {
         this.field_147660_d = (float)this.creetle.field_70165_t;
         this.field_147661_e = (float)this.creetle.field_70163_u;
         this.field_147658_f = (float)this.creetle.field_70161_v;
         this.field_147663_c = this.creetle.func_70647_i() * this.defPitch * TickrateHandler.clientTickrate / 20.0F;
      } else {
         this.field_147668_j = true;
      }
   }
}
