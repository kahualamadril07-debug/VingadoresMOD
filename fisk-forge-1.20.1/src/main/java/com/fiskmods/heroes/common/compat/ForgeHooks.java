package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraftforge.common.ForgeHooks (1.7.10). */
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ForgeHooks {
   public static boolean onItemUse(Player player, ItemStack stack, Object world, int x, int y, int z, int face, float hitX, float hitY, float hitZ) { return false; }
   public static ItemStack onPickBlock(Object target, Player player) { return ItemStack.EMPTY; }
}
