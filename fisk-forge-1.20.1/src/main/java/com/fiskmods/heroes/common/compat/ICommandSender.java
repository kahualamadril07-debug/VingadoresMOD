package com.fiskmods.heroes.common.compat;

import net.minecraft.world.level.Level;

/** Port fiel da interface ICommandSender (net.minecraft.command, 1.7.10). */
public interface ICommandSender {
   String getCommandSenderName();

   IChatComponent addChatMessage(IChatComponent component);

   boolean canCommandSenderUseCommand(int permLevel, String commandName);

   ChunkPosition getPlayerCoordinates();

   Level getEntityWorld();
}
