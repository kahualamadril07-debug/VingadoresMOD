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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de SpeedsterHelper (1.7.10): núcleo do velocista (velocidade máxima/táquions/esteira/efeitos) —
 * lógica original integral. Render (JsonTrail/HeroRenderer — @SideOnly CLIENT) na fase 4; NBT de itens -> CustomData.
 */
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
      if (entity instanceof Player player) {
         updateTachyon(player, iter, e);
         updateTreadmill(player);
         if (maxSpeed >= 19) {
            SHAchievements.KMPH_1000.award(player); // fiel: func_71029_a(KMPH_1000)
         }

         if (Vars.SPEED_EXPERIENCE_LEVEL.get(player) >= 30) {
            SHAchievements.MAX_SPEED.award(player); // fiel: func_71029_a(MAX_SPEED)
         }
      }

      if (entity.level().isClientSide()) {
         SpeedsterSoundHandler.update(entity, iter);
      }
   }

   // fiel: atualização dos táquions (lógica original integral)
   public static void updateTachyon(Player player, HeroIteration iter, ModifierEntry e) {
      if (!player.level().isClientSide()) {
         ItemStack tachyonDevice = getEquippedTachyonDevice(player);
         if (e != null && e.get(PowerProperty.CAN_USE_TACHYONS)) {
            Vars.TACHYON_DEVICE_ON.set(player, tachyonDevice != null && !tachyonDevice.isEmpty() && ItemTachyonDevice.getCharge(tachyonDevice) > 0).sync();
            if (player.tickCount % 40 == 0
               && Vars.SPEEDING.get(player)
               && Vars.SPEED.get(player) > getFilteredMaxSpeedSetting(player, SpeedsterHelper.SpeedBar.TACHYON)) {
               float f = getTachyonCharge(player, iter);
               if (f > 0.0F) {
                  for (int i = 1; i <= 4; i++) {
                     ItemStack stack = player.getItemBySlot(EquipmentSlot.values()[i + 1]); // fiel: func_71124_b(i) (1..4 = armadura)
                     int charge;
                     if (stack != null && !stack.isEmpty() && (charge = getArmorTachyonCharge(stack)) > 0) {
                        setArmorTachyonCharge(stack, --charge);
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

   // fiel: carga de táquion na armadura (NBT -> CustomData 1.21.1)
   private static int getArmorTachyonCharge(ItemStack stack) {
      net.minecraft.world.item.component.CustomData data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
      return data != null ? data.copyTag().getInt("TachyonCharge") : 0;
   }

   private static void setArmorTachyonCharge(ItemStack stack, int charge) {
      net.minecraft.nbt.CompoundTag tag = stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)
         ? stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag() : new net.minecraft.nbt.CompoundTag();
      tag.putInt("TachyonCharge", charge);
      stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
   }

   // fiel: atualização da esteira (lógica original integral)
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

   // fiel: níveis de velocidade base da armadura (lógica original)
   public static int getSuitBaseSpeed(LivingEntity entity, Hero hero) {
      return (int)Math.floor(ArmorAttribute.BASE_SPEED_LEVELS.get(entity, hero, 0.0F)); // fiel: MathHelper.func_76128_c
   }

   // fiel: lista de barras de velocidade (lógica original integral)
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
            int i = (int)Math.floor(4.0F * Vars.TACHYON_CHARGE.get(entity));

            for (int j = 0; j < i; j++) {
               list.add(SpeedsterHelper.SpeedBar.TACHYON);
            }
         }

         if (getTachyonCharge(entity, hero) > 0.0F && (e == null || e.get(PowerProperty.CAN_USE_TACHYONS))) {
            float f = Math.min(getTachyonCharge(entity, hero) * 2.0F, 1.0F);
            int i = (int)Math.floor(f * 3.0F + 1.0F);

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

   // fiel: velocidade de topo do jogador (lógica original integral)
   public static float getPlayerTopSpeed(LivingEntity entity) {
      float f = Vars.SPEED.get(entity) * 50 * Math.min(TemperatureHelper.getCurrentBodyTemperature(entity) / 36.0F, 1.0F);
      return Math.max(f, 20.0F);
   }

   // fiel: trail JSON do velocista (render de cliente — fase 4)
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

   // fiel: aspecto de raio do trail (render de cliente — fase 4)
   public static ITrailAspect getTrailLightning(LivingEntity entity) {
      return getJsonTrail(entity).getTrailLightning();
   }

   public static boolean hasSuperSpeed(LivingEntity entity) {
      return (Modifier.SUPER_SPEED.test(entity, null) || StatusEffect.has(entity, StatEffect.VELOCITY_9)) && Modifier.SUPER_SPEED.isActive(entity);
   }

   public static boolean hasSuperSpeed(Entity entity) {
      return entity instanceof LivingEntity && hasSuperSpeed((LivingEntity)entity);
   }

   // fiel: todos os jogadores em câmera lenta? (lógica original)
   public static boolean areAllPlayersSlowMotion(net.minecraft.world.level.Level world) {
      for (Player player : world.players()) { // fiel: world.field_73010_i
         if (!player.isAlive() || !Vars.SLOW_MOTION.get(player)) { // fiel: func_70089_S
            return false;
         }
      }

      return true;
   }

   // fiel: esteira em que o jogador está (lógica original — lista de block entities carregados; fiel na fase 3 lote tile)
   public static TileEntityTreadmill getTreadmill(Player player) {
      for (net.minecraft.world.level.block.entity.BlockEntity tileentity : com.fiskmods.heroes.util.WorldHelper.getLoadedBlockEntities(player.level())) {
         if (tileentity instanceof TileEntityTreadmill tile && tile.playerId == player.getId()) { // fiel: func_145782_y
            return tile;
         }
      }

      return null;
   }

   public static boolean isOnTreadmill(Player player) {
      return getTreadmill(player) != null;
   }

   // fiel: localiza slot do dispositivo de táquions equipado (lógica original)
   public static byte locateEquippedTachyonDevice(Player player) {
      net.minecraft.world.entity.player.Inventory inventory = player.getInventory(); // fiel: field_71071_by
      byte slot = -1;

      for (byte b = 0; b < inventory.items.size(); b++) { // fiel: field_70462_a
         ItemStack stack = inventory.items.get(b);
         if (stack != null && !stack.isEmpty() && stack.getItem() == ModItems.tachyonDevice) {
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

   // fiel: carga de táquion do traje (lógica original integral)
   public static float getTachyonCharge(LivingEntity entity, Hero hero) {
      if (hero == null) {
         return 0.0F;
      }

      float f = 0.0F;

      for (int i = 1; i <= 4; i++) {
         ItemStack stack = entity.getItemBySlot(EquipmentSlot.values()[i + 1]); // fiel: func_71124_b(i)
         if (stack != null && !stack.isEmpty() && stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)) {
            f += getArmorTachyonCharge(stack);
         }
      }

      f /= hero.getPiecesToSet();
      return f / 200.0F;
   }

   public static float getTachyonCharge(LivingEntity entity, HeroIteration iter) {
      return iter != null ? getTachyonCharge(entity, iter.hero) : 0.0F;
   }

   // fiel: dispositivo de táquions equipado (lógica original)
   public static ItemStack getEquippedTachyonDevice(Player player) {
      return FiskServerUtils.getStackInSlot(player, Vars.EQUIPPED_TACHYON_DEVICE_SLOT.get(player));
   }

   public static boolean hasTachyonDevice(LivingEntity entity) {
      return Vars.EQUIPPED_TACHYON_DEVICE_SLOT.get(entity) >= 0
         && (entity.getMainHandItem() == null || entity.getMainHandItem().getItem() != ModItems.tachyonDevice); // fiel: func_70694_bm
   }

   // fiel: barras de velocidade (enum original c/ cores originais)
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
         this.color = new Vec3(r, g, b);
      }

      // fiel: cor da barra (render de cliente — fase 4)
      public Vec3 getColor(LivingEntity entity) {
         return this == SUIT ? SpeedsterHelper.getTrailLightning(entity).getVecColor() : this.color;
      }
   }
}
