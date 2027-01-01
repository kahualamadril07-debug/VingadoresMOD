package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.Raytrace;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: ModifierWallCrawling original (1.7.10) integral — ativação por agachar+colisão na parede (servidor; cliente sai pelo pulo), movimento customizado na parede (moveEntity) e com heading (moveEntityWithHeading; gravidade 0.08 contra a parede normal-virada).
// NOTA (1.21.1): rede (MessageWallCrawl) na F7 — setWallCrawling local mantém o comportamento de servidor; leitura de input do cliente (proxy MovementInput) não existe common-side no 1.21.1 (Player sem campo input) — saída da parede pelo pulo fica no lote de input/rede (F7).
// NOTA (1.21.1): AABB.calculateX/Y/ZOffset removidos — helpers privados abaixo replicam a semântica 1.7.10 (func_72316_a/func_72323_b/func_72322_c); colisões via Level.getCollisions achatadas (func_72945_a).
// NOTA (1.21.1): campos removidos/encapsulados omitidos onde indicado — eyeHeightOffset/yOffset (field_70129_M/70139_V), isAirBorne (field_70160_al), isCollided (field_70132_H), distância de caminhada (canTriggerWalking/distanceWalkedModified/distanceWalkedOnStepModified/nextStepDistance), jumpMovementFactor (field_70747_aH; default 0.02F), getAIMoveSpeed (func_70689_ay; vira atributo MOVEMENT_SPEED), limbSwing/limbSwingAmount (viram walkAnimation).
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
               if (mop instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK && bhr.getDirection() == Direction.DOWN && entity.horizontalCollision && !entity.onGround()) {
                  crawling.setWallCrawling(entity, bhr.getDirection().get3DDataValue());
                  com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToDimension(
                     new com.fiskmods.heroes.common.network.MessageWallCrawl(entity, bhr.getDirection().get3DDataValue(), true), entity.level().dimension());
                  // NOTA (1.21.1): isAirBorne/isCollided do original omitidos (campos não expostos no 1.21.1)
                  entity.setDeltaMovement(0.0, 0.0, 0.0);
                  entity.horizontalCollision = true;
               }
            }
         } else if (!entity.level().isClientSide()) {
            if (crawling.timer >= 1.0F && !entity.onGround()) {
               crawling.setWallCrawling(entity, 1);
               com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToDimension(
                  new com.fiskmods.heroes.common.network.MessageWallCrawl(entity, 1, true), entity.level().dimension());
            }
         } else if (entity instanceof Player) {
            // NOTA (1.21.1): MovementInput (proxy client) não existe common-side no 1.21.1 — pulo->sair da parede + MessageWallCrawl ficam no lote de input/rede (F7)
         }
      }
   }

   // fiel: moveEntity original — colisão contra a parede em 3 eixos (sem gravidade em Y; apoio de step lateral)
   public static boolean moveEntity(LivingEntity entity, double x, double y, double z) {
      int side = WallCrawling.getCrawlSide(entity);
      // NOTA (1.21.1): profiler (EngineMove) sem classe no port — seções omitidas; yOffset *= 0.4F do original omitido (campo não exposto no 1.21.1)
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
         y = calcYOffset(aabb, entity.getBoundingBox(), y);
      }

      entity.setBoundingBox(entity.getBoundingBox().move(0.0, y, 0.0));
      if (!entity.noPhysics && y0 != y) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      boolean flag1 = entity.onGround() || y0 != y && y0 > 0.0;

      for (AABB aabb : list) {
         x = calcXOffset(aabb, entity.getBoundingBox(), x);
      }

      entity.setBoundingBox(entity.getBoundingBox().move(x, 0.0, 0.0));
      if (!entity.noPhysics && x0 != x) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      for (AABB aabb : list) {
         z = calcZOffset(aabb, entity.getBoundingBox(), z);
      }

      entity.setBoundingBox(entity.getBoundingBox().move(0.0, 0.0, z));
      if (!entity.noPhysics && z0 != z) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      // fiel: apoio de step (stepHeight) — NOTA: a cláusula (flag || yOffset < 0.05F) do original vira sempre-verdade (yOffset≈0 p/ jogadores; campo não exposto no 1.21.1)
      if (entity.maxUpStep() > 0.0 && side == 0 && flag1) {
         if (y0 == y || y0 <= 0.0) {
            double d10 = y;
            y = entity.maxUpStep();

            for (AABB aabb : collidingList(entity, x0, y, z0)) {
               y = calcYOffset(aabb, entity.getBoundingBox(), y);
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
            entity.setBoundingBox(aabb0);
            list = collidingList(entity, x0, y, z0);

            for (AABB aabb : list) {
               y = calcYOffset(aabb, entity.getBoundingBox(), y);
            }

            entity.setBoundingBox(entity.getBoundingBox().move(0.0, y, 0.0));
            if (!entity.noPhysics && y0 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            for (AABB aabb : list) {
               x = calcXOffset(aabb, entity.getBoundingBox(), x);
            }

            entity.setBoundingBox(entity.getBoundingBox().move(x, 0.0, 0.0));
            if (!entity.noPhysics && x0 != x) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            for (AABB aabb : list) {
               z = calcZOffset(aabb, entity.getBoundingBox(), z);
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

               for (AABB aabb : list) {
                  y = calcYOffset(aabb, entity.getBoundingBox(), y);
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

      // NOTA (1.21.1): posição original = centro do box + eyeHeightOffset - yOffset; setPos usa os pés (minY) — box equivalente reconstruído por makeBoundingBox
      AABB box = entity.getBoundingBox();
      entity.setPos(box.getCenter().x, box.minY, box.getCenter().z);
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

      // NOTA (1.21.1): isCollided = horizontalCollision || verticalCollision do original omitido (campo não exposto no 1.21.1)
      entity.fallDistance = 0.0F;
      Vec3 dm = entity.getDeltaMovement();
      if (x0 != x) {
         dm = new Vec3(0.0, dm.y, dm.z);
      }

      if (y0 != y) {
         dm = new Vec3(dm.x, 0.0, dm.z);
      }

      if (z0 != z) {
         dm = new Vec3(dm.x, dm.y, 0.0);
      }

      entity.setDeltaMovement(dm.x, dm.y, dm.z);
      // NOTA (1.21.1): bloco de distância de caminhada (canTriggerWalking/distanceWalkedModified/distanceWalkedOnStepModified/nextStepDistance) omitido — campos encapsulados/removidos no 1.21.1
      return true;
   }

   // fiel: moveEntityWithHeading original — aceleração tangencial pela câmera, gravidade 0.08 contra a parede (normal-virada), fricções por lado
   public static boolean moveEntityWithHeading(LivingEntity entity, float strafe, float forward) {
      WallCrawling crawling = Vars.WALL_CRAWLING.get(entity);
      if (!crawling.enabled) {
         return false;
      }

      int side = crawling.side;
      Direction dir = Direction.from3DDataValue(side);
      Level level = entity.level();
      AABB box = entity.getBoundingBox();
      int fx;
      int fy;
      int fz;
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

      BlockPos groundPos = new BlockPos(fx, fy, fz);
      float friction = 0.91F;
      if (entity.onGround()) {
         friction *= (float)level.getBlockState(groundPos).getFriction(level, groundPos, entity);
      }

      float f3 = 0.16277136F / (friction * friction * friction);
      float speed;
      if (entity.onGround()) {
         speed = (float)entity.getAttributeValue(Attributes.MOVEMENT_SPEED) * f3;
      } else {
         speed = 0.02F;
      }

      Vec3 dm = entity.getDeltaMovement();
      double mx = dm.x;
      double my = dm.y;
      double mz = dm.z;
      if (side == 0) {
         // fiel: func_70060_a(-strafe, forward, speed/1.5F) no teto (aceleração rotacionada pelo yaw, replicada manualmente)
         float s = -strafe;
         float fw = forward;
         float f = s * s + fw * fw;
         if (f >= 1.0E-4F) {
            f = Mth.sqrt(f);
            if (f < 1.0F) {
               f = 1.0F;
            }

            f = (speed / 1.5F) / f;
            s *= f;
            fw *= f;
            float sin = Mth.sin(entity.getYRot() * (float)Math.PI / 180.0F);
            float cos = Mth.cos(entity.getYRot() * (float)Math.PI / 180.0F);
            mx += s * cos - fw * sin;
            mz += fw * cos + s * sin;
         }

         entity.setDeltaMovement(mx, my, mz);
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
         friction *= (float)level.getBlockState(groundPos).getFriction(level, groundPos, entity);
      }

      moveEntity(entity, mx, my, mz);
      Vec3 dm2 = entity.getDeltaMovement();
      if (level.isClientSide()
         && (!level.hasChunkAt(new BlockPos(Mth.floor(entity.getX()), 0, Mth.floor(entity.getZ())))
            || !level.hasChunkAt(entity.blockPosition()))) {
         entity.setDeltaMovement(dm2.x, entity.getY() > 0.0 ? -0.1 : 0.0, dm2.z);
      } else {
         double d = 0.08;
         entity.setDeltaMovement(dm2.x - dir.getStepX() * d, dm2.y - dir.getStepY() * d, dm2.z - dir.getStepZ() * d);
      }

      Vec3 dm3 = entity.getDeltaMovement();
      entity.setDeltaMovement(dm3.x * friction, dm3.y * (side == 0 ? 0.98 : friction), dm3.z * friction);
      double dx = entity.getX() - entity.xOld;
      double dy = entity.getY() - entity.yOld;
      double dz = entity.getZ() - entity.zOld;
      f3 = Math.min((float)Math.sqrt(dx * dx + dy * dy + dz * dz) * 4.0F, 1.0F);
      // NOTA (1.21.1): limbSwingAmount/limbSwing/limbSwing(position) viram walkAnimation.update(f, 0.4) — speedOld/speed idênticos ao original; position avança ×delta (0.4) contra ×1.0 (sem setter exposto no 1.21.1)
      entity.walkAnimation.update(f3, 0.4F);
      return true;
   }

   // fiel: func_72945_a (caixas de colisão ao redor do box movido) — getCollisions do 1.21.1 retorna VoxelShapes achatados
   private static List<AABB> collidingList(LivingEntity entity, double x, double y, double z) {
      List<AABB> result = new ArrayList<>();

      for (VoxelShape shape : entity.level().getCollisions(entity, entity.getBoundingBox().move(x, y, z))) {
         result.addAll(shape.toAabbs());
      }

      return result;
   }

   // fiel: func_72316_a (calculateXOffset) original — obstáculo=this, bb=other
   private static double calcXOffset(AABB obstacle, AABB bb, double offset) {
      if (bb.minY > obstacle.maxY || bb.maxY < obstacle.minY || bb.minZ > obstacle.maxZ || bb.maxZ < obstacle.minZ) {
         return offset;
      }

      if (offset > 0.0 && bb.minX >= obstacle.maxX) {
         double d = obstacle.maxX - bb.minX;
         if (d < offset) {
            offset = d;
         }
      }

      if (offset < 0.0 && bb.maxX <= obstacle.minX) {
         double d = obstacle.minX - bb.maxX;
         if (d > offset) {
            offset = d;
         }
      }

      return offset;
   }

   // fiel: func_72323_b (calculateYOffset) original
   private static double calcYOffset(AABB obstacle, AABB bb, double offset) {
      if (bb.minX > obstacle.maxX || bb.maxX < obstacle.minX || bb.minZ > obstacle.maxZ || bb.maxZ < obstacle.minZ) {
         return offset;
      }

      if (offset > 0.0 && bb.minY >= obstacle.maxY) {
         double d = obstacle.maxY - bb.minY;
         if (d < offset) {
            offset = d;
         }
      }

      if (offset < 0.0 && bb.maxY <= obstacle.minY) {
         double d = obstacle.minY - bb.maxY;
         if (d > offset) {
            offset = d;
         }
      }

      return offset;
   }

   // fiel: func_72322_c (calculateZOffset) original
   private static double calcZOffset(AABB obstacle, AABB bb, double offset) {
      if (bb.minX > obstacle.maxX || bb.maxX < obstacle.minX || bb.minY > obstacle.maxY || bb.maxY < obstacle.minY) {
         return offset;
      }

      if (offset > 0.0 && bb.minZ >= obstacle.maxZ) {
         double d = obstacle.maxZ - bb.minZ;
         if (d < offset) {
            offset = d;
         }
      }

      if (offset < 0.0 && bb.maxZ <= obstacle.minZ) {
         double d = obstacle.minZ - bb.maxZ;
         if (d > offset) {
            offset = d;
         }
      }

      return offset;
   }
}
