package com.fiskmods.heroes.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.fiskmods.heroes.client.model.tile.ModelCreetleJar;
import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.common.tileentity.TileEntityCreetleJar;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderCreetleJar (1.7.10): jarra com o creetle dentro.
 * NOTA (1.21.1): o nametag ao mirar (SHReflection.renderNametag) fica adiado
 * (lote entity); o renderer do creetle entra no lote entity tambem.
 */
public class RenderCreetleJar extends BlockEntityRenderer<TileEntityCreetleJar> {
   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tiles/creetle_jar.png");
   public static final ModelCreetleJar MODEL = new ModelCreetleJar(ModelCreetleJar.createBodyLayer().bakeRoot());

   public RenderCreetleJar(BlockEntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(TileEntityCreetleJar tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      poseStack.pushPose();
      poseStack.translate(0.5F, 1.5F, 0.5F);
      poseStack.scale(-1.0F, -1.0F, 1.0F);
      MODEL.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), packedLight, packedOverlay, -1);
      poseStack.scale(-1.0F, -1.0F, 1.0F);
      poseStack.translate(0.0F, -1.5F, 0.0F);
      EntityCreetle creetle = tile.getCreetle();
      if (creetle != null) {
         float yaw = SHRenderHelper.interpolate(creetle.getYRot(), creetle.yRotO);
         float scale = tile.getScale();
         poseStack.pushPose();
         poseStack.scale(scale, scale, scale);
         EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
         if (dispatcher.getRenderer(creetle) != null) {
            dispatcher.render(creetle, 0.0, 0.0, 0.0, yaw, partialTicks, poseStack, bufferSource, packedLight);
         }
         poseStack.popPose();
      }

      poseStack.popPose();
   }
}
