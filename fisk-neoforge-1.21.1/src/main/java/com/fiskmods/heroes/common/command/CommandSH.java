package com.fiskmods.heroes.common.command;

import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;

/**
 * Port fiel de CommandSH (1.7.10) para NeoForge 1.21.1 (CommandBase -> Brigadier).
 * Constantes de permissao e helpers fiéis originais preservados.
 */
public abstract class CommandSH {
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

   public int getPermissionLevel() {
      return this.permissionLevel;
   }

   public String getUsageKey() {
      return this.usage;
   }

   protected String[] getAllUsernames() {
      MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
      return server != null ? server.getPlayerNames() : new String[0];
   }

   public static List<String> getDomainOptionalListOfStringsMatchingLastWord(String remaining, Collection<String> c) {
      return c.stream().sorted().filter(key -> matches(remaining, key) || matches("fiskheroes:" + remaining, key)).collect(Collectors.toList());
   }

   private static boolean matches(String pattern, String key) {
      return key.toLowerCase().startsWith(pattern.toLowerCase());
   }

   public static <T> T getOrAll(String s, Function<String, T> func, String exception) {
      T t = null;
      if (!"*".equals(s) && (t = func.apply(s)) == null) {
         throw new IllegalArgumentException(exception);
      }
      return t;
   }

   // NOTA 1.21.1: Style imutavel — o Consumer original descartava o withColor; Function + setStyle aplica a cor (fiel ao setColor 1.7)
   public static MutableComponent style(MutableComponent c, Function<Style, Style> style) {
      c.setStyle(style.apply(c.getStyle()));
      return c;
   }

   public static MutableComponent style(String text, Function<Style, Style> style) {
      return style(Component.literal(text), style);
   }

   public static MutableComponent style(String text, ChatFormatting color) {
      return style(Component.literal(text), t -> t.withColor(color));
   }

   public static void error(CommandSourceStack sender, MutableComponent c) {
      sender.sendSystemMessage(style(c, t -> t.withColor(ChatFormatting.RED)));
   }

   public static void error(CommandSourceStack sender, String translationKey, Object... arguments) {
      error(sender, Component.translatable(translationKey, arguments));
   }

   public static void feedback(CommandSourceStack sender, String translationKey, Object... arguments) {
      sender.sendSystemMessage(Component.translatable(translationKey, arguments));
   }

   // fiel a func_152373_a (broadcast para todos os ops)
   public static void feedbackAll(CommandSourceStack sender, String translationKey, Object... arguments) {
      sender.sendSuccess(() -> Component.translatable(translationKey, arguments), true);
   }

   public static void feedbackAll(CommandSourceStack sender, Function<Style, Style> style, String translationKey, Object... arguments) {
      sender.sendSuccess(() -> Component.translatable(translationKey, arguments), true);
      sender.sendSystemMessage(style(Component.translatable(translationKey, arguments), style));
   }

   public static void handleException(CommandSourceStack sender, Exception e) {
      sender.sendSystemMessage(style(String.valueOf(e.getMessage()), ChatFormatting.RED));
   }

   protected static int ok(CommandContext<CommandSourceStack> ctx) {
      return 1;
   }
}
