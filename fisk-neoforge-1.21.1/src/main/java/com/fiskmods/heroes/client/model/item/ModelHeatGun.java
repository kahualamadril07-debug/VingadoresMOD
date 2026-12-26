package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelHeatGun (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x64 fiel). */
public class ModelHeatGun {
   public final ModelPart wire1_1;
   public final ModelPart canister1;
   public final ModelPart wire2_1;
   public final ModelPart gun1;
   public final ModelPart wire3_1;

   public ModelHeatGun(ModelPart root) {
      this.wire1_1 = root.getChild("wire1_1");
      this.canister1 = root.getChild("canister1");
      this.wire2_1 = root.getChild("wire2_1");
      this.gun1 = root.getChild("gun1");
      this.wire3_1 = root.getChild("wire3_1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var wire1_1 = meshRoot.addOrReplaceChild("wire1_1", CubeListBuilder.create().texOffs(0, 8).addBox(-0.5F, -0.5F, -3.0F, 1, 1, 3), PartPose.offsetAndRotation(-3.0F, -2.0F, -3.7F, 0.08726646F, -0.12217305F, 0.0F));
         var wire1_2 = wire1_1.addOrReplaceChild("wire1_2", CubeListBuilder.create().texOffs(5, 5).addBox(0.0F, -0.5F, -3.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.5F, 0.0F, -3.0F, 0.0F, (float) (-Math.PI / 6), 0.0F));
      var canister1 = meshRoot.addOrReplaceChild("canister1", CubeListBuilder.create().texOffs(25, 14).addBox(-0.5F, -0.5F, -8.0F, 1, 1, 15), PartPose.offsetAndRotation(0.0F, -5.1F, -0.2F, 0.0F, 0.0F, 0.0F));
         var canister2 = canister1.addOrReplaceChild("canister2", CubeListBuilder.create().texOffs(0, 18).addBox(-1.0F, -1.0F, -2.5F, 2, 2, 4), PartPose.offsetAndRotation(0.0F, 0.0F, -4.4F, 0.0F, 0.0F, 0.0F));
         var canister3 = canister1.addOrReplaceChild("canister3", CubeListBuilder.create().texOffs(0, 18).addBox(-1.0F, -1.0F, -2.5F, 2, 2, 4), PartPose.offsetAndRotation(0.0F, 0.0F, 0.3F, 0.0F, 0.0F, 0.0F));
         var canister4 = canister1.addOrReplaceChild("canister4", CubeListBuilder.create().texOffs(0, 18).addBox(-1.0F, -1.0F, -2.5F, 2, 2, 4), PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.0F, 0.0F, 0.0F));
      var wire2_1 = meshRoot.addOrReplaceChild("wire2_1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.5F, 0.0F, 1, 1, 4), PartPose.offsetAndRotation(0.0F, -5.1F, 4.6F, 0.0F, 0.13962634F, 0.0F));
         var wire2_2 = wire2_1.addOrReplaceChild("wire2_2", CubeListBuilder.create().texOffs(6, 0).addBox(0.0F, -0.5F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.5F, 0.0F, 4.0F, 0.0F, 0.5934119F, 0.0F));
            var wire2_3 = wire2_2.addOrReplaceChild("wire2_3", CubeListBuilder.create().texOffs(11, 0).addBox(0.0F, -0.5F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, (float) (Math.PI / 4), 0.0F));
               var wire2_4 = wire2_3.addOrReplaceChild("wire2_4", CubeListBuilder.create().texOffs(11, 0).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.5F, -0.5F, 1.0F, (float) (-Math.PI / 9), 0.0F, 0.0F));
                  var wire2_5 = wire2_4.addOrReplaceChild("wire2_5", CubeListBuilder.create().texOffs(11, 0).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, (float) (-Math.PI / 9), 0.0F, 0.0F));
                     var wire2_6 = wire2_5.addOrReplaceChild("wire2_6", CubeListBuilder.create().texOffs(11, 0).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, (float) (-Math.PI / 9), 0.0F, 0.0F));
                        var wire2_7 = wire2_6.addOrReplaceChild("wire2_7", CubeListBuilder.create().texOffs(11, 0).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, (float) (-Math.PI / 9), 0.0F, 0.0F));
                           var wire2_8 = wire2_7.addOrReplaceChild("wire2_8", CubeListBuilder.create().texOffs(0, 5).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, (float) (-Math.PI / 12), 0.0F, 0.0F));
                              var wire2_9 = wire2_8.addOrReplaceChild("wire2_9", CubeListBuilder.create().texOffs(11, 0).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, -0.43633232F, 0.0F, 0.0F));
                                 var wire2_10 = wire2_9.addOrReplaceChild("wire2_10", CubeListBuilder.create().texOffs(11, 0).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, -0.43633232F, 0.0F, 0.0F));
                                    var wire2_11 = wire2_10.addOrReplaceChild("wire2_11", CubeListBuilder.create().texOffs(11, 0).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, -0.43633232F, 0.0F, 0.0F));
      var gun1 = meshRoot.addOrReplaceChild("gun1", CubeListBuilder.create().texOffs(0, 32).addBox(-1.0F, -1.0F, -8.0F, 2, 1, 15), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var gun11 = gun1.addOrReplaceChild("gun11", CubeListBuilder.create().texOffs(19, 37).addBox(-0.5F, 0.0F, -1.0F, 1, 2, 3), PartPose.offsetAndRotation(0.0F, -0.8F, -1.0F, 0.0F, 0.0F, 0.0F));
         var gun5 = gun1.addOrReplaceChild("gun5", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -2.0F, -8.0F, 3, 2, 16), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var gun9 = gun5.addOrReplaceChild("gun9", CubeListBuilder.create().texOffs(16, 23).addBox(0.0F, -0.5F, -0.5F, 1, 1, 2), PartPose.offsetAndRotation(-1.5F, -0.7F, -7.7F, 0.05235988F, -0.6806784F, 0.0F));
            var gun8 = gun5.addOrReplaceChild("gun8", CubeListBuilder.create().mirror().texOffs(19, 30).addBox(-1.0F, -1.0F, -6.2F, 1, 1, 12), PartPose.offsetAndRotation(1.5F, -2.0F, 0.0F, 0.0F, 0.0F, -0.52534413F));
            var gun10 = gun5.addOrReplaceChild("gun10", CubeListBuilder.create().texOffs(0, 24).addBox(-1.0F, -1.0F, 0.0F, 2, 2, 4), PartPose.offsetAndRotation(0.0F, -1.86F, 4.6F, 0.0F, 0.0F, 0.0F));
            var gun7 = gun5.addOrReplaceChild("gun7", CubeListBuilder.create().texOffs(19, 30).addBox(0.0F, -1.0F, -6.2F, 1, 1, 12), PartPose.offsetAndRotation(-1.5F, -2.0F, 0.0F, 0.0F, 0.0F, 0.52534413F));
            var gun6 = gun5.addOrReplaceChild("gun6", CubeListBuilder.create().texOffs(0, 18).addBox(-1.0F, -2.0F, -6.2F, 2, 2, 12), PartPose.offsetAndRotation(0.0F, -1.4F, 0.0F, 0.0F, 0.0F, 0.0F));
         var gun3 = gun1.addOrReplaceChild("gun3", CubeListBuilder.create().texOffs(19, 32).addBox(-1.0F, 0.0F, -1.5F, 2, 2, 3), PartPose.offsetAndRotation(0.0F, -0.1F, -3.5F, 0.0F, 0.0F, 0.0F));
            var gun4 = gun3.addOrReplaceChild("gun4", CubeListBuilder.create().texOffs(24, 37).addBox(-1.0F, -2.0F, 0.0F, 2, 2, 1), PartPose.offsetAndRotation(0.0F, 2.0F, -1.5F, (float) (Math.PI / 12), 0.0F, 0.0F));
         var gun12 = gun1.addOrReplaceChild("gun12", CubeListBuilder.create().texOffs(0, 32).addBox(-1.0F, -3.0F, 0.0F, 2, 3, 1), PartPose.offsetAndRotation(0.0F, -0.29F, -8.95F, -0.29670596F, 0.0F, 0.0F));
            var gun16 = gun12.addOrReplaceChild("gun16", CubeListBuilder.create().mirror().texOffs(8, 35).addBox(-0.5F, -2.0F, -0.5F, 1, 2, 1), PartPose.offsetAndRotation(1.2F, 0.0F, 0.8F, 0.12217305F, 0.0F, 0.0F));
               var gun17 = gun16.addOrReplaceChild("gun17", CubeListBuilder.create().mirror().texOffs(10, 4).addBox(-1.0F, -0.5F, -2.0F, 1, 1, 2), PartPose.offsetAndRotation(0.6F, -0.3F, 0.0F, (float) (-Math.PI / 12), (float) (Math.PI / 18), 0.0F));
            var gun13 = gun12.addOrReplaceChild("gun13", CubeListBuilder.create().texOffs(6, 32).addBox(-1.0F, -2.0F, 0.0F, 2, 2, 1), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.9075712F, 0.0F, 0.0F));
            var gun14 = gun12.addOrReplaceChild("gun14", CubeListBuilder.create().texOffs(8, 35).addBox(-0.5F, -2.0F, -0.5F, 1, 2, 1), PartPose.offsetAndRotation(-1.2F, 0.0F, 0.8F, 0.12217305F, 0.0F, 0.0F));
               var gun15 = gun14.addOrReplaceChild("gun15", CubeListBuilder.create().texOffs(10, 4).addBox(0.0F, -0.5F, -2.0F, 1, 1, 2), PartPose.offsetAndRotation(-0.6F, -0.3F, 0.0F, (float) (-Math.PI / 12), (float) (-Math.PI / 18), 0.0F));
            var gun18 = gun12.addOrReplaceChild("gun18", CubeListBuilder.create().texOffs(0, 36).addBox(-1.5F, -0.5F, -0.5F, 3, 1, 2), PartPose.offsetAndRotation(0.0F, -0.1F, 0.3F, 0.43633232F, 0.0F, 0.0F));
         var gun2 = gun1.addOrReplaceChild("gun2", CubeListBuilder.create().texOffs(30, 18).addBox(-1.0F, 0.0F, 0.0F, 2, 5, 3), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, (float) (Math.PI / 9), 0.0F, 0.0F));
         var gun19 = gun1.addOrReplaceChild("gun19", CubeListBuilder.create().texOffs(16, 18).addBox(-3.0F, -1.5F, -4.0F, 3, 3, 8), PartPose.offsetAndRotation(-1.5F, -2.0F, 1.8F, 0.0F, 0.0F, 0.0F));
            var gun20 = gun19.addOrReplaceChild("gun20", CubeListBuilder.create().texOffs(16, 18).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 1), PartPose.offsetAndRotation(-1.5F, 0.0F, -3.6F, 0.0F, 0.0F, 0.0F));
               var gun21 = gun20.addOrReplaceChild("gun21", CubeListBuilder.create().texOffs(16, 21).addBox(-0.5F, -0.5F, -1.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
      var wire3_1 = meshRoot.addOrReplaceChild("wire3_1", CubeListBuilder.create().texOffs(11, 0).addBox(-0.5F, -0.5F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-3.0F, -2.0F, 5.8F, 0.0F, 0.0F, -0.05235988F));
         var wire3_2 = wire3_1.addOrReplaceChild("wire3_2", CubeListBuilder.create().texOffs(11, 0).addBox(0.0F, -0.5F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-0.5F, 0.0F, 1.0F, 0.0F, 0.36651915F, 0.0F));
            var wire3_3 = wire3_2.addOrReplaceChild("wire3_3", CubeListBuilder.create().texOffs(0, 5).addBox(0.0F, -0.5F, 0.0F, 1, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.36651915F, 0.0F));
               var wire3_4 = wire3_3.addOrReplaceChild("wire3_4", CubeListBuilder.create().texOffs(11, 0).addBox(0.0F, -0.5F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, 0.4537856F, 0.0F));
                  var wire3_5 = wire3_4.addOrReplaceChild("wire3_5", CubeListBuilder.create().texOffs(11, 0).addBox(0.0F, -0.5F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.36651915F, 0.0F));
      return LayerDefinition.create(mesh, 64, 64);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      poseStack.pushPose();
      poseStack.translate(this.wire1_1.x / 16.0F, this.wire1_1.y / 16.0F, this.wire1_1.z / 16.0F);
      poseStack.scale(0.5F, 0.5F, 0.5F);
      poseStack.translate(-this.wire1_1.x / 16.0F, -this.wire1_1.y / 16.0F, -this.wire1_1.z / 16.0F);
      this.wire1_1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
      poseStack.pushPose();
      poseStack.translate(this.canister1.x / 16.0F, this.canister1.y / 16.0F, this.canister1.z / 16.0F);
      poseStack.scale(0.7F, 0.7F, 0.7F);
      poseStack.translate(-this.canister1.x / 16.0F, -this.canister1.y / 16.0F, -this.canister1.z / 16.0F);
      this.canister1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
      poseStack.pushPose();
      poseStack.translate(this.wire2_1.x / 16.0F, this.wire2_1.y / 16.0F, this.wire2_1.z / 16.0F);
      poseStack.scale(0.5F, 0.5F, 0.5F);
      poseStack.translate(-this.wire2_1.x / 16.0F, -this.wire2_1.y / 16.0F, -this.wire2_1.z / 16.0F);
      this.wire2_1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
      this.gun1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.pushPose();
      poseStack.translate(this.wire3_1.x / 16.0F, this.wire3_1.y / 16.0F, this.wire3_1.z / 16.0F);
      poseStack.scale(0.5F, 0.5F, 0.5F);
      poseStack.translate(-this.wire3_1.x / 16.0F, -this.wire3_1.y / 16.0F, -this.wire3_1.z / 16.0F);
      this.wire3_1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
   }
}
