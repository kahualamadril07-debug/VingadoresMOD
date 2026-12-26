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
 * Port fiel de ModelGrapplingHook (1.7.10): gancho do detonador/grapple.
 * NOTA (1.21.1): ModelRenderer vira ModelPart via LayerDefinition (64x32
 * fiel, espelhos field_78809_i via CubeListBuilder.mirror); o render(float)
 * original ajustava rotateAngleX das extensões pelo timer e fixava 0.0625F.
 */
public class ModelGrapplingHook {
   private final ModelPart root;
   private final ModelPart extension1_1;
   private final ModelPart extension2_1;
   private final ModelPart extension3_1;

   public ModelGrapplingHook(ModelPart root) {
      this.root = root;
      this.extension1_1 = root.getChild("extension1_1");
      this.extension2_1 = root.getChild("extension2_1");
      this.extension3_1 = root.getChild("extension3_1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      var main = root.addOrReplaceChild("main", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, 0.0F, -0.5F, 1, 5, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var extension3_1 = main.addOrReplaceChild("extension3_1", CubeListBuilder.create().texOffs(4, 0).addBox(-0.5F, -1.0F, -4.0F, 1, 1, 4), PartPose.offsetAndRotation(0.0F, 1.7F, 0.0F, 0.0F, (float) (-Math.PI * 2.0 / 3.0), 0.0F));
            var extension3_2 = extension3_1.addOrReplaceChild("extension3_2", CubeListBuilder.create().texOffs(0, 8).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 2), PartPose.offsetAndRotation(0.5F, -0.8F, -4.0F, (float) (Math.PI / 6), 0.61086524F, (float) (Math.PI / 6)));
            var extension3_3 = extension3_1.addOrReplaceChild("extension3_3", CubeListBuilder.create().texOffs(0, 8).mirror().addBox(0.0F, 0.0F, 0.0F, 1, 1, 2), PartPose.offsetAndRotation(-0.5F, -0.8F, -4.0F, (float) (Math.PI / 6), -0.61086524F, (float) (-Math.PI / 6)));
         var extension2_1 = main.addOrReplaceChild("extension2_1", CubeListBuilder.create().texOffs(4, 0).addBox(-0.5F, -1.0F, -4.0F, 1, 1, 4), PartPose.offsetAndRotation(0.0F, 1.7F, 0.0F, 0.0F, (float) (Math.PI * 2.0 / 3.0), 0.0F));
            var extension2_2 = extension2_1.addOrReplaceChild("extension2_2", CubeListBuilder.create().texOffs(0, 8).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 2), PartPose.offsetAndRotation(0.5F, -0.8F, -4.0F, (float) (Math.PI / 6), 0.61086524F, (float) (Math.PI / 6)));
            var extension2_3 = extension2_1.addOrReplaceChild("extension2_3", CubeListBuilder.create().texOffs(0, 8).mirror().addBox(0.0F, 0.0F, 0.0F, 1, 1, 2), PartPose.offsetAndRotation(-0.5F, -0.8F, -4.0F, (float) (Math.PI / 6), -0.61086524F, (float) (-Math.PI / 6)));
         var extension1_1 = main.addOrReplaceChild("extension1_1", CubeListBuilder.create().texOffs(4, 0).addBox(-0.5F, -1.0F, -4.0F, 1, 1, 4), PartPose.offsetAndRotation(0.0F, 1.7F, 0.0F, 0.0F, 0.0F, 0.0F));
            var extension1_2 = extension1_1.addOrReplaceChild("extension1_2", CubeListBuilder.create().texOffs(0, 8).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 2), PartPose.offsetAndRotation(0.5F, -0.8F, -4.0F, (float) (Math.PI / 6), 0.61086524F, (float) (Math.PI / 6)));
            var extension1_3 = extension1_1.addOrReplaceChild("extension1_3", CubeListBuilder.create().texOffs(0, 8).mirror().addBox(0.0F, 0.0F, 0.0F, 1, 1, 2), PartPose.offsetAndRotation(-0.5F, -0.8F, -4.0F, (float) (Math.PI / 6), -0.61086524F, (float) (-Math.PI / 6)));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color, float grappleTimer) {
      float f = 1.0F - grappleTimer;
      this.extension1_1.xRot = 0.5F + 1.2F * f;
      this.extension2_1.xRot = 0.5F + 1.2F * f;
      this.extension3_1.xRot = 0.5F + 1.2F * f;
      poseStack.pushPose();
      poseStack.scale(0.0625F, 0.0625F, 0.0625F);
      this.root.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
   }
}
