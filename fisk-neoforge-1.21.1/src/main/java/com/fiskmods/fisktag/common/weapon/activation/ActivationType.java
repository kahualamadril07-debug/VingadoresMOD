package com.fiskmods.fisktag.common.weapon.activation;

import java.util.function.Supplier;

/** Port fiel de ActivationType (1.7.10). */
public enum ActivationType {
   NORMAL(ActivationNormal::new),
   AUTO(ActivationAuto::new),
   CHARGED(ActivationCharged::new),
   PRECHARGED(ActivationPreCharged::new),
   SHIELD(ActivationShield::new);

   public final Supplier<Activation> activation;

   ActivationType(Supplier<Activation> activation) {
      this.activation = activation;
   }
}
