package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelRuptureScythe;
import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.client.render.item.LiveryItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemRuptureScythe (1.7.10): a foice de ruptura.
 *
 * <p>NOTA: o arco de energia estatica ao redor da lamina/cabo (ENERGY_CHARGE,
 * SHRenderHooks.renderEnergyStatic) nao foi portado — a funcao nao existe no
 * port e RenderPropEnergyManip real e do lote hero. Os pontos da lamina
 * ficam registrados aqui para o lote de efeitos.</p>
 */
public enum RenderItemRuptureScythe {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/ruptures_scythe.png");
   private static final ModelRuptureScythe MODEL = new ModelRuptureScythe(ModelRuptureScythe.createBodyLayer().bakeRoot());

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            pose.pushPose();
            switch (kind(context)) {
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  pose.translate(0.9F, 0.4F, 0.25F);
                  rotateDeg(pose, 80.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -20.0F, 1.0F, 0.0F, 0.0F);
                  pose.scale(1.2F, -1.2F, -1.2F);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 45.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 100.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 180.0F, 0.0F, 1.0F, 0.0F);
                  pose.translate(0.0F, 0.8F, 0.75F);
                  pose.scale(1.6F, 1.6F, 1.6F);
               }
               case GUI -> {
                  guiSetup(pose);
                  rotateDeg(pose, -45.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -40.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, -25.0F, 0.0F, 0.0F, 1.0F);
                  pose.scale(0.5F, -0.5F, -0.5F);
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  pose.translate(0.0F, 0.0F, -0.2F);
                  rotateDeg(pose, 90.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
               }
            }
            RenderItemRuptureScythe.renderScythe(pose, buffers, light, overlay, stack, holder());
            pose.popPose();
         }
      };
   }

   public static void renderScythe(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity) {
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, LiveryItemRenderer.RUPTURES_SCYTHE, TEXTURE,
         (consumer, l) -> MODEL.render(pose, consumer, l, overlay, -1));
   }
}
