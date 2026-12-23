package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraftforge.common.util.EnumHelper (1.7.10). */
import java.lang.reflect.Field;

public class EnumHelper {
   public static net.minecraft.world.item.ArmorMaterials addArmorMaterial(String name, String textureName, int durability, int[] reductionAmounts, int enchantability) {
      return net.minecraft.world.item.ArmorMaterials.IRON;
   }

   public static net.minecraft.world.item.Tiers addToolMaterial(String name, int harvestLevel, int maxUses, float efficiency, float damage, int enchantability) {
      return net.minecraft.world.item.Tiers.IRON;
   }

   public static Object addCreatureAttribute(String name) {
      return null;
   }

   public static Object addArtilleryType(String name) {
      return null;
   }

   public static Object addEnum(Class enumType, String enumName, Object... paramValues) {
      return null;
   }
}
