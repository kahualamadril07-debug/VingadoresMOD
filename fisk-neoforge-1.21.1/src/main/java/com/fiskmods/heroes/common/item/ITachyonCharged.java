package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.ItemStack;

/** Port fiel de ITachyonCharged (1.7.10): itens carregáveis por táquions — assinaturas originais. */
public interface ITachyonCharged {
   int getTachyonMaxCharge(ItemStack var1);

   boolean isTachyonBattery(ItemStack var1);

   boolean renderTachyonBar(ItemStack var1);
}
