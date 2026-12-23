package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.Heroes;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public class MovingSoundSpodermen extends MovingSound {
   public final EntityLivingBase theEntity;
   private final float defPitch;

   public MovingSoundSpodermen(EntityLivingBase entity, float vol, float pitch) {
      super(new ResourceLocation(SHSounds.RANDOM_SPIDER.toString()));
      this.theEntity = entity;
      this.field_147662_b = vol;
      this.defPitch = this.field_147663_c = pitch;
   }

   public void func_73660_a() {
      if (!this.theEntity.field_70128_L && HeroTracker.get(this.theEntity) == Heroes.spodermen) {
         this.field_147660_d = (float)this.theEntity.field_70165_t;
         this.field_147661_e = (float)this.theEntity.field_70163_u;
         this.field_147658_f = (float)this.theEntity.field_70161_v;
         this.field_147663_c = this.defPitch * TickrateHandler.clientTickrate / 20.0F;
      } else {
         this.field_147668_j = true;
      }
   }
}
