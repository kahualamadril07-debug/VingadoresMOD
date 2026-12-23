package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import java.util.List;
import com.fiskmods.heroes.common.command.CommandException;
import com.fiskmods.heroes.common.compat.ICommandSender;
import com.fiskmods.heroes.common.command.NumberInvalidException;
import com.fiskmods.heroes.common.command.WrongUsageException;
import net.minecraft.server.level.ServerPlayer;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;

public class CommandStatEffect extends CommandSH {
   public CommandStatEffect() {
      super("stateffect", 2);
   }

   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length < 2) {
         throw new WrongUsageException("commands.stateffect.usage", new Object[0]);
      }

      ServerPlayer player = getPlayer(sender, args[0]);
      if (args[1].equals("clear")) {
         if (StatusEffect.get(player).isEmpty()) {
            throw new CommandException("commands.stateffect.failure.notActive.all", new Object[]{player.getCommandSenderName()});
         }

         StatusEffect.clear(player);
         notifyOperators(sender, this, "commands.stateffect.success.removed.all", new Object[]{player.getCommandSenderName()});
      } else {
         StatEffect effect = StatEffect.REGISTRY.lookup(args[1]);
         int seconds = 30;
         int amplifier = 0;
         if (effect == null) {
            throw new NumberInvalidException("commands.stateffect.notFound", new Object[]{args[1]});
         }

         if (args.length >= 3) {
            seconds = parseIntBounded(sender, args[2], 0, 1000000);
         }

         if (args.length >= 4) {
            amplifier = parseIntBounded(sender, args[3], 0, 255);
         }

         if (seconds == 0) {
            if (!StatusEffect.has(player, effect)) {
               throw new CommandException(
                  "commands.stateffect.failure.notActive",
                  new Object[]{new ChatComponentTranslation(effect.getUnlocalizedName(), new Object[0]), player.getCommandSenderName()}
               );
            }

            StatusEffect.clear(player, effect);
            notifyOperators(
               sender,
               this,
               "commands.stateffect.success.removed",
               new Object[]{new ChatComponentTranslation(effect.getUnlocalizedName(), new Object[0]), player.getCommandSenderName()}
            );
         } else {
            StatusEffect.add(player, effect, seconds * 20, amplifier);
            notifyOperators(
               sender,
               this,
               "commands.stateffect.success",
               new Object[]{new ChatComponentTranslation(effect.getUnlocalizedName(), new Object[0]), amplifier, player.getCommandSenderName(), seconds}
            );
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      switch (args.length) {
         case 1:
            return getListOfStringsMatchingLastWord(args, this.getAllUsernames());
         case 2:
            return getDomainOptionalListOfStringsMatchingLastWord(args, StatEffect.REGISTRY.getKeys());
         default:
            return null;
      }
   }

   public boolean isUsernameIndex(String[] args, int index) {
      return index == 0;
   }
}
