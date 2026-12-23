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
import net.minecraftforge.fml.common.Optional.Interface;
import net.minecraftforge.fml.common.Optional.InterfaceList;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import mods.battlegear2.api.IAllowItem;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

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
      this.setMaxStackSize(1);
      this.setHasSubtypes(true);
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.CUSTOM_WEAPON;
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
      FiskTagWeapon weapon = get(stack);
      WeaponRenderer renderer;
      if (weapon != null && (renderer = WeaponRenderer.get(weapon)) != null) {
         if (weapon.holdingPose == HoldingPose.DOUBLE) {
            float f = 0.25F;
            model.bipedRightArm.rotateAngleX *= f;
            model.bipedRightArm.rotateAngleY *= f;
            model.bipedRightArm.rotateAngleZ *= f;
            model.bipedLeftArm.rotateAngleX *= f / 2.0F;
            model.bipedLeftArm.rotateAngleY *= f;
            model.bipedLeftArm.rotateAngleZ *= f;
            model.bipedRightArm.rotationPointX -= 0.5F;
            model.bipedRightArm.rotationPointZ++;
            model.bipedRightArm.rotateAngleX -= 0.8F;
            model.bipedRightArm.rotateAngleY -= 0.7F;
            model.bipedRightArm.rotateAngleZ += 0.1F;
            model.bipedLeftArm.rotateAngleX = model.bipedLeftArm.rotateAngleX - (model.isSneak ? 0.9F : 0.7F);
            model.bipedLeftArm.rotateAngleY += 0.4F;
            model.bipedLeftArm.rotateAngleZ -= 0.2F;
            if (aiming > 0.0F) {
               float headX = Math.min(Mth.wrapAngleTo180_float(rotationPitch) / (180.0F / (float)Math.PI), 0.6F);
               float headY = Mth.wrapAngleTo180_float(rotationYaw) / (180.0F / (float)Math.PI);
               float deg = Math.abs(headY) / (float) (Math.PI / 2);
               aiming = FiskMath.curve(aiming);
               model.bipedRightArm.rotationPointX += aiming * 1.0F;
               model.bipedRightArm.rotateAngleX += aiming * (0.1F + headX);
               model.bipedRightArm.rotateAngleY += aiming * (0.4F + headY - headX * 0.25F);
               model.bipedRightArm.rotationPointZ = model.bipedRightArm.rotationPointZ
                  + aiming * (1.5F + Math.min(headY * 4.0F, 0.0F) * (1.0F - deg) - deg * 2.0F);
               model.bipedLeftArm.rotationPointX = model.bipedLeftArm.rotationPointX - aiming * (1.5F + Math.max(headY, -0.5F));
               model.bipedLeftArm.rotationPointZ = model.bipedLeftArm.rotationPointZ - aiming * (0.5F + Math.max(headY, -0.5F));
               model.bipedLeftArm.rotationPointY = 2.0F + aiming;
               model.bipedLeftArm.rotateAngleX = model.bipedLeftArm.rotateAngleX - aiming * (0.5F - headX * 1.3F + Math.min(headX + 1.0F, 0.0F));
               model.bipedLeftArm.rotateAngleY = model.bipedLeftArm.rotateAngleY
                  + aiming * (0.4F + Math.min(headY, 0.5F) * 1.25F - headX * 0.25F + 0.4F * Math.min(headX, 0.0F));
               model.bipedLeftArm.rotateAngleZ = model.bipedLeftArm.rotateAngleZ + aiming * (0.2F + Math.max(headX, 0.0F) + Math.min(headX, 0.0F) * 0.7F);
            }
         }

         renderer.applyAngles(entity, motion, look, model, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch);
      }
   }

   @Override
   public ShieldInfo getShieldInfo(ItemStack stack) {
      return FiskTagWeapon.get(stack).filter(t -> t.activation instanceof ShieldInfo).map(t -> (ShieldInfo)t.activation).orElse(null);
   }

   public String getItemStackDisplayName(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::getLocalizedName).orElseGet(() -> super.getItemStackDisplayName(stack));
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      FiskTagWeapon.get(stack).ifPresent(t -> t.trigger(player, stack));
      return stack;
   }

   public boolean onEntitySwing(LivingEntity entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }

   public void onUpdate(ItemStack stack, Level world, Entity entity, int slot, boolean isHeld) {
      if (!world.isRemote) {
         FiskTagWeapon.get(stack).ifPresent(t -> t.onUpdate(entity, stack, isHeld));
      }
   }

   public void onUsingTick(ItemStack stack, Player player, int count) {
      FiskTagWeapon.get(stack).ifPresent(t -> t.activation.onUsingTick(player, stack, t, count));
   }

   public void onPlayerStoppedUsing(ItemStack stack, Level world, Player player, int count) {
      FiskTagWeapon.get(stack).ifPresent(t -> t.activation.onPlayerStoppedUsing(player, stack, t, count));
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(t -> t.activation.getMaxItemUseDuration(stack, t)).orElse(0);
   }

   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      FiskTagWeaponRegistry.weapons().stream().filter(t -> !t.isHidden).sorted().forEach(t -> list.add(set(new ItemStack(this), t)));
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return 1.0 - (double)IReloadableWeapon.getAmmo(stack) / this.getMaxAmmo(stack);
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::usesAmmo).orElse(false);
   }

   @Override
   public int getCooldownTime(ItemStack stack, LivingEntity entity, Hero hero) {
      return FiskTagWeapon.get(stack).map(t -> t.cooldown).orElse(20);
   }

   @Override
   public int getMaxAmmo(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::getAmmo).map(t -> t.amount).orElse(0);
   }

   @Override
   public int getReloadTime(ItemStack stack, LivingEntity entity, Hero hero) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::getAmmo).map(t -> t.reloadTime).orElse(0);
   }

   @Override
   public boolean isDual(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(t -> t.holdingPose == HoldingPose.DUAL).orElse(false);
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

   public boolean isOffhandWieldable(ItemStack stack, Player player) {
      return false;
   }

   public boolean allowOffhand(ItemStack main, ItemStack off) {
      return false;
   }

   @Override
   public boolean isPunchWeapon(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::getMelee).isPresent();
   }

   public boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, Player player) {
      return this.isPunchWeapon(stack) && player.capabilities.isCreativeMode;
   }

   public Multimap getAttributeModifiers(ItemStack stack) {
      Multimap multimap = super.getAttributeModifiers(stack);
      FiskTagWeapon.get(stack)
         .map(FiskTagWeapon::getMelee)
         .ifPresent(
            t -> multimap.put(
               Attributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(itemModifierUUID, "Weapon modifier", t.attackDamage, 0)
            )
         );
      return multimap;
   }

   public static FiskTagWeapon get(ItemStack stack) {
      return stack.hasTagCompound() && stack.getTagCompound().hasKey("WeaponType", 8)
         ? FiskTagWeaponRegistry.get(stack.getTagCompound().getString("WeaponType"))
         : null;
   }

   public static ItemStack set(ItemStack stack, FiskTagWeapon weapon) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      stack.getTagCompound().setString("WeaponType", weapon.getName());
      return stack;
   }
}
