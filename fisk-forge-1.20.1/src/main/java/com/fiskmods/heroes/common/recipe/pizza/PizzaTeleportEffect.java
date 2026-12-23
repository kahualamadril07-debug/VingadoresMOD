package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.client.resources.language.I18n;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

public class PizzaTeleportEffect implements PizzaEffect {
   public final float range;

   public PizzaTeleportEffect(float range) {
      this.range = range;
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      if (!entity.worldObj.isRemote) {
         boolean flag = false;
         int i = 0;

         while (++i < 8 && !(flag = this.teleportRandomly(entity, this.range * (1 + amplified)))) {
         }

         if (flag && entity instanceof ServerPlayer) {
            ((ServerPlayer)entity).mountEntity(null);
            ((ServerPlayer)entity)
               .playerNetServerHandler
               .setPlayerLocation(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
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
      double d0 = entity.posX + (entity.getRNG().nextDouble() - 0.5) * range;
      double d1 = entity.posY + (entity.getRNG().nextDouble() - 0.5) * range;
      double d2 = entity.posZ + (entity.getRNG().nextDouble() - 0.5) * range;
      return this.teleportTo(entity, d0, d1, d2);
   }

   protected boolean teleportTo(LivingEntity entity, double x, double y, double z) {
      EnderTeleportEvent event = new EnderTeleportEvent(entity, x, y, z, 0.0F);
      if (MinecraftForge.EVENT_BUS.post(event)) {
         return false;
      }

      double d3 = entity.posX;
      double d4 = entity.posY;
      double d5 = entity.posZ;
      entity.posX = event.targetX;
      entity.posY = event.targetY;
      entity.posZ = event.targetZ;
      boolean flag = false;
      int i = Mth.floor_double(entity.posX);
      int j = Mth.floor_double(entity.posY);
      int k = Mth.floor_double(entity.posZ);
      if (entity.worldObj.blockExists(i, j, k)) {
         boolean flag1 = false;

         while (!flag1 && j > 0) {
            Block block = entity.worldObj.getBlock(i, j - 1, k);
            if (block.getMaterial().blocksMovement()) {
               flag1 = true;
            } else {
               entity.posY--;
               j--;
            }
         }

         if (flag1) {
            entity.setPosition(entity.posX, entity.posY, entity.posZ);
            if (entity.worldObj.getCollidingBoundingBoxes(entity, entity.boundingBox).isEmpty() && !entity.worldObj.isAnyLiquid(entity.boundingBox)) {
               flag = true;
            }
         }
      }

      if (!flag) {
         entity.setPosition(d3, d4, d5);
         return false;
      }

      short short1 = 128;

      for (int l = 0; l < short1; l++) {
         double d6 = l / (short1 - 1.0);
         float f = (entity.getRNG().nextFloat() - 0.5F) * 0.2F;
         float f1 = (entity.getRNG().nextFloat() - 0.5F) * 0.2F;
         float f2 = (entity.getRNG().nextFloat() - 0.5F) * 0.2F;
         double d7 = d3 + (entity.posX - d3) * d6 + (entity.getRNG().nextDouble() - 0.5) * entity.width * 2.0;
         double d8 = d4 + (entity.posY - d4) * d6 + entity.getRNG().nextDouble() * entity.height;
         double d9 = d5 + (entity.posZ - d5) * d6 + (entity.getRNG().nextDouble() - 0.5) * entity.width * 2.0;
         entity.worldObj.spawnParticle("portal", d7, d8, d9, f, f1, f2);
      }

      entity.worldObj.playSoundEffect(d3, d4, d5, "mob.endermen.portal", 1.0F, 1.0F);
      entity.playSound("mob.endermen.portal", 1.0F, 1.0F);
      return true;
   }
}
