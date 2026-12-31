package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.item.ItemUntextured;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// fiel: ItemDualOptWeapon original (1.7.10) integral — arma de soco dual-opcional: dano de ataque
// attackDamage (+base 1.0 da mao), durabilidade x1.5 e nome ".dual" quando dual, encantabilidade 10,
// hitEntity/mineBlock 1.7 (1/2 de dano ao item) e metodos battlegear2.
// NOTA (1.21.1): interfaces battlegear2 (IOffhandWield/IAllowItem/IBattlegearSheathed) sem o mod —
// metodos preservados sem interface (molde ItemCapsShield); onBlockStartBreak (gate criativo 1.7)
// sem hook moderno, omitido; setHasSubtypes/isFull3D sem equivalente; getAttributeModifiers vira
// ItemAttributeModifiers (component) no ctor; getMaxDamage dual (x1.5) sobrescrito como no original,
// mas o componente MAX_DAMAGE segue o base (quebra efetiva dual adiata); subitens criativos
// (getSubItems normal+dual) adiados p/ evento F7 (molde ItemFlashRing F6by).
public class ItemDualOptWeapon extends ItemUntextured implements IDualOptionalItem, IPunchWeapon {
   public final float attackDamage;

   public ItemDualOptWeapon(float damage, int durability) {
      super(
         new Item.Properties()
            .durability(durability)
            .stacksTo(1)
            .attributes(
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.ATTACK_DAMAGE,
                     new AttributeModifier(ResourceLocation.fromNamespaceAndPath("fiskheroes", "weapon_modifier"), damage, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.MAINHAND
                  )
                  .build()
            )
      );
      this.attackDamage = damage;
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

   // fiel: func_77619_b (getItemEnchantability) = 10
   @Override
   public int getEnchantmentValue() {
      return 10;
   }

   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
      return true;
   }

   @Override
   public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
      if (state.getDestroySpeed(level, pos) != 0.0F) {
         stack.hurtAndBreak(2, miner, EquipmentSlot.MAINHAND);
      }

      return true;
   }

   // fiel: onBlockStartBreak original omitido (sem hook no 1.21.1) — ver NOTA no cabecalho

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
