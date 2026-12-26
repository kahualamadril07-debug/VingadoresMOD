package com.fiskmods.heroes.client.model.shape;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Quaternionf;

/**
 * Port fiel de ShapeRenderer (1.7.10): montador de malhas (equivalente ao
 * ModelRenderer, com vértices livres-textura).
 * NOTA (1.21.1): display lists viram emissão direta no VertexConsumer; o
 * modo 7 (GL_QUADS) é o modo corrente aberto pelo chamador.
 */
public class ShapeRenderer {
   public float textureWidth;
   public float textureHeight;
   public float rotationPointX;
   public float rotationPointY;
   public float rotationPointZ;
   public float rotateAngleX;
   public float rotateAngleY;
   public float rotateAngleZ;
   public boolean showModel = true;
   public boolean isHidden;
   public List<DrawnShape> shapeList = new ArrayList<>();
   public List<ShapeRenderer> childModels;
   public List<float[]> vertexList;
   public int vertexMode;
   public float offsetX;
   public float offsetY;
   public float offsetZ;

   public ShapeRenderer(int width, int height) {
      this.setTextureSize(width, height);
   }

   public void addChild(ShapeRenderer renderer) {
      if (this.childModels == null) {
         this.childModels = new ArrayList<>();
      }

      this.childModels.add(renderer);
   }

   public void startBuilding(int mode) {
      this.vertexList = new ArrayList<>();
      this.vertexMode = mode;
   }

   public void startBuildingQuads() {
      this.startBuilding(7);
   }

   public ShapeRenderer mirrorFace() {
      if (this.vertexList.size() == 3) {
         float[] v = this.vertexList.get(0);
         this.vertexList.set(0, this.vertexList.get(2));
         this.vertexList.set(2, v);
      } else if (this.vertexList.size() > 2) {
         float[] v = this.vertexList.get(0);
         this.vertexList.set(0, this.vertexList.get(this.vertexList.size() - 2));
         this.vertexList.set(this.vertexList.size() - 2, v);
      }

      return this;
   }

   public void build() {
      this.addShape(this.vertexList.toArray(new float[0][]));
      this.vertexList.clear();
   }

   public void addVertex(float x, float y, float z, float textureX, float textureY) {
      this.vertexList.add(new float[]{x, y, z, textureX, textureY});
   }

   public void addVertex(Vec3 vector, float textureX, float textureY) {
      this.addVertex((float)vector.x, (float)vector.y, (float)vector.z, textureX, textureY);
   }

   public void addVertex(Vec3 vector, double textureX, double textureY) {
      this.addVertex(vector, (float)textureX, (float)textureY);
   }

   public void addShape(float[]... vertices) {
      for (float[] vertex : vertices) {
         vertex[3] = vertex[3] / this.textureWidth;
         vertex[4] = vertex[4] / this.textureHeight;
      }

      this.shapeList.add(new DrawnShape(this.vertexMode, vertices));
   }

   public void addShape(float textureX, float textureY, Vec3... vectors) {
      this.shapeList.add(new DrawnShape(this.vertexMode, textureX / this.textureWidth, textureY / this.textureHeight, vectors));
   }

   public void addShape(Vec3... vectors) {
      this.shapeList.add(new DrawnShape(this.vertexMode, vectors));
   }

   public void setRotationPoint(float x, float y, float z) {
      this.rotationPointX = x;
      this.rotationPointY = y;
      this.rotationPointZ = z;
   }

   private void drawShapes(PoseStack poseStack, VertexConsumer consumer, float scale, float uvOffU, float uvOffV, float uvScaleU, float uvScaleV) {
      for (DrawnShape shape : this.shapeList) {
         shape.draw(poseStack, consumer, scale, uvOffU, uvOffV, uvScaleU, uvScaleV);
      }
   }

   private void renderChildren(PoseStack poseStack, VertexConsumer consumer, float scale, float uvOffU, float uvOffV, float uvScaleU, float uvScaleV) {
      if (this.childModels != null) {
         for (int i = 0; i < this.childModels.size(); i++) {
            this.childModels.get(i).render(poseStack, consumer, scale, uvOffU, uvOffV, uvScaleU, uvScaleV);
         }
      }
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, float scale, float uvOffU, float uvOffV, float uvScaleU, float uvScaleV) {
      if (!this.isHidden && this.showModel) {
         poseStack.translate(this.offsetX, this.offsetY, this.offsetZ);
         if (this.rotateAngleX == 0.0F && this.rotateAngleY == 0.0F && this.rotateAngleZ == 0.0F) {
            if (this.rotationPointX == 0.0F && this.rotationPointY == 0.0F && this.rotationPointZ == 0.0F) {
               this.drawShapes(poseStack, consumer, scale, uvOffU, uvOffV, uvScaleU, uvScaleV);
               this.renderChildren(poseStack, consumer, scale, uvOffU, uvOffV, uvScaleU, uvScaleV);
            } else {
               poseStack.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
               this.drawShapes(poseStack, consumer, scale, uvOffU, uvOffV, uvScaleU, uvScaleV);
               this.renderChildren(poseStack, consumer, scale, uvOffU, uvOffV, uvScaleU, uvScaleV);
               poseStack.translate(-this.rotationPointX * scale, -this.rotationPointY * scale, -this.rotationPointZ * scale);
            }
         } else {
            poseStack.pushPose();
            poseStack.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
            if (this.rotateAngleZ != 0.0F) {
               poseStack.mulPose(new Quaternionf().rotateZ(this.rotateAngleZ));
            }
            if (this.rotateAngleY != 0.0F) {
               poseStack.mulPose(new Quaternionf().rotateY(this.rotateAngleY));
            }
            if (this.rotateAngleX != 0.0F) {
               poseStack.mulPose(new Quaternionf().rotateX(this.rotateAngleX));
            }
            this.drawShapes(poseStack, consumer, scale, uvOffU, uvOffV, uvScaleU, uvScaleV);
            this.renderChildren(poseStack, consumer, scale, uvOffU, uvOffV, uvScaleU, uvScaleV);
            poseStack.popPose();
         }

         poseStack.translate(-this.offsetX, -this.offsetY, -this.offsetZ);
      }
   }

