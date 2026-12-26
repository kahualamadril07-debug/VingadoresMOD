package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.util.Vectors;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de ModelCapsShield (1.7.10): disco procedural (ShapeRenderer) + correas.
 * NOTA (1.21.1): o glEnable/glDisable de cull (2884) vira o RenderType noCull do
 * chamador; os ModelRenderer das correas viram ModelPart via LayerDefinition (32x32 fiel).
 */
public class ModelCapsShield {
   public final ShapeRenderer shape;
   public final ShapeRenderer straps;
   public final ModelPart strapWrist;
   public final ModelPart strapGrip;

   public ModelCapsShield() {
      this.shape = new ShapeRenderer(32, 32);
      float cScale = 0.9F;
      float scale = 0.33749998F;
      float length = 0.88593745F;
      float offsetY = -0.4F;
      float res = 0.59259266F;
      float thickness = 0.033749998F;
      float angle = 72.0F;
      int corners = 48;
      int curves = 6;
      Vec3 vec0 = new Vec3(0.33749998F, -0.4F - thickness, 0.0);
      this.shape.startBuilding(4);
      float minU = 4.0F;
      float minV = 16.0F;

      for (int i = 0; i < 5; i++) {
         Vec3 vec30 = Vectors.rotateAroundY(new Vec3(0.88593745F, vec0.y + thickness / 4.0F * 3.0F, 0.0), Math.toRadians(angle * i - 90.0F));
         Vec3 vec31 = Vectors.rotateAroundY(vec0, Math.toRadians(angle * (i - 0.5F) - 90.0F));
         Vec3 vec32 = Vectors.rotateAroundY(vec0, Math.toRadians(angle * (i + 0.5F) - 90.0F));
         this.shape.addVertex(vec31, vec31.x * res * 8.0 + minU, -vec31.z * res * 8.0 + minV + 0.5);
         this.shape.addVertex(new Vec3(0.0, vec0.y, 0.0), minU, minV + 0.5F);
         this.shape.addVertex(vec32, vec32.x * res * 8.0 + minU, -vec32.z * res * 8.0 + minV + 0.5);
         this.shape.build();
         this.shape.addVertex(vec30, vec30.x * res * 8.0 + minU, -vec30.z * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec31, vec31.x * res * 8.0 + minU, -vec31.z * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec32, vec32.x * res * 8.0 + minU, -vec32.z * res * 8.0 + minV + 0.5);
         this.shape.build();
      }

      this.shape.startBuildingQuads();

      for (int i = 0; i < 5; i++) {
         Vec3 vec30 = Vectors.rotateAroundY(new Vec3(0.88593745F, vec0.y + thickness / 4.0F * 3.0F, 0.0), Math.toRadians(angle * i - 90.0F));
         Vec3 vec31 = Vectors.rotateAroundY(vec0, Math.toRadians(angle * (i - 0.5F) - 90.0F));
         Vec3 vec32 = Vectors.rotateAroundY(vec0, Math.toRadians(angle * (i + 0.5F) - 90.0F));
         Vec3 vec33 = vec30.add(0.0, thickness / 2.0F, 0.0);
         this.shape.addVertex(vec33, vec33.x * res * 8.0 + minU, -vec33.z * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec31.add(0.0, thickness, 0.0), vec31.x * res * 8.0 + minU, -vec31.z * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec31, vec31.x * res * 8.0 + minU, -vec31.z * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec30, vec30.x * res * 8.0 + minU, -vec30.z * res * 8.0 + minV + 0.5);
         this.shape.build();
         this.shape.addVertex(vec32, vec32.x * res * 8.0 + minU, -vec32.z * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec32.add(0.0, thickness, 0.0), vec32.x * res * 8.0 + minU, -vec32.z * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec33, vec33.x * res * 8.0 + minU, -vec33.z * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec30, vec30.x * res * 8.0 + minU, -vec30.z * res * 8.0 + minV + 0.5);
         this.shape.build();
      }

      vec0 = new Vec3(0.9F, -0.4F, 0.0);
      angle = 7.5F;
      thickness = 0.5F;
      res = 0.5F;
      float f = thickness / 2.0F;
      this.shape.startBuilding(4);

      for (int i = 0; i < 48; i++) {
         Vec3 vec30 = Vectors.rotateAroundY(vec0, Math.toRadians(angle * i - 90.0F));
         Vec3 vec31 = Vectors.rotateAroundY(vec0, Math.toRadians(angle * (i + 1) - 90.0F));
         minU = 12.0F;
         minV = 16.0F;
         this.shape.addVertex(vec30, vec30.x * res * 8.0 + minU, -vec30.z * res * 8.0 + minV);
         this.shape.addVertex(0.0F, -0.4F, 0.0F, minU, minV);
         this.shape.addVertex(vec31, vec31.x * res * 8.0 + minU, -vec31.z * res * 8.0 + minV);
         this.shape.build();
         minU = 20.0F;
         this.shape.addVertex(vec30.add(0.0, f, 0.0), -vec30.x * res * 8.0 + minU, -vec30.z * res * 8.0 + minV);
         this.shape.addVertex(vec31.add(0.0, f, 0.0), -vec31.x * res * 8.0 + minU, -vec31.z * res * 8.0 + minV);
         this.shape.addVertex(new Vec3(0.0, -0.4F + f, 0.0), minU, minV);
         this.shape.build();
      }

      this.shape.startBuildingQuads();
      float texW = 24.0F;
      float texH = 6.0F;

      for (int i = 0; i < 48; i++) {
         double a0 = Math.toRadians(angle * i - 90.0F);
         double a1 = Math.toRadians(angle * (i + 1) - 90.0F);
         Vec3 vec30 = Vectors.rotateAroundY(vec0.add(0.0, f, 0.0), a0);
         Vec3 vec31 = Vectors.rotateAroundY(vec0.add(0.0, f, 0.0), a1);
         float u0 = texW * i / 48.0F;
         float u1 = texW * (i + 1) / 48.0F;
         float texY = 1.0F;
         minU = 0.0F;
         minV = 6.0F;

         for (int j = 1; j <= 6; j++) {
            float f1 = j / 6.0F;
            this.shape.addVertex(vec30, minU + u0, minV + texY * texH);
            this.shape.addVertex(vec31, minU + u1, minV + texY * texH);
            texY -= (j + 1) / 6.0F - f1;
            Vec3 var61 = new Vec3(0.9F + Math.sin(f1) * 1.5 / 0.9F, -0.4F + f1 * f + f, 0.0);
            vec31 = Vectors.rotateAroundY(var61, a1);
            vec30 = Vectors.rotateAroundY(var61, a0);
            this.shape.addVertex(vec31, minU + u1, minV + texY * texH);
            this.shape.addVertex(vec30, minU + u0, minV + texY * texH);
            this.shape.mirrorFace().build();
         }

         vec30 = Vectors.rotateAroundY(vec0, a0);
         vec31 = Vectors.rotateAroundY(vec0, a1);
         texY = 1.0F;
         minV = 0.0F;
         minU = 0.0F;

         for (int j = 1; j <= 6; j++) {
            float f1 = j / 6.0F;
            this.shape.addVertex(vec30, minU + u0, minV + texY * texH);
            this.shape.addVertex(vec31, minU + u1, minV + texY * texH);
            texY -= (j + 1) / 6.0F - f1;
            Vec3 var63 = new Vec3(0.9F + Math.sin(f1) * 1.5 / 0.9F, -0.4F + f1 * thickness, 0.0);
            vec31 = Vectors.rotateAroundY(var63, a1);
            vec30 = Vectors.rotateAroundY(var63, a0);
            this.shape.addVertex(vec31, minU + u1, minV + texY * texH);
            this.shape.addVertex(vec30, minU + u0, minV + texY * texH);
            this.shape.build();
         }
      }

      this.straps = new ShapeRenderer(32, 32);
      this.straps.startBuildingQuads();
      float edg = 7.0F;
      float w = 4.5F;
      float indent = 0.1396F;
      float yOff = 0.3F;
      minU = 0.0F;
      minV = 20.5F;
      float maxU = 1.0F;
      float maxV = minV + w;

      for (int i = 0; i < 2; i++) {
         for (int j = 0; j < 2; j++) {
            float rot = (float) Math.toRadians(90 + (j * 2 - 1) * 40 + i * 180);
            float x = edg * (float) Math.sin(rot);
            float y = edg * (float) Math.cos(rot);
            rot += (float) (Math.PI / 2);
            this.straps
               .addVertex(Vectors.rotateAroundY(Vectors.rotateAroundZ(new Vec3(w, 0.0, -0.5), indent), rot).add(x, yOff, y), minU, minV);
            this.straps.addVertex(Vectors.rotateAroundY(new Vec3(0.0, 0.0, -0.5), rot).add(x, yOff, y), minU, maxV);
            this.straps.addVertex(Vectors.rotateAroundY(new Vec3(0.0, 0.0, 0.5), rot).add(x, yOff, y), maxU, maxV);
            this.straps
               .addVertex(Vectors.rotateAroundY(Vectors.rotateAroundZ(new Vec3(w, 0.0, 0.5), indent), rot).add(x, yOff, y), maxU, minV);
         }
      }

      float x = -2.625F;
      yOff = -0.37F;
      minU = 1.0F;
      maxU = 5.0F;
      minV = 20.0F;
      maxV = 21.0F;
      w = 2.0F;
      this.straps.addVertex(x, yOff, w, minU, minV);
      this.straps.addVertex(x + 1.0F, yOff, w, minU, maxV);
      this.straps.addVertex(x + 1.0F, yOff, -w, maxU, maxV);
      this.straps.addVertex(x, yOff, -w, maxU, minV);
      x = -x - 1.0F;
      this.straps.addVertex(x, yOff, w, minU, minV);
      this.straps.addVertex(x + 1.0F, yOff, w, minU, maxV);
      this.straps.addVertex(x + 1.0F, yOff, -w, maxU, maxV);
      this.straps.addVertex(x, yOff, -w, maxU, minV);
      this.straps.build();

      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      meshRoot.addOrReplaceChild("strapWrist", CubeListBuilder.create().texOffs(12, 20).addBox(-0.5F, 0.0F, -2.5F, 1, 3, 5), PartPose.offsetAndRotation(-2.075F, -0.5F, 0.0F, 0.0F, 0.0F, 0.0873F));
      meshRoot.addOrReplaceChild("strapGrip", CubeListBuilder.create().texOffs(0, 20).addBox(-0.5F, 0.0F, -2.5F, 1, 5, 5), PartPose.offsetAndRotation(2.075F, -0.5F, 0.0F, 0.0F, 0.0F, -0.1396F));
      ModelPart root = LayerDefinition.create(mesh, 32, 32).bakeRoot();
      this.strapWrist = root.getChild("strapWrist");
      this.strapGrip = root.getChild("strapGrip");
   }

   // fiel: render(strapFlag) — disco em escala 3.0875, correas sempre, alcas se flag==1
   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color, int strapFlag) {
      float scale = 3.0874999F;
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      this.shape.render(poseStack, consumer, 0.0625F, 0.0F, 0.0F, 1.0F / 32.0F, 1.0F / 32.0F);
      poseStack.popPose();
      this.straps.render(poseStack, consumer, 0.0625F, 0.0F, 0.0F, 1.0F / 32.0F, 1.0F / 32.0F);
      if (strapFlag == 1) {
         this.strapWrist.render(poseStack, consumer, packedLight, packedOverlay, color);
         this.strapGrip.render(poseStack, consumer, packedLight, packedOverlay, color);
      }
   }
}
