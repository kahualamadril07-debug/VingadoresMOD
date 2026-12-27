// Port fiel de ItemChronosRifle (1.7.10): rifle de energia explosivo com mira noturna.
// NOTA (1.21.1): battlegear nao portado (metodos viram API simples); ModelBiped vira
// HumanoidModel (field_78117_n = crouching).
package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.model.IAnimatedItem;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityEnergyBolt;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ItemChronosRifle extends ItemUntextured implements ICooldownWeapon, IScopeWeapon, IAnimatedItem {
   public ItemChronosRifle() {
      super(new net.minecraft.world.item.Item.Properties().durability(1).stacksTo(1));
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.CHRONOS_RIFLE;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void applyItemAnimations(
      HumanoidModel<?> model,
      LivingEntity entity,
      ItemStack stack,
      Vec3 motion,
      Vec3 look,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch,
      float aiming
   ) {
      float f = 0.25F;
      model.rightArm.xRot *= f;
      model.rightArm.yRot *= f;
      model.rightArm.zRot *= f;
      model.leftArm.xRot *= f / 2.0F;
      model.leftArm.yRot *= f;
      model.leftArm.zRot *= f;
      model.rightArm.x -= 0.5F;
      model.rightArm.z++;
      model.rightArm.xRot -= 0.8F;
      model.rightArm.yRot -= 0.7F;
      model.rightArm.zRot += 0.1F;
      model.leftArm.xRot = model.leftArm.xRot - (model.crouching ? 0.9F : 0.7F);
      model.leftArm.yRot += 0.4F;
      model.leftArm.zRot -= 0.2F;
      if (aiming > 0.0F) {
         float headX = Math.min(Mth.wrapDegrees(rotationPitch) / (180.0F / (float)Math.PI), 0.6F);
         float headY = Mth.wrapDegrees(rotationYaw) / (180.0F / (float)Math.PI);
         float deg = Math.abs(headY) / (float)(Math.PI / 2);
         aiming = FiskMath.curve(aiming);
         model.rightArm.x += aiming * 1.0F;
         model.rightArm.xRot += aiming * (0.1F + headX);
         model.rightArm.yRot += aiming * (0.4F + headY - headX * 0.25F);
         model.rightArm.zRot = model.rightArm.zRot + aiming * (1.5F + Math.min(headY * 4.0F, 0.0F) * (1.0F - deg) - deg * 2.0F);
         model.leftArm.x = model.leftArm.x - aiming * (1.5F + Math.max(headY, -0.5F));
         model.leftArm.zRot = model.leftArm.zRot - aiming * (0.5F + Math.max(headY, -0.5F));
         model.leftArm.y = 2.0F + aiming;
         model.leftArm.xRot = model.leftArm.xRot - aiming * (0.5F - headX * 1.3F + Math.min(headX + 1.0F, 0.0F));
         model.leftArm.yRot = model.leftArm.yRot
            + aiming * (0.4F + Math.min(headY, 0.5F) * 1.25F - headX * 0.25F + 0.4F * Math.min(headX, 0.0F));
         model.leftArm.zRot = model.leftArm.zRot + aiming * (0.2F + Math.max(headX, 0.0F) + Math.min(headX, 0.0F) * 0.7F);
      }
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      HeroIteration iter;
      if (Vars.AIMING.get(player)
         && Vars.RECOIL.get(player) == 0.0F
         && (iter = HeroTracker.iter(player)) != null
         && iter.hero.hasPermission(player, "USE_CHRONOS_RIFLE")) {
         if (!level.isClientSide()) {
            EntityEnergyBolt entity = new EntityEnergyBolt(level, player, DamageProfiles.LASER_BOLT_RIFLE, iter, true);
            entity.setExplosive(true);
            level.addFreshEntity(entity);
         }

         level.playSound(null, player.blockPosition(), SHSounds.ITEM_CHRONOSRIFLE_SHOOT.getEvent(), SoundSource.PLAYERS, 1.0F, 1.0F / (player.getRandom().nextFloat() * 0.3F + 0.7F));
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
      return Rule.COOLDOWN_CHRONOSRIFLE.get(entity, hero);
   }

   @Override
   public boolean canUseScope(ItemStack stack) {
      return true;
   }

   @Override
   public float getScopeZoom(ItemStack stack) {
      return 1.0F;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public boolean hasScopeOverlay(ItemStack stack) {
      return true;
   }

   // fiel: metodos battlegear2 (API simples no port)
   public boolean isOffhandWieldable(ItemStack stack, Player player) {
      return false;
   }

   public boolean allowOffhand(ItemStack main, ItemStack off) {
      return false;
   }
}
