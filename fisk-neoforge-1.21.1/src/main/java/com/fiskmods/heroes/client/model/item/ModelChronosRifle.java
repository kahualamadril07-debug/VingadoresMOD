package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelChronosRifle (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x32 fiel). */
public class ModelChronosRifle {
   public final ModelPart shape1;

   public ModelChronosRifle(ModelPart root) {
      this.shape1 = root.getChild("shape1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var shape1 = meshRoot.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 25).addBox(-10.0F, -1.0F, -1.0F, 10, 4, 2), PartPose.offsetAndRotation(0.0F, -3.0F, -10.0F, 0.0F, (float) (Math.PI / 2), 0.0F));
         var shape7 = shape1.addOrReplaceChild("shape7", CubeListBuilder.create().texOffs(24, 28).addBox(-2.5F, 0.0F, -1.0F, 5, 2, 2), PartPose.offsetAndRotation(0.0F, 2.5F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape8 = shape7.addOrReplaceChild("shape8", CubeListBuilder.create().texOffs(6, 20).addBox(-2.5F, 0.0F, -0.5F, 5, 1, 1), PartPose.offsetAndRotation(-5.0F, 0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape23 = shape1.addOrReplaceChild("shape23", CubeListBuilder.create().texOffs(0, 6).addBox(-3.0F, 0.0F, -1.0F, 3, 5, 2), PartPose.offsetAndRotation(-7.0F, 3.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 9)));
         var shape9 = shape1.addOrReplaceChild("shape9", CubeListBuilder.create().texOffs(18, 13).addBox(-6.0F, -1.0F, -1.0F, 6, 2, 2), PartPose.offsetAndRotation(-10.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape15 = shape9.addOrReplaceChild("shape15", CubeListBuilder.create().texOffs(0, 13).addBox(-2.0F, -1.0F, -1.5F, 2, 1, 3), PartPose.offsetAndRotation(1.2F, 0.86F, 0.0F, 0.0F, 0.0F, 0.40142572F));
               var shape16 = shape15.addOrReplaceChild("shape16", CubeListBuilder.create().texOffs(8, 6).addBox(0.0F, -1.0F, -0.5F, 10, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, -0.40142572F));
               var shape18 = shape15.addOrReplaceChild("shape18", CubeListBuilder.create().texOffs(12, 10).addBox(-7.0F, 0.0F, -1.0F, 7, 1, 2), PartPose.offsetAndRotation(-4.96F, -1.0F, 0.0F, 0.0F, 0.0F, -0.40142572F));
                  var shape19 = shape18.addOrReplaceChild("shape19", CubeListBuilder.create().texOffs(0, 20).addBox(0.0F, 0.0F, -1.0F, 2, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.40142572F));
               var shape21 = shape15.addOrReplaceChild("shape21", CubeListBuilder.create().texOffs(0, 18).addBox(-3.0F, -0.5F, -1.0F, 3, 1, 1), PartPose.offsetAndRotation(-2.0F, -0.5F, 1.5F, 0.0F, -0.16929694F, 0.0F));
               var shape17 = shape15.addOrReplaceChild("shape17", CubeListBuilder.create().texOffs(8, 6).addBox(0.0F, -1.0F, -0.5F, 10, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, -0.40142572F));
               var shape20 = shape15.addOrReplaceChild("shape20", CubeListBuilder.create().texOffs(0, 18).addBox(-3.0F, -0.5F, 0.0F, 3, 1, 1), PartPose.offsetAndRotation(-2.0F, -0.5F, -1.5F, 0.0F, 0.16929694F, 0.0F));
            var shape10 = shape9.addOrReplaceChild("shape10", CubeListBuilder.create().texOffs(36, 0).addBox(-5.0F, -1.0F, -1.0F, 5, 3, 2), PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var shape13 = shape10.addOrReplaceChild("shape13", CubeListBuilder.create().texOffs(33, 17).addBox(-1.5F, -2.0F, -0.2F, 3, 4, 1), PartPose.offsetAndRotation(-3.0F, 1.5F, -1.0F, 0.0F, 0.0F, 0.0F));
               var shape11 = shape10.addOrReplaceChild("shape11", CubeListBuilder.create().texOffs(33, 5).addBox(-2.0F, 0.0F, -1.0F, 4, 2, 2), PartPose.offsetAndRotation(-3.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                  var shape12 = shape11.addOrReplaceChild("shape12", CubeListBuilder.create().texOffs(27, 17).addBox(-1.0F, -4.0F, -1.0F, 1, 4, 2), PartPose.offsetAndRotation(2.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.4886922F));
               var shape14 = shape10.addOrReplaceChild("shape14", CubeListBuilder.create().texOffs(33, 17).addBox(-1.5F, -2.0F, -0.8F, 3, 4, 1), PartPose.offsetAndRotation(-3.0F, 1.5F, 1.0F, 0.0F, 0.0F, 0.0F));
         var shape24 = shape1.addOrReplaceChild("shape24", CubeListBuilder.create().texOffs(0, 23).addBox(-15.0F, -1.0F, -0.5F, 21, 1, 1), PartPose.offsetAndRotation(-6.0F, -0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape25 = shape24.addOrReplaceChild("shape25", CubeListBuilder.create().texOffs(8, 18).addBox(-2.0F, -1.0F, -0.5F, 4, 1, 1), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var shape26 = shape25.addOrReplaceChild("shape26", CubeListBuilder.create().texOffs(34, 13).addBox(-2.5F, -2.0F, -1.0F, 5, 2, 2), PartPose.offsetAndRotation(-0.4F, -0.9F, 0.0F, 0.0F, 0.0F, 0.0F));
                  var shape29 = shape26.addOrReplaceChild("shape29", CubeListBuilder.create().texOffs(46, 27).addBox(-0.17F, -1.0F, -1.0F, 3, 1, 2), PartPose.offsetAndRotation(3.2F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                     var shape30 = shape29.addOrReplaceChild("shape30", CubeListBuilder.create().texOffs(38, 28).addBox(0.0F, 0.0F, -1.0F, 3, 1, 2), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.33964106F));
                  var shape27 = shape26.addOrReplaceChild("shape27", CubeListBuilder.create().texOffs(44, 23).addBox(-1.0F, -0.5F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-2.5F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                     var shape28 = shape27.addOrReplaceChild("shape28", CubeListBuilder.create().texOffs(46, 23).addBox(-2.0F, -1.0F, -1.0F, 2, 2, 2), PartPose.offsetAndRotation(-0.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                  var shape31 = shape26.addOrReplaceChild("shape31", CubeListBuilder.create().texOffs(12, 13).addBox(0.0F, 0.0F, -0.5F, 2, 3, 1), PartPose.offsetAndRotation(2.5F, -2.0F, 0.0F, 0.0F, 0.0F, 0.40142572F));
         var shape32 = shape1.addOrReplaceChild("shape32", CubeListBuilder.create().texOffs(0, 3).addBox(0.0F, -1.0F, -0.5F, 16, 2, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape33 = shape32.addOrReplaceChild("shape33", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -0.5F, -1.0F, 16, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var shape34 = shape33.addOrReplaceChild("shape34", CubeListBuilder.create().texOffs(41, 17).addBox(-1.0F, -3.0F, -1.2F, 1, 3, 1), PartPose.offsetAndRotation(15.5F, -0.5F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI * 2.0 / 9.0)));
                  var shape35 = shape34.addOrReplaceChild("shape35", CubeListBuilder.create().texOffs(41, 17).addBox(-1.0F, -3.0F, 0.2F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape37 = shape32.addOrReplaceChild("shape37", CubeListBuilder.create().texOffs(43, 19).addBox(0.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(16.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape36 = shape32.addOrReplaceChild("shape36", CubeListBuilder.create().texOffs(12, 8).addBox(-5.0F, -0.5F, -0.5F, 10, 1, 1), PartPose.offsetAndRotation(7.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape2 = shape1.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(32, 9).addBox(0.0F, -1.0F, -1.0F, 5, 2, 2), PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape3 = shape2.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(36, 25).addBox(-0.12F, -1.0F, -1.0F, 4, 1, 2), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var shape4 = shape3.addOrReplaceChild("shape4", CubeListBuilder.create().texOffs(24, 25).addBox(0.0F, -1.0F, -1.0F, 4, 1, 2), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.25481808F));
            var shape6 = shape2.addOrReplaceChild("shape6", CubeListBuilder.create().texOffs(1, 8).addBox(0.0F, -0.2F, -7.0F, 1, 1, 9), PartPose.offsetAndRotation(-1.0F, -0.7F, 1.0F, (float) (Math.PI / 2), 0.61086524F, (float) (Math.PI / 2)));
            var shape5 = shape2.addOrReplaceChild("shape5", CubeListBuilder.create().mirror().texOffs(1, 8).addBox(-1.0F, -0.8F, -2.0F, 1, 1, 9), PartPose.offsetAndRotation(-1.0F, -0.7F, -1.0F, (float) (Math.PI / 2), 0.61086524F, (float) (-Math.PI / 2)));
         var shape22 = shape1.addOrReplaceChild("shape22", CubeListBuilder.create().texOffs(19, 17).addBox(0.0F, -4.0F, -1.0F, 2, 4, 2), PartPose.offsetAndRotation(-10.0F, 3.0F, 0.0F, 0.0F, 0.0F, -0.9948377F));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
