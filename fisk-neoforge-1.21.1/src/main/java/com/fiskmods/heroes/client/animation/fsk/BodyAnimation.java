package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.common.DoubleIterator;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de BodyAnimation (1.7.10): animações de corpo aplicadas ao modelo biped.
 * ModelBiped 1.7.10 vira HumanoidModel no 1.21.1; GLProxy.RENDER (GL global) vira
 * instância sobre PoseStack temporária até o hook de câmera do lote render.
 */
public class BodyAnimation {
   private static final String[] VAR_NAMES = new String[]{
      "motX", "motY", "motZ", "lookX", "lookY", "lookZ", "limbSwing", "limbSwingAmount", "ticks", "bodyYaw", "yaw", "pitch"
   };
   private final IAnimation<HumanoidModel<?>> animation;
   private double[] pivotPoint = new double[3];
   private boolean isPivotSet;
   private float pivotScale;
   private boolean isFirstPerson;
   private boolean firstPerson;
   private GLProxy gl;

   public BodyAnimation(IAnimation<HumanoidModel<?>> anim) {
      this.animation = anim;
      anim.addListener(this::listen);
      anim.init(VAR_NAMES);
      anim.setup(null);
   }

   private void listen(String channel, double[] data) {
      if (this.gl != null) {
         if (channel.equals("firstPerson")) {
            this.firstPerson = data.length > 0 && data[0] == 1.0;
         } else if (this.isFirstPerson == this.firstPerson) {
            if (channel.equals("rotate")) {
               if (this.isPivotSet) {
                  this.gl.translate(
                     this.pivotPoint[0] * 0.6F * this.pivotScale, this.pivotPoint[1] * 1.8F * this.pivotScale, this.pivotPoint[2] * 0.6F * this.pivotScale
                  );
               }

               DoubleIterator i = DoubleIterator.of(data);
               this.gl.rotate(i.next(), i.next(), i.next(), i.next());
               if (this.isPivotSet) {
                  this.gl.translate(
                     -this.pivotPoint[0] * 0.6F * this.pivotScale,
                     -this.pivotPoint[1] * 1.8F * this.pivotScale,
                     -this.pivotPoint[2] * 0.6F * this.pivotScale
                  );
               }
            } else if (channel.equals("translate")) {
               DoubleIterator i = DoubleIterator.of(data);
               this.gl.translate(i.next() * this.pivotScale, i.next() * this.pivotScale, i.next() * this.pivotScale);
            } else if (channel.equals("pivot")) {
               System.arraycopy(data, 0, this.pivotPoint, 0, Math.min(data.length, 3));
               this.isPivotSet = true;
            }
         }
      }
   }

   private void acceptData(
      Vec3 motion, Vec3 look, double limbSwing, double limbSwingAmount, double ticks, double renderYawOffset, double rotationYaw, double rotationPitch
   ) {
      this.animation.set(0, motion.x);
      this.animation.set(1, motion.y);
      this.animation.set(2, motion.z);
      this.animation.set(3, look.x);
      this.animation.set(4, look.y);
      this.animation.set(5, look.z);
      this.animation.set(6, limbSwing);
      this.animation.set(7, limbSwingAmount);
      this.animation.set(8, ticks);
      this.animation.set(9, renderYawOffset);
      this.animation.set(10, rotationYaw);
      this.animation.set(11, rotationPitch);
   }

   public void apply(
      HumanoidModel<?> model,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch,
      Vec3 motion,
      Vec3 look,
      float... data
   ) {
      this.gl = null;
      this.animation.prime(data);
      this.acceptData(motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch);
      this.animation.apply(model);
   }

   public void apply(
      Vec3 motion,
      Vec3 look,
      GLProxy glProxy,
      float scale,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch,
      float... data
   ) {
      this.pivotScale = scale;
      this.isPivotSet = false;
      this.firstPerson = false;
      this.gl = glProxy;
      this.animation.prime(data);
      this.acceptData(motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch);
      this.animation.acceptData().run();
   }

   public void applyFirstPerson(Vec3 motion, Vec3 look, float ticks, float... data) {
      this.isFirstPerson = true;
      this.apply(motion, look, GLProxy.RENDER, 1.0F, 0.0F, 0.0F, ticks, 0.0F, 0.0F, 0.0F, data);
      this.isFirstPerson = false;
   }

   // NOTA (Fase 6e): overload sobre o ModelBipedMultiLayer (tipo do BIPED no
   // port, F6a) — o campo segue tipado HumanoidModel (F5b); cast unchecked
   // espelhando apply(HumanoidModel). O lote hero-render unifica o tipo.
   @SuppressWarnings("unchecked")
   public void apply(
      ModelBipedMultiLayer model,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch,
      Vec3 motion,
      Vec3 look,
      float... data
   ) {
      this.gl = null;
      this.animation.prime(data);
      this.acceptData(motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch);
      ((IAnimation<ModelBipedMultiLayer>) (IAnimation)this.animation).apply(model);
   }
}
