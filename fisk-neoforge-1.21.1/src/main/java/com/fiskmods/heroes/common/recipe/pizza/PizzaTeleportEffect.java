package com.fiskmods.heroes.common.recipe.pizza;

import java.text.DecimalFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;

// fiel: PizzaTeleportEffect original integral — teleporta aleatoriamente (até 8 tentativas), só no servidor
// NOTA (1.21.1): EnderTeleportEvent removido no NeoForge 21.1 -> EntityTeleportEvent base (precedente EntityEnderPearlArrow); func_72899_e -> isLoaded; func_76230_c (blocksMovement) -> isFaceSturdy(UP); func_72945_a -> noCollision(entity, bb); func_72953_d (containsAnyLiquid) replicado via fluidos do bb; func_70107_b -> setPos; func_70681_au -> getRandom; func_147364_a -> ServerPlayer.teleportTo (func_70078_a(null) sem equivalente confirmado, omitido); StatCollector -> I18n; ItemStack.field_111284_a -> DecimalFormat("#,##0.0").
public class PizzaTeleportEffect implements PizzaEffect {
   private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.0");
   public final float range;

   public PizzaTeleportEffect(float range) {
      this.range = range;
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      if (!entity.level().isClientSide()) {
         boolean flag = false;
         int i = 0;

         while (++i < 8 && !(flag = this.teleportRandomly(entity, this.range * (1 + amplified)))) {
         }

         if (flag && entity instanceof ServerPlayer player) {
            player.teleportTo(player.getX(), player.getY(), player.getZ());
         }
      }
   }

   @Override
   public boolean isNegative() {
      return true;
   }

   @Override
   public String getDescription(int amplified) {
      return ChatFormatting.LIGHT_PURPLE + I18n.get("tooltip.pizza.effects.teleport", DECIMAL_FORMAT.format(this.range * (1 + amplified)));
   }

   protected boolean teleportRandomly(LivingEntity entity, float range) {
      double d0 = entity.getX() + (entity.getRandom().nextDouble() - 0.5) * range;
      double d1 = entity.getY() + (entity.getRandom().nextDouble() - 0.5) * range;
      double d2 = entity.getZ() + (entity.getRandom().nextDouble() - 0.5) * range;
      return this.teleportTo(entity, d0, d1, d2);
   }

   protected boolean teleportTo(LivingEntity entity, double x, double y, double z) {
      EntityTeleportEvent event = new EntityTeleportEvent(entity, x, y, z);
      NeoForge.EVENT_BUS.post(event);
      if (event.isCanceled()) {
         return false;
      }

      Level level = entity.level();
      double d3 = entity.getX();
      double d4 = entity.getY();
      double d5 = entity.getZ();
      double tx = event.getTargetX();
      double ty = event.getTargetY();
      double tz = event.getTargetZ();
      boolean flag = false;
      int i = Mth.floor(tx);
      int j = Mth.floor(ty);
      int k = Mth.floor(tz);
      if (level.isLoaded(new BlockPos(i, j, k))) {
         boolean flag1 = false;

         while (!flag1 && j > 0) {
            BlockPos below = new BlockPos(i, j - 1, k);
            BlockState state = level.getBlockState(below);
            if (state.isFaceSturdy(level, below, Direction.UP)) {
               flag1 = true;
            } else {
               ty--;
               j--;
            }
         }

         if (flag1) {
            entity.setPos(tx, ty, tz);
            if (level.noCollision(entity, entity.getBoundingBox()) && !this.containsAnyLiquid(level, entity.getBoundingBox())) {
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
         float f = (entity.getRandom().nextFloat() - 0.5F) * 0.2F;
         float f1 = (entity.getRandom().nextFloat() - 0.5F) * 0.2F;
         float f2 = (entity.getRandom().nextFloat() - 0.5F) * 0.2F;
         double d7 = d3 + (entity.getX() - d3) * d6 + (entity.getRandom().nextDouble() - 0.5) * entity.getBbWidth() * 2.0;
         double d8 = d4 + (entity.getY() - d4) * d6 + entity.getRandom().nextDouble() * entity.getBbHeight();
         double d9 = d5 + (entity.getZ() - d5) * d6 + (entity.getRandom().nextDouble() - 0.5) * entity.getBbWidth() * 2.0;
         level.addParticle(ParticleTypes.PORTAL, d7, d8, d9, f, f1, f2);
      }

      level.playSound(null, d3, d4, d5, SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 1.0F, 1.0F);
      entity.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
      return true;
   }

   // fiel: func_72953_d (containsAnyLiquid) original — algum fluido dentro da caixa
   private boolean containsAnyLiquid(Level level, AABB bb) {
      BlockPos min = BlockPos.containing(bb.minX, bb.minY, bb.minZ);
      BlockPos max = BlockPos.containing(bb.maxX, bb.maxY, bb.maxZ);
      for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
         if (!level.getFluidState(pos).isEmpty()) {
            return true;
         }
      }

      return false;
   }
}
