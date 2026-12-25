package com.fiskmods.heroes.common.damage;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de CustomDamageSourceSH (1.7.10): mensagem de morte custom — func_151519_b original (getLocalizedDeathMessage). */
public class CustomDamageSourceSH extends DamageSourceSH {
   private final String message;

   public CustomDamageSourceSH(String message) {
      super("custom");
      this.message = message;
      this.getExtendedDamage().setIndirect();
   }

   // fiel: func_151519_b — mensagem traduzida com o nome da vítima
   public Component getDeathMessage(LivingEntity entity) {
      return Component.translatable(this.message, entity.getDisplayName());
   }
}
