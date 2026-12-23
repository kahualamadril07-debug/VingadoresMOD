package com.fiskmods.heroes.common.damage;

import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.IChatComponent;

public class CustomEntityDamageSourceSH extends EntityDamageSourceSH {
   private final String message;

   public CustomEntityDamageSourceSH(Entity entity, String message) {
      super("custom", entity);
      this.message = message;
      this.getExtendedDamage().setIndirect();
   }

   public IChatComponent getDeathMessage(LivingEntity entity) {
      return new ChatComponentTranslation(this.message, new Object[]{entity.getFormattedCommandSenderName(), this.damageSourceEntity.getFormattedCommandSenderName()});
   }
}
