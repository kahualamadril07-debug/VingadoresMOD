package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.Heroes;
import com.fiskmods.heroes.common.hero.WeaponList;
import com.fiskmods.heroes.common.predicate.HeroSelector;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.util.SaveHelper;
import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

// fiel: CommandSuit original (1.7.10) integral — /suit <heroi|{nbt}> [jogador]: monta o traje (Id ponderado, Random por critérios/TierBias, Iterate, Seed, NBT, Equip, Force, Durability, Equipment); spodermen bloqueado com a mensagem original
// NOTA (1.21.1): exceções 1.7 viram CommandSyntaxException (ERROR_TYPE como CommandHeroPacks) ou error() para tagError (func_152373_a); o join de args com seletores (func_147178_a) é substituído pelo argumento Brigadier único; o dono do drop (setOwner 1.7) é omitido; sugestões via Brigadier absorvem func_71516_a/func_82358_a; areItemStacksEqual vira isSameItemSameComponents.
public class CommandSuit extends CommandSH {
   private static final CommandExceptionType ERROR_TYPE = new CommandExceptionType() {
   };
   // fiel: slot = 4 - i (1.7) com i=0..3 = helmet..boots
   private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

   public CommandSuit() {
      super("suit", 2);
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("suit").requires(src -> src.hasPermission(2))
         .then(Commands.argument("suit", StringArgumentType.string())
            .suggests((ctx, builder) -> {
               String s = builder.getRemaining();
               Iterable<String> keys = HeroIteration.getKeys();
               if (s.startsWith("#")) {
                  keys = Hero.REGISTRY.getAliases().stream().map(t -> "#" + t).collect(Collectors.toSet());
               }

               for (String key : keys) {
                  if (key.startsWith(s) || key.startsWith("fiskheroes:" + s)) {
                     builder.suggest(key);
                  }
               }

               return builder.buildFuture();
            })
            .executes(ctx -> run(ctx, StringArgumentType.getString(ctx, "suit"), null))
            .then(Commands.argument("player", EntityArgument.player())
               .executes(ctx -> run(ctx, StringArgumentType.getString(ctx, "suit"), EntityArgument.getPlayer(ctx, "player"))))));
   }

   private static int run(CommandContext<CommandSourceStack> ctx, String arg, ServerPlayer target) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      ServerPlayer player = target != null ? target : sender.getPlayer();
      if (player == null) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.suit.usage"));
      }

      CompoundTag compound = new CompoundTag();
      String tagString = "{}";
      if (arg.startsWith("{")) {
         tagString = arg;

         try {
            compound = TagParser.parseTag(tagString);
         } catch (Exception e) {
            error(sender, "commands.suit.tagError", String.valueOf(e.getMessage()));
            return 0;
         }

         if (!compound.contains("Id") && !compound.contains("Random", 10)) {
            error(sender, "commands.suit.tagError", "Missing required tag 'Id'");
            return 0;
         }
      } else {
         compound.putString("Id", arg);
      }

      String s = compound.getString("Id");
      Random rand = new Random();
      boolean iterate = false;
      if (compound.contains("Seed")) {
         rand.setSeed(compound.getLong("Seed"));
      }

      if (compound.contains("Iterate", 99)) {
         iterate = compound.getBoolean("Iterate");
      }

      if (compound.contains("Id", 9)) {
         ListTag list = compound.getList("Id", 10);
         Map<String, Integer> map = new HashMap<>();

         for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            if (tag.contains("Id")) {
               map.put(tag.getString("Id"), Math.max(tag.getInt("Weight"), 1));
            }
         }

         if (!map.isEmpty()) {
            s = FiskMath.getWeighted(rand, map);
         }
      }

      if (compound.contains("Random", 10)) {
         CompoundTag randTag = compound.getCompound("Random");
         List<Hero> list = Hero.REGISTRY.getValues().stream().filter(HeroSelector.selector(randTag).and(t -> !t.isHidden())).collect(Collectors.toList());
         if (list.isEmpty()) {
            throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.suit.notFound.criteria", tagString));
         }

         if (randTag.contains("TierBias", 99)) {
            Map<Hero, Float> map = new HashMap<>();
            float bias = randTag.getFloat("TierBias");

            for (Hero hero : list) {
               map.put(hero, 1.0F + (10 - hero.getTier().tier) * bias);
            }

            s = Hero.getNameForHero(FiskMath.getWeighted(rand, map));
         } else {
            s = Hero.getNameForHero(list.get(rand.nextInt(list.size())));
         }
      }

      HeroIteration iter = getHeroByText(s);
      if (iter.hero == Heroes.spodermen) {
         throw new CommandSyntaxException(
            ERROR_TYPE,
            Component.literal(
               "Nice try mate, but you're gonna have to try a bit harder than that if you want to get the " + iter.hero.getLocalizedName() + " suit. :P"
            )
         );
      }

      Collection<HeroIteration> c = iter.hero.getIterations();
      if (iterate && !c.isEmpty()) {
         iter = Iterables.get(c, rand.nextInt(c.size()));
      }

      CompoundTag tag = compound.getCompound("NBT");
      boolean equip = compound.getBoolean("Equip");
      boolean force = compound.getBoolean("Force");
      float durability = 1.0F;
      if (compound.contains("Durability")) {
         durability = Mth.clamp(compound.getFloat("Durability"), 0.0F, 1.0F);
      }

      for (int i = 0; i < 4; i++) {
         ItemStack stack = iter.createArmor(i);
         boolean present = stack != null && !stack.isEmpty();
         if (present) {
            if (durability < 1.0F) {
               stack.setDamageValue(Math.round((1.0F - durability) * stack.getMaxDamage()));
            }

            CompoundTag existing = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(SaveHelper.merge(existing, tag)));
         }

         EquipmentSlot slot = ARMOR_SLOTS[i];
         if (equip && (present || force)) {
            if (player.getItemBySlot(slot).isEmpty() || force) {
               player.setItemSlot(slot, present ? stack : ItemStack.EMPTY);
               continue;
            }
         }

         if (present) {
            ItemEntity entityitem = player.drop(stack, false);
            if (entityitem != null) {
               entityitem.setPickUpDelay(0);
            }
         }
      }

      byte equipment = compound.getByte("Equipment");
      if (equipment == -1) {
         equipment = 127;
      }

      if (equipment > 0) {
         List<ItemStack> stacks = iter.hero.getEquipmentStacks();
         WeaponList weapons = iter.hero.getWeaponStacks();
         int slot = 0;

         for (int index = 0; slot < stacks.size() && index < equipment; index++) {
            ItemStack stack = stacks.get(slot);
            boolean isWeapon = false;

            for (ItemStack weapon : weapons) {
               if (ItemStack.isSameItemSameComponents(weapon, stack)) {
                  isWeapon = true;
                  break;
               }
            }

            if (isWeapon) {
               index--;
            } else if (index != 0 || !player.getMainHandItem().isEmpty() && !force) {
               ItemEntity entityitem = player.drop(stack.copy(), false);
               if (entityitem != null) {
                  entityitem.setPickUpDelay(0);
               }
            } else {
               player.setItemSlot(EquipmentSlot.MAINHAND, stack);
            }

            slot++;
         }
      }

      feedbackAll(sender, "commands.suit.success", SHFormatHelper.formatHero(iter), player.getName().getString());
      return 1;
   }

   public static HeroIteration getHeroByText(String key) throws CommandSyntaxException {
      HeroIteration iter = HeroIteration.get(key);
      if (iter != null) {
         return iter;
      }

      throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.suit.notFound", key));
   }
}
