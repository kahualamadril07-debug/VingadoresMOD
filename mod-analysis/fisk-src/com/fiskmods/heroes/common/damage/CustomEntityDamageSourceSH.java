package com.fiskmods.heroes.common.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public class CustomEntityDamageSourceSH extends EntityDamageSourceSH {
   private final String message;

   public CustomEntityDamageSourceSH(Entity entity, String message) {
      super("custom", entity);
      this.message = message;
      this.getExtendedDamage().setIndirect();
   }

   public IChatComponent func_151519_b(EntityLivingBase entity) {
      return new ChatComponentTranslation(this.message, new Object[]{entity.func_145748_c_(), this.field_76386_o.func_145748_c_()});
   }
}
