// Port fiel de ItemRipHuntersGun (1.7.10): arma de energia de Rip Hunter com mira.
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemRipHuntersGun extends ItemUntextured implements ICooldownWeapon, IScopeWeapon {
   public ItemRipHuntersGun() {
      super(new net.minecraft.world.item.Item.Properties().durability(1).stacksTo(1));
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      HeroIteration iter;
      if (Vars.AIMING.get(player)
         && Vars.RECOIL.get(player) == 0.0F
         && (iter = HeroTracker.iter(player)) != null
         && iter.hero.hasPermission(player, "USE_RIPS_GUN")) {
         if (!level.isClientSide()) {
            level.addFreshEntity(new EntityEnergyBolt(level, player, DamageProfiles.LASER_BOLT, iter, true));
         }

         level.playSound(null, player.blockPosition(), SHSounds.ITEM_RIPSGUN_SHOOT.getEvent(), SoundSource.PLAYERS, 1.0F, 1.0F / (player.getRandom().nextFloat() * 0.3F + 0.7F));
         ICooldownWeapon.setRecoil(player, stack, iter.hero);
      }

      return InteractionResultHolder.success(stack);
   }

   // fiel: onEntitySwing original (sem hook na API de itens 1.21.1 — API preservada)
   public boolean onEntitySwing(LivingEntity entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }

   @Override
   public int getCooldownTime(ItemStack stack, LivingEntity entity, Hero hero) {
      return Rule.COOLDOWN_RIPSGUN.get(entity, hero);
   }

   @Override
   public float getScopeZoom(ItemStack stack) {
      return 0.45F;
   }
}
