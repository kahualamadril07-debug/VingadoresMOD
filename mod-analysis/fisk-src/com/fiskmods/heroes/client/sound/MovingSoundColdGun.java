package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.item.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public class MovingSoundColdGun extends MovingSound {
   public final EntityLivingBase living;

   public MovingSoundColdGun(EntityLivingBase entity, SHSounds sound) {
      super(new ResourceLocation(sound.toString()));
      this.living = entity;
      this.field_147662_b = 1.0F;
   }

   protected float volume() {
      return 1.0F;
   }

   public void func_73660_a() {
      if (!this.living.field_70128_L
         && this.living instanceof EntityPlayer
         && ((EntityPlayer)this.living).func_71039_bw()
         && this.living.func_70694_bm() != null
         && this.living.func_70694_bm().func_77973_b() == ModItems.coldGun) {
         this.field_147660_d = (float)this.living.field_70165_t;
         this.field_147661_e = (float)this.living.field_70163_u;
         this.field_147658_f = (float)this.living.field_70161_v;
         this.field_147663_c = TickrateHandler.clientTickrate / 20.0F;
         this.field_147662_b = this.volume();
      } else {
         this.field_147668_j = true;
      }
   }

   public static class Loop extends MovingSoundColdGun implements IDistantSound {
      public Loop(EntityLivingBase entity) {
         super(entity, SHSounds.ITEM_COLDGUN_BEAM_LOOP);
         this.field_147659_g = true;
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
