package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelQuiver (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x64 fiel). */
public class ModelQuiver {
   public final ModelPart body;
   public final ModelPart rightArm;
   public final ModelPart leftArm;
   public final ModelPart quiver;

   public ModelQuiver(ModelPart root) {
      this.body = root.getChild("body");
      this.rightArm = root.getChild("rightArm");
      this.leftArm = root.getChild("leftArm");
      this.quiver = root.getChild("body").getChild("quiver");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var body = meshRoot.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         body.addOrReplaceChild("body$g0", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, new CubeDeformation(0.06F)), PartPose.ZERO);
         body.addOrReplaceChild("body$g1", CubeListBuilder.create().texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, new CubeDeformation(0.56F)), PartPose.ZERO);
         var quiver = body.addOrReplaceChild("quiver", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, 0.5F, -1.5F, 4, 11, 3), PartPose.offsetAndRotation(-3.75F, 0.0F, 3.51F, 0.0F, 0.0F, -0.523599F));
      var rightArm = meshRoot.addOrReplaceChild("rightArm", CubeListBuilder.create().texOffs(40, 16), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         rightArm.addOrReplaceChild("rightArm$g0", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, new CubeDeformation(0.035F)), PartPose.ZERO);
         rightArm.addOrReplaceChild("rightArm$g1", CubeListBuilder.create().texOffs(40, 32).addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, new CubeDeformation(0.535F)), PartPose.ZERO);
      var leftArm = meshRoot.addOrReplaceChild("leftArm", CubeListBuilder.create().texOffs(32, 48), PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         leftArm.addOrReplaceChild("leftArm$g0", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, new CubeDeformation(0.035F)), PartPose.ZERO);
         leftArm.addOrReplaceChild("leftArm$g1", CubeListBuilder.create().texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, new CubeDeformation(0.535F)), PartPose.ZERO);
      return LayerDefinition.create(mesh, 64, 64);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.body.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.rightArm.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.leftArm.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
