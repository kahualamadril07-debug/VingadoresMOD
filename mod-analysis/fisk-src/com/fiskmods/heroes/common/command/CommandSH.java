package com.fiskmods.heroes.common.command;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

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

   public String func_71517_b() {
      return this.commandName;
   }

   public int func_82362_a() {
      return this.permissionLevel;
   }

   public String func_71518_a(ICommandSender sender) {
      return this.usage;
   }

   protected String[] getAllUsernames() {
      return MinecraftServer.func_71276_C().func_71213_z();
   }

   public void feedbackAll(ICommandSender sender, String translationKey, Object... arguments) {
      feedbackAll(sender, this, translationKey, arguments);
   }

   public void feedbackAll(ICommandSender sender, Consumer<ChatStyle> style, String translationKey, Object... arguments) {
      feedbackAll(sender, this, style, translationKey, arguments);
   }

   public static List getDomainOptionalListOfStringsMatchingLastWord(String[] args, Collection<String> c) {
      String s = args[args.length - 1];
      return c.stream().sorted().filter(key -> func_71523_a(s, key) || func_71523_a("fiskheroes:" + s, key)).collect(Collectors.toList());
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
      style.accept(c.func_150256_b());
      return c;
   }

   public static IChatComponent style(String text, Consumer<ChatStyle> style) {
      return style(new ChatComponentText(text), style);
   }

   public static IChatComponent style(String text, EnumChatFormatting color) {
      return style(new ChatComponentText(text), t -> t.func_150238_a(color));
   }

   public static void error(ICommandSender sender, IChatComponent c) {
      sender.func_145747_a(style(c, t -> t.func_150238_a(EnumChatFormatting.RED)));
   }

   public static void error(ICommandSender sender, String translationKey, Object... arguments) {
      error(sender, new ChatComponentTranslation(translationKey, arguments));
   }

   public static void feedback(ICommandSender sender, String translationKey, Object... arguments) {
      sender.func_145747_a(new ChatComponentTranslation(translationKey, arguments));
   }

   public static void feedbackAll(ICommandSender sender, ICommand command, String translationKey, Object... arguments) {
      func_152374_a(sender, command, 0, translationKey, arguments);
   }

   public static void feedbackAll(ICommandSender sender, ICommand command, Consumer<ChatStyle> style, String translationKey, Object... arguments) {
      func_152374_a(sender, command, 1, translationKey, arguments);
      sender.func_145747_a(style(new ChatComponentTranslation(translationKey, arguments), style));
   }

   public static void handleException(ICommandSender sender, Exception e) {
      sender.func_145747_a(style(e.getMessage(), EnumChatFormatting.RED));
   }
}
