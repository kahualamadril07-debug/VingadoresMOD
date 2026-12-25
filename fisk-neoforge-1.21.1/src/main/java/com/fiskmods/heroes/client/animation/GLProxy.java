package com.fiskmods.heroes.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Port fiel de GLProxy (1.7.10): interface de transformações do render imediato.
 * No 1.7.10 era interface com singletons RENDER/RENDER_MIRROR_X/NULL sobre GL11;
 * no 1.21.1 o pipeline é PoseStack — vira classe concreta sobre a pose corrente,
 * com a mesma semântica (ângulos em graus, como no glRotated original).
 * Lote animation/render completa os singletons e os demais métodos.
 */
public class GLProxy {
   private final PoseStack pose;

   // fiel: singleton RENDER original (GL global) — pose temporária até o hook de câmera
   public static final GLProxy RENDER = new GLProxy(new PoseStack());

   public GLProxy(PoseStack pose) {
      this.pose = pose;
   }

   public void translate(double x, double y, double z) {
      this.pose.translate(x, y, z);
   }

   public void rotate(double angle, double x, double y, double z) {
      Vector3f axis = new Vector3f((float) x, (float) y, (float) z).normalize();
      this.pose.mulPose(new Quaternionf().setAngleAxis((float) Math.toRadians(angle), axis.x, axis.y, axis.z));
   }

   public void scale(double x, double y, double z) {
      this.pose.scale((float) x, (float) y, (float) z);
   }
}
