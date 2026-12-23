package com.fiskmods.fisktag.common.weapon.activation;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.shield.Coverage;
import com.fiskmods.heroes.common.shield.Shield;
import com.fiskmods.heroes.common.shield.ShieldInfo;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ActivationShield extends ActivationSlowed implements ShieldInfo {
   private Shield shield;
   private Coverage coverage;
   private float knockback;

   public ActivationShield() {
   }

   @Override
   public void onItemRightClick(LivingEntity entity, ItemStack stack, FiskTagWeapon weapon) {
      if (Vars.SHIELD_COOLDOWN.get(entity) == 0 && weapon.hasPermission(entity) && entity instanceof Player) {
         ((Player)entity).setItemInUse(stack, this.getMaxItemUseDuration(stack, weapon));
      }
   }

   @Override
   public int getMaxItemUseDuration(ItemStack stack, FiskTagWeapon weapon) {
      return 72000;
   }

   @Override
   public boolean hasAnimation() {
      return false;
   }

   @Override
   public void onShieldHit(LivingEntity entity, ItemStack stack, float damage, boolean wasDestroyed) {
      if (!entity.worldObj.isRemote) {
         FiskTagWeapon.get(stack).ifPresent(t -> t.dispatchSoundAtEntity(entity, wasDestroyed ? SoundTrigger.DISARM : SoundTrigger.DEFLECT));
      }
   }

   @Override
   public Shield getShield() {
      return this.shield;
   }

   @Override
   public Coverage getCoverage() {
      return this.coverage;
   }

   @Override
   public float getKnockback() {
      return this.knockback;
   }

   @Override
   public ShieldInfo.ShieldType getShieldType() {
      return ShieldInfo.ShieldType.ITEM;
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("shield")) {
         this.shield = Shield.read(in);
      } else if (name.equals("coverage")) {
         this.coverage = Coverage.read(in);
      } else if (name.equals("knockback") && in.peek() == JsonToken.NUMBER) {
         this.knockback = (float)in.nextDouble();
      } else {
         super.read(in, name, next);
      }
   }
}
