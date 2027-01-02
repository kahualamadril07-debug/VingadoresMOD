package com.fiskmods.fisktag.common.weapon.activation;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.weapon.ICooldownWeapon;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de ActivationPreCharged (1.7.10): NBT via getTag/setTag; func_71008_a vira startUsingItem(MAIN_HAND); func_71039_bw vira isUsingItem. */
public class ActivationPreCharged extends ActivationSlowed {
   private static final String TAG = "Charged";
   private int chargeTime = 20;

   public ActivationPreCharged() {
   }

   @Override
   public void onItemRightClick(LivingEntity entity, ItemStack stack, FiskTagWeapon weapon) {
      if (Vars.RECOIL.get(entity) == 0.0F && this.canUse(entity, stack, weapon)) {
         if (charged(stack)) {
            weapon.shoot(entity, stack, 1.0F);
            ICooldownWeapon.setRecoil(entity, stack);
            setCharged(stack, false);
         } else if (entity instanceof Player player) {
            player.startUsingItem(InteractionHand.MAIN_HAND);
         }
      }
   }

   @Override
   public void onUsingTick(Player player, ItemStack stack, FiskTagWeapon weapon, int count) {
      if (!this.canUse(player, stack, weapon)) {
         player.stopUsingItem();
      } else if (player.level().isClientSide) {
         count = this.getMaxItemUseDuration(stack, weapon) - count;
         if (count == this.chargeTime) {
            weapon.dispatchSoundAtEntity(player, SoundTrigger.CHARGED);
         } else if (count == 0) {
            weapon.dispatchSoundAtEntity(player, SoundTrigger.START);
         }
      }
   }

   @Override
   public void onPlayerStoppedUsing(Player player, ItemStack stack, FiskTagWeapon weapon, int count) {
      count = this.getMaxItemUseDuration(stack, weapon) - count;
      if (count > this.chargeTime && this.canUse(player, stack, weapon)) {
         setCharged(stack, true);
      } else if (!player.level().isClientSide) {
         weapon.dispatchSoundAtEntity(player, SoundTrigger.STOP);
      }
   }

   @Override
   public void onUpdate(Entity entity, ItemStack stack, FiskTagWeapon weapon, boolean isHeld) {
      if (isHeld && entity instanceof Player player) {
         if (charged(stack)) {
            Vars.WEAPON_ANIMATION_TIMER.set(entity, 1.0F);
         } else {
            float f = Vars.WEAPON_ANIMATION_TIMER.get(entity);
            if (player.isUsingItem()) {
               if (f < 1.0F) {
                  f += 1.0F / this.chargeTime;
                  Vars.WEAPON_ANIMATION_TIMER.set(entity, Math.min(f, 1.0F));
               }
            } else if (f > 0.0F) {
               f *= 0.5F;
               Vars.WEAPON_ANIMATION_TIMER.set(entity, f);
            }
         }
      } else if (charged(stack)) {
         setCharged(stack, false);
      }
   }

   @Override
   public int getMaxItemUseDuration(ItemStack stack, FiskTagWeapon weapon) {
      return 32000;
   }

   @Override
   public boolean hasAnimation() {
      return true;
   }

   // fiel: NBT "Charged" original — 1.21.1 via CUSTOM_DATA (molde BlockDisplayStand)
   private static boolean charged(ItemStack stack) {
      return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean("Charged");
   }

   private static void setCharged(ItemStack stack, boolean value) {
      CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      tag.putBoolean("Charged", value);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("chargeTime") && in.peek() == JsonToken.NUMBER) {
         this.chargeTime = (int)in.nextDouble();
      } else {
         super.read(in, name, next);
      }
   }
}
