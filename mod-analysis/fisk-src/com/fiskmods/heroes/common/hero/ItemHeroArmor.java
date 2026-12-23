package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.texture.HeroTextureMap;
import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.attribute.AttributeWrapper;
import com.fiskmods.heroes.common.entity.attribute.IAttributeEntry;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.hero.augment.AugmentContainer;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.item.ITachyonCharged;
import com.fiskmods.heroes.common.item.ItemTachyonDevice;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.PackReference;
import com.fiskmods.heroes.util.SHHelper;
import com.google.common.collect.Lists;
import com.google.common.collect.UnmodifiableIterator;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.resources.I18n;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.util.StringUtils;
import net.minecraft.world.World;
import net.minecraftforge.common.ISpecialArmor;
import net.minecraftforge.common.ISpecialArmor.ArmorProperties;

public class ItemHeroArmor extends ItemArmor implements ISpecialArmor, ITachyonCharged, IItemListEntry {
   public static final Map<String, Integer> CREATIVE_TAB_ALT = new HashMap<>();
   public static final String TAG_HERO = "HeroType";
   public static final String TAG_ID_TEMP = "Temp";
   public static final String TAG_UPGRADES = "Upgrades";
   public static final String TAG_WEAPONS = "Equipment";
   public static final String TAG_SURVIVAL = "NeedsUnlock";
   @SideOnly(Side.CLIENT)
   private Map<String, IIcon> icons;
   BackupMap<String, String> registry = new BackupMap<>();

   public ItemHeroArmor(int armorPiece) {
      super(ModItems.MATERIAL_SUPERHERO, 4, armorPiece);
      this.func_77656_e(1024);
      this.func_77627_a(true);
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      return this.canPlayerWear(player, stack) ? super.func_77659_a(stack, world, player) : stack;
   }

   public boolean isValidArmor(ItemStack stack, int armorType, Entity entity) {
      if (super.isValidArmor(stack, armorType, entity)) {
         return entity instanceof EntityPlayer && !DisplayEntity.isInanimate(entity) ? this.canPlayerWear((EntityPlayer)entity, stack) : true;
      } else {
         return false;
      }
   }

   public boolean canPlayerWear(EntityPlayer player, ItemStack stack) {
      if (!isSurvival(stack)) {
         return true;
      }

      HeroIteration iter = get(stack);
      return iter == null || FabricatorData.get(player).isUnlocked(iter.hero);
   }

   public String getArmorType(ItemStack stack) {
      HeroIteration iter = get(stack);
      if (iter != null) {
         String s = iter.getArmorOverride(this.field_77881_a);
         return !StringUtils.func_151246_b(s) ? s : this.registry.getOrDefault(Hero.getNameForHero(iter.hero), "Unknown");
      } else {
         return "Unknown";
      }
   }

   @Override
   public int getTachyonMaxCharge(ItemStack stack) {
      return 200;
   }

   @Override
   public boolean isTachyonBattery(ItemStack stack) {
      return false;
   }

   @Override
   public boolean renderTachyonBar(ItemStack stack) {
      return ItemTachyonDevice.getCharge(stack) > 0;
   }

   public String func_77653_i(ItemStack stack) {
      HeroIteration iter = get(stack);
      if (iter == null) {
         return super.func_77653_i(stack);
      }

      String name = iter.hero.getLocalizedName();
      String key = "item.superhero_armor.name";
      int i;
      if (stack != null && (i = name.indexOf("/")) != -1) {
         name = name.substring(0, i);
      }

      List<String> args = Lists.newArrayList(new String[]{name, StatCollector.func_74838_a(this.getArmorType(stack))});
      if (iter.hero.getVersion() != null) {
         key = key + ".version";
         args.add(StatCollector.func_74838_a(iter.hero.getVersion()));
      }

      if (name.toLowerCase(Locale.ROOT).endsWith("s")) {
         key = key + ".alt";
      }

      return StatCollector.func_74837_a(key, args.toArray()).trim();
   }

