package com.fiskmods.heroes.common.hero;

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
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.PackReference;
import com.fiskmods.heroes.util.SHHelper;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/**
 * Port fiel de ItemHeroArmor (1.7.10) — 604 linhas originais: armadura de super-herói (4 peças).
 * TODAS as constantes/tags NBT originais (HeroType/Temp/Upgrades/Equipment/NeedsUnlock) e comportamentos
 * (canPlayerWear/getArmorType/damageArmor/tooltip completo/create/get/set/Upgrades/Weapons/Survival).
 * Adaptacoes 1.21.1: NBT -> CustomData; ISpecialArmor/battlegear/render de modelo (cliente) nas fases 4/5.
 * getArmorModel portado como HeroArmorExtension (IClientItemExtensions); func_150895_a (getSubItems)
 * delegava ao getListItems ja portado (subitens criativos via evento F7); getIcon/icons adiados aos
 * assets F6; isBookEnchantable omitido (tipos de encantamento 1.7 sem equivalente moderno).
 */
public class ItemHeroArmor extends ArmorItem implements ITachyonCharged, IItemListEntry {
   public static final Map<String, Integer> CREATIVE_TAB_ALT = new HashMap<>();
   public static final String TAG_HERO = "HeroType";
   public static final String TAG_ID_TEMP = "Temp";
   public static final String TAG_UPGRADES = "Upgrades";
   public static final String TAG_WEAPONS = "Equipment";
   public static final String TAG_SURVIVAL = "NeedsUnlock";
   BackupMap<String, String> registry = new BackupMap<>();

   public ItemHeroArmor(int armorPiece) {
      // fiel: MATERIAL_SUPERHERO/4/armorPiece + durabilidade 1024 (func_77656_e) — subtipos (func_77627_a) não existem 1.21.1
      super(ArmorMaterials.IRON, ArmorItem.Type.values()[armorPiece],
         new Item.Properties().stacksTo(1).durability(1024));
   }

   // fiel: pode vestir? (lógica original integral)
   public boolean canPlayerWear(Player player, ItemStack stack) {
      if (!isSurvival(stack)) {
         return true;
      }

      HeroIteration iter = get(stack);
      return iter == null || FabricatorData.get(player).isUnlocked(iter.hero);
   }

