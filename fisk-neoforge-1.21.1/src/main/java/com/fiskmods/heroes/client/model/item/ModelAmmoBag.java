package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelAmmoBag (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (32x32 fiel). */
public class ModelAmmoBag {
   public final ModelPart bag;

   public ModelAmmoBag(ModelPart root) {
      this.bag = root.getChild("bag");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var bag = meshRoot.addOrReplaceChild("bag", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var bone = bag.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 14).addBox(-2.0F, -3.0F, -7.5F, 5, 3, 2), PartPose.offsetAndRotation(0.957F, -18.168F, 4.0F, 0.0F, 0.0F, -1.0472F));
            var cube_r1 = bone.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 9).addBox(2.1142F, -1.1123F, -1.7578F, 1, 1, 1), PartPose.offsetAndRotation(-4.7375F, -4.4579F, -0.5446F, 0.0F, 0.0F, 0.2662F));
            var cube_r2 = bone.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 4).addBox(2.1142F, -1.1123F, -1.7578F, 8, 1, 1), PartPose.offsetAndRotation(-4.1983F, -4.3141F, -0.5446F, 0.0F, 0.0F, 0.2662F));
            var cube_r3 = bone.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-3.8013F, -3.0469F, -0.5446F, 0.0F, 0.0F, 0.2662F));
               cube_r3.addOrReplaceChild("cube_r3$g0", CubeListBuilder.create().texOffs(0, 0).addBox(0.1142F, -1.2412F, -1.7578F, 10, 1, 1), PartPose.ZERO);
               cube_r3.addOrReplaceChild("cube_r3$g1", CubeListBuilder.create().texOffs(0, 2).addBox(0.1142F, -1.1123F, -1.7578F, 10, 1, 1), PartPose.ZERO);
            var cube_r4 = bone.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(0, 6).addBox(-1.0F, -2.0F, -3.0F, 1, 2, 1), PartPose.offsetAndRotation(6.8523F, -0.9948F, 0.7054F, 0.0F, 0.0F, -0.5236F));
            var cube_r5 = bone.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(0, 12).addBox(-0.8398F, -1.0F, 3.0F, 2, 1, 1), PartPose.offsetAndRotation(-2.9288F, -3.5355F, -5.2946F, 0.0F, 0.0F, -0.5105F));
            var cube_r6 = bone.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(0, 6).addBox(-0.8398F, -1.0F, -1.0F, 2, 1, 5), PartPose.offsetAndRotation(-2.9353F, -3.5469F, -5.5446F, 0.0F, 0.0F, -0.5105F));
            var cube_r7 = bone.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(14, 14).addBox(-3.9725F, -2.1578F, 0.0023F, 4, 2, 1), PartPose.offsetAndRotation(-1.25F, 0.0F, -7.0F, -0.0055F, 0.1141F, 0.8868F));
            var cube_r8 = bone.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(9, 7).addBox(-1.0F, -2.0F, -7.0F, 1, 2, 5), PartPose.offsetAndRotation(6.8452F, -1.0F, 0.3526F, 0.0F, 0.0F, -0.5236F));
            var cube_r9 = bone.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(16, 6).addBox(0.0F, 0.0F, 0.0F, 3, 2, 1), PartPose.offsetAndRotation(3.0F, -2.5F, -7.0F, 0.0F, -0.1178F, 0.0F));
      return LayerDefinition.create(mesh, 32, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.bag.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
