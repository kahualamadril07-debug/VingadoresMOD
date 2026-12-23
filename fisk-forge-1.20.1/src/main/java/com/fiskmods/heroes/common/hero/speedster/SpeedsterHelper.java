package com.fiskmods.heroes.common.hero.speedster;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.pack.json.trail.ITrailAspect;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropTrail;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.item.ItemTachyonDevice;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntityTreadmill;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.TemperatureHelper;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class SpeedsterHelper {
   public SpeedsterHelper() {
   }

   public static void updateEntity(LivingEntity entity, HeroIteration iter) {
      ModifierEntry e = null;
      StatusEffect v9 = StatusEffect.get(entity, StatEffect.VELOCITY_9);
      int maxSpeed = getMaxSpeedSetting(entity);
      if (iter != null) {
         e = iter.hero.getEnabledModifier(entity, Modifier.SUPER_SPEED);
      }

      if (Vars.SPEED.get(entity) < 1) {
         Vars.SPEED.set(entity, (byte)maxSpeed);
      }

      if (v9 != null && e == null) {
         Vars.SPEEDING.set(entity, true);
         if (Vars.SPEED.get(entity) < maxSpeed) {
            Vars.SPEED.set(entity, (byte)maxSpeed);
         }
      }

      if ((v9 != null || e != null) && Modifier.SUPER_SPEED.isActive(entity) && Vars.SPEED.get(entity) > maxSpeed) {
         Vars.SPEED.set(entity, (byte)Math.max(maxSpeed, 0));
      }

      SHHelper.incr(Vars.VEL9_CONVERT, entity, 10.0F, v9 != null);
      if (entity instanceof Player) {
         Player player = (Player)entity;
         updateTachyon(player, iter, e);
         updateTreadmill(player);
         if (maxSpeed >= 19) {
            player.triggerAchievement(SHAchievements.KMPH_1000);
         }

         if (Vars.SPEED_EXPERIENCE_LEVEL.get(player) >= 30) {
            player.triggerAchievement(SHAchievements.MAX_SPEED);
         }
      }

      if (entity.worldObj.isRemote) {
         SpeedsterSoundHandler.update(entity, iter);
      }
   }

   public static void updateTachyon(Player player, HeroIteration iter, ModifierEntry e) {
      if (!player.worldObj.isRemote) {
         ItemStack tachyonDevice = getEquippedTachyonDevice(player);
         if (e != null && e.get(PowerProperty.CAN_USE_TACHYONS)) {
            Vars.TACHYON_DEVICE_ON.set(player, tachyonDevice != null && ItemTachyonDevice.getCharge(tachyonDevice) > 0).sync();
            if (player.ticksExisted % 40 == 0
               && Vars.SPEEDING.get(player)
               && Vars.SPEED.get(player) > getFilteredMaxSpeedSetting(player, SpeedsterHelper.SpeedBar.TACHYON)) {
               float f = getTachyonCharge(player, iter);
               if (f > 0.0F) {
                  for (int i = 1; i <= 4; i++) {
                     ItemStack stack = player.getEquipmentInSlot(i);
                     int charge;
                     if (stack != null && (charge = stack.getTagCompound().getInteger("TachyonCharge")) > 0) {
                        stack.getTagCompound().setInteger("TachyonCharge", --charge);
                     }
                  }
               } else if (Vars.TACHYON_DEVICE_ON.get(player) && Vars.TACHYON_CHARGE.get(player) >= 1.0F) {
                  ItemStack stack = getEquippedTachyonDevice(player);
                  ItemTachyonDevice.setCharge(stack, ItemTachyonDevice.getCharge(stack) - 1);
               }
            }
         } else {
            Vars.TACHYON_DEVICE_ON.set(player, false).sync();
         }
      }

      if (hasTachyonDevice(player)) {
         SHHelper.incr(Vars.TACHYON_CHARGE, player, 10.0F, Vars.TACHYON_DEVICE_ON.get(player) && getTachyonCharge(player, iter) == 0.0F);
      } else {
         Vars.TACHYON_CHARGE.set(player, 0.0F);
      }
   }

   public static void updateTreadmill(Player player) {
      if (isOnTreadmill(player)) {
         if (Vars.TREADMILL_DECREASING.get(player)) {
            Vars.TREADMILL_LIMB_FACTOR.set(player, Vars.TREADMILL_LIMB_FACTOR.get(player) * 0.9F);
         } else {
            Vars.TREADMILL_LIMB_FACTOR.incr(player, 0.05F);
         }

         Vars.TREADMILL_LIMB_FACTOR.clamp(player, 0.0F, 1.0F);
         Vars.TREADMILL_LIMB_PROGRESS.incr(player, Vars.TREADMILL_LIMB_FACTOR.get(player));
      }
   }

   public static int getSuitBaseSpeed(LivingEntity entity, Hero hero) {
      return Mth.floor_double(ArmorAttribute.BASE_SPEED_LEVELS.get(entity, hero, 0.0F));
   }

   public static List<SpeedsterHelper.SpeedBar> getSpeedSettingList(LivingEntity entity) {
      Hero hero = HeroTracker.get(entity);
      ModifierEntry e = hero != null ? hero.getEnabledModifier(entity, Modifier.SUPER_SPEED) : null;
      StatusEffect vel9 = StatusEffect.get(entity, StatEffect.VELOCITY_9);
      StatusEffect sickness = StatusEffect.get(entity, StatEffect.SPEED_SICKNESS);
      List<SpeedsterHelper.SpeedBar> list = new ArrayList<>();
      if (e != null) {
         int levels = getSuitBaseSpeed(entity, hero);

         for (int i = 0; i < levels; i++) {
            list.add(SpeedsterHelper.SpeedBar.SUIT);
         }

         if (e.get(PowerProperty.CAN_USE_TREADMILL) || vel9 != null) {
            int var9 = Vars.SPEED_EXPERIENCE_LEVEL.get(entity);

            for (int i = 0; i < var9; i++) {
               list.add(SpeedsterHelper.SpeedBar.NATURAL);
            }
         }
      }

      if (vel9 != null) {
         for (int i = 0; i < (vel9.amplifier + 1) * 3; i++) {
            list.add(SpeedsterHelper.SpeedBar.VELOCITY9);
         }
      }

      if (sickness != null && !list.isEmpty()) {
         for (int i = 0; i <= sickness.amplifier && !list.isEmpty(); i++) {
            list.remove(0);
         }
      }

      if (e != null) {
         if (hasTachyonDevice(entity)) {
            int i = Mth.floor_double(4.0F * Vars.TACHYON_CHARGE.get(entity));

            for (int j = 0; j < i; j++) {
               list.add(SpeedsterHelper.SpeedBar.TACHYON);
            }
         }

         if (getTachyonCharge(entity, hero) > 0.0F && (e == null || e.get(PowerProperty.CAN_USE_TACHYONS))) {
            float f = Math.min(getTachyonCharge(entity, hero) * 2.0F, 1.0F);
            int i = Mth.floor_double(f * 3.0F + 1.0F);

            for (int j = 0; j < i; j++) {
               list.add(SpeedsterHelper.SpeedBar.TACHYON);
            }
         }
      }

      return list;
   }

   public static int getMaxSpeedSetting(LivingEntity entity) {
      return getSpeedSettingList(entity).size();
   }

   public static int getMaxSpeedSetting(LivingEntity entity, SpeedsterHelper.SpeedBar bar) {
      return getSpeedSettingList(entity).stream().filter(t -> t == bar).mapToInt(t -> 1).sum();
   }

   public static int getFilteredMaxSpeedSetting(LivingEntity entity, SpeedsterHelper.SpeedBar bar) {
      return getSpeedSettingList(entity).stream().filter(t -> t != bar).mapToInt(t -> 1).sum();
   }

   public static float getPlayerTopSpeed(LivingEntity entity) {
      float f = Vars.SPEED.get(entity) * 50 * Math.min(TemperatureHelper.getCurrentBodyTemperature(entity) / 36.0F, 1.0F);
      return Math.max(f, 20.0F);
   }

   @SideOnly(Side.CLIENT)
   public static JsonTrail getJsonTrail(LivingEntity entity) {
      HeroRenderer renderer = HeroRenderer.get(HeroTracker.iter(entity), entity);
      RenderPropTrail prop = renderer.getProp(RenderPropTrail.class, entity);
      if (prop == null) {
         prop = renderer.getAnyProp(RenderPropTrail.class);
      }

      if (prop != null) {
         JsonTrail trail = PropAccess.getTrail(prop);
         if (trail != null) {
            return trail;
         }
      }

      return SHResourceHandler.getV9Trail();
   }

   @SideOnly(Side.CLIENT)
   public static ITrailAspect getTrailLightning(LivingEntity entity) {
      return getJsonTrail(entity).getTrailLightning();
   }

   public static boolean hasSuperSpeed(LivingEntity entity) {
      return (Modifier.SUPER_SPEED.test(entity) || StatusEffect.has(entity, StatEffect.VELOCITY_9)) && Modifier.SUPER_SPEED.isActive(entity);
   }

   public static boolean hasSuperSpeed(Entity entity) {
      return entity instanceof LivingEntity && hasSuperSpeed((LivingEntity)entity);
   }

   public static boolean areAllPlayersSlowMotion(Level world) {
      for (Player player : world.playerEntities) {
         if (!player.isEntityAlive() || !Vars.SLOW_MOTION.get(player)) {
            return false;
         }
      }

      return true;
   }

   public static TileEntityTreadmill getTreadmill(Player player) {
      for (BlockEntity tileentity : player.worldObj.loadedTileEntityList) {
         if (tileentity instanceof TileEntityTreadmill) {
            TileEntityTreadmill tile = (TileEntityTreadmill)tileentity;
            if (tile.playerId == player.getEntityId()) {
               return tile;
            }
         }
      }

      return null;
   }

   public static boolean isOnTreadmill(Player player) {
      return getTreadmill(player) != null;
   }

   public static byte locateEquippedTachyonDevice(Player player) {
      InventoryPlayer inventory = player.inventory;
      byte slot = -1;

      for (byte b = 0; b < inventory.mainInventory.length; b++) {
         ItemStack stack = inventory.mainInventory[b];
         if (stack != null && stack.getItem() == ModItems.tachyonDevice) {
            if (slot < 0) {
               slot = b;
            }

            if (ItemTachyonDevice.getCharge(stack) > 0) {
               return b;
            }
         }
      }

      return slot;
   }

   public static float getTachyonCharge(LivingEntity entity, Hero hero) {
      if (hero == null) {
         return 0.0F;
      }

      float f = 0.0F;

      for (int i = 1; i <= 4; i++) {
         ItemStack stack = entity.getEquipmentInSlot(i);
         if (stack != null && stack.hasTagCompound()) {
            f += stack.getTagCompound().getInteger("TachyonCharge");
         }
      }

      f /= hero.getPiecesToSet();
      return f / 200.0F;
   }

   public static float getTachyonCharge(LivingEntity entity, HeroIteration iter) {
      return iter != null ? getTachyonCharge(entity, iter.hero) : 0.0F;
   }

   public static ItemStack getEquippedTachyonDevice(Player player) {
      return FiskServerUtils.getStackInSlot(player, Vars.EQUIPPED_TACHYON_DEVICE_SLOT.get(player));
   }

   public static boolean hasTachyonDevice(LivingEntity entity) {
      return Vars.EQUIPPED_TACHYON_DEVICE_SLOT.get(entity) >= 0
         && (entity.getHeldItem() == null || entity.getHeldItem().getItem() != ModItems.tachyonDevice);
   }

   public enum SpeedBar {
      SUIT(-1),
      NATURAL(8434176),
      TACHYON(11678515),
      VELOCITY9(3355520);

      private final Vec3 color;

      SpeedBar(int hex) {
         float r = (hex >> 16 & 0xFF) / 255.0F;
         float g = (hex >> 8 & 0xFF) / 255.0F;
         float b = (hex & 0xFF) / 255.0F;
         this.color = Vec3.createVectorHelper(r, g, b);
      }

      public Vec3 getColor(LivingEntity entity) {
         return this == SUIT ? SpeedsterHelper.getTrailLightning(entity).getVecColor() : this.color;
      }
   }
}
