package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelGrapplingGun (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (32x32 fiel). */
public class ModelGrapplingGun {
   public final ModelPart shape1;

   public ModelGrapplingGun(ModelPart root) {
      this.shape1 = root.getChild("shape1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var shape1 = meshRoot.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, 0.0F, 2, 5, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, (float) (Math.PI * 2.0 / 9.0), 0.0F, 0.0F));
         var shape2 = shape1.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(0, 12).addBox(-1.0F, -2.0F, -1.0F, 2, 2, 1), PartPose.offsetAndRotation(0.0F, 5.0F, 0.4F, 0.0F, 0.0F, 0.0F));
            var shape4 = shape2.addOrReplaceChild("shape4", CubeListBuilder.create().texOffs(6, 0).addBox(-1.0F, -1.0F, -1.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, (float) (-Math.PI / 9), 0.0F, 0.0F));
            var shape3 = shape2.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(17, 6).addBox(-1.0F, -2.0F, 0.0F, 2, 2, 1), PartPose.offsetAndRotation(0.0F, -2.0F, -1.0F, -0.33161256F, 0.0F, 0.0F));
         var shape5 = shape1.addOrReplaceChild("shape5", CubeListBuilder.create().texOffs(7, 6).addBox(-0.5F, 0.0F, 0.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, -0.5F, -0.3F, -0.33161256F, 0.0F, 0.0F));
         var shape7 = shape1.addOrReplaceChild("shape7", CubeListBuilder.create().texOffs(6, 4).addBox(-1.5F, -3.0F, -3.9F, 3, 3, 5), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, (float) (-Math.PI * 2.0 / 9.0), 0.0F, 0.0F));
            var shape8 = shape7.addOrReplaceChild("shape8", CubeListBuilder.create().texOffs(0, 21).addBox(-1.0F, -1.0F, -2.0F, 2, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.5F, 0.33161256F, 0.0F, 0.0F));
               var shape9 = shape8.addOrReplaceChild("shape9", CubeListBuilder.create().texOffs(5, 17).addBox(-1.0F, -2.0F, -7.0F, 2, 2, 7), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, -0.33161256F, 0.0F, 0.0F));
            var shape11 = shape7.addOrReplaceChild("shape11", CubeListBuilder.create().texOffs(14, 12).addBox(-1.0F, 0.0F, -2.0F, 2, 3, 2), PartPose.offsetAndRotation(0.0F, -3.7F, 0.7F, 0.715585F, 0.0F, 0.0F));
               var shape12 = shape11.addOrReplaceChild("shape12", CubeListBuilder.create().texOffs(8, 12).addBox(-1.0F, -4.0F, -1.0F, 2, 4, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.8552113F, 0.0F, 0.0F));
                  var shape13 = shape12.addOrReplaceChild("shape13", CubeListBuilder.create().texOffs(10, 0).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 2), PartPose.offsetAndRotation(0.0F, 0.3F, -1.3F, 0.8552113F, 0.0F, 0.0F));
                     var shape14 = shape13.addOrReplaceChild("shape14", CubeListBuilder.create().mirror().texOffs(10, 0).addBox(-0.8F, -1.0F, -1.0F, 2, 2, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                        var shape15 = shape14.addOrReplaceChild("shape15", CubeListBuilder.create().texOffs(10, 0).addBox(-1.2F, -1.0F, -1.0F, 2, 2, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape10 = shape7.addOrReplaceChild("shape10", CubeListBuilder.create().texOffs(0, 15).addBox(-1.0F, -1.0F, -4.0F, 2, 2, 4), PartPose.offsetAndRotation(0.0F, -2.45F, -3.3F, 0.0F, 0.0F, 0.0F));
         var shape6 = shape1.addOrReplaceChild("shape6", CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -4.0F, -1.0F, 2, 4, 1), PartPose.offsetAndRotation(0.0F, 4.55F, 2.0F, (float) (-Math.PI / 18), 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 32, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
