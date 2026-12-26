package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelThrowingStar (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (16x16 fiel). */
public class ModelThrowingStar {
   public final ModelPart shape1;

   public ModelThrowingStar(ModelPart root) {
      this.shape1 = root.getChild("shape1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var shape1 = meshRoot.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 2, 7, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape2 = shape1.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 2, 1), PartPose.offsetAndRotation(-1.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.35953784F));
            var shape3 = shape2.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, -0.83775806F));
         var shape18 = shape1.addOrReplaceChild("shape18", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(0.0F, -1.0F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(1.0F, 1.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
            var shape19 = shape18.addOrReplaceChild("shape19", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 4, 1), PartPose.offsetAndRotation(2.0F, -1.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 12)));
               var shape20 = shape19.addOrReplaceChild("shape20", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(0.0F, -1.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(1.0F, 4.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
                  var shape21 = shape20.addOrReplaceChild("shape21", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(3.0F, -1.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 9)));
                     var shape22 = shape21.addOrReplaceChild("shape22", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-3.0F, -3.0F, -0.5F, 3, 3, 1), PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.13788101F));
                        var shape23 = shape22.addOrReplaceChild("shape23", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, -6.0F, -0.5F, 2, 6, 1), PartPose.offsetAndRotation(-1.0F, -3.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 9)));
                           var shape24 = shape23.addOrReplaceChild("shape24", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(0.0F, -7.0F, -0.5F, 1, 7, 1), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
            var shape25 = shape18.addOrReplaceChild("shape25", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(-0.3F, -1.3F, 0.0F, 0.0F, 0.0F, -0.4712389F));
               var shape28 = shape25.addOrReplaceChild("shape28", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(1.0F, 0.5F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 9)));
               var shape26 = shape25.addOrReplaceChild("shape26", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 9)));
                  var shape27 = shape26.addOrReplaceChild("shape27", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(0.0F, -5.5F, -0.5F, 1, 10, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.21293017F));
         var shape6 = shape1.addOrReplaceChild("shape6", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -3.5F, -0.5F, 2, 4, 1), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape4 = shape1.addOrReplaceChild("shape4", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 2, 1), PartPose.offsetAndRotation(1.0F, 4.0F, 0.0F, 0.0F, 0.0F, -0.36128315F));
            var shape5 = shape4.addOrReplaceChild("shape5", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.83775806F));
         var shape7 = shape1.addOrReplaceChild("shape7", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -1.0F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(-1.0F, 1.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 6)));
            var shape14 = shape7.addOrReplaceChild("shape14", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, 0.0F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(0.3F, -1.3F, 0.0F, 0.0F, 0.0F, 0.4712389F));
               var shape15 = shape14.addOrReplaceChild("shape15", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, 0.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 9)));
                  var shape16 = shape15.addOrReplaceChild("shape16", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -5.5F, -0.5F, 1, 10, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.21293017F));
               var shape17 = shape14.addOrReplaceChild("shape17", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, 0.0F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.5F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 9)));
            var shape8 = shape7.addOrReplaceChild("shape8", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 4, 1), PartPose.offsetAndRotation(-2.0F, -1.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 12)));
               var shape9 = shape8.addOrReplaceChild("shape9", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -1.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(-1.0F, 4.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
                  var shape10 = shape9.addOrReplaceChild("shape10", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, 0.0F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(-3.0F, -1.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 9)));
                     var shape11 = shape10.addOrReplaceChild("shape11", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -3.0F, -0.5F, 3, 3, 1), PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.13788101F));
                        var shape12 = shape11.addOrReplaceChild("shape12", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -6.0F, -0.5F, 2, 6, 1), PartPose.offsetAndRotation(1.0F, -3.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 9)));
                           var shape13 = shape12.addOrReplaceChild("shape13", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -7.0F, -0.5F, 1, 7, 1), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
      return LayerDefinition.create(mesh, 16, 16);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
