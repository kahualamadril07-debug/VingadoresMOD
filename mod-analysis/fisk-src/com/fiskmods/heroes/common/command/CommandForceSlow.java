package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.network.MessageForceSlow;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class CommandForceSlow extends CommandSH {
   public CommandForceSlow() {
      super("forceslow", 3);
   }

   public void func_71515_b(ICommandSender sender, String[] args) {
      if (args.length > 0 && args.length <= 1) {
         World world = sender.func_130014_f_();
         float amount = (float)func_110661_a(sender, args[0], -2.0, 2.0);
         int i = Math.round(amount * 100.0F);
         amount = i * 0.01F;
         if (TickrateHandler.getForceSlow() != amount) {
            TickrateHandler.INSTANCE.forceSlow = amount;
            SHNetworkManager.wrapper.sendToAll(new MessageForceSlow(amount));
            IChatComponent component = new ChatComponentTranslation("commands.forceslow.success." + (i > 0 ? "on" : "off"), new Object[0])
               .func_150255_a(new ChatStyle().func_150238_a(i > 0 ? EnumChatFormatting.GREEN : EnumChatFormatting.RED));
            MinecraftServer.func_71276_C()
               .func_71203_ab()
               .func_148539_a(
                  new ChatComponentTranslation("commands.forceslow.success", new Object[]{component, Math.round(amount * 100.0F)})
                     .func_150255_a(new ChatStyle().func_150238_a(EnumChatFormatting.GOLD))
               );
         }
      } else {
         throw new WrongUsageException("commands.forceslow.usage", new Object[0]);
      }
   }
}
