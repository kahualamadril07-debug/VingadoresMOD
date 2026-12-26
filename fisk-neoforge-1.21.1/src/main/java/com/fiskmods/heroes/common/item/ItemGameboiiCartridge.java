// Port fiel do original 1.7.10 (Fase 5f) - cartucho do gameboii.
package com.fiskmods.heroes.common.item;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.games.batfish.BatfishCartridge;
import com.fiskmods.heroes.util.SaveHelper;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

/**
 * Port fiel de ItemGameboiiCartridge (1.7.10).
 *
 * <p>NOTAS (1.21.1): EnumRarity.uncommon vira o componente RARITY no create;
 * os IIcons por cartucho nao tem equivalente — modelo unico com a textura
 * do batfish (outros cartuchos entram com o lote de assets/packs); a tag
 * usa o SaveHelper (persistencia real na Fase 7).
 */
public class ItemGameboiiCartridge extends Item {
   private static final String TAG_GAME = "Game";

   public ItemGameboiiCartridge() {
      super(new Item.Properties().stacksTo(1));
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      Cartridge cartridge = get(stack);
      if (cartridge != null) {
         tooltip.add(Component.translatable("gameboii.cartridge." + cartridge.id));
      }
   }

   public static Cartridge get(ItemStack stack) {
      if (stack != null) {
         CompoundTag tag = SaveHelper.getTagCopy(stack);
         if (tag != null && tag.contains(TAG_GAME)) {
            return Cartridge.get(tag.getString(TAG_GAME));
         }
      }

      return stack != null ? BatfishCartridge.INSTANCE : null;
   }

   public static ItemStack create(Cartridge cartridge) {
      ItemStack stack = new ItemStack(ModItems.gameboiiCartridge);
      SaveHelper.getOrCreateTag(stack).putString(TAG_GAME, cartridge.id);
      stack.set(DataComponents.RARITY, Rarity.UNCOMMON);
      return stack;
   }
}
