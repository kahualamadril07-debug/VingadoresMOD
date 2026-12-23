package com.fiskmods.fisktag.common.item;

import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeaponRegistry;
import com.fiskmods.fisktag.common.weapon.HoldingPose;
import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.model.IAnimatedItem;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.common.item.weapon.ICooldownWeapon;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.common.item.weapon.IPunchWeapon;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.common.item.weapon.IScopeWeapon;
import com.fiskmods.heroes.common.shield.ShieldInfo;
import com.fiskmods.heroes.common.shield.ShieldInfoProvider;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.google.common.collect.Multimap;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import mods.battlegear2.api.IAllowItem;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

@InterfaceList(
   {
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IOffhandWield"),
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IAllowItem")
   }
)
public class ItemFTWeapon
   extends ItemUntextured
   implements IDualItem,
   IScopeWeapon,
   ICooldownWeapon,
   IReloadableWeapon,
   IAnimatedItem,
   IOffhandWield,
   IAllowItem,
   ShieldInfoProvider,
   IPunchWeapon {
   private static final String TAG_TYPE = "WeaponType";

   public ItemFTWeapon() {
      this.func_77625_d(1);
      this.func_77627_a(true);
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.CUSTOM_WEAPON;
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
      FiskTagWeapon weapon = get(stack);
      WeaponRenderer renderer;
      if (weapon != null && (renderer = WeaponRenderer.get(weapon)) != null) {
         if (weapon.holdingPose == HoldingPose.DOUBLE) {
            float f = 0.25F;
            model.field_78112_f.field_78795_f *= f;
            model.field_78112_f.field_78796_g *= f;
            model.field_78112_f.field_78808_h *= f;
            model.field_78113_g.field_78795_f *= f / 2.0F;
            model.field_78113_g.field_78796_g *= f;
            model.field_78113_g.field_78808_h *= f;
            model.field_78112_f.field_78800_c -= 0.5F;
            model.field_78112_f.field_78798_e++;
            model.field_78112_f.field_78795_f -= 0.8F;
            model.field_78112_f.field_78796_g -= 0.7F;
            model.field_78112_f.field_78808_h += 0.1F;
            model.field_78113_g.field_78795_f = model.field_78113_g.field_78795_f - (model.field_78117_n ? 0.9F : 0.7F);
            model.field_78113_g.field_78796_g += 0.4F;
            model.field_78113_g.field_78808_h -= 0.2F;
            if (aiming > 0.0F) {
               float headX = Math.min(MathHelper.func_76142_g(rotationPitch) / (180.0F / (float)Math.PI), 0.6F);
               float headY = MathHelper.func_76142_g(rotationYaw) / (180.0F / (float)Math.PI);
               float deg = Math.abs(headY) / (float) (Math.PI / 2);
               aiming = FiskMath.curve(aiming);
               model.field_78112_f.field_78800_c += aiming * 1.0F;
               model.field_78112_f.field_78795_f += aiming * (0.1F + headX);
               model.field_78112_f.field_78796_g += aiming * (0.4F + headY - headX * 0.25F);
               model.field_78112_f.field_78798_e = model.field_78112_f.field_78798_e
                  + aiming * (1.5F + Math.min(headY * 4.0F, 0.0F) * (1.0F - deg) - deg * 2.0F);
               model.field_78113_g.field_78800_c = model.field_78113_g.field_78800_c - aiming * (1.5F + Math.max(headY, -0.5F));
               model.field_78113_g.field_78798_e = model.field_78113_g.field_78798_e - aiming * (0.5F + Math.max(headY, -0.5F));
               model.field_78113_g.field_78797_d = 2.0F + aiming;
               model.field_78113_g.field_78795_f = model.field_78113_g.field_78795_f - aiming * (0.5F - headX * 1.3F + Math.min(headX + 1.0F, 0.0F));
               model.field_78113_g.field_78796_g = model.field_78113_g.field_78796_g
                  + aiming * (0.4F + Math.min(headY, 0.5F) * 1.25F - headX * 0.25F + 0.4F * Math.min(headX, 0.0F));
               model.field_78113_g.field_78808_h = model.field_78113_g.field_78808_h + aiming * (0.2F + Math.max(headX, 0.0F) + Math.min(headX, 0.0F) * 0.7F);
            }
         }

         renderer.applyAngles(entity, motion, look, model, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch);
      }
   }

   @Override
   public ShieldInfo getShieldInfo(ItemStack stack) {
      return FiskTagWeapon.get(stack).filter(t -> t.activation instanceof ShieldInfo).map(t -> (ShieldInfo)t.activation).orElse(null);
   }

   public String func_77653_i(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::getLocalizedName).orElseGet(() -> super.func_77653_i(stack));
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      FiskTagWeapon.get(stack).ifPresent(t -> t.trigger(player, stack));
      return stack;
   }

   public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }

   public void func_77663_a(ItemStack stack, World world, Entity entity, int slot, boolean isHeld) {
      if (!world.field_72995_K) {
         FiskTagWeapon.get(stack).ifPresent(t -> t.onUpdate(entity, stack, isHeld));
      }
   }

   public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
      FiskTagWeapon.get(stack).ifPresent(t -> t.activation.onUsingTick(player, stack, t, count));
   }

   public void func_77615_a(ItemStack stack, World world, EntityPlayer player, int count) {
      FiskTagWeapon.get(stack).ifPresent(t -> t.activation.onPlayerStoppedUsing(player, stack, t, count));
   }

   public int func_77626_a(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(t -> t.activation.getMaxItemUseDuration(stack, t)).orElse(0);
   }

   public void func_150895_a(Item item, CreativeTabs tab, List list) {
      FiskTagWeaponRegistry.weapons().stream().filter(t -> !t.isHidden).sorted().forEach(t -> list.add(set(new ItemStack(this), t)));
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return 1.0 - (double)IReloadableWeapon.getAmmo(stack) / this.getMaxAmmo(stack);
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::usesAmmo).orElse(false);
   }

   @Override
   public int getCooldownTime(ItemStack stack, EntityLivingBase entity, Hero hero) {
      return FiskTagWeapon.get(stack).map(t -> t.cooldown).orElse(20);
   }

   @Override
   public int getMaxAmmo(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::getAmmo).map(t -> t.amount).orElse(0);
   }

   @Override
   public int getReloadTime(ItemStack stack, EntityLivingBase entity, Hero hero) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::getAmmo).map(t -> t.reloadTime).orElse(0);
   }

   @Override
   public boolean isDual(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(t -> t.holdingPose == HoldingPose.DUAL).orElse(false);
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

   @Override
   public boolean canUseScope(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::getScope).isPresent();
   }

   @Override
   public float getScopeZoom(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::getScope).map(t -> t.zoom).orElse(0.0F);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean hasScopeOverlay(ItemStack stack) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, EntityPlayer player) {
      return false;
   }

   public boolean allowOffhand(ItemStack main, ItemStack off) {
      return false;
   }

   @Override
   public boolean isPunchWeapon(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::getMelee).isPresent();
   }

   public boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, EntityPlayer player) {
      return this.isPunchWeapon(stack) && player.field_71075_bZ.field_75098_d;
   }

   public Multimap getAttributeModifiers(ItemStack stack) {
      Multimap multimap = super.getAttributeModifiers(stack);
      FiskTagWeapon.get(stack)
         .map(FiskTagWeapon::getMelee)
         .ifPresent(
            t -> multimap.put(
               SharedMonsterAttributes.field_111264_e.func_111108_a(), new AttributeModifier(field_111210_e, "Weapon modifier", t.attackDamage, 0)
            )
         );
      return multimap;
   }

   public static FiskTagWeapon get(ItemStack stack) {
      return stack.func_77942_o() && stack.func_77978_p().func_150297_b("WeaponType", 8)
         ? FiskTagWeaponRegistry.get(stack.func_77978_p().func_74779_i("WeaponType"))
         : null;
   }

   public static ItemStack set(ItemStack stack, FiskTagWeapon weapon) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      stack.func_77978_p().func_74778_a("WeaponType", weapon.getName());
      return stack;
   }
}
