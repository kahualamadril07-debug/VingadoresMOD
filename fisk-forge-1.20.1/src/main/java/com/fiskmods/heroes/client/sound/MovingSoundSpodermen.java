package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.Heroes;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.MovingSound;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;

@SideOnly(Side.CLIENT)
public class MovingSoundSpodermen extends MovingSound {
   public final LivingEntity theEntity;
   private final float defPitch;

   public MovingSoundSpodermen(LivingEntity entity, float vol, float pitch) {
      super(new ResourceLocation(SHSounds.RANDOM_SPIDER.toString()));
      this.theEntity = entity;
      this.volume = vol;
      this.defPitch = this.pitch = pitch;
   }

   public void update() {
      if (!this.theEntity.isDead && HeroTracker.get(this.theEntity) == Heroes.spodermen) {
         this.xPosF = (float)this.theEntity.getX();
         this.yPosF = (float)this.theEntity.getY();
         this.zPosF = (float)this.theEntity.getZ();
         this.pitch = this.defPitch * TickrateHandler.clientTickrate / 20.0F;
      } else {
         this.donePlaying = true;
      }
   }
}
