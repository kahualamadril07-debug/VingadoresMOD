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
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import mods.battlegear2.api.IAllowItem;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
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
      EntityLivingBase entity,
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
            float f = MathHelper.func_76126_a((float) Math.PI * reload);
            float f1 = MathHelper.func_76126_a((float) Math.PI * r);
            model.field_78112_f.field_78797_d += 1.0F * f1;
            model.field_78112_f.field_78798_e += 2.0F * f;
            model.field_78112_f.field_78795_f -= 1.7F * f;
            model.field_78112_f.field_78796_g -= 0.3F * f - 0.2F * f1;
            model.field_78112_f.field_78808_h -= 0.3F * f1;
            model.field_78113_g.field_78797_d += 1.0F * f1;
            model.field_78113_g.field_78798_e += 2.0F * f;
            model.field_78113_g.field_78795_f -= 1.5F * f;
            model.field_78113_g.field_78796_g += 0.2F * f - 0.3F * f1;
            model.field_78113_g.field_78808_h += 0.3F * f1;
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void applyItemAnimations(EntityLivingBase entity, ItemStack stack, float reload, float recoil, float m, boolean mirrored, boolean isFirstPerson) {
      if (!IDualItem.test(stack)) {
         super.applyItemAnimations(entity, stack, reload, recoil, m, mirrored, isFirstPerson);
      } else {
         if (reload > 0.0F) {
            reload = 1.0F - reload;
            reload = 1.0F - reload * reload;
            float f = MathHelper.func_76126_a((float) Math.PI * reload);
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
   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      HeroIteration iter = HeroTracker.iter(player);
      if (this.canUseGun(player, iter)) {
         this.trigger(stack, player, iter, this.getCooldownTime(stack, player, iter.hero), this.isDual(stack));
      }

      return stack;
   }

   @Override
   public float getSpread(ItemStack stack, EntityLivingBase entity) {
      float f = this.spread.getHero(entity) * (this.isDual(stack) ? 1.3F : 1.0F);
      if (entity != null) {
         if (entity.func_70051_ag()) {
            f *= 1.6F;
         }

         if (!entity.field_70122_E && !Vars.HOVERING.get(entity) && !Vars.FLYING.get(entity) && !SHPredicates.IS_FLYING.test(entity)) {
            f *= 1.4F;
         }
      }

      return this.negateScope(entity, f);
   }

   @Override
   protected float getSpreadFactor(ItemStack stack, EntityLivingBase entity) {
      return super.getSpreadFactor(stack, entity) * (this.isDual(stack) ? 1.3F : 1.0F);
   }

   @Override
   public int getCooldownTime(ItemStack stack, EntityLivingBase entity, Hero hero) {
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

   public String func_77667_c(ItemStack stack) {
      String s = super.func_77667_c(stack);
      return this.isDual(stack) ? s + ".dual" : s;
   }

   @SideOnly(Side.CLIENT)
   public void func_150895_a(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item));
      list.add(IDualOptionalItem.setDual(new ItemStack(item)));
   }

   @Override
   public boolean canSwingOffHand(EntityPlayer player, ItemStack stack) {
      return false;
   }

   @Override
   public boolean onEntitySwingOffHand(EntityPlayer player, ItemStack stack) {
      return false;
   }

   @Override
   public boolean onSwingEnd(EntityPlayer player, ItemStack stack, boolean right) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, EntityPlayer player) {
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
