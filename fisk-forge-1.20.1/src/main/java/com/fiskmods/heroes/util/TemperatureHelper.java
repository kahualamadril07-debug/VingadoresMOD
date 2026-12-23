package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.network.MessageSetTemperature;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.level.biome.Biome;

public class TemperatureHelper {
   public static final float DEFAULT_BODY_TEMPERATURE = 36.0F;

   public TemperatureHelper() {
   }

   public static float getCurrentBiomeTemperature(LivingEntity entity) {
      return getCurrentBiomeTemperature(
         entity.worldObj,
         Mth.floor_double(entity.posX),
         Mth.floor_double(entity.boundingBox.minY),
         Mth.floor_double(entity.posZ)
      );
   }

   public static float getCurrentBiomeTemperature(Level world, int x, int y, int z) {
      Biome biome = world.getBiomeGenForCoords(x, z);
      float f = biome.getFloatTemperature(x, y, z);
      return f * 70.0F / 2.0F - 10.0F;
   }

   public static float getCurrentBodyTemperature(LivingEntity entity) {
      return getTemperature(entity);
   }

   @SideOnly(Side.CLIENT)
   public static int getTemperatureForGui() {
      Player player = Minecraft.getMinecraft().thePlayer;
      float temp = getCurrentBodyTemperature(player);
      if (temp != 36.0F) {
         float diff = temp - 36.0F;
         int amount = 7 - (int)(7.0F * Math.min(temp / 36.0F, 1.0F));
         if (diff < 0.0F) {
            amount *= -1;
         }

         return Mth.clamp_int(amount, -7, 7);
      } else {
         return 0;
      }
   }

   public static void updateTemperature(LivingEntity entity) {
      float temp = getCurrentBodyTemperature(entity);
      float newTemp = temp;
      if (temp > 36.0F) {
         newTemp -= 0.01F;
      } else if (temp < 36.0F) {
         newTemp += 0.01F;
      }

      if (newTemp < 0.0F) {
         newTemp = 0.0F;
      }

      newTemp = Math.round(newTemp * 100.0F) / 100.0F;
      setTemperatureWithoutNotify(entity, newTemp);
   }

   public static boolean shouldFreeze(LivingEntity entity) {
      return getCurrentBodyTemperature(entity) < 36.0F;
   }

   public static void setTemperatureWithoutNotify(LivingEntity entity, float temperature) {
      float prevTemperature = SHEntityData.getData(entity).temperature;
      Hero hero = HeroTracker.get(entity);
      ModifierEntry e;
      if (hero != null
         && (e = hero.getEnabledModifier(entity, Modifier.DAMAGE_RESISTANCE, PowerProperty.DAMAGE_TYPE.isValue(DamageType.COLD))) != null
         && temperature < prevTemperature) {
         temperature = prevTemperature - (prevTemperature - temperature) * (1.0F - e.get(PowerProperty.FACTOR));
      }

      SHEntityData.getData(entity).temperature = temperature;
   }

   public static void setTemperature(LivingEntity entity, float temperature) {
      if (getTemperature(entity) != temperature) {
         if (!entity.worldObj.isRemote) {
            SHNetworkManager.wrapper.sendToDimension(new MessageSetTemperature(entity, temperature), entity.dimension);
         }

         setTemperatureWithoutNotify(entity, temperature);
      }
   }

   public static float getTemperature(LivingEntity entity) {
      return SHEntityData.getData(entity).temperature;
   }
}
