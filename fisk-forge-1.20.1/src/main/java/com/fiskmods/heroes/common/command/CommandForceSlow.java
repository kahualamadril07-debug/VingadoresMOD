package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.network.MessageForceSlow;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.compat.ICommandSender;
import com.fiskmods.heroes.common.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.ChatStyle;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;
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
            IChatComponent component = new ChatComponentTranslation("commands.forceslow.success." + (i > 0 ? "on" : "off"), new Object[0])
               .setChatStyle(new ChatStyle().setColor(i > 0 ? EnumChatFormatting.GREEN : EnumChatFormatting.RED));
            MinecraftServer.getServer()
               .getConfigurationManager()
               .sendChatMsg(
                  new ChatComponentTranslation("commands.forceslow.success", new Object[]{component, Math.round(amount * 100.0F)})
                     .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD))
               );
         }
      } else {
         throw new WrongUsageException("commands.forceslow.usage", new Object[0]);
      }
   }
}
