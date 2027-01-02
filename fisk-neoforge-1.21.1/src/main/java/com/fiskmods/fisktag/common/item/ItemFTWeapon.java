package com.fiskmods.fisktag.common.item;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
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
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de ItemFTWeapon (1.7.10).
 * NOTA (1.21.1): battlegear2 (IOffhandWield/IAllowItem) nao existe — metodos preservados sem
 * interface; applyItemAnimations religado ao WeaponRenderer (NOTA inline);
 * getSubItems vira BuildCreativeModeTabContentsEvent em FiskHeroes; onBlockStartBreak sem
 * hook moderno (padrao ItemCompoundBow).
 */
public class ItemFTWeapon
   extends ItemUntextured
   implements IDualItem, IScopeWeapon, ICooldownWeapon, IReloadableWeapon, IAnimatedItem, ShieldInfoProvider, IPunchWeapon {
   private static final String TAG_TYPE = "WeaponType";

   public ItemFTWeapon() {
      super(new Item.Properties().stacksTo(1));
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.CUSTOM_WEAPON;
   }

   // NOTA (1.21.1): campos do ModelBiped de 1.7 viram ModelPart moderno (rightArm/leftArm,
   // xRot/yRot/zRot, pivôs x/y/z); isSneak do modelo vira entity.isCrouching(). Este metodo
   // so eh invocado no cliente pelo infra de render (molde ItemGun) — a referencia a
   // WeaponRenderer resolve lazily (nunca carregada no servidor).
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
      FiskTagWeapon.get(stack).ifPresent(weapon -> {
         WeaponRenderer renderer = WeaponRenderer.get(weapon);
         if (renderer != null) {
            if (weapon.holdingPose == HoldingPose.DOUBLE) {
               float f = 0.25F;
               model.rightArm.xRot *= f;
               model.rightArm.yRot *= f;
               model.rightArm.zRot *= f;
               model.leftArm.xRot *= f / 2.0F;
               model.leftArm.yRot *= f;
               model.leftArm.zRot *= f;
               model.rightArm.y -= 0.5F;
               model.rightArm.x++;
               model.rightArm.xRot -= 0.8F;
               model.rightArm.yRot -= 0.7F;
               model.rightArm.zRot += 0.1F;
               model.leftArm.xRot = model.leftArm.xRot - (entity.isCrouching() ? 0.9F : 0.7F);
               model.leftArm.yRot += 0.4F;
               model.leftArm.zRot -= 0.2F;
               if (aiming > 0.0F) {
                  float headX = Math.min(Math.abs(rotationPitch) / (180.0F / (float)Math.PI), 0.6F);
                  float headY = Math.abs(rotationYaw) / (180.0F / (float)Math.PI);
                  float deg = Math.abs(headY) / (float)(Math.PI / 2);
                  float curved = FiskMath.curve(aiming);
                  model.rightArm.y += curved * 1.0F;
                  model.rightArm.xRot += curved * (0.1F + headX);
                  model.rightArm.yRot += curved * (0.4F + headY - headX * 0.25F);
                  model.rightArm.x = model.rightArm.x
                     + curved * (1.5F + Math.min(headY * 4.0F, 0.0F) * (1.0F - deg) - deg * 2.0F);
                  model.leftArm.y = model.leftArm.y - curved * (1.5F + Math.max(headY, -0.5F));
                  model.leftArm.x = model.leftArm.x - curved * (0.5F + Math.max(headY, -0.5F));
                  model.leftArm.z = 2.0F + curved;
                  model.leftArm.xRot = model.leftArm.xRot - curved * (0.5F - headX * 1.3F + Math.min(headX + 1.0F, 0.0F));
                  model.leftArm.yRot = model.leftArm.yRot
                     + curved * (0.4F + Math.min(headY, 0.5F) * 1.25F - headX * 0.25F + 0.4F * Math.min(headX, 0.0F));
                  model.leftArm.zRot = model.leftArm.zRot + curved * (0.2F + Math.max(headX, 0.0F) + Math.min(headX, 0.0F) * 0.7F);
               }
            }

            renderer.applyAngles(entity, motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch);
         }
      });
   }

   @Override
   public ShieldInfo getShieldInfo(ItemStack stack) {
      return FiskTagWeapon.get(stack).filter(t -> t.activation instanceof ShieldInfo).map(t -> (ShieldInfo)t.activation).orElse(null);
   }

   @Override
   public Component getName(ItemStack stack) {
      java.util.Optional<FiskTagWeapon> weapon = FiskTagWeapon.get(stack);
      return weapon.isPresent() ? Component.translatable(weapon.get().getUnlocalizedName()) : super.getName(stack);
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (hand == InteractionHand.MAIN_HAND) {
         FiskTagWeapon.get(stack).ifPresent(t -> t.trigger(player, stack));
      }

      return InteractionResultHolder.pass(stack);
   }

   public boolean onEntitySwing(LivingEntity entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }

   @Override
   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
      if (!level.isClientSide) {
         FiskTagWeapon.get(stack).ifPresent(t -> t.onUpdate(entity, stack, isSelected));
      }
   }

   @Override
   public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int count) {
      if (entity instanceof Player player) {
         FiskTagWeapon.get(stack).ifPresent(t -> t.activation.onUsingTick(player, stack, t, count));
      }
   }

   @Override
   public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int count) {
      if (entity instanceof Player player) {
         FiskTagWeapon.get(stack).ifPresent(t -> t.activation.onPlayerStoppedUsing(player, stack, t, count));
      }
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return FiskTagWeapon.get(stack).map(t -> t.activation.getMaxItemUseDuration(stack, t)).orElse(0);
   }

   // fiel: getDurabilityForDisplay original (fracao da barra = 1 - ammo/max)
   public double getDurabilityForDisplay(ItemStack stack) {
      return 1.0 - (double)IReloadableWeapon.getAmmo(stack) / this.getMaxAmmo(stack);
   }

   @Override
   public boolean isBarVisible(ItemStack stack) {
      return FiskTagWeapon.get(stack).map(FiskTagWeapon::usesAmmo).orElse(false);
   }

   @Override
   public int getBarWidth(ItemStack stack) {
      return (int)Math.round(13.0 * this.getDurabilityForDisplay(stack));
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
      return FiskTagWeapon.get(stack).map(t -> t.holdingPose == com.fiskmods.fisktag.common.weapon.HoldingPose.DUAL).orElse(false);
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

   @Override
   public boolean hasScopeOverlay(ItemStack stack) {
      return false;
   }

   // fiel: metodos battlegear2 (IOffhandWield) — mod ausente no 1.21.1, preservados sem interface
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

   // fiel: onBlockStartBreak original — sem hook moderno (padrao ItemCompoundBow); gate criativo preservado
   public boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, Player player) {
      return this.isPunchWeapon(stack) && player.getAbilities().instabuild;
   }

   // fiel: getAttributeModifiers original — dano melee da arma como modificador de ataque
   @Override
   public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
      java.util.Optional<com.fiskmods.fisktag.common.weapon.Melee> melee = FiskTagWeapon.get(stack).map(FiskTagWeapon::getMelee);
      if (melee.isEmpty()) {
         return super.getDefaultAttributeModifiers(stack);
      }

      return ItemAttributeModifiers.builder()
         .add(
            Attributes.ATTACK_DAMAGE,
            new AttributeModifier(
               ResourceLocation.fromNamespaceAndPath("fisktag", "weapon_modifier"), melee.get().attackDamage, AttributeModifier.Operation.ADD_VALUE
            ),
            net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND
         )
         .build();
   }

   // fiel: NBT "WeaponType" original — 1.21.1 via CUSTOM_DATA (molde BlockDisplayStand)
   public static FiskTagWeapon get(ItemStack stack) {
      CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      return tag.contains("WeaponType", 8) ? FiskTagWeaponRegistry.get(tag.getString("WeaponType")) : null;
   }

   public static ItemStack set(ItemStack stack, FiskTagWeapon weapon) {
      CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      tag.putString("WeaponType", weapon.getName());
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      return stack;
   }
}
