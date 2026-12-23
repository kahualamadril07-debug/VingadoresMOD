package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.common.DoubleIterator;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.util.Vec3;

public class BodyAnimation {
   private static final String[] VAR_NAMES = new String[]{
      "motX", "motY", "motZ", "lookX", "lookY", "lookZ", "limbSwing", "limbSwingAmount", "ticks", "bodyYaw", "yaw", "pitch"
   };
   private final IAnimation<ModelBiped> animation;
   private double[] pivotPoint = new double[3];
   private boolean isPivotSet;
   private float pivotScale;
   private boolean isFirstPerson;
   private boolean firstPerson;
   private GLProxy gl;

   public BodyAnimation(IAnimation<ModelBiped> anim) {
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
                  this.gl
                     .translate(
                        this.pivotPoint[0] * 0.6F * this.pivotScale, this.pivotPoint[1] * 1.8F * this.pivotScale, this.pivotPoint[2] * 0.6F * this.pivotScale
                     );
               }

               DoubleIterator i = DoubleIterator.of(data);
               this.gl.rotate(i.next(), i.next(), i.next(), i.next());
               if (this.isPivotSet) {
                  this.gl
                     .translate(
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
      this.animation.set(0, motion.field_72450_a);
      this.animation.set(1, motion.field_72448_b);
      this.animation.set(2, motion.field_72449_c);
      this.animation.set(3, look.field_72450_a);
      this.animation.set(4, look.field_72448_b);
      this.animation.set(5, look.field_72449_c);
      this.animation.set(6, limbSwing);
      this.animation.set(7, limbSwingAmount);
      this.animation.set(8, ticks);
      this.animation.set(9, renderYawOffset);
      this.animation.set(10, rotationYaw);
      this.animation.set(11, rotationPitch);
   }

   public void apply(
      ModelBiped model,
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
}
