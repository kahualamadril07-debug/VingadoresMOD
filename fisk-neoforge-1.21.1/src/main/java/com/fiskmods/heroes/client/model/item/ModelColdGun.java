package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelColdGun (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x64 fiel). */
public class ModelColdGun {
   public final ModelPart shape1;

   public ModelColdGun(ModelPart root) {
      this.shape1 = root.getChild("shape1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var shape1 = meshRoot.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 22).addBox(-1.0F, -3.0F, -3.41F, 2, 3, 6), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape55 = shape1.addOrReplaceChild("shape55", CubeListBuilder.create().texOffs(39, 0).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(1.3F, -0.7F, -13.75F, 0.0F, 0.0F, (float) (Math.PI / 18)));
         var shape56 = shape1.addOrReplaceChild("shape56", CubeListBuilder.create().texOffs(39, 2).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.3F, -13.55F, 0.8552113F, 0.58817595F, 0.572468F));
         var shape57 = shape1.addOrReplaceChild("shape57", CubeListBuilder.create().texOffs(39, 2).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.1F, -1.5F, -13.55F, 0.8552113F, 0.58817595F, 0.572468F));
         var shape39 = shape1.addOrReplaceChild("shape39", CubeListBuilder.create().texOffs(31, 0).addBox(-2.0F, 0.0F, 0.0F, 2, 2, 2), PartPose.offsetAndRotation(0.0F, -4.0F, -14.22F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
         var shape6 = shape1.addOrReplaceChild("shape6", CubeListBuilder.create().texOffs(37, 0).addBox(0.0F, 0.0F, 0.0F, 1, 4, 6), PartPose.offsetAndRotation(-1.9F, -4.5F, -9.11F, 0.0F, 0.0F, 0.0F));
         var shape10 = shape1.addOrReplaceChild("shape10", CubeListBuilder.create().texOffs(45, 0).addBox(0.0F, 0.0F, 0.0F, 4, 3, 1), PartPose.offsetAndRotation(-2.0F, -4.6F, -2.8F, 0.0F, 0.0F, 0.0F));
            var shape11 = shape10.addOrReplaceChild("shape11", CubeListBuilder.create().texOffs(18, 20).addBox(0.01F, -2.0F, -1.0F, 4, 2, 1), PartPose.offsetAndRotation(0.0F, 3.0F, 1.0F, -0.43633232F, 0.0F, 0.0F));
            var shape12 = shape10.addOrReplaceChild("shape12", CubeListBuilder.create().texOffs(18, 14).addBox(0.0F, 0.0F, 0.0F, 4, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.94F, 0.0F, 0.0F, 0.0F));
               var shape13 = shape12.addOrReplaceChild("shape13", CubeListBuilder.create().texOffs(18, 17).addBox(0.01F, 0.0F, -1.0F, 4, 1, 1), PartPose.offsetAndRotation(0.0F, 1.0F, 1.0F, -0.43633232F, 0.0F, 0.0F));
         var shape3 = shape1.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(0, 33).addBox(0.0F, -0.4F, 0.0F, 2, 3, 4), PartPose.offsetAndRotation(-1.0F, -0.5F, -6.4F, 0.0F, 0.0F, 0.0F));
            var shape4 = shape3.addOrReplaceChild("shape4", CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, 0.0F, 0.0F, 3, 3, 5), PartPose.offsetAndRotation(-0.52F, 0.2F, 4.0F, 0.0F, 0.0F, 0.0F));
               var shape5 = shape4.addOrReplaceChild("shape5", CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, 0.0F, 0.0F, 3, 3, 5), PartPose.offsetAndRotation(0.04F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape2 = shape1.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(0, 57).addBox(0.0F, 0.0F, 0.0F, 3, 4, 3), PartPose.offsetAndRotation(-1.5F, -2.7F, -3.5F, (float) (Math.PI / 9), 0.0F, 0.0F));
         var shape9 = shape1.addOrReplaceChild("shape9", CubeListBuilder.create().texOffs(22, 34).addBox(0.0F, 0.0F, 0.0F, 2, 1, 6), PartPose.offsetAndRotation(-1.0F, -4.1F, -9.1F, 0.034906585F, 0.0F, 0.0F));
         var shape58 = shape1.addOrReplaceChild("shape58", CubeListBuilder.create().texOffs(39, 2).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(1.1F, -1.5F, -13.55F, 0.8552113F, 0.58817595F, 0.572468F));
         var shape54 = shape1.addOrReplaceChild("shape54", CubeListBuilder.create().texOffs(39, 0).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.3F, -0.7F, -13.75F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
         var shape26 = shape1.addOrReplaceChild("shape26", CubeListBuilder.create().texOffs(48, 26).addBox(0.0F, 0.0F, 0.0F, 1, 0, 5), PartPose.offsetAndRotation(-0.5F, -4.0F, -14.0F, 0.0F, 0.0F, 0.0F));
            var shape27 = shape26.addOrReplaceChild("shape27", CubeListBuilder.create().mirror().texOffs(33, 26).addBox(-1.0F, 0.0F, 0.0F, 1, 0, 5), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
               var shape28 = shape27.addOrReplaceChild("shape28", CubeListBuilder.create().mirror().texOffs(18, 26).addBox(-1.0F, 0.0F, 0.0F, 1, 0, 5), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                  var shape29 = shape28.addOrReplaceChild("shape29", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-2.0F, 0.01F, 0.0F, 2, 0, 5), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                  var shape30 = shape28.addOrReplaceChild("shape30", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.02F, 0.9F, 0.0F, 0.0F, 0.0F));
               var shape31 = shape27.addOrReplaceChild("shape31", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.02F, 0.9F, 0.0F, 0.0F, 0.0F));
            var shape32 = shape26.addOrReplaceChild("shape32", CubeListBuilder.create().texOffs(33, 26).addBox(0.0F, 0.0F, 0.0F, 1, 0, 5), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 6)));
               var shape33 = shape32.addOrReplaceChild("shape33", CubeListBuilder.create().texOffs(18, 26).addBox(0.0F, 0.0F, 0.0F, 1, 0, 5), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 6)));
                  var shape34 = shape33.addOrReplaceChild("shape34", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 2, 0, 5), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 6)));
                     var shape35 = shape34.addOrReplaceChild("shape35", CubeListBuilder.create().texOffs(0, 2).addBox(-1.02F, 0.0F, 0.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.9F, 0.0F, 0.0F, (float) (-Math.PI / 2)));
                  var shape36 = shape33.addOrReplaceChild("shape36", CubeListBuilder.create().mirror().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.02F, 0.9F, 0.0F, 0.0F, 0.0F));
               var shape37 = shape32.addOrReplaceChild("shape37", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.02F, 0.9F, 0.0F, 0.0F, 0.0F));
            var shape38 = shape26.addOrReplaceChild("shape38", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.02F, 0.9F, 0.0F, 0.0F, 0.0F));
         var shape7 = shape1.addOrReplaceChild("shape7", CubeListBuilder.create().mirror().texOffs(23, 0).addBox(-1.0F, 0.0F, 0.0F, 1, 4, 6), PartPose.offsetAndRotation(1.9F, -4.5F, -9.11F, 0.0F, 0.0F, 0.0F));
         var shape18 = shape1.addOrReplaceChild("shape18", CubeListBuilder.create().texOffs(31, 19).addBox(0.0F, 0.0F, 0.0F, 2, 2, 2), PartPose.offsetAndRotation(-1.0F, -1.8F, 6.2F, -0.43633232F, 0.0F, 0.0F));
            var shape25 = shape18.addOrReplaceChild("shape25", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -1.0F, 1, 2, 1), PartPose.offsetAndRotation(0.5F, 0.4F, -0.4F, -0.08726646F, 0.0F, 0.0F));
            var shape19 = shape18.addOrReplaceChild("shape19", CubeListBuilder.create().texOffs(0, 50).addBox(-0.02F, 0.0F, 0.0F, 2, 4, 2), PartPose.offsetAndRotation(0.0F, 1.7F, 0.3F, 0.61086524F, 0.0F, 0.0F));
               var shape20 = shape19.addOrReplaceChild("shape20", CubeListBuilder.create().texOffs(23, 0).addBox(0.0F, -2.0F, -1.0F, 2, 2, 1), PartPose.offsetAndRotation(0.0F, 4.0F, 2.0F, (float) (Math.PI / 3), 0.0F, 0.0F));
                  var shape21 = shape20.addOrReplaceChild("shape21", CubeListBuilder.create().texOffs(20, 35).addBox(-0.01F, -4.0F, 0.0F, 2, 4, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, (float) (Math.PI / 9), 0.0F, 0.0F));
                     var shape22 = shape21.addOrReplaceChild("shape22", CubeListBuilder.create().texOffs(13, 35).addBox(0.0F, -4.0F, 0.0F, 2, 4, 1), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, (float) (-Math.PI * 2.0 / 9.0), 0.0F, 0.0F));
                        var shape23 = shape22.addOrReplaceChild("shape23", CubeListBuilder.create().texOffs(13, 35).addBox(0.01F, -4.0F, 0.0F, 2, 4, 1), PartPose.offsetAndRotation(0.0F, 0.2F, 0.3F, (float) (-Math.PI / 18), 0.0F, 0.0F));
               var shape24 = shape19.addOrReplaceChild("shape24", CubeListBuilder.create().texOffs(0, 50).addBox(0.04F, 0.0F, 0.0F, 2, 4, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape8 = shape1.addOrReplaceChild("shape8", CubeListBuilder.create().texOffs(31, 15).addBox(0.0F, -1.0F, 0.0F, 2, 2, 2), PartPose.offsetAndRotation(-1.0F, -4.2F, -3.2F, 0.08726646F, 0.0F, 0.0F));
         var shape53 = shape1.addOrReplaceChild("shape53", CubeListBuilder.create().texOffs(39, 0).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, -1.4F, -13.75F, 0.0F, 0.0F, 0.0F));
         var shape40 = shape1.addOrReplaceChild("shape40", CubeListBuilder.create().texOffs(4, 0).addBox(0.0F, 0.0F, 0.0F, 0, 1, 11), PartPose.offsetAndRotation(-2.0F, -1.7F, -14.1F, 0.0F, 0.0F, 0.0F));
            var shape49 = shape40.addOrReplaceChild("shape49", CubeListBuilder.create().texOffs(4, 0).addBox(0.01F, 0.0F, 0.0F, 0, 1, 11), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape41 = shape40.addOrReplaceChild("shape41", CubeListBuilder.create().texOffs(0, 36).addBox(0.0F, 0.0F, 0.0F, 0, 2, 11), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.25307274F));
               var shape42 = shape41.addOrReplaceChild("shape42", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -2.0F, 0.0F, 1, 2, 1), PartPose.offsetAndRotation(0.02F, 0.0F, 1.0F, 0.0F, 0.0F, (float) Math.PI));
            var shape50 = shape40.addOrReplaceChild("shape50", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 1, 2, 1), PartPose.offsetAndRotation(0.2F, -1.0F, 1.0F, 0.0F, 0.0F, 0.0F));
               var shape51 = shape50.addOrReplaceChild("shape51", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 1, 2, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                  var shape52 = shape51.addOrReplaceChild("shape52", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 1, 2, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape45 = shape40.addOrReplaceChild("shape45", CubeListBuilder.create().texOffs(41, 7).addBox(0.0F, -1.0F, 0.99F, 3, 0, 10), PartPose.offsetAndRotation(0.5F, 3.94F, 0.0F, 0.0F, 0.0F, 0.0F));
               var shape46 = shape45.addOrReplaceChild("shape46", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 1, 2, 1), PartPose.offsetAndRotation(3.0F, -1.02F, 1.0F, 0.0F, 0.0F, (float) Math.PI));
                  var shape47 = shape46.addOrReplaceChild("shape47", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 1, 2, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                     var shape48 = shape47.addOrReplaceChild("shape48", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 1, 2, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape43 = shape40.addOrReplaceChild("shape43", CubeListBuilder.create().mirror().texOffs(0, 36).addBox(0.0F, 0.0F, 0.0F, 0, 2, 11), PartPose.offsetAndRotation(4.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.25307274F));
               var shape44 = shape43.addOrReplaceChild("shape44", CubeListBuilder.create().mirror().texOffs(0, 2).addBox(0.0F, -2.0F, 0.0F, 1, 2, 1), PartPose.offsetAndRotation(-0.02F, 0.0F, 1.0F, 0.0F, 0.0F, (float) -Math.PI));
         var shape14 = shape1.addOrReplaceChild("shape14", CubeListBuilder.create().texOffs(28, 59).addBox(-0.02F, 0.0F, -1.0F, 3, 2, 3), PartPose.offsetAndRotation(-1.5F, -4.0F, -2.4F, 0.0F, 0.0F, 0.0F));
            var shape15 = shape14.addOrReplaceChild("shape15", CubeListBuilder.create().texOffs(30, 10).addBox(0.0F, 0.0F, 0.0F, 3, 1, 4), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, (float) (-Math.PI / 18), 0.0F, 0.0F));
               var shape16 = shape15.addOrReplaceChild("shape16", CubeListBuilder.create().texOffs(13, 59).addBox(0.0F, 0.0F, 0.0F, 3, 1, 4), PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, (float) (-Math.PI / 18), 0.0F, 0.0F));
            var shape17 = shape14.addOrReplaceChild("shape17", CubeListBuilder.create().texOffs(28, 59).addBox(0.04F, 0.0F, 0.0F, 3, 2, 3), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 64, 64);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
