// Port fiel do original 1.7.10 (Fase 6a) - renderer de cubo tbl (herdeiro do ModelRenderer 1.7).
package com.fiskmods.heroes.client.pack.json.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import org.joml.Quaternionf;

/**
 * NOTA (1.21.1): no 1.7 estendia ModelRenderer (ModelBase+nome, campos
 * publicos field_78800_c etc.); aqui os mesmos campos viram membros proprios
 * (rotationPoint/rotateAngle/textureOffset/showModel/isHidden/mirror),
 * cubeList guarda TblModelCube (posicoes sem expandir para o Mocap) e o
 * render imediato (func_78785_a) vira PoseStack+VertexConsumer que, como
 * no original, reseta o estado inicial apos renderizar.
 */
public abstract class AbstractTblModelRenderer {
   public AbstractTblModelRenderer parent;
   public String modelName;
   public float rotationPointX;
   public float rotationPointY;
   public float rotationPointZ;
   public float rotateAngleX;
   public float rotateAngleY;
   public float rotateAngleZ;
   public boolean showModel = true;
   public boolean isHidden = false;
   public boolean mirror = false;
   public int textureOffsetX;
   public int textureOffsetY;
   public int textureWidth;
   public int textureHeight;
   public final List<TblModelCube> cubeList = new ArrayList<>();
   public final List<AbstractTblModelRenderer> childModels = new ArrayList<>();
   private float defRotationPointX;
   private float defRotationPointY;
   private float defRotationPointZ;
   private float defRotateAngleX;
   private float defRotateAngleY;
   private float defRotateAngleZ;

   public AbstractTblModelRenderer(TblModelBase model, String name) {
      this.modelName = name;
      this.textureWidth = model.getTexWidth();
      this.textureHeight = model.getTexHeight();
      model.add(this);
   }

   // fiel: func_78792_a do ModelRenderer (addChild + parent)
   public void addChild(AbstractTblModelRenderer renderer) {
      this.childModels.add(renderer);
      renderer.parent = this;
   }

   protected void setInitState() {
      this.defRotationPointX = this.rotationPointX;
      this.defRotationPointY = this.rotationPointY;
      this.defRotationPointZ = this.rotationPointZ;
      this.defRotateAngleX = this.rotateAngleX;
      this.defRotateAngleY = this.rotateAngleY;
      this.defRotateAngleZ = this.rotateAngleZ;
   }

   // fiel: func_78785_a do original (ModelRenderer.render + resetOwnDefaults)
   public void render(PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color, float scale) {
      if (this.showModel && !this.isHidden) {
         pose.pushPose();
         pose.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
         if (this.rotateAngleZ != 0.0F) {
            pose.mulPose(new Quaternionf().rotateZ(this.rotateAngleZ));
         }

         if (this.rotateAngleY != 0.0F) {
            pose.mulPose(new Quaternionf().rotateY(this.rotateAngleY));
         }

         if (this.rotateAngleX != 0.0F) {
            pose.mulPose(new Quaternionf().rotateX(this.rotateAngleX));
         }

         for (TblModelCube cube : this.cubeList) {
            cube.render(pose.last(), consumer, scale, packedLight, packedOverlay, color);
         }

         for (AbstractTblModelRenderer child : this.childModels) {
            child.render(pose, consumer, packedLight, packedOverlay, color, scale);
         }

         pose.popPose();
      }

      this.resetOwnDefaults();
   }

   private void resetOwnDefaults() {
      this.rotationPointX = this.defRotationPointX;
      this.rotationPointY = this.defRotationPointY;
      this.rotationPointZ = this.defRotationPointZ;
      this.rotateAngleX = this.defRotateAngleX;
      this.rotateAngleY = this.defRotateAngleY;
      this.rotateAngleZ = this.defRotateAngleZ;
   }

   public void resetDefaults() {
      this.resetOwnDefaults();
      this.childModels.forEach(AbstractTblModelRenderer::resetDefaults);
   }
}
