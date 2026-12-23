package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.MovingSound;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;

@SideOnly(Side.CLIENT)
public class MovingSoundColdGun extends MovingSound {
   public final LivingEntity living;

   public MovingSoundColdGun(LivingEntity entity, SHSounds sound) {
      super(new ResourceLocation(sound.toString()));
      this.living = entity;
      this.volume = 1.0F;
   }

   protected float volume() {
      return 1.0F;
   }

   public void update() {
      if (!this.living.isDead
         && this.living instanceof Player
         && ((Player)this.living).isUsingItem()
         && this.living.getMainHandItem() != null
         && this.living.getMainHandItem().getItem() == ModItems.coldGun) {
         this.xPosF = (float)this.living.getX();
         this.yPosF = (float)this.living.getY();
         this.zPosF = (float)this.living.getZ();
         this.pitch = TickrateHandler.clientTickrate / 20.0F;
         this.volume = this.volume();
      } else {
         this.donePlaying = true;
      }
   }

   public static class Loop extends MovingSoundColdGun implements IDistantSound {
      public Loop(LivingEntity entity) {
         super(entity, SHSounds.ITEM_COLDGUN_BEAM_LOOP);
         this.repeat = true;
      }

      @Override
      public float getSoundRange() {
         return 64.0F;
      }

      @Override
      protected float volume() {
         return Vars.GUN_SHOOTING_TIMER.interpolate(this.living);
      }
   }
}
