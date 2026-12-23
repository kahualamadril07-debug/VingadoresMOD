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
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import mods.battlegear2.api.IAllowItem;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

@InterfaceList(
   {
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IOffhandWield"),
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IAllowItem")
   }
)
public class ItemChronosRifle extends ItemUntextured implements ICooldownWeapon, IScopeWeapon, IAnimatedItem, IOffhandWield, IAllowItem {
   public ItemChronosRifle() {
      this.func_77625_d(1);
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.CHRONOS_RIFLE;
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
         model.field_78112_f.field_78798_e = model.field_78112_f.field_78798_e + aiming * (1.5F + Math.min(headY * 4.0F, 0.0F) * (1.0F - deg) - deg * 2.0F);
         model.field_78113_g.field_78800_c = model.field_78113_g.field_78800_c - aiming * (1.5F + Math.max(headY, -0.5F));
         model.field_78113_g.field_78798_e = model.field_78113_g.field_78798_e - aiming * (0.5F + Math.max(headY, -0.5F));
         model.field_78113_g.field_78797_d = 2.0F + aiming;
         model.field_78113_g.field_78795_f = model.field_78113_g.field_78795_f - aiming * (0.5F - headX * 1.3F + Math.min(headX + 1.0F, 0.0F));
         model.field_78113_g.field_78796_g = model.field_78113_g.field_78796_g
            + aiming * (0.4F + Math.min(headY, 0.5F) * 1.25F - headX * 0.25F + 0.4F * Math.min(headX, 0.0F));
         model.field_78113_g.field_78808_h = model.field_78113_g.field_78808_h + aiming * (0.2F + Math.max(headX, 0.0F) + Math.min(headX, 0.0F) * 0.7F);
      }
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      HeroIteration iter;
      if (Vars.AIMING.get(player)
         && Vars.RECOIL.get(player) == 0.0F
         && (iter = HeroTracker.iter(player)) != null
         && iter.hero.hasPermission(player, "USE_CHRONOS_RIFLE")) {
         if (!player.field_70170_p.field_72995_K) {
            EntityEnergyBolt entity = new EntityEnergyBolt(player.field_70170_p, player, DamageProfiles.LASER_BOLT_RIFLE, iter, true);
            entity.setExplosive(true);
            player.field_70170_p.func_72838_d(entity);
         }

         player.func_85030_a(SHSounds.ITEM_CHRONOSRIFLE_SHOOT.toString(), 1.0F, 1.0F / (field_77697_d.nextFloat() * 0.3F + 0.7F));
         ICooldownWeapon.setRecoil(player, stack, iter.hero);
      }

      return stack;
   }

   public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }

   @Override
   public int getCooldownTime(ItemStack stack, EntityLivingBase entity, Hero hero) {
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

   public boolean isOffhandWieldable(ItemStack stack, EntityPlayer player) {
      return false;
   }

   public boolean allowOffhand(ItemStack main, ItemStack off) {
      return false;
   }
}
