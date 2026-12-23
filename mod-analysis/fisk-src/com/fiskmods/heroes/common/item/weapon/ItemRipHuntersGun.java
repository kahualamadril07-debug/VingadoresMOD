package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityEnergyBolt;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemRipHuntersGun extends ItemUntextured implements ICooldownWeapon, IScopeWeapon {
   public ItemRipHuntersGun() {
      this.func_77625_d(1);
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      HeroIteration iter;
      if (Vars.AIMING.get(player)
         && Vars.RECOIL.get(player) == 0.0F
         && (iter = HeroTracker.iter(player)) != null
         && iter.hero.hasPermission(player, "USE_RIPS_GUN")) {
         if (!world.field_72995_K) {
            world.func_72838_d(new EntityEnergyBolt(world, player, DamageProfiles.LASER_BOLT, iter, true));
         }

         player.func_85030_a(SHSounds.ITEM_RIPSGUN_SHOOT.toString(), 1.0F, 1.0F / (field_77697_d.nextFloat() * 0.3F + 0.7F));
         ICooldownWeapon.setRecoil(player, stack, iter.hero);
      }

      return stack;
   }

   public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }

   @Override
   public int getCooldownTime(ItemStack stack, EntityLivingBase entity, Hero hero) {
      return Rule.COOLDOWN_RIPSGUN.get(entity, hero);
   }

   @Override
   public float getScopeZoom(ItemStack stack) {
      return 0.45F;
   }
}
