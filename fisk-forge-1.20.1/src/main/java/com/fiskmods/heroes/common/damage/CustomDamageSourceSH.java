package com.fiskmods.heroes.common.damage;

import net.minecraft.world.level.entity.LivingEntity;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.IChatComponent;

public class CustomDamageSourceSH extends DamageSourceSH {
   private final String message;

   public CustomDamageSourceSH(String message) {
      super("custom");
      this.message = message;
      this.getExtendedDamage().setIndirect();
   }

   public IChatComponent getDeathMessage(LivingEntity entity) {
      return new ChatComponentTranslation(this.message, new Object[]{entity.getFormattedCommandSenderName()});
   }
}
