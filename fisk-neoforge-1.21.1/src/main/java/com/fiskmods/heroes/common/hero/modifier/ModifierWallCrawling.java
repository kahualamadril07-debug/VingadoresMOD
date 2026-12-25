package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.Raytrace;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;

/**
 * Port fiel de ModifierWallCrawling (1.7.10): escalada de paredes (Homem-Aranha) — lógica original integral;
 * rede (MessageWallCrawl) na fase 7; moveEntity/moveEntityWithHeading (colisão lateral fiel) na fase 3 lote movimento.
 */
public class ModifierWallCrawling extends Modifier {
   private boolean prevJumping;

   public ModifierWallCrawling() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END) {
         WallCrawling crawling = Vars.WALL_CRAWLING.get(entity);
         if (!crawling.enabled) {
            if (!entity.level().isClientSide() && entity.isCrouching() && Vars.WEB_RAPPEL_TIMER.get(entity) == 0.0F) {
               HitResult mop = Raytrace.rayTraceBlocks(entity, 3.0, 0, 1.0F);
               if (mop != null && mop.getType() == HitResult.Type.BLOCK
                  && mop instanceof net.minecraft.world.phys.BlockHitResult bhr && bhr.getDirection().get3DDataValue() == net.minecraft.core.Direction.DOWN.get3DDataValue() && entity.verticalCollision && !entity.onGround()) {
                  crawling.setWallCrawling(entity, bhr.getDirection().get3DDataValue());
                  // fiel: MessageWallCrawl para a dimensão — rede na fase 7
                  entity.setDeltaMovement(0.0, 0.0, 0.0);
                  entity.fallDistance = 0.0F;
                  entity.horizontalCollision = true;
               }
            }
         } else if (!entity.level().isClientSide()) {
            if (crawling.timer >= 1.0F && !entity.onGround()) {
               crawling.setWallCrawling(entity, 1);
               // fiel: MessageWallCrawl — rede na fase 7
            }
         } else if (entity instanceof Player) {
            // fiel: input de pulo (MovementInput) + MessageWallCrawl — cliente/rede fases 4/7
         }
      }
   }
}
