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
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;

public class CommandSuit extends CommandSH {
   public CommandSuit() {
      super("suit", 2);
   }

   public void func_71515_b(ICommandSender sender, String[] args) {
      if (args.length >= 1 && args.length <= 2) {
         EntityPlayerMP player = args.length >= 2 ? func_82359_c(sender, args[1]) : func_71521_c(sender);
         NBTTagCompound compound = new NBTTagCompound();
         String tagString = "{}";
         if (args[0].startsWith("{")) {
            tagString = func_147178_a(sender, new String[]{args[0]}, 0).func_150260_c();

            try {
               NBTBase nbtbase = JsonToNBT.func_150315_a(tagString);
               if (!(nbtbase instanceof NBTTagCompound)) {
                  func_152373_a(sender, this, "commands.suit.tagError", new Object[]{"Not a valid tag"});
                  return;
               }

               compound = (NBTTagCompound)nbtbase;
               if (!compound.func_74764_b("Id") && !compound.func_150297_b("Random", 10)) {
                  func_152373_a(sender, this, "commands.suit.tagError", new Object[]{"Missing required tag 'Id'"});
                  return;
               }
            } catch (NBTException nbtexception) {
               func_152373_a(sender, this, "commands.suit.tagError", new Object[]{nbtexception.getMessage()});
               return;
            }
         } else {
            compound.func_74778_a("Id", args[0]);
         }

         String s = compound.func_74779_i("Id");
         Random rand = new Random();
         boolean iterate = false;
         if (compound.func_74764_b("Seed")) {
            rand.setSeed(compound.func_74763_f("Seed"));
         }

         if (compound.func_150297_b("Iterate", 99)) {
            iterate = compound.func_74767_n("Iterate");
         }

         if (compound.func_150297_b("Id", 9)) {
            NBTTagList list = compound.func_150295_c("Id", 10);
            Map<String, Integer> map = new HashMap<>();

            for (int i = 0; i < list.func_74745_c(); i++) {
               NBTTagCompound tag = list.func_150305_b(i);
               if (tag.func_74764_b("Id")) {
                  map.put(tag.func_74779_i("Id"), Math.max(tag.func_74762_e("Weight"), 1));
               }
            }

            if (!map.isEmpty()) {
               s = FiskMath.getWeighted(rand, map);
            }
         }

         if (compound.func_150297_b("Random", 10)) {
            NBTTagCompound randTag = compound.func_74775_l("Random");
            Iterator<Hero> iter = Hero.REGISTRY.getValues().stream().filter(HeroSelector.selector(randTag).and(t -> !t.isHidden())).iterator();
            if (!iter.hasNext()) {
               throw new NumberInvalidException("commands.suit.notFound.criteria", new Object[]{tagString});
            }

            if (randTag.func_150297_b("TierBias", 99)) {
               Map<Hero, Float> map = new HashMap<>();
               float bias = randTag.func_74760_g("TierBias");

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

         NBTTagCompound tag = compound.func_74775_l("NBT");
         boolean equip = compound.func_74767_n("Equip");
         boolean force = compound.func_74767_n("Force");
         float durability = 1.0F;
         if (compound.func_74764_b("Durability")) {
            durability = MathHelper.func_76131_a(compound.func_74760_g("Durability"), 0.0F, 1.0F);
         }

         for (int i = 0; i < 4; i++) {
            ItemStack stack = iter.createArmor(i);
            if (stack != null) {
               if (durability < 1.0F) {
                  stack.func_77964_b(Math.round((1.0F - durability) * stack.func_77958_k()));
               }

               stack.func_77982_d(SaveHelper.merge(stack.func_77978_p(), tag));
            }

            if (equip && (stack != null || force)) {
               int slot = 4 - i;
               if (player.func_71124_b(slot) == null || force) {
                  player.func_70062_b(slot, stack);
                  continue;
               }
            }

            if (stack != null) {
               EntityItem entityitem = player.func_71019_a(stack, false);
               if (entityitem != null) {
                  entityitem.field_145804_b = 0;
                  entityitem.func_145797_a(player.func_70005_c_());
               }
            }
         }

         byte equipment = compound.func_74771_c("Equipment");
         if (equipment == -1) {
            equipment = 127;
         }

         if (equipment > 0) {
            List<ItemStack> stacks = iter.hero.getEquipmentStacks();
            WeaponList weapons = iter.hero.getWeaponStacks();
            int slot = 0;

            for (int index = 0; slot < stacks.size() && index < equipment; index++) {
               ItemStack stack = stacks.get(slot);
               if (weapons.stream().anyMatch(t -> ItemStack.func_77989_b(t, stack))) {
                  index--;
               } else if (index != 0 || player.func_71124_b(0) != null && !force) {
                  EntityItem entityitem = player.func_71019_a(stack.func_77946_l(), false);
                  if (entityitem != null) {
                     entityitem.field_145804_b = 0;
                     entityitem.func_145797_a(player.func_70005_c_());
                  }
               } else {
                  player.func_70062_b(0, stack);
               }

               slot++;
            }
         }

         func_152373_a(sender, this, "commands.suit.success", new Object[]{SHFormatHelper.formatHero(iter), player.func_70005_c_()});
      } else {
         throw new WrongUsageException("commands.suit.usage", new Object[0]);
      }
   }

   public List func_71516_a(ICommandSender sender, String[] args) {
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
            return func_71530_a(args, this.getAllUsernames());
         default:
            return null;
      }

      for (String key : set) {
         if (func_71523_a(s, key) || func_71523_a("fiskheroes:" + s, key)) {
            list.add(key);
         }
      }

      return list;
   }

   public boolean func_82358_a(String[] args, int index) {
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
