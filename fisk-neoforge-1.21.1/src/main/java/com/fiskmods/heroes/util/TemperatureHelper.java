package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de TemperatureHelper (1.7.10). Adaptacao: getCurrentBiomeTemperature usa o bioma
 * da posicao (escala original f*35-10 sobre a temperatura do bioma vanilla); envio
 * MessageSetTemperature fica para a fase de rede.
 */
public class TemperatureHelper {
   public static final float DEFAULT_BODY_TEMPERATURE = 36.0F;

   public TemperatureHelper() {
   }

   public static float getCurrentBiomeTemperature(LivingEntity entity) {
      return getCurrentBiomeTemperature(entity.level(), Mth.floor(entity.getX()), Mth.floor(entity.getY()), Mth.floor(entity.getZ()));
   }

   public static float getCurrentBiomeTemperature(Level world, int x, int y, int z) {
      Biome biome = world.getBiome(new BlockPos(x, y, z)).value();
      float f = (float)biome.getBaseTemperature();
      return f * 70.0F / 2.0F - 10.0F;
   }

   public static float getCurrentBodyTemperature(LivingEntity entity) {
      return getTemperature(entity);
   }

   @OnlyIn(Dist.CLIENT)
   public static int getTemperatureForGui() {
      Player player = Minecraft.getInstance().player;
      float temp = getCurrentBodyTemperature(player);
      if (temp != 36.0F) {
         float diff = temp - 36.0F;
         int amount = 7 - (int)(7.0F * Math.min(temp / 36.0F, 1.0F));
         if (diff < 0.0F) {
            amount *= -1;
         }

         return Mth.clamp(amount, -7, 7);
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
         if (!entity.level().isClientSide()) {
            com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToDimension(
               new com.fiskmods.heroes.common.network.MessageSetTemperature(entity, temperature), entity.level().dimension());
         }
         setTemperatureWithoutNotify(entity, temperature);
      }
   }

   public static float getTemperature(LivingEntity entity) {
      return SHEntityData.getData(entity).temperature;
   }
}
