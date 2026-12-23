package com.fiskmods.heroes.common.command;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.fiskmods.heroes.common.command.CommandBase;
import net.minecraft.commands.CommandException;
import net.minecraft.commands.ICommand;
import com.fiskmods.heroes.common.compat.ICommandSender;
import net.minecraft.server.MinecraftServer;
import com.fiskmods.heroes.common.compat.TextComponent;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.Style;
import com.fiskmods.heroes.common.compat.ChatFormatting;
import com.fiskmods.heroes.common.compat.Component;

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

   public void feedbackAll(ICommandSender sender, Consumer<Style> style, String translationKey, Object... arguments) {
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

   public static Component style(Component c, Consumer<Style> style) {
      style.accept(c.getChatStyle());
      return c;
   }

   public static Component style(String text, Consumer<Style> style) {
      return style(new TextComponent(text), style);
   }

   public static Component style(String text, ChatFormatting color) {
      return style(new TextComponent(text), t -> t.setColor(color));
   }

   public static void error(ICommandSender sender, Component c) {
      sender.addChatMessage(style(c, t -> t.setColor(ChatFormatting.RED)));
   }

   public static void error(ICommandSender sender, String translationKey, Object... arguments) {
      error(sender, new ChatComponentTranslation(translationKey, arguments));
   }

   public static void feedback(ICommandSender sender, String translationKey, Object... arguments) {
      sender.addChatMessage(new ChatComponentTranslation(translationKey, arguments));
   }

   public static void feedbackAll(ICommandSender sender, ICommand command, String translationKey, Object... arguments) {
      notifyOperators(sender, command, 0, translationKey, arguments);
   }

   public static void feedbackAll(ICommandSender sender, ICommand command, Consumer<Style> style, String translationKey, Object... arguments) {
      notifyOperators(sender, command, 1, translationKey, arguments);
      sender.addChatMessage(style(new ChatComponentTranslation(translationKey, arguments), style));
   }

   public static void handleException(ICommandSender sender, Exception e) {
      sender.addChatMessage(style(e.getMessage(), ChatFormatting.RED));
   }
}
