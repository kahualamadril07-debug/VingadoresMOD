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
import net.minecraftforge.fml.common.Optional.Interface;
import net.minecraftforge.fml.common.Optional.InterfaceList;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import mods.battlegear2.api.IAllowItem;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

@InterfaceList(
   {
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IOffhandWield"),
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IAllowItem")
   }
)
public class ItemChronosRifle extends ItemUntextured implements ICooldownWeapon, IScopeWeapon, IAnimatedItem, IOffhandWield, IAllowItem {
   public ItemChronosRifle() {
      this.setMaxStackSize(1);
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.CHRONOS_RIFLE;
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
         model.bipedRightArm.rotationPointZ = model.bipedRightArm.rotationPointZ + aiming * (1.5F + Math.min(headY * 4.0F, 0.0F) * (1.0F - deg) - deg * 2.0F);
         model.bipedLeftArm.rotationPointX = model.bipedLeftArm.rotationPointX - aiming * (1.5F + Math.max(headY, -0.5F));
         model.bipedLeftArm.rotationPointZ = model.bipedLeftArm.rotationPointZ - aiming * (0.5F + Math.max(headY, -0.5F));
         model.bipedLeftArm.rotationPointY = 2.0F + aiming;
         model.bipedLeftArm.rotateAngleX = model.bipedLeftArm.rotateAngleX - aiming * (0.5F - headX * 1.3F + Math.min(headX + 1.0F, 0.0F));
         model.bipedLeftArm.rotateAngleY = model.bipedLeftArm.rotateAngleY
            + aiming * (0.4F + Math.min(headY, 0.5F) * 1.25F - headX * 0.25F + 0.4F * Math.min(headX, 0.0F));
         model.bipedLeftArm.rotateAngleZ = model.bipedLeftArm.rotateAngleZ + aiming * (0.2F + Math.max(headX, 0.0F) + Math.min(headX, 0.0F) * 0.7F);
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      HeroIteration iter;
      if (Vars.AIMING.get(player)
         && Vars.RECOIL.get(player) == 0.0F
         && (iter = HeroTracker.iter(player)) != null
         && iter.hero.hasPermission(player, "USE_CHRONOS_RIFLE")) {
         if (!player.worldObj.isRemote) {
            EntityEnergyBolt entity = new EntityEnergyBolt(player.worldObj, player, DamageProfiles.LASER_BOLT_RIFLE, iter, true);
            entity.setExplosive(true);
            player.worldObj.spawnEntityInWorld(entity);
         }

         player.playSound(SHSounds.ITEM_CHRONOSRIFLE_SHOOT.toString(), 1.0F, 1.0F / (itemRand.nextFloat() * 0.3F + 0.7F));
         ICooldownWeapon.setRecoil(player, stack, iter.hero);
      }

      return stack;
   }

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

   @SideOnly(Side.CLIENT)
   @Override
   public boolean hasScopeOverlay(ItemStack stack) {
      return true;
   }

   public boolean isOffhandWieldable(ItemStack stack, Player player) {
      return false;
   }

   public boolean allowOffhand(ItemStack main, ItemStack off) {
      return false;
   }
}
