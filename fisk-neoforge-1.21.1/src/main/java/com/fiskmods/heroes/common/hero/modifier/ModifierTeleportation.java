package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.common.world.TeleporterMoon;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Port fiel de ModifierTeleportation (1.7.10): teletransporte (Noturno) — lógica original integral. */
public class ModifierTeleportation extends Modifier {
   public ModifierTeleportation() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         int delay = Vars.TELEPORT_DELAY.get(entity) & 255;
         SHHelper.incr(Vars.TELEPORT_TIMER, entity, 5.0F, delay > 0);
         if (delay > 0) {
            delay--;
            if (Vars.TELEPORT_DELAY.set(entity, (byte)delay).success() && delay == 0 && !entity.level().isClientSide()) {
               DimensionalCoords coords = Vars.TELEPORT_DEST.get(entity);
               if (coords != null) {
                  if (entity.isPassenger()) {
                     entity.stopRiding(); // fiel: func_70078_a(null)
                  }

                  int id = Vars.GRABBED_BY.get(entity);
                  Entity grabber;
                  if (id > -1 && (grabber = entity.level().getEntity(id)) != null) {
                     Vars.GRAB_ID.set(grabber, -1).sync();
                     Vars.GRABBED_BY.set(entity, -1).sync();
                  }

                  Vars.TELEPORT_DEST.set(entity, null);
                  // fiel: coords.dimension != dimensão atual -> transferência de dimensão (Lua) — fase 7 (dimensões 1.21.1)
                  BlockPos pos = new BlockPos(coords.x, coords.y, coords.z);
                  BlockState block = entity.level().getBlockState(pos.below());
                  net.minecraft.world.phys.shapes.VoxelShape shape = block.getCollisionShape(entity.level(), pos.below());
                  double destY = shape.isEmpty() ? coords.y - 1 : shape.bounds().maxY;
                  entity.teleportTo(coords.x + 0.5, destY, coords.z + 0.5); // fiel: func_70634_a
                  entity.fallDistance = 0.0F;
               }
            }
         }
      }
   }
}
