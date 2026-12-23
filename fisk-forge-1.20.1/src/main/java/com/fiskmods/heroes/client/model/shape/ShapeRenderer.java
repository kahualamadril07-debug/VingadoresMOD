package com.fiskmods.heroes.client.model.shape;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.ArrayList;
import java.util.List;
import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.PositionTextureVertex;
import com.fiskmods.heroes.client.compat.GLAllocation;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public class ShapeRenderer {
   public float textureWidth;
   public float textureHeight;
   public float rotationPointX;
   public float rotationPointY;
   public float rotationPointZ;
   public float rotateAngleX;
   public float rotateAngleY;
   public float rotateAngleZ;
   private boolean compiled;
   private int displayList;
   public boolean showModel = true;
   public boolean isHidden;
   public List<DrawnShape> shapeList = new ArrayList<>();
   public List<ShapeRenderer> childModels;
   public List<PositionTextureVertex> vertexList;
   public int vertexMode;
   public float offsetX;
   public float offsetY;
   public float offsetZ;

   public ShapeRenderer(int width, int height) {
      this.setTextureSize(width, height);
   }

   public ShapeRenderer(ModelBase model) {
      this(model.textureWidth, model.textureHeight);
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
         PositionTextureVertex v = this.vertexList.get(0);
         this.vertexList.set(0, this.vertexList.get(2));
         this.vertexList.set(2, v);
      } else if (this.vertexList.size() > 2) {
         PositionTextureVertex v = this.vertexList.get(0);
         this.vertexList.set(0, this.vertexList.get(this.vertexList.size() - 2));
         this.vertexList.set(this.vertexList.size() - 2, v);
      }

      return this;
   }

   public void build() {
      this.addShape(this.vertexList.toArray(new PositionTextureVertex[0]));
      this.vertexList.clear();
   }

   public void addVertex(float x, float y, float z, float textureX, float textureY) {
      this.addVertex(new PositionTextureVertex(x, y, z, textureX, textureY));
   }

   public void addVertex(Vec3 vector, float textureX, float textureY) {
      this.addVertex(new PositionTextureVertex(vector, textureX, textureY));
   }

   public void addVertex(Vec3 vector, double textureX, double textureY) {
      this.addVertex(vector, (float)textureX, (float)textureY);
   }

   public void addVertex(PositionTextureVertex vertex) {
      this.vertexList.add(vertex);
   }

   public void addShape(PositionTextureVertex... vertices) {
      for (PositionTextureVertex vertex : vertices) {
         vertex.texturePositionX = vertex.texturePositionX / this.textureWidth;
         vertex.texturePositionY = vertex.texturePositionY / this.textureHeight;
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

   @SideOnly(Side.CLIENT)
   public void render(float scale) {
      if (!this.isHidden && this.showModel) {
         if (!this.compiled) {
            this.compileDisplayList(scale);
         }

         GL11.glTranslatef(this.offsetX, this.offsetY, this.offsetZ);
         if (this.rotateAngleX == 0.0F && this.rotateAngleY == 0.0F && this.rotateAngleZ == 0.0F) {
            if (this.rotationPointX == 0.0F && this.rotationPointY == 0.0F && this.rotationPointZ == 0.0F) {
               GL11.glCallList(this.displayList);
               if (this.childModels != null) {
                  for (int i = 0; i < this.childModels.size(); i++) {
                     this.childModels.get(i).render(scale);
                  }
               }
            } else {
               GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
               GL11.glCallList(this.displayList);
               if (this.childModels != null) {
                  for (int i = 0; i < this.childModels.size(); i++) {
                     this.childModels.get(i).render(scale);
                  }
               }

               GL11.glTranslatef(-this.rotationPointX * scale, -this.rotationPointY * scale, -this.rotationPointZ * scale);
            }
         } else {
            GL11.glPushMatrix();
            GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
            if (this.rotateAngleZ != 0.0F) {
               GL11.glRotatef(this.rotateAngleZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
            }

            if (this.rotateAngleY != 0.0F) {
               GL11.glRotatef(this.rotateAngleY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            }

            if (this.rotateAngleX != 0.0F) {
               GL11.glRotatef(this.rotateAngleX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            }

            GL11.glCallList(this.displayList);
            if (this.childModels != null) {
               for (int i = 0; i < this.childModels.size(); i++) {
                  this.childModels.get(i).render(scale);
               }
            }

            GL11.glPopMatrix();
         }

         GL11.glTranslatef(-this.offsetX, -this.offsetY, -this.offsetZ);
      }
   }

   @SideOnly(Side.CLIENT)
   public void renderWithRotation(float scale) {
      if (!this.isHidden && this.showModel) {
         if (!this.compiled) {
            this.compileDisplayList(scale);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
         if (this.rotateAngleY != 0.0F) {
            GL11.glRotatef(this.rotateAngleY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (this.rotateAngleX != 0.0F) {
            GL11.glRotatef(this.rotateAngleX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }

         if (this.rotateAngleZ != 0.0F) {
            GL11.glRotatef(this.rotateAngleZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         GL11.glCallList(this.displayList);
         GL11.glPopMatrix();
      }
   }

   @SideOnly(Side.CLIENT)
   public void postRender(float scale) {
      if (!this.isHidden && this.showModel) {
         if (!this.compiled) {
            this.compileDisplayList(scale);
         }

         if (this.rotateAngleX != 0.0F || this.rotateAngleY != 0.0F || this.rotateAngleZ != 0.0F) {
            GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
            if (this.rotateAngleZ != 0.0F) {
               GL11.glRotatef(this.rotateAngleZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
            }

            if (this.rotateAngleY != 0.0F) {
               GL11.glRotatef(this.rotateAngleY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            }

            if (this.rotateAngleX != 0.0F) {
               GL11.glRotatef(this.rotateAngleX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            }
         } else if (this.rotationPointX != 0.0F || this.rotationPointY != 0.0F || this.rotationPointZ != 0.0F) {
            GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   private void compileDisplayList(float scale) {
      this.displayList = GLAllocation.generateDisplayLists(1);
      GL11.glNewList(this.displayList, 4864);
      Tessellator tessellator = Tessellator.instance;

      for (DrawnShape element : this.shapeList) {
         element.draw(tessellator, scale);
      }

      GL11.glEndList();
      this.compiled = true;
   }

   public ShapeRenderer setTextureSize(int width, int height) {
      this.textureWidth = width;
      this.textureHeight = height;
      return this;
   }
}
