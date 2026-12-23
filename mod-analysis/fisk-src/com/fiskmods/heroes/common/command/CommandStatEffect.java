package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import java.util.List;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;

public class CommandStatEffect extends CommandSH {
   public CommandStatEffect() {
      super("stateffect", 2);
   }

   public void func_71515_b(ICommandSender sender, String[] args) {
      if (args.length < 2) {
         throw new WrongUsageException("commands.stateffect.usage", new Object[0]);
      }

      EntityPlayerMP player = func_82359_c(sender, args[0]);
      if (args[1].equals("clear")) {
         if (StatusEffect.get(player).isEmpty()) {
            throw new CommandException("commands.stateffect.failure.notActive.all", new Object[]{player.func_70005_c_()});
         }

         StatusEffect.clear(player);
         func_152373_a(sender, this, "commands.stateffect.success.removed.all", new Object[]{player.func_70005_c_()});
      } else {
         StatEffect effect = StatEffect.REGISTRY.lookup(args[1]);
         int seconds = 30;
         int amplifier = 0;
         if (effect == null) {
            throw new NumberInvalidException("commands.stateffect.notFound", new Object[]{args[1]});
         }

         if (args.length >= 3) {
            seconds = func_71532_a(sender, args[2], 0, 1000000);
         }

         if (args.length >= 4) {
            amplifier = func_71532_a(sender, args[3], 0, 255);
         }

         if (seconds == 0) {
            if (!StatusEffect.has(player, effect)) {
               throw new CommandException(
                  "commands.stateffect.failure.notActive",
                  new Object[]{new ChatComponentTranslation(effect.getUnlocalizedName(), new Object[0]), player.func_70005_c_()}
               );
            }

            StatusEffect.clear(player, effect);
            func_152373_a(
               sender,
               this,
               "commands.stateffect.success.removed",
               new Object[]{new ChatComponentTranslation(effect.getUnlocalizedName(), new Object[0]), player.func_70005_c_()}
            );
         } else {
            StatusEffect.add(player, effect, seconds * 20, amplifier);
            func_152373_a(
               sender,
               this,
               "commands.stateffect.success",
               new Object[]{new ChatComponentTranslation(effect.getUnlocalizedName(), new Object[0]), amplifier, player.func_70005_c_(), seconds}
            );
         }
      }
   }

   public List func_71516_a(ICommandSender sender, String[] args) {
      switch (args.length) {
         case 1:
            return func_71530_a(args, this.getAllUsernames());
         case 2:
            return getDomainOptionalListOfStringsMatchingLastWord(args, StatEffect.REGISTRY.func_148742_b());
         default:
            return null;
      }
   }

   public boolean func_82358_a(String[] args, int index) {
      return index == 0;
   }
}
