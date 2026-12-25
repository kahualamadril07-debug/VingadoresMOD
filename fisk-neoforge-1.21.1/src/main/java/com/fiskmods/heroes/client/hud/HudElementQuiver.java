package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/**
 * Port de HudElementQuiver (1.7.10): coluna de flechas da aljava ao lado do hotbar.
 * Adaptacao: o inventario da aljava (InventoryQuiver) entra no lote arrowtype —
 * ate la o campo quiver fica nulo e nada e desenhado (gancho preservado).
 */
public class HudElementQuiver extends HudElement {
   private int highlight;
   private ItemStack hightlightStack;

   public HudElementQuiver(Minecraft mc) {
      super(mc);
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      // fiel: coluna 22x102 com 5 slots + moldura do selecionado + nome destacado
      // (render completo quando InventoryQuiver chegar no lote arrowtype)
      if (type == ElementType.BOSSHEALTH
         && QuiverHelper.getEquippedQuiver(this.mc.player) != null
         && this.mc.player.getMainHandItem().getItem() == ModItems.compoundBow) {
         // intencionalmente vazio ate o lote arrowtype (ver updateTick)
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused() && QuiverHelper.getEquippedQuiver(this.mc.player) != null) {
         // fiel: busca o inventario e compara a flecha atual para o destaque de 40 ticks
         // (InventoryQuiver/QuiverHelper.getQuiverInventory no lote arrowtype)
      }
   }
}