   // fiel: tipo de armadura do stack (lógica original integral)
   public String getArmorType(ItemStack stack) {
      HeroIteration iter = get(stack);
      if (iter != null) {
         String s = iter.getArmorOverride(this.getType().ordinal());
         return !s.isEmpty() ? s : this.registry.getOrDefault(Hero.getNameForHero(iter.hero), "Unknown");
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

   // fiel: nome do item (lógica original integral — chave item.superhero_armor.name)
   @Override
   public Component getName(ItemStack stack) {
      HeroIteration iter = get(stack);
      if (iter == null) {
         return super.getName(stack);
      }

      String name = iter.hero.getLocalizedName();
      String key = "item.superhero_armor.name";
      int i;
      if (stack != null && (i = name.indexOf("/")) != -1) {
         name = name.substring(0, i);
      }

      java.util.List<Object> args = new java.util.ArrayList<>();
      args.add(name);
      args.add(Component.translatable(this.getArmorType(stack)).getString());
      if (iter.hero.getVersion() != null) {
         key = key + ".version";
         args.add(Component.translatable(iter.hero.getVersion()).getString());
      }

      if (name.toLowerCase(Locale.ROOT).endsWith("s")) {
         key = key + ".alt";
      }

      return Component.translatable(key, args.toArray());
   }

   // fiel: dano na armadura (lógica original integral — DAMAGE_REDUCTION + canArmorBlock)
   public void damageArmor(LivingEntity entity, ItemStack stack, net.minecraft.world.damagesource.DamageSource source, int damage, int slot) {
      if (!entity.level().isClientSide() && SHHelper.canArmorBlock(entity, source)) {
         HeroIteration iter = get(stack, entity);
         AttributeWrapper wrapper;
         if (iter != null
            && ((wrapper = SHAttributes.getAttribute(entity, iter.hero, ArmorAttribute.DAMAGE_REDUCTION)) == null || wrapper.getValue(1.0F) <= 1.0F)) {
            return;
         }

         stack.hurtAndBreak((int)Math.max(damage / 4.0F, 1.0F), entity, net.minecraft.world.entity.EquipmentSlot.values()[5 - slot]); // fiel: armorType 0..3 -> HEAD..FEET
      }
   }

   // fiel: tooltip completo (lógica original integral — @SideOnly CLIENT no original; I18n -> Component.translatable)
   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flag) {
      Player player = null; // fiel: jogador local (tooltip de cliente — fase 4)

      HeroIteration iter = get(stack);
      if (iter != null) {
         PackReference pack = HeroPackLoader.INSTANCE.getPack(iter.getRegistryName().getNamespace());
         String s = iter.hero.getLocalizedName();
         int i = s.indexOf("/");
         if (i != -1) {
            String name = s.substring(i + 1);
            list.add(Component.literal(name).withStyle(ChatFormatting.WHITE));
         }

         if (iter.hasName()) {
            list.add(Component.literal(iter.getLocalizedIterName())
               .withStyle(iter.isVanity() ? ChatFormatting.YELLOW : ChatFormatting.DARK_AQUA));
         }

         if (pack != null && pack.watermark != null) {
            list.add(Component.literal(pack.watermark));
         }

         list.add(Component.translatable("tooltip.suit.tier", iter.hero.getTier().tier));
         boolean isCore = iter.hero.getCorePieceOfSet() == this.getType().ordinal();
         if (this.renderTachyonBar(stack)) {
            list.add(Component.literal(ItemTachyonDevice.getChargeForDisplay(stack)));
         }

         if (isSurvival(stack) && player != null && !FabricatorData.get(player).isUnlocked(iter.hero)) {
            list.add(Component.translatable("tooltip.suit.locked").withStyle(ChatFormatting.RED));
            if (flag.isAdvanced()) {
               list.add(Component.literal(iter.getName()).withStyle(ChatFormatting.DARK_GRAY));
            }
         } else if (isCore) {
            ItemStack[] weapons = getWeapons(stack);
            if (weapons != null) {
               list.add(Component.translatable("tooltip.suit.equipment"));

               for (ItemStack weapon : weapons) {
                  if (weapon != null) {
                     list.add(weapon.getHoverName().copy().withStyle(ChatFormatting.DARK_GREEN));
                  }
               }
            }

            // fiel: GuiScreen.func_146272_n() (shift) — cliente na fase 4; original mostra conjunto completo com shift
            if (flag.isAdvanced()) {
               list.add(Component.literal(iter.getName()).withStyle(ChatFormatting.DARK_GRAY));
            }

            Set<Power> powers = iter.hero.getPowers();
            if (!powers.isEmpty()) {
               list.add(Component.empty());
            }

            powers.stream().sorted().forEach(t -> list.add(Component.literal(t.getLocalizedName()).withStyle(ChatFormatting.GREEN)));
            boolean flag1 = true;
            AugmentContainer upgrades = getUpgrades(stack);
            AugmentSet set = iter.hero.getAugmentSet();
            boolean augmented = upgrades.hashCode() > 0;

            for (IAttributeEntry a : iter.hero.getAttributeProfile(stack)) {
               double d = a.value();
               double d0 = d;
               if (d != 0.0) {
                  ChatFormatting c = ChatFormatting.BLUE;
                  int op = a.operator();
                  i = op != 1 && op != 2 ? 1 : 100;
                  d *= i;
                  if (d < 0.0) {
                     d *= -1.0;
                     c = ChatFormatting.RED;
                  }

                  if (flag1) {
                     list.add(Component.empty());
                     flag1 = false;
                     if (augmented) {
                        if (set != null && set.isMaxed(upgrades)) {
                           list.add(Component.translatable("tooltip.suit.augmented.max").withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
                        } else {
                           list.add(Component.translatable("tooltip.suit.augmented").withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
                        }
                     }
                  }

                  String var25 = Component.translatable("attribute.name." + a.getAttribute().func_111108_a()).getString();
                  if (augmented) {
                     double d1 = a.diff() * i;
                     d -= d1 * Math.signum(d0);
                     if (d < 0.0) {
                        c = ChatFormatting.RED;
                     }

                     var25 = String.format("(%s) %s",
                        Component.translatable("attribute.modifier.plus." + op, String.format("%.1f", d1), "").getString(), var25);
                  }

                  if (augmented && d < 0.0) {
                     list.add(Component.literal(Component.translatable("attribute.modifier.take." + op, String.format("%.1f", -d), var25).getString()).withStyle(c));
                  } else {
                     list.add(Component.literal(Component.translatable("attribute.modifier." + (d0 < 0.0 ? "take." : "plus.") + op, String.format("%.1f", d), var25).getString()).withStyle(c));
                  }
               }
            }
         } else if (flag.isAdvanced()) {
            list.add(Component.literal(iter.getName()).withStyle(ChatFormatting.DARK_GRAY));
         }
      } else if (flag.isAdvanced()) {
         CompoundTag tag = getTag(stack);
         list.add(Component.literal(tag.contains(TAG_HERO) ? tag.getString(TAG_HERO) : "null").withStyle(ChatFormatting.DARK_GRAY));
      }

      // fiel: onItemTooltip original (ClientEventHandler 1.7.10) — traje criativo ganha a linha
      // vermelha no fim do tooltip (RenderTooltipEvent 1.21.1 nao expoe a lista mutavel; o ramo
      // cycleAlt da aba criativa e F7 — ver a NOTA em ClientEventHandler)
      if (!isSurvival(stack)) {
         list.add(Component.translatable("tooltip.suit.creative").withStyle(ChatFormatting.RED));
      }
   }

   // fiel: func_77659_a (onItemRightClick) — so veste se pode usar (canPlayerWear)
   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      return this.canPlayerWear(player, player.getItemInHand(hand)) ? super.use(level, player, hand) : InteractionResultHolder.pass(player.getItemInHand(hand));
   }

   // fiel: isValidArmor original — tipo confere e (jogador animado) canPlayerWear; sem chamador
   // vanilla na 1.21.1 (equip e livre) — API preservada; o gate vale hoje no use() acima.
   public boolean isValidArmor(ItemStack stack, int armorType, Entity entity) {
      if (this.getType().ordinal() == armorType) {
         return entity instanceof Player player && !DisplayEntity.isInanimate(entity) ? this.canPlayerWear(player, stack) : true;
      } else {
         return false;
      }
   }

   // fiel: func_82789_a (getIsRepairable) — repara com gema de tutridium (molde ItemCapsShield)
   @Override
   public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
      return repairCandidate.getItem() == ModItems.tutridiumGem || super.isValidRepairItem(stack, repairCandidate);
   }

   // fiel: getArmorDisplay original retornava 0 — hook de HUD de armadura 1.7 sem equivalente
   // moderno (API preservada).
   public int getArmorDisplay(Player player, ItemStack armor, int slot) {
      return 0;
   }

   // fiel: getArmorTexture original — textura do HeroRenderer da iteracao (@OnlyIn: o renderer de
   // modelo resolve a textura sozinho hoje; API preservada p/ o cliente).
   @net.neoforged.api.distmarker.OnlyIn(net.neoforged.api.distmarker.Dist.CLIENT)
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

   // fiel: itens da aba criativa (lógica original integral)
   @Override
   public void getListItems(Item item, net.minecraft.world.item.CreativeModeTab tab, List list) {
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
               for (HeroIteration iter : hero.getIterations()) {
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
   public String getPageLink(ItemStack stack) {
      return get(stack).hero.getUnlocalizedName();
   }

   // fiel: registro do tipo de armadura por herói (assinatura original)
   public boolean register(Hero hero, String armorType) {
      return this.registry.put(Hero.getNameForHero(hero), armorType) == null;
   }

   // fiel: criação do stack c/ iteração (lógica original integral)
   public static ItemStack create(Item item, HeroIteration iter, boolean creative) {
      if (!(item instanceof ItemHeroArmor armor)) {
         return null;
      } else {
         return !iter.hero.hasPieceOfSet(armor.getType().ordinal()) ? null : set(new ItemStack(item), iter, creative);
      }
   }

   public static ItemStack create(Item item, Hero hero, boolean creative) {
      return create(item, hero.getDefault(), creative);
   }

   // fiel: iteração do stack (lógica original integral — "Temp" legado -> "HeroType")
   public static HeroIteration get(ItemStack stack) {
      CompoundTag tag = getTag(stack);
      return tag.isEmpty() ? null : HeroPackLoader.loaded().get(() -> {
         if (tag.contains(TAG_ID_TEMP)) {
            String s = HeroIteration.getName(tag.getInt(TAG_ID_TEMP));
            tag.remove(TAG_ID_TEMP);
            if (!s.isEmpty()) {
               tag.putString(TAG_HERO, s);
               setTag(stack, tag);
               return HeroIteration.lookup(s);
            }
         } else if (tag.contains(TAG_HERO)) {
            return HeroIteration.lookup(tag.getString(TAG_HERO));
         }

         return null;
      }).orElse(null);
   }

   // fiel: iteração considerando survival/jogador (lógica original integral)
   public static HeroIteration get(ItemStack stack, Entity entity) {
      HeroIteration iter = get(stack);
      if (entity.level().isClientSide() && DisplayEntity.isInanimate(entity)) {
         return iter;
      } else if (iter != null && isSurvival(stack) && entity instanceof Player player) {
         return FabricatorData.get(player).isUnlocked(iter.hero) ? iter : null;
      } else {
         return iter;
      }
   }

   // fiel: grava iteração no stack (lógica original integral — "Temp" criativo / "HeroType" normal)
   public static ItemStack set(ItemStack stack, HeroIteration iter, boolean creative) {
      CompoundTag tag = getTag(stack);
      if (creative) {
         tag.putInt(TAG_ID_TEMP, HeroIteration.indexOf(iter.getName()));
      } else {
         tag.putString(TAG_HERO, iter.getName());
      }

      setTag(stack, tag);
      return stack;
   }

   // fiel: upgrades de augment (lógica original integral)
   public static AugmentContainer getUpgrades(ItemStack stack) {
      CompoundTag tag = getTag(stack);
      return stack != null && tag.contains(TAG_UPGRADES)
         ? new AugmentContainer(tag.getInt(TAG_UPGRADES))
         : AugmentContainer.EMPTY;
   }

   public static ItemStack setUpgrades(ItemStack stack, AugmentContainer upgrades) {
      CompoundTag tag = getTag(stack);
      tag.putInt(TAG_UPGRADES, upgrades.hashCode());
      setTag(stack, tag);
      return stack;
   }

   // fiel: armas equipadas no traje (lógica original integral — lista "Equipment" c/ índice)
   public static ItemStack[] getWeapons(ItemStack stack) {
      HeroIteration iter;
      if (stack != null && (iter = get(stack)) != null) {
         CompoundTag tag = getTag(stack);
         if (tag.contains(TAG_WEAPONS)) {
            if (tag.get(TAG_WEAPONS) instanceof CompoundTag single) {
               ItemStack[] weapons = new ItemStack[iter.hero.getWeaponStacks().size()];
               weapons[0] = com.fiskmods.heroes.util.SaveHelper.loadItemStack(single); // fiel: ItemStack.func_77949_a (NBT -> stack)
               return weapons;
            }

            if (tag.get(TAG_WEAPONS) instanceof ListTag list) {
               ItemStack[] weapons = new ItemStack[iter.hero.getWeaponStacks().size()];

               for (int i = 0; i < list.size(); i++) {
                  CompoundTag entry = list.getCompound(i);
                  int index = entry.getByte("Index") & 255;
                  if (index >= 0 && index < weapons.length) {
                     weapons[index] = com.fiskmods.heroes.util.SaveHelper.loadItemStack(entry.getCompound("Item")); // fiel: ItemStack.func_77949_a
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

   // fiel: grava armas no traje (lógica original integral)
   public static ItemStack setWeapons(ItemStack stack, ItemStack[] weapons) {
      CompoundTag tag = getTag(stack);
      ListTag list = new ListTag();
      if (weapons != null) {
         for (int i = 0; i < weapons.length; i++) {
            if (weapons[i] != null) {
               CompoundTag entry = new CompoundTag();
               entry.putByte("Index", (byte)i);
               entry.put("Item", com.fiskmods.heroes.util.SaveHelper.saveItemStack(weapons[i])); // fiel: func_77955_b
               list.add(entry);
            }
         }
      }

      tag.put(TAG_WEAPONS, list);
      setTag(stack, tag);
      return stack;
   }

   // fiel: precisa desbloquear no fabricador? (lógica original integral)
   public static boolean isSurvival(ItemStack stack) {
      return getTag(stack).getBoolean(TAG_SURVIVAL);
   }

   public static ItemStack setSurvival(ItemStack stack, boolean survival) {
      CompoundTag tag = getTag(stack);
      tag.putBoolean(TAG_SURVIVAL, survival);
      setTag(stack, tag);
      return stack;
   }

   // fiel: acesso ao NBT do stack -> CUSTOM_DATA 1.21.1
   private static CompoundTag getTag(ItemStack stack) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      return data != null ? data.copyTag() : new CompoundTag();
   }

   private static void setTag(ItemStack stack, CompoundTag tag) {
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
   }
}
