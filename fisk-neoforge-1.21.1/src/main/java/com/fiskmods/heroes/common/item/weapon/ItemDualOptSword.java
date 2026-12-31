package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// fiel: ItemDualOptSword original (1.7.10) integral — ItemSwordSH dual-opcional (katana/chokuto):
// durabilidade x1.5 e nome ".dual" quando dual e metodos battlegear2.
// NOTA (1.21.1): interfaces battlegear2 (IOffhandWield/IAllowItem/IBattlegearSheathed) sem o mod —
// metodos preservados sem interface (molde ItemCapsShield/ItemDualOptWeapon); setHasSubtypes sem
// equivalente; getMaxDamage dual (x1.5) sobrescrito como no original, mas o componente MAX_DAMAGE
// segue o base (quebra efetiva dual adiata); subitens criativos (getSubItems normal+dual) adiados
// p/ evento F7 (molde ItemFlashRing F6by).
public class ItemDualOptSword extends ItemSwordSH implements IDualOptionalItem {
   public ItemDualOptSword(float damage, int durability) {
      super(damage, durability);
   }

   @Override
   public int getMaxDamage(ItemStack stack) {
      int i = super.getMaxDamage(stack);
      return this.isDual(stack) ? Math.round(i * 1.5F) : i;
   }

   @Override
   public Component getName(ItemStack stack) {
      return this.isDual(stack) ? Component.translatable(this.getDescriptionId(stack) + ".dual") : super.getName(stack);
   }

   // battlegear2 (sem o mod): metodos preservados sem interface — ver NOTA no cabecalho
   @Override
   public boolean onEntitySwingOffHand(Player player, ItemStack stack) {
      return false;
   }

   @Override
   public boolean onSwingEnd(Player player, ItemStack stack, boolean right) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, Player player) {
      return !this.isDual(stack);
   }

   public boolean allowOffhand(ItemStack main, ItemStack off) {
      return off != null && !this.isDual(off);
   }

   public boolean renderSheathed(boolean back) {
      return false;
   }
}
