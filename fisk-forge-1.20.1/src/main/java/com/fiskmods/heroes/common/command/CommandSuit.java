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
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import com.fiskmods.heroes.common.command.CommandException;
import com.fiskmods.heroes.common.compat.ICommandSender;
import com.fiskmods.heroes.common.command.NumberInvalidException;
import com.fiskmods.heroes.common.command.WrongUsageException;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.TagParser;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;

public class CommandSuit extends CommandSH {
   public CommandSuit() {
      super("suit", 2);
   }

   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length >= 1 && args.length <= 2) {
         ServerPlayer player = args.length >= 2 ? getPlayer(sender, args[1]) : getCommandSenderAsPlayer(sender);
         CompoundTag compound = new CompoundTag();
         String tagString = "{}";
         if (args[0].startsWith("{")) {
            tagString = getChatComponentFromNthArg(sender, new String[]{args[0]}, 0).getUnformattedText();

            try {
               Tag nbtbase = JsonToNBT.func_150315_a(tagString);
               if (!(nbtbase instanceof CompoundTag)) {
                  notifyOperators(sender, this, "commands.suit.tagError", new Object[]{"Not a valid tag"});
                  return;
               }

               compound = (CompoundTag)nbtbase;
               if (!compound.hasKey("Id") && !compound.hasKey("Random", 10)) {
                  notifyOperators(sender, this, "commands.suit.tagError", new Object[]{"Missing required tag 'Id'"});
                  return;
               }
            } catch (NBTException nbtexception) {
               notifyOperators(sender, this, "commands.suit.tagError", new Object[]{nbtexception.getMessage()});
               return;
            }
         } else {
            compound.setString("Id", args[0]);
         }

         String s = compound.getString("Id");
         Random rand = new Random();
         boolean iterate = false;
         if (compound.hasKey("Seed")) {
            rand.setSeed(compound.getLong("Seed"));
         }

         if (compound.hasKey("Iterate", 99)) {
            iterate = compound.getBoolean("Iterate");
         }

         if (compound.hasKey("Id", 9)) {
            ListTag list = compound.getTagList("Id", 10);
            Map<String, Integer> map = new HashMap<>();

            for (int i = 0; i < list.tagCount(); i++) {
               CompoundTag tag = list.getCompoundTagAt(i);
               if (tag.hasKey("Id")) {
                  map.put(tag.getString("Id"), Math.max(tag.getInteger("Weight"), 1));
               }
            }

            if (!map.isEmpty()) {
               s = FiskMath.getWeighted(rand, map);
            }
         }

         if (compound.hasKey("Random", 10)) {
            CompoundTag randTag = compound.getCompoundTag("Random");
            Iterator<Hero> iter = Hero.REGISTRY.getValues().stream().filter(HeroSelector.selector(randTag).and(t -> !t.isHidden())).iterator();
            if (!iter.hasNext()) {
               throw new NumberInvalidException("commands.suit.notFound.criteria", new Object[]{tagString});
            }

            if (randTag.hasKey("TierBias", 99)) {
               Map<Hero, Float> map = new HashMap<>();
               float bias = randTag.getFloat("TierBias");

               Hero hero;
               while (iter.hasNext() && (hero = iter.next()) != null) {
                  map.put(hero, 1.0F + (10 - hero.getTier().tier) * bias);
               }

               s = Hero.getNameForHero(FiskMath.getWeighted(rand, map));
            } else {
               List<Hero> list = Lists.newArrayList(iter);
               s = Hero.getNameForHero(list.get(rand.nextInt(list.size())));
            }
         }

         HeroIteration iter = getHeroByText(s);
         if (iter.hero == Heroes.spodermen) {
            throw new CommandException(
               "Nice try mate, but you're gonna have to try a bit harder than that if you want to get the %s suit. :P",
               new Object[]{iter.hero.getLocalizedName()}
            );
         }

         Collection<HeroIteration> c = iter.hero.getIterations();
         if (iterate && !c.isEmpty()) {
            iter = (HeroIteration)Iterables.get(c, rand.nextInt(c.size()));
         }

         CompoundTag tag = compound.getCompoundTag("NBT");
         boolean equip = compound.getBoolean("Equip");
         boolean force = compound.getBoolean("Force");
         float durability = 1.0F;
         if (compound.hasKey("Durability")) {
            durability = Mth.clamp_float(compound.getFloat("Durability"), 0.0F, 1.0F);
         }

         for (int i = 0; i < 4; i++) {
            ItemStack stack = iter.createArmor(i);
            if (stack != null) {
               if (durability < 1.0F) {
                  stack.setMetadata(Math.round((1.0F - durability) * stack.getMaxDurability()));
               }

               stack.setTagCompound(SaveHelper.merge(stack.getTagCompound(), tag));
            }

            if (equip && (stack != null || force)) {
               int slot = 4 - i;
               if (player.getEquipmentInSlot(slot) == null || force) {
                  player.setCurrentItemOrArmor(slot, stack);
                  continue;
               }
            }

            if (stack != null) {
               ItemEntity entityitem = player.dropPlayerItemWithRandomChoice(stack, false);
               if (entityitem != null) {
                  entityitem.delayBeforeCanPickup = 0;
                  entityitem.setOwner(player.getCommandSenderName());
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
               if (weapons.stream().anyMatch(t -> ItemStack.areItemStacksEqual(t, stack))) {
                  index--;
               } else if (index != 0 || player.getEquipmentInSlot(0) != null && !force) {
                  ItemEntity entityitem = player.dropPlayerItemWithRandomChoice(stack.copy(), false);
                  if (entityitem != null) {
                     entityitem.delayBeforeCanPickup = 0;
                     entityitem.setOwner(player.getCommandSenderName());
                  }
               } else {
                  player.setCurrentItemOrArmor(0, stack);
               }

               slot++;
            }
         }

         notifyOperators(sender, this, "commands.suit.success", new Object[]{SHFormatHelper.formatHero(iter), player.getCommandSenderName()});
      } else {
         throw new WrongUsageException("commands.suit.usage", new Object[0]);
      }
   }

   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      String s;
      List<String> list;
      Set<String> set;
      switch (args.length) {
         case 1:
            s = args[args.length - 1];
            list = new ArrayList<>();
            set = HeroIteration.getKeys();
            if (s.startsWith("#")) {
               set = Hero.REGISTRY.getAliases().stream().map(t -> "#" + t).collect(Collectors.toSet());
            }
            break;
         case 2:
            return getListOfStringsMatchingLastWord(args, this.getAllUsernames());
         default:
            return null;
      }

      for (String key : set) {
         if (doesStringStartWith(s, key) || doesStringStartWith("fiskheroes:" + s, key)) {
            list.add(key);
         }
      }

      return list;
   }

   public boolean isUsernameIndex(String[] args, int index) {
      return index == 1;
   }

   public static HeroIteration getHeroByText(String key) {
      HeroIteration iter = HeroIteration.get(key);
      if (iter != null) {
         return iter;
      } else {
         throw new NumberInvalidException("commands.suit.notFound", new Object[]{key});
      }
   }
}
