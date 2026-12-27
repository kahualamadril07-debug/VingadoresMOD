// Port fiel de ItemDualOptGun (1.7.10): arma de fogo com uso em duas mãos (dual wield).
// NOTA (1.21.1): battlegear2 (IOffhandWield/IAllowItem) nao existe no port — os metodos
//corresponding ficam como API simples; o overload GL de animacao vive em GunAnim.
package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public abstract class ItemDualOptGun extends ItemGun implements IDualOptionalItem {
   public ItemDualOptGun(
      Rule<Integer> ammo, Rule<Float> range, Rule<Float> spread, Rule<Integer> cooldown, Rule<Integer> reload, Rule<Float> damage, Rule<Float> recoil
   ) {
      super(ammo, range, spread, cooldown, reload, damage, recoil);
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.GUNS;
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
      if (!IDualItem.test(stack)) {
         super.applyItemAnimations(model, entity, stack, motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, aiming);
      } else {
         float reload = Vars.RELOAD_TIMER.interpolate(entity);
         if (reload > 0.0F) {
            float r = 1.0F - Math.min(reload * 1.5F, 1.0F);
            r = 1.0F - r * r;
            reload = 1.0F - reload;
            reload = 1.0F - reload * reload;
            float f = Mth.sin((float)Math.PI * reload);
            float f1 = Mth.sin((float)Math.PI * r);
            model.rightArm.y += 1.0F * f1;
            model.rightArm.z += 2.0F * f;
            model.rightArm.xRot -= 1.7F * f;
            model.rightArm.yRot -= 0.3F * f - 0.2F * f1;
            model.rightArm.zRot -= 0.3F * f1;
            model.leftArm.y += 1.0F * f1;
            model.leftArm.z += 2.0F * f;
            model.leftArm.xRot -= 1.5F * f;
            model.leftArm.yRot += 0.2F * f - 0.3F * f1;
            model.leftArm.zRot += 0.3F * f1;
         }
      }
   }

   @Override
   public float getFirerate(ItemStack stack) {
      return super.getFirerate(stack) * (this.isDual(stack) ? 2 : 1);
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      HeroIteration iter = HeroTracker.iter(player);
      if (this.canUseGun(player, iter)) {
         this.trigger(stack, player, iter, this.getCooldownTime(stack, player, iter.hero), this.isDual(stack));
      }

      return InteractionResultHolder.success(stack);
   }

   @Override
   public float getSpread(ItemStack stack, LivingEntity entity) {
      float f = this.spread.getHero(entity) * (this.isDual(stack) ? 1.3F : 1.0F);
      if (entity != null) {
         if (entity.isSprinting()) {
            f *= 1.6F;
         }

         if (!entity.onGround() && !Vars.HOVERING.get(entity) && !Vars.FLYING.get(entity) && !SHPredicates.IS_FLYING.test(entity)) {
            f *= 1.4F;
         }
      }

      return this.negateScope(entity, f);
   }

   @Override
   protected float getSpreadFactor(ItemStack stack, LivingEntity entity) {
      return super.getSpreadFactor(stack, entity) * (this.isDual(stack) ? 1.3F : 1.0F);
   }

   @Override
   public int getCooldownTime(ItemStack stack, LivingEntity entity, Hero hero) {
      return Math.round(this.cooldown.get(entity, hero).intValue() * (this.isDual(stack) ? 1.2F : 1.0F));
   }

   @Override
   public int getMaxAmmo(ItemStack stack) {
      return super.getMaxAmmo(stack) * (this.isDual(stack) ? 2 : 1);
   }

   @Override
   public boolean canUseScope(ItemStack stack) {
      return !this.isDual(stack);
   }

   @Override
   public String getDescriptionId(ItemStack stack) {
      String s = super.getDescriptionId(stack);
      return this.isDual(stack) ? s + ".dual" : s;
   }

   // fiel: func_150895_a (getSubItems) — variante dual na aba criativa
   @OnlyIn(Dist.CLIENT)
   public void getSubItems(Item item, CreativeModeTab tab, List<ItemStack> list) {
      list.add(new ItemStack(item));
      list.add(IDualOptionalItem.setDual(new ItemStack(item)));
   }

   // fiel: metodos battlegear2 (API simples no port)
   public boolean canSwingOffHand(Player player, ItemStack stack) {
      return false;
   }

   public boolean onEntitySwingOffHand(Player player, ItemStack stack) {
      return false;
   }

   public boolean onSwingEnd(Player player, ItemStack stack, boolean right) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, Player player) {
      return !this.isDual(stack);
   }

   public boolean allowOffhand(ItemStack main, ItemStack off) {
      return !off.isEmpty() && !this.isDual(off);
   }

   @OnlyIn(Dist.CLIENT)
   protected BodyPart getSide(TrackingProjectile projectile) {
      return projectile.data.length > 0 && projectile.data[0] == 0 ? BodyPart.LEFT_ARM : BodyPart.RIGHT_ARM;
   }
}
