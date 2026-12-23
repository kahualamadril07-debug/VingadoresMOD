package com.fiskmods.heroes.common.compat;

import net.minecraft.world.item.ItemStack;

/** Port fiel da interface IItemRenderer (net.minecraftforge.client, 1.7.10). */
public interface IItemRenderer {
   boolean handleRenderType(ItemStack item, ItemRenderType type);

   boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper);

   void renderItem(ItemRenderType type, ItemStack item, Object... data);

   enum ItemRenderType {
      ENTITY,
      EQUIPPED,
      EQUIPPED_FIRST_PERSON,
      INVENTORY,
      FIRST_PERSON_MAP
   }

   enum ItemRendererHelper {
      ENTITY_ROTATION,
      ENTITY_BOBBING,
      EQUIPPED_BLOCK,
      BLOCK_3D,
      INVENTORY_BLOCK
   }
}
