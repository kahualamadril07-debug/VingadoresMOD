package com.fiskmods.heroes.common.damage;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public class CustomDamageSourceSH extends DamageSourceSH {
   private final String message;

   public CustomDamageSourceSH(String message) {
      super("custom");
      this.message = message;
      this.getExtendedDamage().setIndirect();
   }

   public IChatComponent func_151519_b(EntityLivingBase entity) {
      return new ChatComponentTranslation(this.message, new Object[]{entity.func_145748_c_()});
   }
}
