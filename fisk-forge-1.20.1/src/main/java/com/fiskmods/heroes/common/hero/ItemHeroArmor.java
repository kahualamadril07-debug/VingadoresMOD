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
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.model.HumanoidModel;
import com.fiskmods.heroes.common.compat.IIconRegister;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.EnumAction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemArmor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.locale.Language;
import org.apache.commons.lang3.StringUtils;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ISpecialArmor;
import com.fiskmods.heroes.common.compat.ISpecialArmor.ArmorProperties;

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
      this.setMaxDurability(1024);
      this.setHasSubtypes(true);
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      return this.canPlayerWear(player, stack) ? super.onItemRightClick(stack, world, player) : stack;
   }

   public boolean isValidArmor(ItemStack stack, int armorType, Entity entity) {
      if (super.isValidArmor(stack, armorType, entity)) {
         return entity instanceof Player && !DisplayEntity.isInanimate(entity) ? this.canPlayerWear((Player)entity, stack) : true;
      } else {
         return false;
      }
   }

   public boolean canPlayerWear(Player player, ItemStack stack) {
      if (!isSurvival(stack)) {
         return true;
      }

      HeroIteration iter = get(stack);
      return iter == null || FabricatorData.get(player).isUnlocked(iter.hero);
   }

   public String getArmorType(ItemStack stack) {
      HeroIteration iter = get(stack);
      if (iter != null) {
         String s = iter.getArmorOverride(this.armorType);
         return !StringUtils.isNullOrEmpty(s) ? s : this.registry.getOrDefault(Hero.getNameForHero(iter.hero), "Unknown");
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

   public String getItemStackDisplayName(ItemStack stack) {
      HeroIteration iter = get(stack);
      if (iter == null) {
         return super.getItemStackDisplayName(stack);
      }

      String name = iter.hero.getLocalizedName();
      String key = "item.superhero_armor.name";
      int i;
      if (stack != null && (i = name.indexOf("/")) != -1) {
         name = name.substring(0, i);
      }

      List<String> args = Lists.newArrayList(new String[]{name, Language.translateToLocal(this.getArmorType(stack))});
      if (iter.hero.getVersion() != null) {
         key = key + ".version";
         args.add(Language.translateToLocal(iter.hero.getVersion()));
      }

      if (name.toLowerCase(Locale.ROOT).endsWith("s")) {
         key = key + ".alt";
      }

      return Language.translateToLocalFormatted(key, args.toArray()).trim();
   }

   public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
      return !EnchantmentHelper.getEnchantments(book).keySet().stream().anyMatch(t -> Enchantment.enchantmentsList[(Integer)t] != Enchantment.unbreaking);
   }

   public boolean getIsRepairable(ItemStack stack1, ItemStack stack2) {
      return stack2.getItem() == ModItems.tutridiumGem || super.getIsRepairable(stack1, stack2);
   }

   public ArmorProperties getProperties(LivingEntity player, ItemStack armor, DamageSource source, double damage, int slot) {
      return new ArmorProperties(0, 0.01F, armor.getMaxDurability() + 1 - armor.getMetadata());
   }

   public int getArmorDisplay(Player player, ItemStack armor, int slot) {
      return 0;
   }

   public void damageArmor(LivingEntity entity, ItemStack stack, DamageSource source, int damage, int slot) {
      if (!entity.worldObj.isRemote && SHHelper.canArmorBlock(entity, source)) {
         HeroIteration iter = get(stack, entity);
         AttributeWrapper wrapper;
         if (iter != null
            && ((wrapper = SHAttributes.getAttribute(entity, iter.hero, ArmorAttribute.DAMAGE_REDUCTION)) == null || wrapper.getValue(1.0F) <= 1.0F)) {
            return;
         }

         stack.damageItem((int)Math.max(damage / 4.0F, 1.0F), entity);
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
   public void addInformation(ItemStack stack, Player player, List list, boolean advanced) {
      HeroIteration iter = get(stack);
      if (iter != null) {
         PackReference pack = HeroPackLoader.INSTANCE.getPack(iter.getRegistryName().getResourceDomain());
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

         list.add(I18n.format("tooltip.suit.tier", new Object[]{iter.hero.getTier().tier}));
         boolean isCore = iter.hero.getCorePieceOfSet() == this.armorType;
         if (this.renderTachyonBar(stack)) {
            list.add(ItemTachyonDevice.getChargeForDisplay(stack));
         }

         if (isSurvival(stack) && !FabricatorData.get(player).isUnlocked(iter.hero)) {
            list.add(EnumChatFormatting.RED + I18n.format("tooltip.suit.locked", new Object[0]));
            if (advanced) {
               list.add(EnumChatFormatting.DARK_GRAY + iter.getName());
            }

            if (stack.isItemEnchanted()) {
               list.add("");
            }
         } else if (isCore) {
            ItemStack[] weapons = getWeapons(stack);
            if (weapons != null) {
               list.add(I18n.format("tooltip.suit.equipment", new Object[0]));

               for (ItemStack weapon : weapons) {
                  if (weapon != null) {
                     list.add(EnumChatFormatting.DARK_GREEN + StringUtils.stripControlCodes(weapon.getDisplayName()));
                  }
               }
            }

            if (GuiScreen.isShiftKeyDown()) {
               if (weapons != null) {
                  list.add("");
               }

               list.add(I18n.format("tooltip.suit.fullSet", new Object[0]));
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
                           if (isCore = GuiScreen.isCtrlKeyDown()) {
                              list.add(
                                 EnumChatFormatting.GOLD
                                    + EnumChatFormatting.ITALIC.toString()
                                    + I18n.format("tooltip.suit.augmented" + (set != null && set.isMaxed(upgrades) ? ".max" : ""), new Object[0])
                              );
                           } else {
                              list.add(
                                 EnumChatFormatting.DARK_GRAY
                                    + EnumChatFormatting.ITALIC.toString()
                                    + I18n.format("tooltip.suit.augmentInfo", new Object[0])
                              );
                           }
                        }
                     }

                     String var25 = I18n.format("attribute.name." + a.getAttribute().getAttributeUnlocalizedName(), new Object[0]);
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
                                 + I18n.format("attribute.modifier.plus." + op, new Object[]{ItemStack.field_111284_a.format(d1), ""}).trim()
                                 + EnumChatFormatting.DARK_GRAY,
                              c + var25
                           );
                     }

                     if (isCore && d < 0.0) {
                        list.add(c + I18n.format("attribute.modifier.take." + op, new Object[]{ItemStack.field_111284_a.format(-d), var25}));
                     } else {
                        list.add(
                           c
                              + I18n.format(
                                 "attribute.modifier." + (d0 < 0.0 ? "take." : "plus.") + op, new Object[]{ItemStack.field_111284_a.format(d), var25}
                              )
                        );
                     }
                  }
               }

               if (stack.isItemEnchanted()) {
                  list.add("");
               }
            } else {
               if (advanced) {
                  list.add(EnumChatFormatting.DARK_GRAY + iter.getName());
               }

               list.add(EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC.toString() + I18n.format("tooltip.suit.statInfo", new Object[0]));
            }
         } else if (advanced) {
            list.add(EnumChatFormatting.DARK_GRAY + iter.getName());
         }
      } else if (advanced) {
         list.add(EnumChatFormatting.DARK_GRAY + (stack.hasTagCompound() ? stack.getTagCompound().getString("HeroType") : null));
      }
   }

   public void getSubItems(Item item, CreativeModeTab tab, List list) {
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
   public void getListItems(Item item, CreativeModeTab tab, List list) {
      this.getSubItems(item, tab, list);
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return get(stack).hero.getUnlocalizedName();
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(LivingEntity entity, ItemStack stack, int slot) {
      HeroRenderer renderer = HeroRenderer.get(get(stack), entity);
      ModelBipedMultiLayer model = renderer.model;
      model.armorSlot = slot;
      model.renderer = renderer;
      renderer.setupRenderLayers(model, slot);
      if (entity != null) {
         ItemStack heldItem = entity.getHeldItem();
         model.isSneak = entity.isSneaking();
         model.isRiding = entity.isRiding();
         model.isChild = entity.isChild();
         model.heldItemRight = heldItem != null ? 1 : 0;
         model.heldItemLeft = IDualItem.test(heldItem) ? 1 : 0;
         if (entity instanceof Player) {
            Player player = (Player)entity;
            boolean usingItem = heldItem != null && player.getItemInUseDuration() > 0;
            model.aimedBow = usingItem && heldItem.getItemUseAction() == EnumAction.bow;
            model.heldItemRight = usingItem && heldItem.getItemUseAction() == EnumAction.block ? 3 : model.heldItemRight;
            model.heldItemLeft = usingItem && IDualItem.test(heldItem) && heldItem.getItemUseAction() == EnumAction.block ? 3 : model.heldItemLeft;
            if (FiskHeroes.isBattlegearLoaded) {
               ItemStack offhand = ((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon();
               if (offhand != null) {
                  model.heldItemLeft = 1;
                  if (player.getItemInUseCount() > 0 && player.getItemInUse() == offhand) {
                     EnumAction action = offhand.getItemUseAction();
                     if (action == EnumAction.block) {
                        model.heldItemLeft = 3;
                     } else if (action == EnumAction.bow) {
                        model.aimedBow = true;
                     }

                     heldItem = player.inventory.getCurrentItem();
                     model.heldItemRight = heldItem != null ? 1 : 0;
                  } else if (((IBattlePlayer)player).isBlockingWithShield()) {
                     model.heldItemLeft = 3;
                  }
               }
            }
         } else {
            model.aimedBow = false;
         }
      }

      return model;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconIndex(ItemStack stack) {
      HeroIteration iter = get(stack);
      return iter != null ? this.icons.get(iter.getName()) : super.getIconIndex(stack);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(ItemStack stack, int pass) {
      return this.getIconIndex(stack);
   }

   @SideOnly(Side.CLIENT)
   public int getSpriteNumber() {
      return HeroTextureMap.ID;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.icons = new HashMap<>();
      this.itemIcon = iconRegister.registerIcon(this.getIconString());

      for (Entry<String, String> e : this.registry.entrySet()) {
         Hero hero = Hero.getHeroFromName(e.getKey());
         if (hero != null) {
            UnmodifiableIterator var5 = hero.getIterations().iterator();

            while (var5.hasNext()) {
               HeroIteration iter = (HeroIteration)var5.next();
               HeroRenderer renderer = HeroRenderer.get(iter, null);
               String s = renderer.getItemIcons()[this.armorType];
               if (s != null) {
                  ResourceLocation name = iter.getRegistryName();
                  this.icons.put(iter.getName(), iconRegister.registerIcon(name.getResourceDomain() + ":" + String.format(s, name.getResourcePath())));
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
         return !iter.hero.hasPieceOfSet(((ItemHeroArmor)item).armorType) ? null : set(new ItemStack(item), iter, creative);
      }
   }

   public static ItemStack create(Item item, Hero hero, boolean creative) {
      return create(item, hero.getDefault(), creative);
   }

   public static HeroIteration get(ItemStack stack) {
      return !stack.hasTagCompound() ? null : HeroPackLoader.loaded().get(() -> {
         if (stack.getTagCompound().hasKey("Temp", 99)) {
            String s = HeroIteration.getName(stack.getTagCompound().getInteger("Temp"));
            stack.getTagCompound().removeTag("Temp");
            if (!StringUtils.isNullOrEmpty(s)) {
               stack.getTagCompound().setString("HeroType", s);
               return HeroIteration.lookup(s);
            }
         } else if (stack.getTagCompound().hasKey("HeroType", 8)) {
            return HeroIteration.lookup(stack.getTagCompound().getString("HeroType"));
         }

         return null;
      }).orElse(null);
   }

   public static HeroIteration get(ItemStack stack, Entity entity) {
      HeroIteration iter = get(stack);
      if (entity.worldObj.isRemote && DisplayEntity.isInanimate(entity)) {
         return iter;
      } else if (iter != null && isSurvival(stack) && entity instanceof Player) {
         return FabricatorData.get((Player)entity).isUnlocked(iter.hero) ? iter : null;
      } else {
         return iter;
      }
   }

   public static ItemStack set(ItemStack stack, HeroIteration iter, boolean creative) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      if (creative) {
         stack.getTagCompound().setInteger("Temp", HeroIteration.indexOf(iter.getName()));
      } else {
         stack.getTagCompound().setString("HeroType", iter.getName());
      }

      return stack;
   }

   public static AugmentContainer getUpgrades(ItemStack stack) {
      return stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey("Upgrades", 3)
         ? new AugmentContainer(stack.getTagCompound().getInteger("Upgrades"))
         : AugmentContainer.EMPTY;
   }

   public static ItemStack setUpgrades(ItemStack stack, AugmentContainer upgrades) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      stack.getTagCompound().setInteger("Upgrades", upgrades.hashCode());
      return stack;
   }

   public static ItemStack[] getWeapons(ItemStack stack) {
      HeroIteration iter;
      if (stack != null && (iter = get(stack)) != null) {
         if (stack.hasTagCompound()) {
            if (stack.getTagCompound().hasKey("Equipment", 10)) {
               ItemStack[] weapons = new ItemStack[iter.hero.getWeaponStacks().size()];
               weapons[0] = ItemStack.loadItemStackFromNBT(stack.getTagCompound().getCompoundTag("Equipment"));
               return weapons;
            }

            if (stack.getTagCompound().hasKey("Equipment", 9)) {
               ListTag list = stack.getTagCompound().getTagList("Equipment", 10);
               ItemStack[] weapons = new ItemStack[iter.hero.getWeaponStacks().size()];

               for (int i = 0; i < list.tagCount(); i++) {
                  CompoundTag tag = list.getCompoundTagAt(i);
                  int index = tag.getByte("Index") & 255;
                  if (index >= 0 && index < weapons.length) {
                     weapons[index] = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("Item"));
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
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      ListTag list = new ListTag();
      if (weapons != null) {
         for (int i = 0; i < weapons.length; i++) {
            if (weapons[i] != null) {
               CompoundTag tag = new CompoundTag();
               tag.setByte("Index", (byte)i);
               tag.setTag("Item", weapons[i].writeToNBT(new CompoundTag()));
               list.appendTag(tag);
            }
         }
      }

      stack.getTagCompound().setTag("Equipment", list);
      return stack;
   }

   public static boolean isSurvival(ItemStack stack) {
      return stack.hasTagCompound() && stack.getTagCompound().getBoolean("NeedsUnlock");
   }

   public static ItemStack setSurvival(ItemStack stack, boolean survival) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      stack.getTagCompound().setBoolean("NeedsUnlock", survival);
      return stack;
   }
}
