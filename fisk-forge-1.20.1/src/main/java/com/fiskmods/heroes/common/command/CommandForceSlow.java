package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.network.MessageForceSlow;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import net.minecraft.commands.ICommandSender;
import net.minecraft.commands.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.network.chat.Style;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

public class CommandForceSlow extends CommandSH {
   public CommandForceSlow() {
      super("forceslow", 3);
   }

   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length > 0 && args.length <= 1) {
         Level world = sender.getEntityWorld();
         float amount = (float)parseDouble(sender, args[0], -2.0, 2.0);
         int i = Math.round(amount * 100.0F);
         amount = i * 0.01F;
         if (TickrateHandler.getForceSlow() != amount) {
            TickrateHandler.INSTANCE.forceSlow = amount;
            SHNetworkManager.wrapper.sendToAll(new MessageForceSlow(amount));
            Component component = new ChatComponentTranslation("commands.forceslow.success." + (i > 0 ? "on" : "off"), new Object[0])
               .setChatStyle(new Style().setColor(i > 0 ? ChatFormatting.GREEN : ChatFormatting.RED));
            MinecraftServer.getServer()
               .getConfigurationManager()
               .sendChatMsg(
                  new ChatComponentTranslation("commands.forceslow.success", new Object[]{component, Math.round(amount * 100.0F)})
                     .setChatStyle(new Style().setColor(ChatFormatting.GOLD))
               );
         }
      } else {
         throw new WrongUsageException("commands.forceslow.usage", new Object[0]);
      }
   }
}