   private void drawShapes(PoseStack poseStack, VertexConsumer consumer, float scale, Matrix3f uvMatrix, float r, float g, float b, float a) {
      for (DrawnShape shape : this.shapeList) {
         shape.draw(poseStack, consumer, scale, uvMatrix, r, g, b, a);
      }
   }

   private void renderChildren(PoseStack poseStack, VertexConsumer consumer, float scale, Matrix3f uvMatrix, float r, float g, float b, float a) {
      if (this.childModels != null) {
         for (int i = 0; i < this.childModels.size(); i++) {
            this.childModels.get(i).render(poseStack, consumer, scale, uvMatrix, r, g, b, a);
         }
      }
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, float scale, Matrix3f uvMatrix, float r, float g, float b, float a) {
      if (!this.isHidden && this.showModel) {
         poseStack.translate(this.offsetX, this.offsetY, this.offsetZ);
         if (this.rotateAngleX == 0.0F && this.rotateAngleY == 0.0F && this.rotateAngleZ == 0.0F) {
            if (this.rotationPointX == 0.0F && this.rotationPointY == 0.0F && this.rotationPointZ == 0.0F) {
               this.drawShapes(poseStack, consumer, scale, uvMatrix, r, g, b, a);
               this.renderChildren(poseStack, consumer, scale, uvMatrix, r, g, b, a);
            } else {
               poseStack.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
               this.drawShapes(poseStack, consumer, scale, uvMatrix, r, g, b, a);
               this.renderChildren(poseStack, consumer, scale, uvMatrix, r, g, b, a);
               poseStack.translate(-this.rotationPointX * scale, -this.rotationPointY * scale, -this.rotationPointZ * scale);
            }
         } else {
            poseStack.pushPose();
            poseStack.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
            if (this.rotateAngleZ != 0.0F) {
               poseStack.mulPose(new Quaternionf().rotateZ(this.rotateAngleZ));
            }
            if (this.rotateAngleY != 0.0F) {
               poseStack.mulPose(new Quaternionf().rotateY(this.rotateAngleY));
            }
            if (this.rotateAngleX != 0.0F) {
               poseStack.mulPose(new Quaternionf().rotateX(this.rotateAngleX));
            }
            this.drawShapes(poseStack, consumer, scale, uvMatrix, r, g, b, a);
            this.renderChildren(poseStack, consumer, scale, uvMatrix, r, g, b, a);
            poseStack.popPose();
         }

         poseStack.translate(-this.offsetX, -this.offsetY, -this.offsetZ);
      }
   }

   public void renderWithRotation(PoseStack poseStack, VertexConsumer consumer, float scale, float uvOffU, float uvOffV, float uvScaleU, float uvScaleV) {
      if (!this.isHidden && this.showModel) {
         poseStack.pushPose();
         poseStack.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
         if (this.rotateAngleY != 0.0F) {
            poseStack.mulPose(new Quaternionf().rotateY(this.rotateAngleY));
         }
         if (this.rotateAngleX != 0.0F) {
            poseStack.mulPose(new Quaternionf().rotateX(this.rotateAngleX));
         }
         if (this.rotateAngleZ != 0.0F) {
            poseStack.mulPose(new Quaternionf().rotateZ(this.rotateAngleZ));
         }
         this.drawShapes(poseStack, consumer, scale, uvOffU, uvOffV, uvScaleU, uvScaleV);
         poseStack.popPose();
      }
   }

   public void postRender(PoseStack poseStack, float scale) {
      if (!this.isHidden && this.showModel) {
         if (this.rotateAngleX != 0.0F || this.rotateAngleY != 0.0F || this.rotateAngleZ != 0.0F) {
            poseStack.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
            if (this.rotateAngleZ != 0.0F) {
               poseStack.mulPose(new Quaternionf().rotateZ(this.rotateAngleZ));
            }
            if (this.rotateAngleY != 0.0F) {
               poseStack.mulPose(new Quaternionf().rotateY(this.rotateAngleY));
            }
            if (this.rotateAngleX != 0.0F) {
               poseStack.mulPose(new Quaternionf().rotateX(this.rotateAngleX));
            }
         } else if (this.rotationPointX != 0.0F || this.rotationPointY != 0.0F || this.rotationPointZ != 0.0F) {
            poseStack.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
         }
      }
   }

   public ShapeRenderer setTextureSize(int width, int height) {
      this.textureWidth = width;
      this.textureHeight = height;
      return this;
   }
}
