package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

public class PizzaTeleportEffect implements PizzaEffect {
   public final float range;

   public PizzaTeleportEffect(float range) {
      this.range = range;
   }

   @Override
   public void execute(EntityLivingBase entity, Nutrition nutrition, int amplified) {
      if (!entity.field_70170_p.field_72995_K) {
         boolean flag = false;
         int i = 0;

         while (++i < 8 && !(flag = this.teleportRandomly(entity, this.range * (1 + amplified)))) {
         }

         if (flag && entity instanceof EntityPlayerMP) {
            ((EntityPlayerMP)entity).func_70078_a(null);
            ((EntityPlayerMP)entity)
               .field_71135_a
               .func_147364_a(entity.field_70165_t, entity.field_70163_u, entity.field_70161_v, entity.field_70177_z, entity.field_70125_A);
         }
      }
   }

   @Override
   public boolean isNegative() {
      return true;
   }

   @Override
   public String getDescription(int amplified) {
      return EnumChatFormatting.LIGHT_PURPLE
         + StatCollector.func_74837_a("tooltip.pizza.effects.teleport", new Object[]{ItemStack.field_111284_a.format(this.range * (1 + amplified))});
   }

   protected boolean teleportRandomly(EntityLivingBase entity, float range) {
      double d0 = entity.field_70165_t + (entity.func_70681_au().nextDouble() - 0.5) * range;
      double d1 = entity.field_70163_u + (entity.func_70681_au().nextDouble() - 0.5) * range;
      double d2 = entity.field_70161_v + (entity.func_70681_au().nextDouble() - 0.5) * range;
      return this.teleportTo(entity, d0, d1, d2);
   }

   protected boolean teleportTo(EntityLivingBase entity, double x, double y, double z) {
      EnderTeleportEvent event = new EnderTeleportEvent(entity, x, y, z, 0.0F);
      if (MinecraftForge.EVENT_BUS.post(event)) {
         return false;
      }

      double d3 = entity.field_70165_t;
      double d4 = entity.field_70163_u;
      double d5 = entity.field_70161_v;
      entity.field_70165_t = event.targetX;
      entity.field_70163_u = event.targetY;
      entity.field_70161_v = event.targetZ;
      boolean flag = false;
      int i = MathHelper.func_76128_c(entity.field_70165_t);
      int j = MathHelper.func_76128_c(entity.field_70163_u);
      int k = MathHelper.func_76128_c(entity.field_70161_v);
      if (entity.field_70170_p.func_72899_e(i, j, k)) {
         boolean flag1 = false;

         while (!flag1 && j > 0) {
            Block block = entity.field_70170_p.func_147439_a(i, j - 1, k);
            if (block.func_149688_o().func_76230_c()) {
               flag1 = true;
            } else {
               entity.field_70163_u--;
               j--;
            }
         }

         if (flag1) {
            entity.func_70107_b(entity.field_70165_t, entity.field_70163_u, entity.field_70161_v);
            if (entity.field_70170_p.func_72945_a(entity, entity.field_70121_D).isEmpty() && !entity.field_70170_p.func_72953_d(entity.field_70121_D)) {
               flag = true;
            }
         }
      }

      if (!flag) {
         entity.func_70107_b(d3, d4, d5);
         return false;
      }

      short short1 = 128;

      for (int l = 0; l < short1; l++) {
         double d6 = l / (short1 - 1.0);
         float f = (entity.func_70681_au().nextFloat() - 0.5F) * 0.2F;
         float f1 = (entity.func_70681_au().nextFloat() - 0.5F) * 0.2F;
         float f2 = (entity.func_70681_au().nextFloat() - 0.5F) * 0.2F;
         double d7 = d3 + (entity.field_70165_t - d3) * d6 + (entity.func_70681_au().nextDouble() - 0.5) * entity.field_70130_N * 2.0;
         double d8 = d4 + (entity.field_70163_u - d4) * d6 + entity.func_70681_au().nextDouble() * entity.field_70131_O;
         double d9 = d5 + (entity.field_70161_v - d5) * d6 + (entity.func_70681_au().nextDouble() - 0.5) * entity.field_70130_N * 2.0;
         entity.field_70170_p.func_72869_a("portal", d7, d8, d9, f, f1, f2);
      }

      entity.field_70170_p.func_72908_a(d3, d4, d5, "mob.endermen.portal", 1.0F, 1.0F);
      entity.func_85030_a("mob.endermen.portal", 1.0F, 1.0F);
      return true;
   }
}
