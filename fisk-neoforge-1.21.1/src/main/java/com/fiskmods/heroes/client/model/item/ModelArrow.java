package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Port fiel de ModelArrow (1.7.10): flecha truque (cabo, penas e ponta).
 * NOTA (1.21.1): ModelRenderer vira ModelPart via LayerDefinition (64x32
 * fiel, hierarquia preservada). O render(scale) original (0.0625F) e os
 * squash glScaled por grupo (ponta 0.3/0.4/0.15, penas 0.2/0.5/0.2, cabo
 * 0.3/1/0.3 em torno dos pivôs) viram push/escala/pop na PoseStack; a
 * visibilidade da ponta (showModel) usa ModelPart.visible fielmente.
 */
public class ModelArrow {
   public final ModelPart arrowHeadBase;
   private final ModelPart featherMain1;
   private final ModelPart featherMain2;
   private final ModelPart featherMain3;
   private final ModelPart stick;

   public ModelArrow(ModelPart root) {
      this.arrowHeadBase = root.getChild("arrowHeadBase");
      this.featherMain1 = root.getChild("featherMain1");
      this.featherMain2 = root.getChild("featherMain2");
      this.featherMain3 = root.getChild("featherMain3");
      this.stick = root.getChild("stick");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      var arrowHeadBase = root.addOrReplaceChild("arrowHeadBase", CubeListBuilder.create().texOffs(4, 0).addBox(-0.5F, -3.0F, -1.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var arrowHeadFront = arrowHeadBase.addOrReplaceChild("arrowHeadFront", CubeListBuilder.create().texOffs(4, 5).addBox(-0.5F, -5.0F, -1.0F, 1, 5, 1), PartPose.offsetAndRotation(0.0F, -2.85F, 0.0F, -0.09599311F, 0.0F, 0.0F));
         var arrowHeadMiddle3 = arrowHeadBase.addOrReplaceChild("arrowHeadMiddle3", CubeListBuilder.create().texOffs(8, 12).addBox(-1.0F, -2.0F, -0.5F, 2, 2, 1), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var arrowHeadTip = arrowHeadBase.addOrReplaceChild("arrowHeadTip", CubeListBuilder.create().texOffs(8, 0).addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, -7.8F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
         var arrowHeadSide1 = arrowHeadBase.addOrReplaceChild("arrowHeadSide1", CubeListBuilder.create().texOffs(8, 5).addBox(-0.5F, -6.0F, -0.5F, 1, 6, 1), PartPose.offsetAndRotation(-2.3F, -2.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 9)));
            var arrowHeadMiddle1 = arrowHeadSide1.addOrReplaceChild("arrowHeadMiddle1", CubeListBuilder.create().texOffs(11, 1).addBox(-0.5F, -4.0F, -0.5F, 1, 4, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, -0.06981317F, -0.06981317F));
            var arrowHeadLowerSide1 = arrowHeadSide1.addOrReplaceChild("arrowHeadLowerSide1", CubeListBuilder.create().texOffs(4, 11).addBox(-0.5F, 0.0F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(-0.22F, -0.45F, 0.0F, 0.0F, 0.0F, -1.2217305F));
         var arrowHeadSide2 = arrowHeadBase.addOrReplaceChild("arrowHeadSide2", CubeListBuilder.create().texOffs(8, 5).addBox(-0.5F, -6.0F, -0.5F, 1, 6, 1), PartPose.offsetAndRotation(2.3F, -2.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 9)));
            var arrowHeadLowerSide2 = arrowHeadSide2.addOrReplaceChild("arrowHeadLowerSide2", CubeListBuilder.create().texOffs(4, 11).addBox(-0.5F, 0.0F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(0.28F, -0.45F, 0.0F, 0.0F, 0.0F, 1.2217305F));
            var arrowHeadMiddle2 = arrowHeadSide2.addOrReplaceChild("arrowHeadMiddle2", CubeListBuilder.create().texOffs(11, 1).addBox(-0.5F, -4.0F, -0.5F, 1, 4, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, -0.06981317F, 0.06981317F));
         var arrowHeadBack = arrowHeadBase.addOrReplaceChild("arrowHeadBack", CubeListBuilder.create().texOffs(4, 5).addBox(-0.5F, -5.0F, 0.0F, 1, 5, 1), PartPose.offsetAndRotation(0.0F, -2.85F, 0.0F, 0.09599311F, 0.0F, 0.0F));
      var featherMain2 = root.addOrReplaceChild("featherMain2", CubeListBuilder.create().texOffs(4, 24).addBox(0.65F, -0.3F, -0.5F, 3, 7, 1), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, (float) (Math.PI * 2.0 / 3.0), 0.0F));
         var featherOuter2 = featherMain2.addOrReplaceChild("featherOuter2", CubeListBuilder.create().texOffs(4, 17).addBox(-0.9F, 0.0F, -0.5F, 2, 6, 1), PartPose.offsetAndRotation(2.6F, 0.0F, 0.0F, 0.0F, 0.0F, -0.29670596F));
         var featherTop2 = featherMain2.addOrReplaceChild("featherTop2", CubeListBuilder.create().texOffs(4, 15).addBox(-1.6F, -1.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(1.95F, 0.15F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 9)));
      var featherMain1 = root.addOrReplaceChild("featherMain1", CubeListBuilder.create().texOffs(4, 24).addBox(0.65F, -0.3F, -0.5F, 3, 7, 1), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var featherTop1 = featherMain1.addOrReplaceChild("featherTop1", CubeListBuilder.create().texOffs(4, 15).addBox(-1.6F, -1.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(1.95F, 0.15F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 9)));
         var featherOuter1 = featherMain1.addOrReplaceChild("featherOuter1", CubeListBuilder.create().texOffs(4, 17).addBox(-0.9F, 0.0F, -0.5F, 2, 6, 1), PartPose.offsetAndRotation(2.6F, 0.0F, 0.0F, 0.0F, 0.0F, -0.29670596F));
      var featherMain3 = root.addOrReplaceChild("featherMain3", CubeListBuilder.create().texOffs(4, 24).addBox(0.65F, -0.3F, -0.5F, 3, 7, 1), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, (float) (-Math.PI * 2.0 / 3.0), 0.0F));
         var featherTop3 = featherMain3.addOrReplaceChild("featherTop3", CubeListBuilder.create().texOffs(4, 15).addBox(-1.6F, -1.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(1.95F, 0.15F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 9)));
         var featherOuter3 = featherMain3.addOrReplaceChild("featherOuter3", CubeListBuilder.create().texOffs(4, 17).addBox(-0.9F, 0.0F, -0.5F, 2, 6, 1), PartPose.offsetAndRotation(2.6F, 0.0F, 0.0F, 0.0F, 0.0F, -0.29670596F));
      var stick = root.addOrReplaceChild("stick", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -9.0F, -0.5F, 1, 18, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 64, 32);
   }

   private static void squashRender(PoseStack poseStack, ModelPart part, float px, float py, float pz, float sx, float sy, float sz, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      poseStack.pushPose();
      poseStack.translate(px, py, pz);
      poseStack.scale(sx, sy, sz);
      poseStack.translate(-px, -py, -pz);
      part.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
   }

   public void renderHead(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      poseStack.pushPose();
      poseStack.scale(0.0625F, 0.0625F, 0.0625F);
      squashRender(poseStack, this.arrowHeadBase, 0.0F, -9.0F, 0.0F, 0.3F, 0.4F, 0.15F, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.renderHead(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.pushPose();
      poseStack.scale(0.0625F, 0.0625F, 0.0625F);
      squashRender(poseStack, this.featherMain2, 0.0F, 4.0F, 0.0F, 0.2F, 0.5F, 0.2F, consumer, packedLight, packedOverlay, color);
      squashRender(poseStack, this.featherMain1, 0.0F, 4.0F, 0.0F, 0.2F, 0.5F, 0.2F, consumer, packedLight, packedOverlay, color);
      squashRender(poseStack, this.featherMain3, 0.0F, 4.0F, 0.0F, 0.2F, 0.5F, 0.2F, consumer, packedLight, packedOverlay, color);
      squashRender(poseStack, this.stick, 0.0F, 0.0F, 0.0F, 0.3F, 1.0F, 0.3F, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
   }
}
