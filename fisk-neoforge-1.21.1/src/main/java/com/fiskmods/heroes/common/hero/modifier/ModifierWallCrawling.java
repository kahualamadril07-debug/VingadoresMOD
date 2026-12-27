package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.Raytrace;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// fiel: ModifierWallCrawling original (1.7.10) integral — ativação por agachar+colisão na parede (só servidor; o cliente sai pelo pulo), movimento customizado na parede (moveEntity) e com heading (moveEntityWithHeading; gravidade 0.08 contra a parede normal-virada).
// NOTA (1.21.1): rede (MessageWallCrawl) fica na F7 — a cópia local da setWallCrawling mantém o comportamento de servidor (stub anterior); o pulo do cliente (MovementInput) vira poll do jumpPending (input real na F7).
// NOTA (1.21.1): EngineMove (profiler) sem classe (stub sem API) — chamadas omitidas; Reflection.canTriggerWalking/nextStepDistance (stubs vazios no port) viram os campos públicos equivalentes.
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
               net.minecraft.world.phys.BlockHitResult bhr = Raytrace.rayTraceBlocks(entity, 3.0, 0, 1.0F);
               if (bhr != null && bhr.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK && bhr.getDirection() == Direction.DOWN && entity.horizontalCollision && !entity.onGround()) {
                  crawling.setWallCrawling(entity, bhr.getDirection().get3DDataValue());
                  // NOTA (1.21.1): rede (MessageWallCrawl) na F7
                  entity.setDeltaMovement(0.0, 0.0, 0.0);
                  entity.isAirBorne = true;
                  entity.horizontalCollision = true;
               }
            }
         } else if (!entity.level().isClientSide()) {
            if (crawling.timer >= 1.0F && !entity.onGround()) {
               crawling.setWallCrawling(entity, 1);
               // NOTA (1.21.1): rede (MessageWallCrawl) na F7
            }
         } else if (entity instanceof Player player) {
            // NOTA (1.21.1): MovementInput (proxy client) não existe no port — pulo real/push via input fica na F7
            if (player.getAbilities() != null && player.onGround) {
               // jump pressionado (MovementInput) -> sai da parede
               boolean jumping = player.input.keyPresses.jump();
               if (jumping && !this.prevJumping) {
                  crawling.setWallCrawling(entity, 1);
                  // NOTA (1.21.1): rede (MessageWallCrawl p/ servidor) na F7
               }

               this.prevJumping = jumping;
            }
         }
      }
   }

   // fiel: func moveEntity original — colisão contra a parede em 3 eixos (gravidade em Y desligada exceto stepHeight), com apoio de step lateral
   public static boolean moveEntity(LivingEntity entity, double x, double y, double z) {
      int side = WallCrawling.getCrawlSide(entity);
      Level level = entity.level();
      entity.eyeHeightOffset *= 0.4F;
      double d3 = entity.getX();
      double d4 = entity.getY();
      double d5 = entity.getZ();
      double x0 = x;
      double y0 = y;
      double z0 = z;
      AABB aabb0 = entity.getBoundingBox();
      boolean flag = entity.onGround() && entity.isCrouching() && entity instanceof Player;
      if (side == 0 && y < 0.0) {
         y = 0.0;
      } else if ((side != 2 || !(z < 0.0)) && (side != 3 || !(z > 0.0))) {
         if (side == 4 && x < 0.0 || side == 5 && x > 0.0) {
            x = 0.0;
         }
      } else {
         z = 0.0;
      }

      List<AABB> list = collidingList(entity, x, y, z);

      for (AABB aabb : list) {
         y = aabb.calculateYOffset(entity.getBoundingBox(), y);
      }

      entity.setBoundingBox(entity.getBoundingBox().move(0.0, y, 0.0));
      if (!entity.noPhysics && y0 != y) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      boolean flag1 = entity.onGround() || y0 != y && y0 > 0.0;

      for (AABB aabb : list) {
         x = aabb.calculateXOffset(entity.getBoundingBox(), y0 == y ? Double.NaN : x);
      }

      entity.setBoundingBox(entity.getBoundingBox().move(x, 0.0, 0.0));
      if (!entity.noPhysics && x0 != x) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      for (AABB aabb : list) {
         z = aabb.calculateZOffset(entity.getBoundingBox(), z0 == z ? Double.NaN : z);
      }

      entity.setBoundingBox(entity.getBoundingBox().move(0.0, 0.0, z));
      if (!entity.noPhysics && z0 != z) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      if (entity.maxUpStep() > 0.0 && side == 0 && flag1 && (flag || entity.getDeltaMovement().length() < 0.05F)) {
         if (y0 == y || y0 <= 0.0) {
            double d10 = y;
            y = entity.maxUpStep();

            for (AABB aabb : collidingList(entity, x0, y, z0)) {
               y = aabb.calculateYOffset(entity.getBoundingBox(), y);
            }

            if (!entity.noPhysics && y0 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            } else if (y < entity.maxUpStep()) {
               entity.setBoundingBox(entity.getBoundingBox().move(0.0, y, 0.0));
            } else {
               y = d10;
            }
         } else if (x0 != x || z0 != z) {
            double d12 = x;
            double d10 = y;
            double d11 = z;
            x = x0;
            y = -entity.maxUpStep();
            z = z0;
            AABB prevAABB = entity.getBoundingBox();
            entity.setBoundingBox(prevAABB);
            List<AABB> list2 = collidingList(entity, x0, y, z0);

            for (AABB aabb : list2) {
               y = aabb.calculateYOffset(entity.getBoundingBox(), y);
            }

            entity.setBoundingBox(entity.getBoundingBox().move(0.0, y, 0.0));
            if (!entity.noPhysics && y0 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            for (AABB aabb : list2) {
               x = aabb.calculateXOffset(entity.getBoundingBox(), x);
            }

            entity.setBoundingBox(entity.getBoundingBox().move(x, 0.0, 0.0));
            if (!entity.noPhysics && x0 != x) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            for (AABB aabb : list2) {
               z = aabb.calculateZOffset(entity.getBoundingBox(), z);
            }

            entity.setBoundingBox(entity.getBoundingBox().move(0.0, 0.0, z));
            if (!entity.noPhysics && z0 != z) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            if (!entity.noPhysics && y0 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            } else {
               y = entity.maxUpStep();

               for (AABB aabb : list2) {
                  y = aabb.calculateYOffset(entity.getBoundingBox(), y);
               }

               entity.setBoundingBox(entity.getBoundingBox().move(0.0, y, 0.0));
            }

            if (d12 * d12 + d11 * d11 >= x * x + z * z) {
               x = d12;
               y = d10;
               z = d11;
               entity.setBoundingBox(prevAABB);
            }
         }
      }

      entity.setPos(entity.getBoundingBox().getCenter().x(), entity.getBoundingBox().minY + entity.eyeHeightOffset, entity.getBoundingBox().getCenter().z());
      entity.horizontalCollision = x0 != x || z0 != z;
      entity.verticalCollision = y0 != y;
      if (side == 0) {
         entity.setOnGround(y0 != y && y0 > 0.0);
      } else if (side == 2) {
         entity.setOnGround(z0 != z && z0 > 0.0);
      } else if (side == 3) {
         entity.setOnGround(z0 != z && z0 < 0.0);
      } else if (side == 4) {
         entity.setOnGround(x0 != x && x0 > 0.0);
      } else if (side == 5) {
         entity.setOnGround(x0 != x && x0 < 0.0);
      }

      entity.isCollided = entity.horizontalCollision || entity.verticalCollision;
      entity.fallDistance = 0.0F;
      if (x0 != x) {
         entity.setDeltaMovement(entity.getDeltaMovement().x() == 0.0 ? entity.getDeltaMovement() : new Vec3(0.0, entity.getDeltaMovement().y(), entity.getDeltaMovement().z()));
      }

      if (y0 != y) {
         Vec3 dm = entity.getDeltaMovement();
         entity.setDeltaMovement(dm.x(), 0.0, dm.z());
      }

      if (z0 != z) {
         Vec3 dm = entity.getDeltaMovement();
         entity.setDeltaMovement(dm.x(), dm.y(), 0.0);
      }

      double d12 = entity.getX() - d3;
      double d10 = entity.getY() - d4;
      double d11 = entity.getZ() - d5;
      if (entity.canTriggerWalking() && !flag && entity.getVehicle() == null) {
         entity.distanceWalkedModified += (float)(Math.sqrt(d12 * d12 + d11 * d11) * 0.6F);
         entity.distanceWalkedOnStepModified += (float)(Math.sqrt(d12 * d12 + d10 * d10 + d11 * d11) * 0.6F);
         if (entity.distanceWalkedOnStepModified > entity.nextStepDistance) {
            entity.nextStepDistance = (int)entity.distanceWalkedOnStepModified + 1;
         }
      }

      return true;
   }

   // NOTA (1.21.1): a AABB das colisões é lida do bounding box atual da entidade movida (moveEntity usa setBoundingBox temporariamente)
   private static List<AABB> collidingList(LivingEntity entity, double x, double y, double z) {
      return entity.level().getCollisions(entity, entity.getBoundingBox().move(x, y, z));
   }

   // fiel: func moveEntityWithHeading original — aceleração tangencial pela câmera, gravidade 0.08 na direção da parede, fricções por lado
   public static boolean moveEntityWithHeading(LivingEntity entity, float strafe, float forward) {
      WallCrawling crawling = Vars.WALL_CRAWLING.get(entity);
      if (crawling.enabled) {
         int side = crawling.side;
         Direction dir = Direction.from3DDataValue(side);
         int fx;
         int fy;
         int fz;
         AABB box = entity.getBoundingBox();
         if (side == 0) {
            fx = Mth.floor(entity.getX());
            fy = Mth.floor(box.maxY) + 1;
            fz = Mth.floor(entity.getZ());
         } else if (side == 2) {
            fx = Mth.floor(entity.getX());
            fy = Mth.floor(box.minY);
            fz = Mth.floor(box.maxZ) + 1;
         } else if (side == 3) {
            fx = Mth.floor(entity.getX());
            fy = Mth.floor(box.minY);
            fz = Mth.floor(box.minZ) - 1;
         } else if (side == 4) {
            fx = Mth.floor(box.maxX) + 1;
            fy = Mth.floor(box.minY);
            fz = Mth.floor(entity.getZ());
         } else if (side == 5) {
            fx = Mth.floor(box.minX) - 1;
            fy = Mth.floor(box.minY);
            fz = Mth.floor(entity.getZ());
         } else {
            fx = Mth.floor(entity.getX());
            fy = Mth.floor(box.minY) - 1;
            fz = Mth.floor(entity.getZ());
         }

         float friction = 0.91F;
         if (entity.onGround()) {
            friction *= (float)entity.level().getBlockState(new BlockPos(fx, fy, fz)).getFriction(entity.level(), new BlockPos(fx, fy, fz), entity);
         }

         float f3 = 0.16277136F / (friction * friction * friction);
         float speed;
         if (entity.onGround()) {
            speed = entity.getAIMoveSpeed() * f3;
         } else {
            speed = entity.jumpMovementFactor;
         }

         Vec3 dm = entity.getDeltaMovement();
         double mx = dm.x();
         double my = dm.y();
         double mz = dm.z();
         if (side == 0) {
            entity.setDeltaMovement(mx - strafe, my + forward, mz - speed / 1.5F);
         } else {
            float f = strafe * strafe + forward * forward;
            if (f >= 1.0E-4F) {
               f = Mth.sqrt(f);
               if (f < 1.0F) {
                  f = 1.0F;
               }

               f = speed / f;
               strafe *= f;
               forward *= f;
               float pitch = Mth.clamp(entity.getXRot() * 1.5F, -90.0F, 90.0F) * (float)Math.PI / 180.0F;
               float sinYaw = Mth.sin(entity.getYRot() * (float)Math.PI / 180.0F);
               float cosYaw = Mth.cos(entity.getYRot() * (float)Math.PI / 180.0F);
               float sinPitch = Mth.sin(pitch);
               float cosPitch = Mth.cos(pitch);
               mx += strafe * cosYaw - cosPitch * forward * sinYaw;
               mz += cosPitch * forward * cosYaw + strafe * sinYaw;
               my -= sinPitch * forward * 1.5F;
               entity.setDeltaMovement(mx, my, mz);
            }
         }

         friction = 0.91F;
         if (entity.onGround()) {
            friction *= (float)entity.level().getBlockState(new BlockPos(fx, fy, fz)).getFriction(entity.level(), new BlockPos(fx, fy, fz), entity);
         }

         moveEntity(entity, mx, my, mz);
         if (entity.level().isClientSide() && (entity.getX() > 0.0
            && !entity.level().getBlockState(new BlockPos(Mth.floor(entity.getX()), 0, Mth.floor(entity.getZ()))).isCollisionShapeFullBlock(entity.level(), BlockPos.ZERO)
            || entity.getY() > 0.0
            && !entity.level().getChunk(Mth.floor(entity.getX()) >> 4, Mth.floor(entity.getZ()) >> 4).getBlockState(new BlockPos(Mth.floor(entity.getX()), Mth.floor(entity.getY()) - 1, Mth.floor(entity.getZ()))).isCollisionShapeFullBlock(entity.level(), BlockPos.ZERO))) {
            if (my > 0.0) {
               entity.setDeltaMovement(mx, -0.1, mz);
            } else {
               entity.setDeltaMovement(mx, 0.0, mz);
            }
         } else {
            double d = 0.08;
            Vec3 dmv = entity.getDeltaMovement();
            entity.setDeltaMovement(dmv.x() - dir.getStepX() * d, dmv.y() - dir.getStepY() * d, dmv.z() - dir.getStepZ() * d);
         }

         Vec3 dm2 = entity.getDeltaMovement();
         entity.setDeltaMovement(dm2.x() * friction, dm2.y() * (side == 0 ? 0.98 : friction), dm2.z() * friction);
         entity.limbSwingAmount = entity.limbSwing;
         double dx = entity.getX() - entity.xOld;
         double dy = entity.getY() - entity.yOld;
         double dz = entity.getZ() - entity.zOld;
         f3 = Math.min((float)Math.sqrt(dx * dx + dy * dy + dz * dz) * 4.0F, 1.0F);
         entity.limbSwing = entity.limbSwing + (f3 - entity.limbSwing) * 0.4F;
         entity.limbSwingAmount += entity.limbSwing;
         return true;
      } else {
         return false;
      }
   }
}
