package com.fiskmods.heroes.common.damage;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.network.chat.Component;

public class CustomDamageSourceSH extends DamageSourceSH {
   private final String message;

   public CustomDamageSourceSH(String message) {
      super("custom");
      this.message = message;
      this.getExtendedDamage().setIndirect();
   }

   public Component getDeathMessage(LivingEntity entity) {
      return new ChatComponentTranslation(this.message, new Object[]{entity.getFormattedCommandSenderName()});
   }
}
