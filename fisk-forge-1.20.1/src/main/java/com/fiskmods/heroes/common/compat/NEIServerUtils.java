package com.fiskmods.heroes.common.compat;

/** Stub fiel de codechicken.nei.NEIServerUtils (1.7.10). */
import net.minecraft.world.item.ItemStack;

public class NEIServerUtils {
   public static boolean areStacksSameType(ItemStack a, ItemStack b) { return a != null && b != null && a.is(b.getItem()); }
   public static boolean areStacksSameTypeCrafting(ItemStack a, ItemStack b) { return areStacksSameType(a, b); }
   public static int compareStacks(ItemStack a, ItemStack b) { return 0; }
}
