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
import com.fiskmods.heroes.util.FiskMath;
import net.minecraftforge.fml.common.Optional.Interface;
import net.minecraftforge.fml.common.Optional.InterfaceList;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import mods.battlegear2.api.IAllowItem;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;
import org.lwjgl.opengl.GL11;

@InterfaceList(
   {
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IOffhandWield"),
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IAllowItem")
   }
)
public abstract class ItemDualOptGun extends ItemGun implements IDualOptionalItem, IOffhandWield, IAllowItem {
   public ItemDualOptGun(
      Rule<Integer> ammo, Rule<Float> range, Rule<Float> spread, Rule<Integer> cooldown, Rule<Integer> reload, Rule<Float> damage, Rule<Float> recoil
   ) {
      super(ammo, range, spread, cooldown, reload, damage, recoil);
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.GUNS;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void applyItemAnimations(
      ModelBiped model,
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
            float f = Mth.sin((float) Math.PI * reload);
            float f1 = Mth.sin((float) Math.PI * r);
            model.bipedRightArm.rotationPointY += 1.0F * f1;
            model.bipedRightArm.rotationPointZ += 2.0F * f;
            model.bipedRightArm.rotateAngleX -= 1.7F * f;
            model.bipedRightArm.rotateAngleY -= 0.3F * f - 0.2F * f1;
            model.bipedRightArm.rotateAngleZ -= 0.3F * f1;
            model.bipedLeftArm.rotationPointY += 1.0F * f1;
            model.bipedLeftArm.rotationPointZ += 2.0F * f;
            model.bipedLeftArm.rotateAngleX -= 1.5F * f;
            model.bipedLeftArm.rotateAngleY += 0.2F * f - 0.3F * f1;
            model.bipedLeftArm.rotateAngleZ += 0.3F * f1;
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void applyItemAnimations(LivingEntity entity, ItemStack stack, float reload, float recoil, float m, boolean mirrored, boolean isFirstPerson) {
      if (!IDualItem.test(stack)) {
         super.applyItemAnimations(entity, stack, reload, recoil, m, mirrored, isFirstPerson);
      } else {
         if (reload > 0.0F) {
            reload = 1.0F - reload;
            reload = 1.0F - reload * reload;
            float f = Mth.sin((float) Math.PI * reload);
            if (isFirstPerson) {
               GL11.glTranslatef(m * f * 0.1F, -0.3F * f, 0.5F * f);
               GL11.glRotatef(-360.0F * FiskMath.curve(reload), 1.0F, 0.0F, 0.0F);
            } else {
               GL11.glTranslatef(m * f * f * 0.2F, -0.0F * f, 0.0F * f);
               GL11.glRotatef(m * 10.0F * f, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(-360.0F * FiskMath.curve(reload), 1.0F, 0.0F, 0.0F);
            }
         }

         if (!isFirstPerson) {
            GL11.glRotatef(-10.0F * recoil, 1.0F, 0.0F, 0.0F);
         }
      }
   }

   @Override
   public float getFirerate(ItemStack stack) {
      return super.getFirerate(stack) * (this.isDual(stack) ? 2 : 1);
   }

   @Override
   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      HeroIteration iter = HeroTracker.iter(player);
      if (this.canUseGun(player, iter)) {
         this.trigger(stack, player, iter, this.getCooldownTime(stack, player, iter.hero), this.isDual(stack));
      }

      return stack;
   }

   @Override
   public float getSpread(ItemStack stack, LivingEntity entity) {
      float f = this.spread.getHero(entity) * (this.isDual(stack) ? 1.3F : 1.0F);
      if (entity != null) {
         if (entity.isSprinting()) {
            f *= 1.6F;
         }

         if (!entity.onGround && !Vars.HOVERING.get(entity) && !Vars.FLYING.get(entity) && !SHPredicates.IS_FLYING.test(entity)) {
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

   public String getUnlocalizedName(ItemStack stack) {
      String s = super.getUnlocalizedName(stack);
      return this.isDual(stack) ? s + ".dual" : s;
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item));
      list.add(IDualOptionalItem.setDual(new ItemStack(item)));
   }

   @Override
   public boolean canSwingOffHand(Player player, ItemStack stack) {
      return false;
   }

   @Override
   public boolean onEntitySwingOffHand(Player player, ItemStack stack) {
      return false;
   }

   @Override
   public boolean onSwingEnd(Player player, ItemStack stack, boolean right) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, Player player) {
      return !this.isDual(stack);
   }

   public boolean allowOffhand(ItemStack main, ItemStack off) {
      return off != null && !this.isDual(off);
   }

   @SideOnly(Side.CLIENT)
   protected BodyPart getSide(TrackingProjectile projectile) {
      return projectile.data.length > 0 && projectile.data[0] == 0 ? BodyPart.LEFT_ARM : BodyPart.RIGHT_ARM;
   }
}
