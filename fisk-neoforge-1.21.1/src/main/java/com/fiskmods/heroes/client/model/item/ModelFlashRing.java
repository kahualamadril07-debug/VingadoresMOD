package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelFlashRing (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (32x32 fiel). */
public class ModelFlashRing {
   public final ModelPart upperRingSide2;
   public final ModelPart upperRingBase1;
   public final ModelPart topRing1;
   public final ModelPart ring1;
   public final ModelPart upperRingSide1;
   public final ModelPart lightningBolt1;

   public ModelFlashRing(ModelPart root) {
      this.upperRingSide2 = root.getChild("upperRingSide2");
      this.upperRingBase1 = root.getChild("upperRingBase1");
      this.topRing1 = root.getChild("topRing1");
      this.ring1 = root.getChild("ring1");
      this.upperRingSide1 = root.getChild("upperRingSide1");
      this.lightningBolt1 = root.getChild("lightningBolt1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var upperRingSide2 = meshRoot.addOrReplaceChild("upperRingSide2", CubeListBuilder.create().mirror().texOffs(0, 15).addBox(-0.5F, 0.0F, -1.0F, 1, 3, 2), PartPose.offsetAndRotation(1.58F, -0.95F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
      var upperRingBase1 = meshRoot.addOrReplaceChild("upperRingBase1", CubeListBuilder.create().texOffs(0, 10).addBox(-2.5F, -1.0F, -2.0F, 5, 1, 4), PartPose.offsetAndRotation(0.0F, -0.4F, 0.0F, 0.0F, 0.0F, 0.0F));
         var upperRingBase2 = upperRingBase1.addOrReplaceChild("upperRingBase2", CubeListBuilder.create().texOffs(0, 4).addBox(-2.0F, -1.0F, -2.5F, 4, 1, 5), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      var topRing1 = meshRoot.addOrReplaceChild("topRing1", CubeListBuilder.create().texOffs(9, 0).addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2), PartPose.offsetAndRotation(0.0F, -0.7F, 0.0F, (float) (Math.PI / 2), 0.0F, 0.0F));
         var topRing7 = topRing1.addOrReplaceChild("topRing7", CubeListBuilder.create().texOffs(9, 0).addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 2)));
         var topRing5 = topRing1.addOrReplaceChild("topRing5", CubeListBuilder.create().texOffs(9, 0).addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) Math.PI));
         var topRing3 = topRing1.addOrReplaceChild("topRing3", CubeListBuilder.create().texOffs(9, 0).addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 2)));
         var topRing4 = topRing1.addOrReplaceChild("topRing4", CubeListBuilder.create().texOffs(9, 0).addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI * 3.0 / 4.0)));
         var topRing6 = topRing1.addOrReplaceChild("topRing6", CubeListBuilder.create().texOffs(9, 0).addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
         var topRing8 = topRing1.addOrReplaceChild("topRing8", CubeListBuilder.create().texOffs(9, 0).addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI * 3.0 / 4.0)));
         var topRing2 = topRing1.addOrReplaceChild("topRing2", CubeListBuilder.create().texOffs(9, 0).addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
      var ring1 = meshRoot.addOrReplaceChild("ring1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var ring2 = ring1.addOrReplaceChild("ring2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
         var ring4 = ring1.addOrReplaceChild("ring4", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI * 3.0 / 4.0)));
         var ring8 = ring1.addOrReplaceChild("ring8", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI * 3.0 / 4.0)));
         var ring3 = ring1.addOrReplaceChild("ring3", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 2)));
         var ring5 = ring1.addOrReplaceChild("ring5", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) Math.PI));
         var ring7 = ring1.addOrReplaceChild("ring7", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 2)));
         var ring6 = ring1.addOrReplaceChild("ring6", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
      var upperRingSide1 = meshRoot.addOrReplaceChild("upperRingSide1", CubeListBuilder.create().texOffs(0, 15).addBox(-0.5F, 0.0F, -1.0F, 1, 3, 2), PartPose.offsetAndRotation(-1.58F, -0.95F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 6)));
      var lightningBolt1 = meshRoot.addOrReplaceChild("lightningBolt1", CubeListBuilder.create().texOffs(6, 15).addBox(-0.5F, -0.5F, -1.0F, 1, 1, 2), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, (float) (Math.PI / 6), 0.0F));
         var lightningBolt2 = lightningBolt1.addOrReplaceChild("lightningBolt2", CubeListBuilder.create().texOffs(6, 15).addBox(0.3F, -0.5F, -0.2F, 1, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.8F, 0.0F, 0.0F, 0.0F));
         var lightningBolt3 = lightningBolt1.addOrReplaceChild("lightningBolt3", CubeListBuilder.create().texOffs(6, 15).addBox(-1.3F, -0.5F, -1.8F, 1, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, -0.8F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 32, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      poseStack.pushPose();
      poseStack.translate(this.upperRingSide2.x / 16.0F, this.upperRingSide2.y / 16.0F, this.upperRingSide2.z / 16.0F);
      poseStack.scale(1.0F, 1.0F, 0.8F);
      poseStack.translate(-this.upperRingSide2.x / 16.0F, -this.upperRingSide2.y / 16.0F, -this.upperRingSide2.z / 16.0F);
      this.upperRingSide2.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
      poseStack.pushPose();
      poseStack.translate(this.upperRingBase1.x / 16.0F, this.upperRingBase1.y / 16.0F, this.upperRingBase1.z / 16.0F);
      poseStack.scale(0.6F, 0.55F, 0.6F);
      poseStack.translate(-this.upperRingBase1.x / 16.0F, -this.upperRingBase1.y / 16.0F, -this.upperRingBase1.z / 16.0F);
      this.upperRingBase1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
      poseStack.pushPose();
      poseStack.translate(this.topRing1.x / 16.0F, this.topRing1.y / 16.0F, this.topRing1.z / 16.0F);
      poseStack.scale(0.55F, 0.5F, 0.55F);
      poseStack.translate(-this.topRing1.x / 16.0F, -this.topRing1.y / 16.0F, -this.topRing1.z / 16.0F);
      this.topRing1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
      this.ring1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.pushPose();
      poseStack.translate(this.upperRingSide1.x / 16.0F, this.upperRingSide1.y / 16.0F, this.upperRingSide1.z / 16.0F);
      poseStack.scale(1.0F, 1.0F, 0.8F);
      poseStack.translate(-this.upperRingSide1.x / 16.0F, -this.upperRingSide1.y / 16.0F, -this.upperRingSide1.z / 16.0F);
      this.upperRingSide1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
      poseStack.pushPose();
      poseStack.translate(this.lightningBolt1.x / 16.0F, this.lightningBolt1.y / 16.0F, this.lightningBolt1.z / 16.0F);
      poseStack.scale(0.4F, 0.5F, 0.9F);
      poseStack.translate(-this.lightningBolt1.x / 16.0F, -this.lightningBolt1.y / 16.0F, -this.lightningBolt1.z / 16.0F);
      this.lightningBolt1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
   }
}
