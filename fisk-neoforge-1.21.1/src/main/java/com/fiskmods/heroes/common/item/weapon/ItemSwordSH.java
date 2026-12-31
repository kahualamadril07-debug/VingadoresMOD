package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.item.ItemUntextured;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

// fiel: ItemSwordSH original (1.7.10) integral — ItemSword(IRON) + setMaxDamage(durability) e
// getItemAttributeModifiers (func_111205_h) substituído pelo modificador único attackDamage
// (base 1.0 da mão + attackDamage, sem modifier de velocidade de ataque como no 1.7).
// NOTA (1.21.1): registerIcons (func_94581_a, vazio no original) omitido (assets F6);
// getAttributeModifiers vira ItemAttributeModifiers no ctor (molde ItemCapsShield).
public class ItemSwordSH extends ItemUntextured {
   public final float attackDamage;

   public ItemSwordSH(float damage, int durability) {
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
}
