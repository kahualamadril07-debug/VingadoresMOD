package com.fiskmods.heroes.common.command;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.fiskmods.heroes.common.command.CommandBase;
import com.fiskmods.heroes.common.command.CommandException;
import com.fiskmods.heroes.common.command.ICommand;
import com.fiskmods.heroes.common.compat.ICommandSender;
import net.minecraft.server.MinecraftServer;
import com.fiskmods.heroes.common.compat.ChatComponentText;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.ChatStyle;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;

public abstract class CommandSH extends CommandBase {
   public static final int PERM_NONE = 0;
   public static final int PERM_LTD = 1;
   public static final int PERM_OPANY = 2;
   public static final int PERM_OPPLAYER = 3;
   public static final int PERM_CONSOLE = 4;
   protected final String commandName;
   protected final int permissionLevel;
   protected String usage;

   protected CommandSH(String name, int permission) {
      this.commandName = name;
      this.permissionLevel = permission;
      this.usage = "commands." + name + ".usage";
   }

   public String getCommandName() {
      return this.commandName;
   }

   public int getRequiredPermissionLevel() {
      return this.permissionLevel;
   }

   public String getCommandUsage(ICommandSender sender) {
      return this.usage;
   }

   protected String[] getAllUsernames() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   public void feedbackAll(ICommandSender sender, String translationKey, Object... arguments) {
      feedbackAll(sender, this, translationKey, arguments);
   }

   public void feedbackAll(ICommandSender sender, Consumer<ChatStyle> style, String translationKey, Object... arguments) {
      feedbackAll(sender, this, style, translationKey, arguments);
   }

   public static List getDomainOptionalListOfStringsMatchingLastWord(String[] args, Collection<String> c) {
      String s = args[args.length - 1];
      return c.stream().sorted().filter(key -> doesStringStartWith(s, key) || doesStringStartWith("fiskheroes:" + s, key)).collect(Collectors.toList());
   }

   public static <T> T getOrAll(String s, Function<String, T> func, String exception) {
      T t = null;
      if (!"*".equals(s) && (t = func.apply(s)) == null) {
         throw new CommandException(exception, new Object[]{s});
      } else {
         return t;
      }
   }

   public static IChatComponent style(IChatComponent c, Consumer<ChatStyle> style) {
      style.accept(c.getChatStyle());
      return c;
   }

   public static IChatComponent style(String text, Consumer<ChatStyle> style) {
      return style(new ChatComponentText(text), style);
   }

   public static IChatComponent style(String text, EnumChatFormatting color) {
      return style(new ChatComponentText(text), t -> t.setColor(color));
   }

   public static void error(ICommandSender sender, IChatComponent c) {
      sender.sendSystemMessage(style(c, t -> t.setColor(EnumChatFormatting.RED)));
   }

   public static void error(ICommandSender sender, String translationKey, Object... arguments) {
      error(sender, new ChatComponentTranslation(translationKey, arguments));
   }

   public static void feedback(ICommandSender sender, String translationKey, Object... arguments) {
      sender.sendSystemMessage(new ChatComponentTranslation(translationKey, arguments));
   }

   public static void feedbackAll(ICommandSender sender, ICommand command, String translationKey, Object... arguments) {
      notifyOperators(sender, command, 0, translationKey, arguments);
   }

   public static void feedbackAll(ICommandSender sender, ICommand command, Consumer<ChatStyle> style, String translationKey, Object... arguments) {
      notifyOperators(sender, command, 1, translationKey, arguments);
      sender.sendSystemMessage(style(new ChatComponentTranslation(translationKey, arguments), style));
   }

   public static void handleException(ICommandSender sender, Exception e) {
      sender.sendSystemMessage(style(e.getMessage(), EnumChatFormatting.RED));
   }
}
