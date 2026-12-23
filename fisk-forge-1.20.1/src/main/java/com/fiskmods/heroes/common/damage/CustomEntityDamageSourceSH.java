package com.fiskmods.heroes.common.damage;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.network.chat.Component;

public class CustomEntityDamageSourceSH extends EntityDamageSourceSH {
   private final String message;

   public CustomEntityDamageSourceSH(Entity entity, String message) {
      super("custom", entity);
      this.message = message;
      this.getExtendedDamage().setIndirect();
   }

   public Component getDeathMessage(LivingEntity entity) {
      return new ChatComponentTranslation(this.message, new Object[]{entity.getFormattedCommandSenderName(), this.damageSourceEntity.getFormattedCommandSenderName()});
   }
}
