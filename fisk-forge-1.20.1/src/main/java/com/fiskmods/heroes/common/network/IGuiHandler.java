package com.fiskmods.heroes.common.network;

import net.minecraft.world.entity.player.Player;

/** Stub fiel de cpw.mods.fml.common.network.IGuiHandler (1.7.10). */
public interface IGuiHandler {
   Object getServerGuiElement(int ID, Player player, Object world, int x, int y, int z);
   Object getClientGuiElement(int ID, Player player, Object world, int x, int y, int z);
}
