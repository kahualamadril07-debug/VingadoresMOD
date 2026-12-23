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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class TemperatureHelper {
   public static final float DEFAULT_BODY_TEMPERATURE = 36.0F;

   public TemperatureHelper() {
   }

   public static float getCurrentBiomeTemperature(EntityLivingBase entity) {
      return getCurrentBiomeTemperature(
         entity.field_70170_p,
         MathHelper.func_76128_c(entity.field_70165_t),
         MathHelper.func_76128_c(entity.field_70121_D.field_72338_b),
         MathHelper.func_76128_c(entity.field_70161_v)
      );
   }

   public static float getCurrentBiomeTemperature(World world, int x, int y, int z) {
      BiomeGenBase biome = world.func_72807_a(x, z);
      float f = biome.func_150564_a(x, y, z);
      return f * 70.0F / 2.0F - 10.0F;
   }

   public static float getCurrentBodyTemperature(EntityLivingBase entity) {
      return getTemperature(entity);
   }

   @SideOnly(Side.CLIENT)
   public static int getTemperatureForGui() {
      EntityPlayer player = Minecraft.func_71410_x().field_71439_g;
      float temp = getCurrentBodyTemperature(player);
      if (temp != 36.0F) {
         float diff = temp - 36.0F;
         int amount = 7 - (int)(7.0F * Math.min(temp / 36.0F, 1.0F));
         if (diff < 0.0F) {
            amount *= -1;
         }

         return MathHelper.func_76125_a(amount, -7, 7);
      } else {
         return 0;
      }
   }

   public static void updateTemperature(EntityLivingBase entity) {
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

   public static boolean shouldFreeze(EntityLivingBase entity) {
      return getCurrentBodyTemperature(entity) < 36.0F;
   }

   public static void setTemperatureWithoutNotify(EntityLivingBase entity, float temperature) {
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

   public static void setTemperature(EntityLivingBase entity, float temperature) {
      if (getTemperature(entity) != temperature) {
         if (!entity.field_70170_p.field_72995_K) {
            SHNetworkManager.wrapper.sendToDimension(new MessageSetTemperature(entity, temperature), entity.field_71093_bK);
         }

         setTemperatureWithoutNotify(entity, temperature);
      }
   }

   public static float getTemperature(EntityLivingBase entity) {
      return SHEntityData.getData(entity).temperature;
   }
}
