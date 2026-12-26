// Port fiel do original 1.7.10 (Fase 5f) - console portatil gameboii.
package com.fiskmods.heroes.common.item;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.games.batfish.BatfishCartridge;
import com.fiskmods.heroes.common.network.MessageGameboii;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.SaveHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Port fiel de ItemGameboii (1.7.10).
 *
 * <p>NOTAS (1.21.1): metadata (cor) vira tag via GameboiiColor; subitens por
 * cor entram por BuildCreativeModeTabContentsEvent em FiskHeroes; a tag do
 * cartucho usa o SaveHelper (persistencia real na Fase 7); o envio do Open
 * usa o wrapper no-op ate a Fase 7.
 */
public class ItemGameboii extends Item {
   private static final String TAG_CARTRIDGE = "Cartridge";

   public ItemGameboii() {
      super(new Item.Properties().stacksTo(1));
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      Cartridge cartridge = get(stack);
      if (cartridge != null) {
         tooltip.add(Component.translatable("gameboii.cartridge." + cartridge.id));
      }
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);

      if (!level.isClientSide) {
         Cartridge cartridge = get(stack);
         if (cartridge != null) {
            SHNetworkManager.wrapper.sendTo(new MessageGameboii.Open(cartridge), (ServerPlayer) player);
         } else {
            player.displayClientMessage(Component.translatable("message.gameboii.noCartridge").withStyle(ChatFormatting.RED), false);
         }
      }

      return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
   }

   // fiel: getContainerItem/hasContainerItem — o cartucho volta ao inventario
   // NOTA (1.21.1): sem cartucho o resto e EMPTY (original: null)
   @Override
   public ItemStack getCraftingRemainingItem(ItemStack stack) {
      Cartridge cartridge = get(stack);
      return cartridge != null ? ItemGameboiiCartridge.create(cartridge) : ItemStack.EMPTY;
   }

   public static Cartridge get(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         CompoundTag tag = SaveHelper.getTagCopy(stack);
         if (tag != null && tag.contains(TAG_CARTRIDGE)) {
            String id = tag.getString(TAG_CARTRIDGE);
            if (!id.isEmpty()) {
               return Cartridge.get(id);
            }

            // legado (tipo 99 original): migra p/ batfish
            tag.putString(TAG_CARTRIDGE, BatfishCartridge.INSTANCE.id);
            return BatfishCartridge.INSTANCE;
         }
      }

      return null;
   }

   public static ItemStack set(ItemStack stack, Cartridge cartridge) {
      if (cartridge == null) {
         CompoundTag tag = SaveHelper.getTagCopy(stack);
         if (tag != null) {
            tag.remove(TAG_CARTRIDGE);
         }

         return stack;
      }

      SaveHelper.getOrCreateTag(stack).putString(TAG_CARTRIDGE, cartridge.id);
      return stack;
   }
}