   public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
      return !EnchantmentHelper.func_82781_a(book).keySet().stream().anyMatch(t -> Enchantment.field_77331_b[(Integer)t] != Enchantment.field_77347_r);
   }

   public boolean func_82789_a(ItemStack stack1, ItemStack stack2) {
      return stack2.func_77973_b() == ModItems.tutridiumGem || super.func_82789_a(stack1, stack2);
   }

   public ArmorProperties getProperties(EntityLivingBase player, ItemStack armor, DamageSource source, double damage, int slot) {
      return new ArmorProperties(0, 0.01F, armor.func_77958_k() + 1 - armor.func_77960_j());
   }

   public int getArmorDisplay(EntityPlayer player, ItemStack armor, int slot) {
      return 0;
   }

   public void damageArmor(EntityLivingBase entity, ItemStack stack, DamageSource source, int damage, int slot) {
      if (!entity.field_70170_p.field_72995_K && SHHelper.canArmorBlock(entity, source)) {
         HeroIteration iter = get(stack, entity);
         AttributeWrapper wrapper;
         if (iter != null
            && ((wrapper = SHAttributes.getAttribute(entity, iter.hero, ArmorAttribute.DAMAGE_REDUCTION)) == null || wrapper.getValue(1.0F) <= 1.0F)) {
            return;
         }

         stack.func_77972_a((int)Math.max(damage / 4.0F, 1.0F), entity);
      }
   }

   public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
      HeroIteration iter = get(stack);
      if (iter != null) {
         ResourceLocation location = HeroRenderer.get(iter, entity).getTexture(stack, entity, slot);
         if (location != null) {
            return location.toString();
         }
      }

      return null;
   }

   @SideOnly(Side.CLIENT)
   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
      HeroIteration iter = get(stack);
      if (iter != null) {
         PackReference pack = HeroPackLoader.INSTANCE.getPack(iter.getRegistryName().func_110624_b());
         String s = iter.hero.getLocalizedName();
         int i = s.indexOf("/");
         if (i != -1) {
            String name = s.substring(i + 1);
            list.add(EnumChatFormatting.WHITE + name);
         }

         if (iter.hasName()) {
            list.add((iter.isVanity() ? EnumChatFormatting.YELLOW : EnumChatFormatting.DARK_AQUA) + iter.getLocalizedIterName());
         }

         if (pack != null && pack.watermark != null) {
            list.add(pack.watermark);
         }

         list.add(I18n.func_135052_a("tooltip.suit.tier", new Object[]{iter.hero.getTier().tier}));
         boolean isCore = iter.hero.getCorePieceOfSet() == this.field_77881_a;
         if (this.renderTachyonBar(stack)) {
            list.add(ItemTachyonDevice.getChargeForDisplay(stack));
         }

         if (isSurvival(stack) && !FabricatorData.get(player).isUnlocked(iter.hero)) {
            list.add(EnumChatFormatting.RED + I18n.func_135052_a("tooltip.suit.locked", new Object[0]));
            if (advanced) {
               list.add(EnumChatFormatting.DARK_GRAY + iter.getName());
            }

            if (stack.func_77948_v()) {
               list.add("");
            }
         } else if (isCore) {
            ItemStack[] weapons = getWeapons(stack);
            if (weapons != null) {
               list.add(I18n.func_135052_a("tooltip.suit.equipment", new Object[0]));

               for (ItemStack weapon : weapons) {
                  if (weapon != null) {
                     list.add(EnumChatFormatting.DARK_GREEN + StringUtils.func_76338_a(weapon.func_82833_r()));
                  }
               }
            }

            if (GuiScreen.func_146272_n()) {
               if (weapons != null) {
                  list.add("");
               }

               list.add(I18n.func_135052_a("tooltip.suit.fullSet", new Object[0]));
               if (advanced) {
                  list.add(EnumChatFormatting.DARK_GRAY + iter.getName());
               }

               Set<Power> powers = iter.hero.getPowers();
               if (!powers.isEmpty()) {
                  list.add("");
               }

               powers.stream().sorted().forEach(t -> list.add(EnumChatFormatting.GREEN + t.getLocalizedName()));
               boolean flag1 = true;
               AugmentContainer upgrades = getUpgrades(stack);
               AugmentSet set = iter.hero.getAugmentSet();
               isCore = upgrades.hashCode() > 0;

               for (IAttributeEntry a : iter.hero.getAttributeProfile(stack)) {
                  double d = a.value();
                  double d0 = d;
                  if (d != 0.0) {
                     EnumChatFormatting c = EnumChatFormatting.BLUE;
                     int op = a.operator();
                     i = op != 1 && op != 2 ? 1 : 100;
                     d *= i;
                     if (d < 0.0) {
                        d *= -1.0;
                        c = EnumChatFormatting.RED;
                     }

                     if (flag1) {
                        list.add("");
                        flag1 = false;
                        if (isCore) {
                           if (isCore = GuiScreen.func_146271_m()) {
                              list.add(
                                 EnumChatFormatting.GOLD
                                    + EnumChatFormatting.ITALIC.toString()
                                    + I18n.func_135052_a("tooltip.suit.augmented" + (set != null && set.isMaxed(upgrades) ? ".max" : ""), new Object[0])
                              );
                           } else {
                              list.add(
                                 EnumChatFormatting.DARK_GRAY
                                    + EnumChatFormatting.ITALIC.toString()
                                    + I18n.func_135052_a("tooltip.suit.augmentInfo", new Object[0])
                              );
                           }
                        }
                     }

                     String var25 = I18n.func_135052_a("attribute.name." + a.getAttribute().func_111108_a(), new Object[0]);
                     if (isCore) {
                        double d1 = a.diff() * i;
                        d -= d1 * Math.signum(d0);
                        if (d < 0.0) {
                           c = EnumChatFormatting.RED;
                        }

                        var25 = EnumChatFormatting.DARK_GRAY
                           + String.format(
                              "(%s) %s",
                              EnumChatFormatting.GOLD
                                 + I18n.func_135052_a("attribute.modifier.plus." + op, new Object[]{ItemStack.field_111284_a.format(d1), ""}).trim()
                                 + EnumChatFormatting.DARK_GRAY,
                              c + var25
                           );
                     }

                     if (isCore && d < 0.0) {
                        list.add(c + I18n.func_135052_a("attribute.modifier.take." + op, new Object[]{ItemStack.field_111284_a.format(-d), var25}));
                     } else {
                        list.add(
                           c
                              + I18n.func_135052_a(
                                 "attribute.modifier." + (d0 < 0.0 ? "take." : "plus.") + op, new Object[]{ItemStack.field_111284_a.format(d), var25}
                              )
                        );
                     }
                  }
               }

               if (stack.func_77948_v()) {
                  list.add("");
               }
            } else {
               if (advanced) {
                  list.add(EnumChatFormatting.DARK_GRAY + iter.getName());
               }

               list.add(EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC.toString() + I18n.func_135052_a("tooltip.suit.statInfo", new Object[0]));
            }
         } else if (advanced) {
            list.add(EnumChatFormatting.DARK_GRAY + iter.getName());
         }
      } else if (advanced) {
         list.add(EnumChatFormatting.DARK_GRAY + (stack.func_77942_o() ? stack.func_77978_p().func_74779_i("HeroType") : null));
      }
   }

   public void func_150895_a(Item item, CreativeTabs tab, List list) {
      for (String s : this.registry.keySet()) {
         Hero hero = Hero.getHeroFromName(s);
         if (hero != null && !hero.isHidden()) {
            if (tab != null) {
               int id = CREATIVE_TAB_ALT.getOrDefault(s, -1);
               ItemStack stack = create(item, hero.getIteration(id), true);
               if (stack != null) {
                  list.add(stack);
               }
            } else {
               UnmodifiableIterator id = hero.getIterations().iterator();

               while (id.hasNext()) {
                  HeroIteration iter = (HeroIteration)id.next();
                  ItemStack stack = create(item, iter, true);
                  if (stack != null) {
                     list.add(stack);
                  }
               }
            }
         }
      }
   }

   @Override
   public void getListItems(Item item, CreativeTabs tab, List list) {
      this.func_150895_a(item, tab, list);
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return get(stack).hero.getUnlocalizedName();
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, int slot) {
      HeroRenderer renderer = HeroRenderer.get(get(stack), entity);
      ModelBipedMultiLayer model = renderer.model;
      model.armorSlot = slot;
      model.renderer = renderer;
      renderer.setupRenderLayers(model, slot);
      if (entity != null) {
         ItemStack heldItem = entity.func_70694_bm();
         model.field_78117_n = entity.func_70093_af();
         model.field_78093_q = entity.func_70115_ae();
         model.field_78091_s = entity.func_70631_g_();
         model.field_78120_m = heldItem != null ? 1 : 0;
         model.field_78119_l = IDualItem.test(heldItem) ? 1 : 0;
         if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)entity;
            boolean usingItem = heldItem != null && player.func_71057_bx() > 0;
            model.field_78118_o = usingItem && heldItem.func_77975_n() == EnumAction.bow;
            model.field_78120_m = usingItem && heldItem.func_77975_n() == EnumAction.block ? 3 : model.field_78120_m;
            model.field_78119_l = usingItem && IDualItem.test(heldItem) && heldItem.func_77975_n() == EnumAction.block ? 3 : model.field_78119_l;
            if (FiskHeroes.isBattlegearLoaded) {
               ItemStack offhand = ((InventoryPlayerBattle)player.field_71071_by).getCurrentOffhandWeapon();
               if (offhand != null) {
                  model.field_78119_l = 1;
                  if (player.func_71052_bv() > 0 && player.func_71011_bu() == offhand) {
                     EnumAction action = offhand.func_77975_n();
                     if (action == EnumAction.block) {
                        model.field_78119_l = 3;
                     } else if (action == EnumAction.bow) {
                        model.field_78118_o = true;
                     }

                     heldItem = player.field_71071_by.func_70448_g();
                     model.field_78120_m = heldItem != null ? 1 : 0;
                  } else if (((IBattlePlayer)player).isBlockingWithShield()) {
                     model.field_78119_l = 3;
                  }
               }
            }
         } else {
            model.field_78118_o = false;
         }
      }

      return model;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77650_f(ItemStack stack) {
      HeroIteration iter = get(stack);
      return iter != null ? this.icons.get(iter.getName()) : super.func_77650_f(stack);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(ItemStack stack, int pass) {
      return this.func_77650_f(stack);
   }

   @SideOnly(Side.CLIENT)
   public int func_94901_k() {
      return HeroTextureMap.ID;
   }

   @SideOnly(Side.CLIENT)
   public void func_94581_a(IIconRegister iconRegister) {
      this.icons = new HashMap<>();
      this.field_77791_bV = iconRegister.func_94245_a(this.func_111208_A());

      for (Entry<String, String> e : this.registry.entrySet()) {
         Hero hero = Hero.getHeroFromName(e.getKey());
         if (hero != null) {
            UnmodifiableIterator var5 = hero.getIterations().iterator();

            while (var5.hasNext()) {
               HeroIteration iter = (HeroIteration)var5.next();
               HeroRenderer renderer = HeroRenderer.get(iter, null);
               String s = renderer.getItemIcons()[this.field_77881_a];
               if (s != null) {
                  ResourceLocation name = iter.getRegistryName();
                  this.icons.put(iter.getName(), iconRegister.func_94245_a(name.func_110624_b() + ":" + String.format(s, name.func_110623_a())));
               }
            }
         }
      }
   }

   public boolean register(Hero hero, String armorType) {
      return this.registry.put(Hero.getNameForHero(hero), armorType) == null;
   }

   public static ItemStack create(Item item, HeroIteration iter, boolean creative) {
      if (!(item instanceof ItemHeroArmor)) {
         return null;
      } else {
         return !iter.hero.hasPieceOfSet(((ItemHeroArmor)item).field_77881_a) ? null : set(new ItemStack(item), iter, creative);
      }
   }

   public static ItemStack create(Item item, Hero hero, boolean creative) {
      return create(item, hero.getDefault(), creative);
   }

   public static HeroIteration get(ItemStack stack) {
      return !stack.func_77942_o() ? null : HeroPackLoader.loaded().get(() -> {
         if (stack.func_77978_p().func_150297_b("Temp", 99)) {
            String s = HeroIteration.getName(stack.func_77978_p().func_74762_e("Temp"));
            stack.func_77978_p().func_82580_o("Temp");
            if (!StringUtils.func_151246_b(s)) {
               stack.func_77978_p().func_74778_a("HeroType", s);
               return HeroIteration.lookup(s);
            }
         } else if (stack.func_77978_p().func_150297_b("HeroType", 8)) {
            return HeroIteration.lookup(stack.func_77978_p().func_74779_i("HeroType"));
         }

         return null;
      }).orElse(null);
   }

   public static HeroIteration get(ItemStack stack, Entity entity) {
      HeroIteration iter = get(stack);
      if (entity.field_70170_p.field_72995_K && DisplayEntity.isInanimate(entity)) {
         return iter;
      } else if (iter != null && isSurvival(stack) && entity instanceof EntityPlayer) {
         return FabricatorData.get((EntityPlayer)entity).isUnlocked(iter.hero) ? iter : null;
      } else {
         return iter;
      }
   }

   public static ItemStack set(ItemStack stack, HeroIteration iter, boolean creative) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      if (creative) {
         stack.func_77978_p().func_74768_a("Temp", HeroIteration.indexOf(iter.getName()));
      } else {
         stack.func_77978_p().func_74778_a("HeroType", iter.getName());
      }

      return stack;
   }

   public static AugmentContainer getUpgrades(ItemStack stack) {
      return stack != null && stack.func_77942_o() && stack.func_77978_p().func_150297_b("Upgrades", 3)
         ? new AugmentContainer(stack.func_77978_p().func_74762_e("Upgrades"))
         : AugmentContainer.EMPTY;
   }

   public static ItemStack setUpgrades(ItemStack stack, AugmentContainer upgrades) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      stack.func_77978_p().func_74768_a("Upgrades", upgrades.hashCode());
      return stack;
   }

   public static ItemStack[] getWeapons(ItemStack stack) {
      HeroIteration iter;
      if (stack != null && (iter = get(stack)) != null) {
         if (stack.func_77942_o()) {
            if (stack.func_77978_p().func_150297_b("Equipment", 10)) {
               ItemStack[] weapons = new ItemStack[iter.hero.getWeaponStacks().size()];
               weapons[0] = ItemStack.func_77949_a(stack.func_77978_p().func_74775_l("Equipment"));
               return weapons;
            }

            if (stack.func_77978_p().func_150297_b("Equipment", 9)) {
               NBTTagList list = stack.func_77978_p().func_150295_c("Equipment", 10);
               ItemStack[] weapons = new ItemStack[iter.hero.getWeaponStacks().size()];

               for (int i = 0; i < list.func_74745_c(); i++) {
                  NBTTagCompound tag = list.func_150305_b(i);
                  int index = tag.func_74771_c("Index") & 255;
                  if (index >= 0 && index < weapons.length) {
                     weapons[index] = ItemStack.func_77949_a(tag.func_74775_l("Item"));
                  }
               }

               return weapons;
            }
         }

         if (!iter.hero.getWeaponStacks().isEmpty()) {
            return iter.hero.getWeaponStacks().entries().map(t -> t.included ? t.value : null).toArray(ItemStack[]::new);
         }
      }

      return null;
   }

   public static ItemStack setWeapons(ItemStack stack, ItemStack[] weapons) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      NBTTagList list = new NBTTagList();
      if (weapons != null) {
         for (int i = 0; i < weapons.length; i++) {
            if (weapons[i] != null) {
               NBTTagCompound tag = new NBTTagCompound();
               tag.func_74774_a("Index", (byte)i);
               tag.func_74782_a("Item", weapons[i].func_77955_b(new NBTTagCompound()));
               list.func_74742_a(tag);
            }
         }
      }

      stack.func_77978_p().func_74782_a("Equipment", list);
      return stack;
   }

   public static boolean isSurvival(ItemStack stack) {
      return stack.func_77942_o() && stack.func_77978_p().func_74767_n("NeedsUnlock");
   }

   public static ItemStack setSurvival(ItemStack stack, boolean survival) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      stack.func_77978_p().func_74757_a("NeedsUnlock", survival);
      return stack;
   }
}
