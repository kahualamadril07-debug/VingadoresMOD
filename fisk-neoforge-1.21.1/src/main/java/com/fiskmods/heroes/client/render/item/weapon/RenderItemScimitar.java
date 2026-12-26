package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelScimitar;
import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.client.render.item.LiveryItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemScimitar (1.7.10): a cimitarra, arma nao-dual com
 * livery. EQUIPPED_SUIT do original nao tem equivalente builtin (NOTA:
 * camada de render do jogador, lote hero).
 */
public enum RenderItemScimitar {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/scimitar.png");
   private static final ModelScimitar MODEL = new ModelScimitar(ModelScimitar.createBodyLayer().bakeRoot());

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            pose.pushPose();
            switch (kind(context)) {
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 80.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 150.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, -10.0F, 0.0F, 0.0F, 1.0F);
                  pose.translate(0.1F, -0.03125F, -0.775F);
                  if (holder() instanceof Player p && p.isUsingItem()) {
                     pose.translate(0.3F, 0.1F, 0.0F);
                  }
                  pose.scale(0.7F, 0.7F, 0.7F);
                  renderScimitar(pose, buffers, light, overlay, stack, holder());
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 85.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 150.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, -2.0F, 0.0F, 0.0F, 1.0F);
                  pose.translate(0.0625F, -0.05F, -0.725F);
                  if (holder() instanceof Player p && p.isUsingItem()) {
                     pose.translate(0.05F, 0.1F, 0.0F);
                     rotateDeg(pose, -20.0F, 1.0F, 0.0F, 0.0F);
                  }
                  pose.scale(0.75F, 0.75F, 0.75F);
                  renderScimitar(pose, buffers, light, overlay, stack, holder());
               }
               case GUI -> {
                  guiSetup(pose);
                  pose.translate(4.5F, 10.5F, 0.0F);
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -42.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, -20.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, 5.0F, 1.0F, 0.0F, 0.0F);
                  pose.scale(10.0F, 10.0F, 10.0F);
                  renderScimitar(pose, buffers, light, overlay, stack, holder());
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 90.0F, 0.0F, 0.0F, 1.0F);
                  pose.translate(0.0F, -0.35F, 0.0F);
                  pose.scale(1.2F, -1.2F, -1.2F);
                  renderScimitar(pose, buffers, light, overlay, stack, holder());
               }
            }
            pose.popPose();
         }

         private void renderScimitar(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity) {
            RenderItemScimitar.renderScimitar(pose, buffers, light, overlay, stack, entity);
         }
      };
   }

   public static void renderScimitar(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity) {
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, LiveryItemRenderer.SCIMITAR, TEXTURE,
         (consumer, l) -> MODEL.render(pose, consumer, l, overlay, -1));
   }
}
