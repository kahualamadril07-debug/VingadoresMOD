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
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ActivationShield extends ActivationSlowed implements ShieldInfo {
   private Shield shield;
   private Coverage coverage;
   private float knockback;

   public ActivationShield() {
   }

   @Override
   public void onItemRightClick(EntityLivingBase entity, ItemStack stack, FiskTagWeapon weapon) {
      if (Vars.SHIELD_COOLDOWN.get(entity) == 0 && weapon.hasPermission(entity) && entity instanceof EntityPlayer) {
         ((EntityPlayer)entity).func_71008_a(stack, this.getMaxItemUseDuration(stack, weapon));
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
   public void onShieldHit(EntityLivingBase entity, ItemStack stack, float damage, boolean wasDestroyed) {
      if (!entity.field_70170_p.field_72995_K) {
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
