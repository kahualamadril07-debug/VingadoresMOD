package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.mode.Beretta93RMode;
import com.fiskmods.heroes.common.item.mode.IModeChangingItem;
import com.fiskmods.heroes.common.item.mode.ModeState;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ItemBeretta93R extends ItemDualOptGun implements IScopeWeapon, IModeChangingItem<Beretta93RMode> {
   public static final String TAG_BURST = "Burst";

   public ItemBeretta93R() {
      super(
         Rule.AMMO_BERETTA93R,
         Rule.RANGE_BERETTA93R,
         Rule.SPREAD_BERETTA93R,
         Rule.COOLDOWN_BERETTA93R,
         Rule.TICKS_RELOAD_BERETTA93R,
         Rule.DMGMULT_BERETTA93R,
         Rule.RECOIL_BERETTA93R
      );
   }

   @Override
   public ModeState<Beretta93RMode> getState() {
      return Beretta93RMode.STATE;
   }

   public void onChangeMode(EntityPlayer player, ItemStack stack, Beretta93RMode from, Beretta93RMode to) {
      player.field_70170_p.func_72956_a(player, SHSounds.ITEM_GUN_BERETTA_SWITCH.toString(), 1.0F, 0.9F - to.ordinal() * 0.1F);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Pair<BodyPart, Vec3> getProjectileOffset(TrackingProjectile projectile, EntityLivingBase entity, ItemStack stack, boolean isFirstPerson) {
      BodyPart part = this.getSide(projectile);
      double m = part == BodyPart.RIGHT_ARM ? -1.0 : 1.0;
      Vec3 v;
      if (isFirstPerson) {
         float f = Vars.SCOPE_TIMER.get(entity);
         v = Vec3.func_72443_a(m * 4.7 * (1.0F - f), 3.0 - f * 2.25, -16.0F - f * 2.0F);
      } else {
         v = Vec3.func_72443_a(m * 0.5, 14.0, -3.0);
      }

      return Pair.of(part, v);
   }

   @Override
   public float getFirerate(ItemStack stack) {
      return Beretta93RMode.STATE.get(stack) == Beretta93RMode.SINGLE ? super.getFirerate(stack) : super.getFirerate(stack) * 3.0F;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void addTooltip(ItemStack stack, EntityPlayer player, List list, boolean flag) {
      list.add(
         I18n.func_135052_a(
            "tooltip.mode", new Object[]{EnumChatFormatting.YELLOW + I18n.func_135052_a(Beretta93RMode.STATE.get(stack).getUnlocalizedName(), new Object[0])}
         )
      );
      list.add("");
   }

   @Override
   protected void trigger(ItemStack stack, EntityLivingBase entity, HeroIteration iter, int cooldown, boolean dual) {
      if (Beretta93RMode.STATE.get(stack) == Beretta93RMode.SINGLE) {
         super.trigger(stack, entity, iter, cooldown, dual);
      } else {
         if (!stack.func_77942_o()) {
            stack.func_77982_d(new NBTTagCompound());
         }

         int burst = stack.func_77978_p().func_74771_c("Burst") & 255;
         if ((burst & 15) == 0 || (burst & 240) == 0) {
            int ammo = IReloadableWeapon.getAmmo(stack);
            if (ammo <= 0) {
               entity.func_85030_a(SHSounds.ITEM_GUN_CLICK.toString(), 1.0F, 1.0F / (field_77697_d.nextFloat() * 0.1F + 0.9F));
               return;
            }

            short s = Vars.TICKS_SINCE_GUNSHOT.get(entity);
            int l = SplitShort.LEFT.get(s);
            int r = SplitShort.RIGHT.get(s);
            if (Math.min(l, r) >= r / 2) {
               if (r >= cooldown && (burst & 15) == 0) {
                  Vars.TICKS_SINCE_GUNSHOT.set(entity, SplitShort.bake(l, 0).shortValue());
                  stack.func_77978_p().func_74774_a("Burst", (byte)(burst & 240 | 6));
                  this.shoot(entity, iter, stack, SplitShort.RIGHT);
               } else if (dual && l >= cooldown && (burst & 240) == 0) {
                  Vars.TICKS_SINCE_GUNSHOT.set(entity, SplitShort.bake(0, r).shortValue());
                  stack.func_77978_p().func_74774_a("Burst", (byte)(burst & 15 | 96));
                  this.shoot(entity, iter, stack, SplitShort.LEFT);
               }
            }
         }
      }
   }

   @Override
   protected void shoot(EntityLivingBase entity, HeroIteration iter, ItemStack stack, SplitShort side) {
      if (IReloadableWeapon.getAmmo(stack) <= 0) {
         entity.func_85030_a(SHSounds.ITEM_GUN_CLICK.toString(), 1.0F, 1.0F / (field_77697_d.nextFloat() * 0.1F + 0.9F));
      } else {
         super.shoot(entity, iter, stack, side);
         entity.func_85030_a(SHSounds.ITEM_GUN_BERETTA_SHOOT.toString(), 4.0F, 1.0F / (field_77697_d.nextFloat() * 0.3F + 0.7F));
      }
   }

   @Override
   public int getCooldownTime(ItemStack stack, EntityLivingBase entity, Hero hero) {
      return Math.round(this.cooldown.get(entity, hero).intValue() * (this.isDual(stack) ? 1.2F : 1.0F) * Beretta93RMode.STATE.get(stack).cooldown);
   }

   public void func_77663_a(ItemStack stack, World world, Entity entity, int slot, boolean held) {
      if (stack.func_77942_o() && entity instanceof EntityLivingBase) {
         EntityLivingBase living = (EntityLivingBase)entity;
         int burst = stack.func_77978_p().func_74771_c("Burst");
         if (burst != 0) {
            HeroIteration iter;
            if (held && this.canUseGun(living, iter = HeroTracker.iter(entity))) {
               burst = this.updateSide(stack, living, iter, SplitShort.RIGHT, burst);
               burst = this.updateSide(stack, living, iter, SplitShort.LEFT, burst);
            } else {
               burst = 0;
            }

            stack.func_77978_p().func_74774_a("Burst", (byte)burst);
         }
      }
   }

   private int updateSide(ItemStack stack, EntityLivingBase entity, HeroIteration iter, SplitShort side, int burst) {
      int shift = (1 - side.ordinal()) * 4;
      int i = burst >> shift & 15;
      if (i > 0) {
         if (--i % 3 == 0) {
            this.shoot(entity, iter, stack, side);
         }

         return burst & 240 >> shift | i << shift;
      } else {
         return burst;
      }
   }
}
