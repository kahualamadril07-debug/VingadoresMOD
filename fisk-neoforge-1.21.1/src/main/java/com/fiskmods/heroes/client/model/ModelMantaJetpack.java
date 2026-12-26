// Port fiel do original 1.7.10 (Fase 6j) - jetpack do Manta (ModelRenderer viram ModelPart via LayerDefinition).
// NOTA (1.21.1): transliteracao mecanica do ctor original (texOffs/pivot/box/
// rotacoes literais); mirror do 1.7 ja esta nas coordenadas literais das caixas.
package com.fiskmods.heroes.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public class ModelMantaJetpack {
   public final ModelPart shape1;
   public final ModelPart shape2;
   public final ModelPart shape3;
   public final ModelPart shape4;
   public final ModelPart shape5;
   public final ModelPart shape6;
   public final ModelPart shape7;
   public final ModelPart shape8;
   public final ModelPart shape9;
   public final ModelPart shape10;
   public final ModelPart shape11;
   public final ModelPart shape12;
   public final ModelPart shape13;
   public final ModelPart shape14;

   public ModelMantaJetpack(ModelPart root) {
      this.shape1 = root.getChild("shape1");
      this.shape2 = root.getChild("shape1").getChild("shape2");
      this.shape3 = root.getChild("shape1").getChild("shape3");
      this.shape4 = root.getChild("shape1").getChild("shape3").getChild("shape4");
      this.shape5 = root.getChild("shape1").getChild("shape3").getChild("shape5");
      this.shape6 = root.getChild("shape1").getChild("shape3").getChild("shape5").getChild("shape6");
      this.shape7 = root.getChild("shape1").getChild("shape7");
      this.shape8 = root.getChild("shape1").getChild("shape8");
      this.shape9 = root.getChild("shape1").getChild("shape9");
      this.shape10 = root.getChild("shape1").getChild("shape9").getChild("shape10");
      this.shape11 = root.getChild("shape1").getChild("shape9").getChild("shape11");
      this.shape12 = root.getChild("shape1").getChild("shape12");
      this.shape13 = root.getChild("shape1").getChild("shape12").getChild("shape13");
      this.shape14 = root.getChild("shape1").getChild("shape12").getChild("shape14");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var shape1 = meshRoot.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -3.0F, 0.0F, 3, 7, 1, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.3F, 1.9F, 0.0F, 0.0F, 0.0F));
         var shape8 = shape1.addOrReplaceChild("shape8", CubeListBuilder.create().texOffs(8, 3).addBox(-1.49F, 0.0F, -1.0F, 3, 2, 1, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, (float) (-Math.PI / 6), 0.0F, 0.0F));
         var shape9 = shape1.addOrReplaceChild("shape9", CubeListBuilder.create().texOffs(16, 0).addBox(-3.0F, -1.5F, -1.5F, 3, 3, 3, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.2F, -1.0F, 1.6F, (float) (Math.PI / 18), (float) (Math.PI / 10), (float) (Math.PI / 18)));
            var shape11 = shape9.addOrReplaceChild("shape11", CubeListBuilder.create().texOffs(18, 6).addBox(-0.5F, -1.0F, -1.0F, 2, 2, 2, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18), 0.0F, 0.0F));
            var shape10 = shape9.addOrReplaceChild("shape10", CubeListBuilder.create().texOffs(12, 8).addBox(-1.0F, 0.0F, -1.0F, 2, 1, 2, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.5F, 1.3F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape7 = shape1.addOrReplaceChild("shape7", CubeListBuilder.create().texOffs(8, 0).addBox(-1.49F, -2.0F, -1.0F, 3, 2, 1, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.7F, 2.1F, 0.5061455F, 0.0F, 0.0F));
         var shape3 = shape1.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(0, 11).addBox(-1.0F, 0.0F, -1.0F, 2, 2, 1, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.6F, 2.6F, -0.10471976F, 0.0F, 0.0F));
            var shape5 = shape3.addOrReplaceChild("shape5", CubeListBuilder.create().texOffs(6, 8).addBox(-1.0F, 0.0F, -1.0F, 2, 2, 1, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, (float) (-Math.PI / 6), 0.0F, 0.0F));
               var shape6 = shape5.addOrReplaceChild("shape6", CubeListBuilder.create().texOffs(6, 11).addBox(-1.0F, 0.0F, 0.0F, 2, 2, 1, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, -1.0F, 0.38397244F, 0.0F, 0.0F));
            var shape4 = shape3.addOrReplaceChild("shape4", CubeListBuilder.create().texOffs(0, 8).addBox(-1.0F, -2.0F, -1.0F, 2, 2, 1, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6632251F, 0.0F, 0.0F));
         var shape12 = shape1.addOrReplaceChild("shape12", CubeListBuilder.create().texOffs(16, 0).addBox(0.0F, -1.5F, -1.5F, 3, 3, 3, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.2F, -1.0F, 1.6F, (float) (Math.PI / 18), (float) (-Math.PI / 10), (float) (-Math.PI / 18)));
            var shape13 = shape12.addOrReplaceChild("shape13", CubeListBuilder.create().texOffs(12, 8).addBox(-1.0F, 0.0F, -1.0F, 2, 1, 2, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.5F, 1.3F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape14 = shape12.addOrReplaceChild("shape14", CubeListBuilder.create().texOffs(18, 6).addBox(-1.5F, -1.0F, -1.0F, 2, 2, 2, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18), 0.0F, 0.0F));
         var shape2 = shape1.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(8, 6).addBox(-1.5F, 0.0F, -1.0F, 3, 1, 1, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 1.0F, (float) (-Math.PI / 4), 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 32, 16);
   }

   public void render(PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.shape1.render(pose, consumer, packedLight, packedOverlay, color);
   }
}
