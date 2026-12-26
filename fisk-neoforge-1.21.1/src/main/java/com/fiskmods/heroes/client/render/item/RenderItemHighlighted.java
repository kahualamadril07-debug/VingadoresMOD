package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiPredicate;

/**
 * Port fiel de RenderItemHighlighted (1.7.10): no inventario, a aljava e a
 * bolsa de municao equipadas sao destacadas com um quad colorido translucido
 * (alfa 0.4) atras do sprite — a aljava quando o jogador segura um arco
 * composto, a bolsa quando segura uma arma de fogo.
 *
 * <p>NOTA: InventoryAmmoBag nao foi portado integralmente; o slot da bolsa
 * vem de Vars.EQUIPPED_AMMO_BAG (byte, bit 7 = slot principal), fiel ao
 * getEquipped original.</p>
 */
public enum RenderItemHighlighted {
   QUIVER(3407667, (p, t) -> p.getMainHandItem().getItem() == ModItems.compoundBow && t == QuiverHelper.getEquippedQuiver(p)),
   AMMO_BAG(7500543, (p, t) -> p.getMainHandItem().getItem() instanceof IGun && t == getEquippedAmmoBag(p));

   private final BiPredicate<Player, ItemStack> predicate;
   private final int highlightColor;

   RenderItemHighlighted(int color, BiPredicate<Player, ItemStack> pred) {
      this.highlightColor = color;
      this.predicate = pred;
   }

   /** Fiel: InventoryAmmoBag.getEquipped — stack no slot de Vars.EQUIPPED_AMMO_BAG. */
   private static ItemStack getEquippedAmmoBag(Player player) {
      byte slot = com.fiskmods.heroes.common.data.var.Vars.EQUIPPED_AMMO_BAG.get(player);
      return slot == -1 ? null : FiskServerUtils.getStackInSlot(player, slot & 127);
   }

   public BuiltinItemRenderer renderer() {
      RenderItemHighlighted self = this;
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Player player = Minecraft.getInstance().player;
            if (kind(context) != Ctx.GUI || player == null || !self.predicate.test(player, stack)) {
               renderSpriteFallback(stack, context, pose, buffers, light, overlay);
               return;
            }
            pose.pushPose();
            guiSetup(pose);
            float r = ((self.highlightColor >> 16) & 255) / 255.0F;
            float g = ((self.highlightColor >> 8) & 255) / 255.0F;
            float b = (self.highlightColor & 255) / 255.0F;
            // quad translucido atras do sprite (z levemente atras no espaco convertido)
            drawColorQuad(pose, 0.0F, 0.0F, -0.5F, 16.0F, 16.0F, r, g, b, 0.4F);
            pose.popPose();
            renderSpriteFallback(stack, context, pose, buffers, light, overlay);
         }
      };
   }
}
