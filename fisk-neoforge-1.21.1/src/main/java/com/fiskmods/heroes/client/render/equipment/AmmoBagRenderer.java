// Port fiel do original 1.7.10 (Fase 6o) - bolsa de municao no corpo do modelo.
// NOTA (1.21.1): InventoryAmmoBag.hasEquipped nao portado (lote inventario) -
// substituido por Vars.EQUIPPED_AMMO_BAG != -1 (precedente
// RenderItemHighlighted); clausula EntityDisplayStandBaseClient omitida
// (entidade nao portada); LiveryRenderer.getLivery (AMMO_BAG) nao portado
// cai no orElse(TEXTURE) fiel; field_78115_e vira body; o truque
// textureOffsetY -256 nao tem equivalente ModelPart (offsets baked) e foi
// omitido; o passe enchanted do TexturePair 1.7 nao existe no port.
package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.item.ModelAmmoBag;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;

public enum AmmoBagRenderer implements EquipmentRenderer {
   INSTANCE;

   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/ammo_bag.png");
   private static final ModelAmmoBag MODEL = new ModelAmmoBag(ModelAmmoBag.createBodyLayer().bakeRoot());

   AmmoBagRenderer() {
   }

   @Override
   public boolean test(Player player, HeroIteration iter) {
      ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
      return Vars.EQUIPPED_AMMO_BAG.get(player) != -1 && (stack.isEmpty() || stack.getItem() != ModItems.ammoBag);
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, ModelBipedMultiLayer model, float partialTicks) {
      return new float[3];
   }

   @Override
   public void render(Player player, HeroIteration iter, ModelBipedMultiLayer model, RenderEquipmentEvent event, float partialTicks, PoseStack pose, MultiBufferSource buffers) {
      TexturePair texture = TexturePair.of(TEXTURE);
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, player);
         if (renderer != null && !renderer.shouldRenderDefaultModel(player, iter, true)) {
            // NOTA: truque textureOffsetY -256 do original omitido (sem equivalente ModelPart)
         }

         // NOTA: LiveryRenderer.getLivery(player, renderer, "AMMO_BAG") adiado (lote livery)
      }

      // NOTA: glDisable(GL_RESCALE_NORMAL) sem equivalente no pipeline 1.21
      model.body.translateAndRotate(pose);
      texture.render(pose, buffers, packedLight(player), OverlayTexture.NO_OVERLAY, (consumer, light) -> MODEL.render(pose, consumer, light, OverlayTexture.NO_OVERLAY, -1));
   }

   private static int packedLight(Player player) {
      int sky = player.level().getBrightness(LightLayer.SKY, player.blockPosition());
      int block = player.level().getBrightness(LightLayer.BLOCK, player.blockPosition());
      return sky << 20 | block << 4;
   }
}
