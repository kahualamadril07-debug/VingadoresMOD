// Port fiel de ItemBeretta93R (1.7.10): pistola com modo rajada (burst) além do single.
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
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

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

   @Override
   public void onChangeMode(Player player, ItemStack stack, Beretta93RMode from, Beretta93RMode to) {
      player.level().playSound(null, player.blockPosition(), SHSounds.ITEM_GUN_BERETTA_SWITCH.getEvent(), SoundSource.PLAYERS, 1.0F, 0.9F - to.ordinal() * 0.1F);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public Pair<BodyPart, Vec3> getProjectileOffset(TrackingProjectile projectile, LivingEntity entity, ItemStack stack, boolean isFirstPerson) {
      BodyPart part = this.getSide(projectile);
      double m = part == BodyPart.RIGHT_ARM ? -1.0 : 1.0;
      Vec3 v;
      if (isFirstPerson) {
         float f = Vars.SCOPE_TIMER.get(entity);
         v = new Vec3(m * 4.7 * (1.0F - f), 3.0 - f * 2.25, -16.0F - f * 2.0F);
      } else {
         v = new Vec3(m * 0.5, 14.0, -3.0);
      }

      return Pair.of(part, v);
   }

   @Override
   public float getFirerate(ItemStack stack) {
      return Beretta93RMode.STATE.get(stack) == Beretta93RMode.SINGLE ? super.getFirerate(stack) : super.getFirerate(stack) * 3.0F;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void addTooltip(ItemStack stack, Player player, List<Component> list, boolean flag) {
      list.add(
         Component.translatable(
            "tooltip.mode", ChatFormatting.YELLOW + I18n.get(Beretta93RMode.STATE.get(stack).getUnlocalizedName())
         )
      );
      list.add(Component.empty());
   }

   @Override
   protected void trigger(ItemStack stack, LivingEntity entity, HeroIteration iter, int cooldown, boolean dual) {
      if (Beretta93RMode.STATE.get(stack) == Beretta93RMode.SINGLE) {
         super.trigger(stack, entity, iter, cooldown, dual);
      } else {
         CompoundTag tag = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
         int burst = tag.getByte(TAG_BURST) & 255;
         if ((burst & 15) == 0 || (burst & 240) == 0) {
            int ammo = IReloadableWeapon.getAmmo(stack);
            if (ammo <= 0) {
               entity.playSound(SHSounds.ITEM_GUN_CLICK.getEvent(), 1.0F, 1.0F / (entity.getRandom().nextFloat() * 0.1F + 0.9F));
               return;
            }

            short s = Vars.TICKS_SINCE_GUNSHOT.get(entity);
            int l = SplitShort.LEFT.get(s);
            int r = SplitShort.RIGHT.get(s);
            if (Math.min(l, r) >= r / 2) {
               if (r >= cooldown && (burst & 15) == 0) {
                  Vars.TICKS_SINCE_GUNSHOT.set(entity, SplitShort.bake(l, 0).shortValue());
                  tag.putByte(TAG_BURST, (byte)(burst & 240 | 6));
                  stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
                  this.shoot(entity, iter, stack, SplitShort.RIGHT);
               } else if (dual && l >= cooldown && (burst & 240) == 0) {
                  Vars.TICKS_SINCE_GUNSHOT.set(entity, SplitShort.bake(0, r).shortValue());
                  tag.putByte(TAG_BURST, (byte)(burst & 15 | 96));
                  stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
                  this.shoot(entity, iter, stack, SplitShort.LEFT);
               }
            }
         }
      }
   }

   @Override
   protected void shoot(LivingEntity entity, HeroIteration iter, ItemStack stack, SplitShort side) {
      if (IReloadableWeapon.getAmmo(stack) <= 0) {
         entity.playSound(SHSounds.ITEM_GUN_CLICK.getEvent(), 1.0F, 1.0F / (entity.getRandom().nextFloat() * 0.1F + 0.9F));
      } else {
         super.shoot(entity, iter, stack, side);
         entity.level()
            .playSound(null, entity.blockPosition(), SHSounds.ITEM_GUN_BERETTA_SHOOT.getEvent(), SoundSource.PLAYERS, 4.0F, 1.0F / (entity.getRandom().nextFloat() * 0.3F + 0.7F));
      }
   }

   @Override
   public int getCooldownTime(ItemStack stack, LivingEntity entity, Hero hero) {
      return Math.round(this.cooldown.get(entity, hero).intValue() * (this.isDual(stack) ? 1.2F : 1.0F) * Beretta93RMode.STATE.get(stack).cooldown);
   }

   // fiel: func_77663_a (onUpdate) — rajada contínua enquanto segura
   @Override
   public void inventoryTick(ItemStack stack, net.minecraft.world.level.Level level, Entity entity, int slot, boolean held) {
      if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA) && entity instanceof LivingEntity) {
         LivingEntity living = (LivingEntity)entity;
         CompoundTag tag = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
         int burst = tag.getByte(TAG_BURST);
         if (burst != 0) {
            HeroIteration iter;
            if (held && this.canUseGun(living, iter = HeroTracker.iter(entity))) {
               burst = this.updateSide(stack, living, iter, SplitShort.RIGHT, burst);
               burst = this.updateSide(stack, living, iter, SplitShort.LEFT, burst);
            } else {
               burst = 0;
            }

            tag.putByte(TAG_BURST, (byte)burst);
            stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
         }
      }
   }

   private int updateSide(ItemStack stack, LivingEntity entity, HeroIteration iter, SplitShort side, int burst) {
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
