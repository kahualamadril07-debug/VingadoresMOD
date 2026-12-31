package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.container.InventoryQuiver;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

// fiel: ItemQuiver original (1.7.10) integral — aljava de 5 slots (InventoryQuiver): modo auto
// (meta>0) puxa 1 flecha do inventario principal a cada 8 ticks no servidor (se nao segurando),
// clique abre a GUI da aljava via FACTORY; canEquip sempre true (item de equipamento)
// NOTA (1.21.1): meta/subtipos 1.7 (auto = meta 1) viram CUSTOM_DATA "Auto" (molde ItemCapsShield
// Electromagnetic) — leitura por getOrDefault, a tag vazia garantida no onUpdate original nao tem
// efeito; subitens criativos (normal/auto) adiados p/ evento F7 (molde ItemFlashRing F6by);
// icones por meta (func_77617_a/iconAuto/registerIcons) adiados aos modelos (assets F6);
// func_77616_k (isItemTool) sem equivalente moderno, omitido; a guarda
// ContainerItem.isInstance(openContainer, slot) omitida (ContainerItem nao portado — GUI F7);
// a validação func_94041_b(0, stack) vira isItemValid do InventoryQuiver (molde do port).
public class ItemQuiver extends Item implements IEquipmentItem {
   public static final String TAG_AUTO = "Auto";

   public ItemQuiver() {
      super(new Item.Properties().stacksTo(1));
   }

   // fiel: canEquip original (sempre true)
   @Override
   public boolean canEquip(ItemStack stack, TileEntityDisplayStandBase tile) {
      return true;
   }

   // fiel: func_77619_b (getItemEnchantability) = 10
   @Override
   public int getEnchantmentValue() {
      return 10;
   }

   // fiel: func_77663_a (onUpdate) adaptado — reposicao automatica a cada 8 ticks (servidor)
   @Override
   public void onInventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      if (entity instanceof Player player && !level.isClientSide() && !selected && isAuto(stack) && player.tickCount % 8 == 0) {
         InventoryQuiver quiver = InventoryQuiver.FACTORY.create(player, slot);
         Inventory inventory = player.getInventory();

         for (int i = 0; i < inventory.items.size(); i++) {
            ItemStack invStack = inventory.items.get(i);
            if (!invStack.isEmpty() && quiver.isItemValid(invStack)) {
               ItemStack stack1 = invStack.copy();
               stack1.setCount(1);
               if (quiver.addItemStackToInventory(stack1)) {
                  invStack.shrink(1);
                  if (invStack.isEmpty()) {
                     inventory.setItem(i, ItemStack.EMPTY);
                  }
                  break;
               }
            }
         }
      }
   }

   // fiel: func_77659_a (onItemRightClick) — a fabrica abre a GUI (menus F7; ver NOTA da fabrica)
   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      InventoryQuiver.FACTORY.openGui(player);
      return InteractionResultHolder.success(player.getItemInHand(hand));
   }

   // fiel: func_77667_c (getUnlocalizedName) — sufixo ".auto" no modo auto
   @Override
   public Component getName(ItemStack stack) {
      return isAuto(stack) ? Component.translatable(this.getDescriptionId(stack) + ".auto") : super.getName(stack);
   }

   // fiel: meta>0 do original via CUSTOM_DATA "Auto" (molde ItemCapsShield)
   public static boolean isAuto(ItemStack stack) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      return data != null && data.copyTag().getBoolean(TAG_AUTO);
   }

   public static ItemStack setAuto(ItemStack stack, boolean auto) {
      CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      tag.putBoolean(TAG_AUTO, auto);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      return stack;
   }
}
