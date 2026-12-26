package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelBeretta93R (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (32x32 fiel). */
public class ModelBeretta93R {
   public final ModelPart root;
   public final ModelPart chamber;
   public final ModelPart hammer;
   public final ModelPart cube_r3;

   public ModelBeretta93R(ModelPart root) {
      this.root = root.getChild("root");
      this.chamber = root.getChild("root").getChild("shape3").getChild("shape12").getChild("chamber");
      this.hammer = root.getChild("root").getChild("shape3").getChild("shape8").getChild("hammer");
      this.cube_r3 = root.getChild("root").getChild("shape18").getChild("shape10").getChild("handle2").getChild("cube_r3");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var root = meshRoot.addOrReplaceChild("root", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape2 = root.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -0.25F, 2.0859F, -0.7854F, 0.0F, 0.0F));
            var shape27 = shape2.addOrReplaceChild("shape27", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape3 = root.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(1.0F, -2.05F, -2.2141F, 0.0F, 0.0F, 0.0F));
            var shape4 = shape3.addOrReplaceChild("shape4", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.5F, -0.1F, -5.5F, 0.0F, 0.0F, 0.0F));
               var Box_r1 = shape4.addOrReplaceChild("Box_r1", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.5F, 0.85F, 0.0117F, 0.0F, 0.0F, 0.7854F));
               var shape5 = shape4.addOrReplaceChild("shape5", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.4F, 0.2F, 1.5F, 0.0F, 0.0F, 0.0F));
               var shape6 = shape4.addOrReplaceChild("shape6", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.6F, 0.2F, 1.5F, 0.0F, 0.0F, 0.0F));
               var shape7 = shape4.addOrReplaceChild("shape7", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 1.4F, 1.0F, 0.0F, 0.0F, 0.0F));
            var shape8 = shape3.addOrReplaceChild("shape8", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
               var hammer = shape8.addOrReplaceChild("hammer", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-1.0F, 1.8483F, 2.5747F, -0.5236F, 0.0F, 0.0F));
                  var Box_r2 = hammer.addOrReplaceChild("Box_r2", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.1401F, -0.1058F, -0.6981F, 0.0F, 0.0F));
            var shape12 = shape3.addOrReplaceChild("shape12", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 1.0F, -4.0F, 0.0F, 0.0F, 0.0F));
               var chamber = shape12.addOrReplaceChild("chamber", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-1.0F, 0.1519F, 6.462F, 0.0F, 0.0F, 0.0F));
                  var cube_r1 = chamber.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-1.0F, -1.1519F, 1.038F, 0.3272F, 0.0F, 0.0F));
         var shape18 = root.addOrReplaceChild("shape18", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(1.0F, -2.05F, -0.7141F, -0.4363F, 0.0F, 0.0F));
            var shape10 = shape18.addOrReplaceChild("shape10", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.5F, 1.0F, 0.5F, 0.4189F, 0.0F, 0.0F));
               var cube_r2 = shape10.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 2.7071F, 0.5355F, -0.7854F, 0.0F, 0.0F));
               var handle2 = shape10.addOrReplaceChild("handle2", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.5F, 0.9572F, -3.7054F, 0.0F, 0.0F, 0.0F));
                  var cube_r3 = handle2.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -0.0195F, 0.0039F, -0.7854F, 0.0F, 0.0F));
            var shape9 = shape18.addOrReplaceChild("shape9", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.5F, 2.0F, 0.0F, 0.1745F, 0.0F, 0.0F));
            var shape11 = shape18.addOrReplaceChild("shape11", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-2.02F, 1.7F, 0.3F, 0.6109F, 0.0F, 0.0F));
               var shape13 = shape11.addOrReplaceChild("shape13", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.02F, 1.5F, 2.0F, 0.1745F, 0.0F, 0.0F));
                  var shape14 = shape13.addOrReplaceChild("shape14", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.03F, 2.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
                     var shape15 = shape14.addOrReplaceChild("shape15", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.01F, 0.0F, -2.4F, 0.0F, 0.0F, 0.0F));
            var shape16 = shape18.addOrReplaceChild("shape16", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.02F, 1.7F, 0.3F, 0.6109F, 0.0F, 0.0F));
               var shape17 = shape16.addOrReplaceChild("shape17", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.02F, 1.5F, 2.0F, 0.1745F, 0.0F, 0.0F));
                  var shape20 = shape17.addOrReplaceChild("shape20", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.03F, 2.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
                     var shape19 = shape20.addOrReplaceChild("shape19", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.01F, 0.0F, -2.4F, 0.0F, 0.0F, 0.0F));
         var bone = root.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 5.25F, 0.0859F, 0.0F, 0.0F, 0.0F));
            var cube_r4 = bone.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.25F, -1.6406F, -0.5F, 0.1745F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 32, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color, float flash, float handle) {
      float x = (float) Math.sin(Math.PI * flash * flash);
      this.chamber.z = 6.462F + x * 3.0F;
      this.hammer.xRot = -0.5236F - (float) Math.log1p(x * 20.0F) * 0.325F;
      this.cube_r3.xRot = -0.7854F * (1.0F + handle * 0.98F);
      this.root.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
