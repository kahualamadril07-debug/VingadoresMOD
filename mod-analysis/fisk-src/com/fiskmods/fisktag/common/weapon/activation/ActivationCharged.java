package com.fiskmods.fisktag.common.weapon.activation;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.weapon.ICooldownWeapon;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ActivationCharged extends ActivationSlowed {
   private int minTime = 4;
   private int maxTime = 20;
   private boolean releaseImmediately;

   public ActivationCharged() {
   }

   @Override
   public void onItemRightClick(EntityLivingBase entity, ItemStack stack, FiskTagWeapon weapon) {
      if (Vars.RECOIL.get(entity) == 0.0F && this.canUse(entity, stack, weapon) && entity instanceof EntityPlayer) {
         ((EntityPlayer)entity).func_71008_a(stack, this.getMaxItemUseDuration(stack, weapon));
      }
   }

   @Override
   public void onUsingTick(EntityPlayer player, ItemStack stack, FiskTagWeapon weapon, int count) {
      if (this.canUse(player, stack, weapon) && (!this.releaseImmediately || count != 1)) {
         count = this.getMaxItemUseDuration(stack, weapon) - count;
         Vars.WEAPON_ANIMATION_TIMER.set(player, Math.min((float)count / this.maxTime, 1.0F));
         if (player.field_70170_p.field_72995_K) {
            if (count == this.maxTime) {
               weapon.dispatchSoundAtEntity(player, SoundTrigger.CHARGED);
            } else if (count == 0) {
               weapon.dispatchSoundAtEntity(player, SoundTrigger.START);
            }
         }
      } else {
         player.func_71034_by();
      }
   }

   @Override
   public void onPlayerStoppedUsing(EntityPlayer player, ItemStack stack, FiskTagWeapon weapon, int count) {
      count = this.getMaxItemUseDuration(stack, weapon) - count;
      if (count >= this.minTime && this.canUse(player, stack, weapon)) {
         float f = (float)count / this.maxTime;
         f = Math.min((f * f + f * 2.0F) / 3.0F, 1.0F);
         weapon.shoot(player, stack, f);
         ICooldownWeapon.setRecoil(player, stack);
      } else if (!player.field_70170_p.field_72995_K) {
         weapon.dispatchSoundAtEntity(player, SoundTrigger.STOP);
      }

      Vars.WEAPON_ANIMATION_TIMER.set(player, 0.0F);
   }

   @Override
   public void onUpdate(Entity entity, ItemStack stack, FiskTagWeapon weapon, boolean isHeld) {
      if (isHeld && (!(entity instanceof EntityPlayer) || !((EntityPlayer)entity).func_71039_bw())) {
         Vars.WEAPON_ANIMATION_TIMER.set(entity, 0.0F);
      }
   }

   @Override
   public int getMaxItemUseDuration(ItemStack stack, FiskTagWeapon weapon) {
      return this.releaseImmediately ? this.maxTime + 2 : 32000;
   }

   @Override
   public boolean hasAnimation() {
      return true;
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("minTime") && in.peek() == JsonToken.NUMBER) {
         this.minTime = (int)in.nextDouble();
      } else if (name.equals("maxTime") && in.peek() == JsonToken.NUMBER) {
         this.maxTime = (int)in.nextDouble();
      } else if (name.equals("releaseImmediately") && in.peek() == JsonToken.BOOLEAN) {
         this.releaseImmediately = in.nextBoolean();
      } else {
         super.read(in, name, next);
      }
   }
}
