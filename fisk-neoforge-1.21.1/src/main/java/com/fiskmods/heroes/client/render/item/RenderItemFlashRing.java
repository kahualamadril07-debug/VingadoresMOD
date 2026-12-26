package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.model.item.ModelFlashRing;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.ItemFlashRing;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderItemFlashRing (1.7.10): o anel do Flash com o raio
 * visivel quando nao contem heroi, e o icone da peca central do heroi
 * contido sobre o anel quando contem.
 */
public enum RenderItemFlashRing {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/the_flash_ring.png");
   private static final ModelFlashRing MODEL = new ModelFlashRing(ModelFlashRing.createBodyLayer().bakeRoot());

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            HeroIteration iter = ItemFlashRing.getContainedHero(stack);
            MODEL.lightningBolt1.visible = iter == null;
            Ctx kind = kind(context);
            pose.pushPose();
            VertexConsumer consumer = modelTexture(buffers, TEXTURE);
            switch (kind) {
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  pose.translate(0.7F, 0.4F, 0.2F);
                  rotateDeg(pose, -5.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 210.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                  Minecraft mc = Minecraft.getInstance();
                  float pitch = mc.player != null ? mc.player.getXRot() : 0.0F;
                  float angle = 70.0F * Mth.sin(Math.max(pitch / 90.0F, 0.0F));
                  pose.mulPose(new Quaternionf().rotateAxisAngle((float)Math.toRadians(angle), -1.0F, 1.0F, 1.0F).normalize());
                  float s = 0.75F;
                  pose.scale(s, s, s);
                  MODEL.render(pose, consumer, light, overlay, -1);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 15.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, -79.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, -105.0F, 1.0F, 0.0F, 0.0F);
                  pose.translate(0.2125F, -0.185F, 0.325F);
                  float s = 0.4F;
                  pose.scale(s, s, s);
                  MODEL.render(pose, consumer, light, overlay, -1);
               }
               case GUI -> {
                  guiSetup(pose);
                  rotateDeg(pose, 45.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 40.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 180.0F, 0.0F, 1.0F, 0.0F);
                  pose.translate(0.0F, 0.4F, 0.0F);
                  float s = 2.75F;
                  pose.scale(s, -s, -s);
                  MODEL.render(pose, consumer, light, overlay, -1);
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 90.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
                  pose.translate(0.0F, 0.2F, 0.0F);
                  pose.scale(1.0F, -1.0F, -1.0F);
                  MODEL.render(pose, consumer, light, overlay, -1);
               }
            }
            if (iter != null) {
               ItemStack item = iter.createArmor(iter.hero.getCorePieceOfSet());
               if (item != null) {
                  rotateDeg(pose, -90.0F, 1.0F, 0.0F, 0.0F);
                  pose.translate(0.0F, 0.0F, -0.0625F);
                  VertexConsumer sprite = modelTexture(buffers, itemTexture(item));
                  if (kind == Ctx.GUI) {
                     float s = 0.01171875F;
                     pose.scale(-s, -s, s);
                     drawTexturedQuad(pose, sprite, light, overlay, -8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
                  } else {
                     float s = 0.1875F;
                     pose.scale(s, s, s);
                     pose.translate(-0.5F, -0.5F, 0.0F);
                     drawTexturedQuad(pose, sprite, light, overlay, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
                  }
               }
            }
            pose.popPose();
         }
      };
   }
}
