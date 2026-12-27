// Port fiel de ItemHeatGun (1.7.10): feixe de calor contínuo (queima, incendeia e derrete).
// NOTA (1.21.1): HitResult no lugar de MovingObjectPosition; o campo hitInfo (distancia do
// impacto) vira olho->hit; Griefing.melt e stub do lote util/griefing (chamada mantida).
package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.ModifierMetalSkin;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.Griefing;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ItemHeatGun extends ItemUntextured {
   public ItemHeatGun() {
      super(new net.minecraft.world.item.Item.Properties().durability(1).stacksTo(1));
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      Hero hero = HeroTracker.get(player);
      if (Vars.AIMING_TIMER.get(player) >= 1.0F && hero != null && hero.hasPermission(player, "USE_HEAT_GUN")) {
         player.startUsingItem(hand);
      }

      return InteractionResultHolder.success(stack);
   }

   @Override
   public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int count) {
      Player player = entity instanceof Player ? (Player)entity : null;
      if (player == null) {
         return;
      }

      Hero hero;
      HitResult mop = null;
      if (Vars.AIMING_TIMER.get(player) >= 1.0F && (hero = HeroTracker.get(player)) != null && hero.hasPermission(player, "USE_HEAT_GUN")) {
         double range = Rule.RANGE_HEATGUN.get(player, hero).floatValue();
         mop = Raytrace.rayTrace(player, (float)range, 0, 1.0F);
         if (mop != null) {
            if (mop instanceof BlockHitResult blockHit) {
               if (!level.isClientSide()) {
                  BlockPos pos = blockHit.getBlockPos();
                  BlockPos target = pos.relative(blockHit.getDirection());
                  if (GriefRules.HEATGUN.get()) {
                     if (player.mayUseItemAt(target, blockHit.getDirection(), stack)
                        && level.isEmptyBlock(target)
                        && level.getBlockState(pos).isFlammable(level, pos, blockHit.getDirection())) {
                        level.setBlock(target, Blocks.FIRE.defaultBlockState(), 3);
                     } else if (FiskServerUtils.canEntityEdit(player, blockHit, stack)) {
                        // NOTA: Griefing.melt e stub do lote util/griefing — assinatura mantida
                        Griefing.melt(level, blockHit, Rule.RANGE_HEATGUN, (int)range, 7);
                     }
                  }
               }
            } else if (mop instanceof EntityHitResult entityHit) {
               net.minecraft.world.entity.Entity hit = entityHit.getEntity();
               if (hit.hurt(ModDamageSources.BURN.apply(player), Rule.DMG_HEATGUN.get(player, hero))) {
                  SHHelper.ignite(hit, 5);
               }

               if (hit instanceof LivingEntity living) {
                  ModifierMetalSkin.HeatSource.HEAT_GUN.applyHeat(living);
               }
            }
         }

         if (level.isClientSide()) {
            double hitDistance = mop != null ? player.getEyePosition().distanceTo(mop.getLocation()) : range;
            double length = hitDistance;
            float spread = 0.2F;
            float motion = 0.05F;
            Vec3 src = Vectors.getOffsetCoords(player, -0.375, -0.05, 0.8);
            Vec3 dest = Vectors.getOffsetCoords(player, 0.0, 0.0, length);
            length = src.distanceTo(dest);

            for (double point = 0.0; point <= length; point += 0.15) {
               Vec3 vec3 = Vectors.interpolateD(dest, src, point);
               SHParticleType.SHORT_FLAME
                  .spawn(
                     vec3.x + (Math.random() - 0.5) * spread,
                     vec3.y + (Math.random() - 0.5) * spread,
                     vec3.z + (Math.random() - 0.5) * spread,
                     (Math.random() - 0.5) * motion,
                     (Math.random() - 0.5) * motion,
                     (Math.random() - 0.5) * motion
                  );
            }
         }
      } else {
         player.stopUsingItem();
      }
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   // fiel: onEntitySwing original (sem hook na API de itens 1.21.1 — API preservada)
   public boolean onEntitySwing(LivingEntity entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }
}
