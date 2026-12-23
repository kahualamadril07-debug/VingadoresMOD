package com.fiskmods.heroes.util;

import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.common.util.EnumHelper;

public class SHEnumHelper extends EnumHelper {
   private static Class[][] commonTypes = new Class[][]{{ItemRenderType.class}, {EnchantmentCategory.class}};
   public static final ItemRenderType EQUIPPED_OFFHAND = addItemRenderType("EQUIPPED_OFFHAND");
   public static final ItemRenderType EQUIPPED_FIRST_PERSON_OFFHAND = addItemRenderType("EQUIPPED_FIRST_PERSON_OFFHAND");
   public static final ItemRenderType EQUIPPED_SUIT = addItemRenderType("EQUIPPED_IN_SUIT");
   public static final EnchantmentCategory ENCH_SHIELD = addEnchantmentType("FISK_SHIELD");
   public static final EnchantmentCategory ENCH_QUIVER = addEnchantmentType("FISK_QUIVER");

   public SHEnumHelper() {
   }

   public static ItemRenderType addItemRenderType(String name) {
      return addEnum(ItemRenderType.class, name);
   }

   public static EnchantmentCategory addEnchantmentType(String name) {
      return addEnum(EnchantmentCategory.class, name);
   }

   public static <T extends Enum<?>> T addEnum(Class<T> enumType, String enumName, Object... paramValues) {
      return (T)addEnum(commonTypes, enumType, enumName, paramValues);
   }
}
