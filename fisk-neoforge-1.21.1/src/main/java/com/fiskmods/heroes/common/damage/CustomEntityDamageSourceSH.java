package com.fiskmods.heroes.common.damage;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de CustomEntityDamageSourceSH (1.7.10): mensagem de morte custom com atacante — func_151519_b original. */
public class CustomEntityDamageSourceSH extends EntityDamageSourceSH {
   private final String message;

   public CustomEntityDamageSourceSH(Entity entity, String message) {
      super("custom", entity);
      this.message = message;
      this.getExtendedDamage().setIndirect();
   }

   // fiel: func_151519_b — vítima + atacante (field_76386_o = getEntity)
   public Component getDeathMessage(LivingEntity entity) {
      return Component.translatable(this.message, entity.getDisplayName(), this.getEntity().getDisplayName());
   }
}
