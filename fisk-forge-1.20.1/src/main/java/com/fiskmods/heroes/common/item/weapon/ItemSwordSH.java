package com.fiskmods.heroes.common.item.weapon;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemSword;
import net.minecraft.world.item.Item.ToolMaterial;

public class ItemSwordSH extends ItemSword {
   public final float attackDamage;

   public ItemSwordSH(float damage, int durability) {
      super(ToolMaterial.IRON);
      this.setMaxDurability(durability);
      this.attackDamage = damage;
   }

   public Multimap getItemAttributeModifiers() {
      Multimap multimap = HashMultimap.create();
      multimap.put(Attributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(itemModifierUUID, "Weapon modifier", this.attackDamage, 0));
      return multimap;
   }

   public void registerIcons(IIconRegister iconRegister) {
   }
}
