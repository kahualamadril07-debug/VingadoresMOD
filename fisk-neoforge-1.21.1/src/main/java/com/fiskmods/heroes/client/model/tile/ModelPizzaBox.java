package com.fiskmods.heroes.client.model.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelPizzaBox (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x32 fiel). */
public class ModelPizzaBox {
   private final ModelPart shape3;
   private final ModelPart shape4;
   private final ModelPart shape5;
   private final ModelPart shape6;
   private final ModelPart shape8;
   private final ModelPart shape10;
   private final ModelPart shape1;

   public ModelPizzaBox(ModelPart root) {
      this.shape3 = root.getChild("shape1").getChild("shape3");
      this.shape4 = root.getChild("shape1").getChild("shape3").getChild("shape4");
      this.shape5 = root.getChild("shape1").getChild("shape3").getChild("shape4").getChild("shape5");
      this.shape6 = root.getChild("shape1").getChild("shape3").getChild("shape4").getChild("shape6");
      this.shape8 = root.getChild("shape1").getChild("shape8");
      this.shape10 = root.getChild("shape1").getChild("shape10");
      this.shape1 = root.getChild("shape1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      var shape1 = root.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(-14, 0).addBox(-7.0F, 0.0F, -7.0F, 14, 0, 14), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape8 = shape1.addOrReplaceChild("shape8", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, -2.0F, -7.0F, 0, 2, 14), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.08726646F));
            var shape9 = shape8.addOrReplaceChild("shape9", CubeListBuilder.create().texOffs(28, 18).addBox(0.0F, -2.0F, 0.0F, 2, 2, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, 0.0F, 0.08726646F, 0.0F));
         var shape3 = shape1.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(0, 18).addBox(-7.0F, -2.0F, 0.0F, 14, 2, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, -1.2217305F, 0.0F, 0.0F));
            var shape4 = shape3.addOrReplaceChild("shape4", CubeListBuilder.create().texOffs(14, 0).addBox(-7.0F, 0.0F, -14.0F, 14, 0, 14), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, -0.61086524F, 0.0F, 0.0F));
               var shape5 = shape4.addOrReplaceChild("shape5", CubeListBuilder.create().texOffs(28, 2).addBox(0.0F, 0.0F, -14.0F, 0, 2, 14), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
               var shape6 = shape4.addOrReplaceChild("shape6", CubeListBuilder.create().mirror().texOffs(28, 2).addBox(0.0F, 0.0F, -14.0F, 0, 2, 14), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
               var shape7 = shape4.addOrReplaceChild("shape7", CubeListBuilder.create().texOffs(28, 14).addBox(-7.0F, 0.0F, 0.0F, 14, 2, 0), PartPose.offsetAndRotation(0.0F, 0.0F, -14.0F, (float) (Math.PI / 18), 0.0F, 0.0F));
         var shape2 = shape1.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(0, 14).addBox(-7.0F, -2.0F, 0.0F, 14, 2, 0), PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.0F, 0.0F, 0.0F));
         var shape10 = shape1.addOrReplaceChild("shape10", CubeListBuilder.create().mirror().texOffs(0, 2).addBox(0.0F, -2.0F, -7.0F, 0, 2, 14), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.08726646F));
            var shape11 = shape10.addOrReplaceChild("shape11", CubeListBuilder.create().mirror().texOffs(28, 18).addBox(-2.0F, -2.0F, 0.0F, 2, 2, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, 0.0F, -0.08726646F, 0.0F));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color, float timer) {
      this.shape3.xRot = -1.2217305F * timer;
      this.shape4.xRot = -0.61086524F * timer;
      this.shape8.zRot = -0.08726646F * timer;
      this.shape10.zRot = 0.08726646F * timer;
      this.shape5.zRot = com.fiskmods.heroes.util.FiskMath.lerp(-0.08726646F, (float) (Math.PI / 18), timer);
      this.shape6.zRot = com.fiskmods.heroes.util.FiskMath.lerp(0.08726646F, (float) (-Math.PI / 18), timer);
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
