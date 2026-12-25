package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.common.compat.MinecraftForge;
import com.fiskmods.heroes.common.compat.event.EnderTeleportEvent;

public class PizzaTeleportEffect implements PizzaEffect {
   public final float range;

   public PizzaTeleportEffect(float range) {
      this.range = range;
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      if (!entity.level.isClientSide) {
         boolean flag = false;
         int i = 0;

         while (++i < 8 && !(flag = this.teleportRandomly(entity, this.range * (1 + amplified)))) {
         }

         if (flag && entity instanceof ServerPlayer) {
            ((ServerPlayer)entity).mountEntity(null);
            ((ServerPlayer)entity)
               .playerNetServerHandler
               .setPlayerLocation(entity.getX(), entity.getY(), entity.getZ(), entity.yRot, entity.xRot);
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
         + Language.translateToLocalFormatted("tooltip.pizza.effects.teleport", new Object[]{ItemStack.field_111284_a.format(this.range * (1 + amplified))});
   }

   protected boolean teleportRandomly(LivingEntity entity, float range) {
      double d0 = entity.getX() + (entity.getRNG().nextDouble() - 0.5) * range;
      double d1 = entity.getY() + (entity.getRNG().nextDouble() - 0.5) * range;
      double d2 = entity.getZ() + (entity.getRNG().nextDouble() - 0.5) * range;
      return this.teleportTo(entity, d0, d1, d2);
   }

   protected boolean teleportTo(LivingEntity entity, double x, double y, double z) {
      EnderTeleportEvent event = new EnderTeleportEvent(entity, x, y, z, 0.0F);
      if (MinecraftForge.EVENT_BUS.post(event)) {
         return false;
      }

      double d3 = entity.getX();
      double d4 = entity.getY();
      double d5 = entity.getZ();
      entity.posX = event.targetX;
      entity.posY = event.targetY;
      entity.posZ = event.targetZ;
      boolean flag = false;
      int i = Mth.floor(entity.getX());
      int j = Mth.floor(entity.getY());
      int k = Mth.floor(entity.getZ());
      if (entity.level.hasChunkAt(i, j, k)) {
         boolean flag1 = false;

         while (!flag1 && j > 0) {
            Block block = entity.level.getBlockState(i, j - 1, k);
            if (block.defaultBlockState().blocksMovement()) {
               flag1 = true;
            } else {
               entity.getY()--;
               j--;
            }
         }

         if (flag1) {
            entity.setPos(entity.getX(), entity.getY(), entity.getZ());
            if (entity.level.getCollisions(entity, entity.getBoundingBox()).isEmpty() && !entity.level.isAnyLiquid(entity.getBoundingBox())) {
               flag = true;
            }
         }
      }

      if (!flag) {
         entity.setPos(d3, d4, d5);
         return false;
      }

      short short1 = 128;

      for (int l = 0; l < short1; l++) {
         double d6 = l / (short1 - 1.0);
         float f = (entity.getRNG().nextFloat() - 0.5F) * 0.2F;
         float f1 = (entity.getRNG().nextFloat() - 0.5F) * 0.2F;
         float f2 = (entity.getRNG().nextFloat() - 0.5F) * 0.2F;
         double d7 = d3 + (entity.getX() - d3) * d6 + (entity.getRNG().nextDouble() - 0.5) * entity.width * 2.0;
         double d8 = d4 + (entity.getY() - d4) * d6 + entity.getRNG().nextDouble() * entity.height;
         double d9 = d5 + (entity.getZ() - d5) * d6 + (entity.getRNG().nextDouble() - 0.5) * entity.width * 2.0;
         entity.level.spawnParticle("portal", d7, d8, d9, f, f1, f2);
      }

      entity.level.playSound(d3, d4, d5, "mob.endermen.portal", 1.0F, 1.0F);
      entity.playSound("mob.endermen.portal", 1.0F, 1.0F);
      return true;
   }
}
