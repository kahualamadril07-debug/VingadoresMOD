package com.fiskmods.heroes.common.item.weapon;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.item.ItemSword;
import net.minecraft.item.Item.ToolMaterial;

public class ItemSwordSH extends ItemSword {
   public final float attackDamage;

   public ItemSwordSH(float damage, int durability) {
      super(ToolMaterial.IRON);
      this.func_77656_e(durability);
      this.attackDamage = damage;
   }

   public Multimap func_111205_h() {
      Multimap multimap = HashMultimap.create();
      multimap.put(SharedMonsterAttributes.field_111264_e.func_111108_a(), new AttributeModifier(field_111210_e, "Weapon modifier", this.attackDamage, 0));
      return multimap;
   }

   public void func_94581_a(IIconRegister iconRegister) {
   }
}
