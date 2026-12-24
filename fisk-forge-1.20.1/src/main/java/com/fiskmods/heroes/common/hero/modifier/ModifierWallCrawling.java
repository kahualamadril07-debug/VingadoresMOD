package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.network.MessageWallCrawl;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class ModifierWallCrawling extends Modifier {
   private boolean prevJumping;

   public ModifierWallCrawling() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         WallCrawling crawling = Vars.WALL_CRAWLING.get(entity);
         if (!crawling.enabled) {
            if (!entity.level.isClientSide && entity.isShiftKeyDown() && Vars.WEB_RAPPEL_TIMER.get(entity) == 0.0F) {
               MovingObjectPosition mop = Raytrace.rayTraceBlocks(entity, 3.0, 0, 1.0F);
               if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK && mop.sideHit == 0 && entity.isCollidedVertically && !entity.onGround) {
                  crawling.setWallCrawling(entity, mop.sideHit);
                  SHNetworkManager.wrapper.sendToDimension(new MessageWallCrawl(entity, mop.sideHit, true), entity.dimension);
                  entity.motionX = entity.motionY = entity.motionZ = 0.0;
                  entity.isAirBorne = true;
                  entity.isCollided = true;
               }
            }
         } else if (!entity.level.isClientSide) {
            if (crawling.timer >= 1.0F && !entity.onGround) {
               crawling.setWallCrawling(entity, 1);
               SHNetworkManager.wrapper.sendToDimension(new MessageWallCrawl(entity, 1, true), entity.dimension);
            }
         } else if (FiskHeroes.proxy.isClientPlayer(entity)) {
            if (FiskHeroes.proxy.getMovementInput().jump() && !this.prevJumping) {
               ForgeDirection dir = ForgeDirection.getOrientation(crawling.side);
               crawling.setWallCrawling(entity, 1);
               SHNetworkManager.wrapper.sendToServer(new MessageWallCrawl(entity, 1, false));
            }

            this.prevJumping = FiskHeroes.proxy.getMovementInput().jump();
         }
      }
   }

   public static boolean move(LivingEntity entity, double x, double y, double z) {
      int side = WallCrawling.getCrawlSide(entity);
      entity.level.theProfiler.startSection("move");
      entity.yOffset2 *= 0.4F;
      double d3 = entity.getX();
      double d4 = entity.getY();
      double d5 = entity.getZ();
      double x0 = x;
      double y0 = y;
      double z0 = z;
      AABB aabb0 = entity.getBoundingBox().copy();
      boolean flag = entity.onGround && entity.isShiftKeyDown() && entity instanceof Player;
      if (side == 0 && y < 0.0) {
         y = 0.0;
      } else if ((side != 2 || !(z < 0.0)) && (side != 3 || !(z > 0.0))) {
         if (side == 4 && x < 0.0 || side == 5 && x > 0.0) {
            x = 0.0;
         }
      } else {
         z = 0.0;
      }

      List<AABB> list = entity.level.getCollisions(entity, entity.getBoundingBox().addCoord(x, y, z));

      for (AABB aabb : list) {
         y = aabb.calculateYOffset(entity.getBoundingBox(), y);
      }

      entity.getBoundingBox().offset(0.0, y, 0.0);
      if (!entity.field_70135_K && y0 != y) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      boolean flag1 = entity.onGround || y0 != y && y0 > 0.0;

      for (AABB aabb : list) {
         x = aabb.calculateXOffset(entity.getBoundingBox(), x);
      }

      entity.getBoundingBox().offset(x, 0.0, 0.0);
      if (!entity.field_70135_K && x0 != x) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      for (AABB aabb : list) {
         z = aabb.calculateZOffset(entity.getBoundingBox(), z);
      }

      entity.getBoundingBox().offset(0.0, 0.0, z);
      if (!entity.field_70135_K && z0 != z) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      if (entity.stepHeight > 0.0F && side == 0 && flag1 && (flag || entity.yOffset2 < 0.05F)) {
         if (y0 == y || y0 <= 0.0) {
            double d10 = y;
            y = entity.stepHeight;

            for (AABB aabb : entity.level.getCollisions(entity, entity.getBoundingBox().addCoord(x0, y, z0))) {
               y = aabb.calculateYOffset(entity.getBoundingBox(), y);
            }

            if (!entity.field_70135_K && y0 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            } else if (y < entity.stepHeight) {
               entity.getBoundingBox().offset(0.0, y, 0.0);
            } else {
               y = d10;
            }
         } else if (x0 != x || z0 != z) {
            double d12 = x;
            double d10 = y;
            double d11 = z;
            x = x0;
            y = -entity.stepHeight;
            z = z0;
            AABB prevAABB = entity.getBoundingBox().copy();
            entity.getBoundingBox().setBB(aabb0);
            list = entity.level.getCollisions(entity, entity.getBoundingBox().addCoord(x0, y, z0));

            for (AABB aabb : list) {
               y = aabb.calculateYOffset(entity.getBoundingBox(), y);
            }

            entity.getBoundingBox().offset(0.0, y, 0.0);
            if (!entity.field_70135_K && y0 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            for (AABB aabb : list) {
               x = aabb.calculateXOffset(entity.getBoundingBox(), x);
            }

            entity.getBoundingBox().offset(x, 0.0, 0.0);
            if (!entity.field_70135_K && x0 != x) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            for (AABB aabb : list) {
               z = aabb.calculateZOffset(entity.getBoundingBox(), z);
            }

            entity.getBoundingBox().offset(0.0, 0.0, z);
            if (!entity.field_70135_K && z0 != z) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            if (!entity.field_70135_K && y0 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            } else {
               y = entity.stepHeight;

               for (AABB aabb : list) {
                  y = aabb.calculateYOffset(entity.getBoundingBox(), y);
               }

               entity.getBoundingBox().offset(0.0, y, 0.0);
            }

            if (d12 * d12 + d11 * d11 >= x * x + z * z) {
               x = d12;
               y = d10;
               z = d11;
               entity.getBoundingBox().setBB(prevAABB);
            }
         }
      }

      entity.level.theProfiler.endSection();
      entity.level.theProfiler.startSection("rest");
      entity.posX = (entity.getBoundingBox().minX + entity.getBoundingBox().maxX) / 2.0;
      entity.posY = entity.getBoundingBox().minY + entity.yOffset - entity.yOffset2;
      entity.posZ = (entity.getBoundingBox().minZ + entity.getBoundingBox().maxZ) / 2.0;
      entity.isCollidedHorizontally = x0 != x || z0 != z;
      entity.isCollidedVertically = y0 != y;
      if (side == 0) {
         entity.onGround = y0 != y && y0 > 0.0;
      } else if (side == 2) {
         entity.onGround = z0 != z && z0 > 0.0;
      } else if (side == 3) {
         entity.onGround = z0 != z && z0 < 0.0;
      } else if (side == 4) {
         entity.onGround = x0 != x && x0 > 0.0;
      } else if (side == 5) {
         entity.onGround = x0 != x && x0 < 0.0;
      }

      entity.isCollided = entity.isCollidedHorizontally || entity.isCollidedVertically;
      entity.fallDistance = 0.0F;
      if (x0 != x) {
         entity.motionX = 0.0;
      }

      if (y0 != y) {
         entity.motionY = 0.0;
      }

      if (z0 != z) {
         entity.motionZ = 0.0;
      }

      double d12 = entity.getX() - d3;
      double d10 = entity.getY() - d4;
      double d11 = entity.getZ() - d5;
      if (SHReflection.canTriggerWalking(entity) && !flag && entity.ridingEntity == null) {
         entity.distanceWalkedModified = entity.distanceWalkedModified + Mth.sqrt(d12 * d12 + d11 * d11) * 0.6F;
         entity.distanceWalkedOnStepModified = entity.distanceWalkedOnStepModified + Mth.sqrt(d12 * d12 + d10 * d10 + d11 * d11) * 0.6F;
         if (entity.distanceWalkedOnStepModified > SHReflection.nextStepDistanceField.get(entity).intValue()) {
            SHReflection.nextStepDistanceField.set(entity, (int)entity.distanceWalkedOnStepModified + 1);
         }
      }

      entity.level.theProfiler.endSection();
      return true;
   }

   public static boolean moveEntityWithHeading(LivingEntity entity, float strafe, float forward) {
      WallCrawling crawling = Vars.WALL_CRAWLING.get(entity);
      if (crawling.enabled) {
         int side = crawling.side;
         ForgeDirection dir = ForgeDirection.getOrientation(side);
         int fx;
         int fy;
         int fz;
         if (side == 0) {
            fx = Mth.floor(entity.getX());
            fy = Mth.floor(entity.getBoundingBox().maxY) + 1;
            fz = Mth.floor(entity.getZ());
         } else if (side == 2) {
            fx = Mth.floor(entity.getX());
            fy = Mth.floor(entity.getBoundingBox().minY);
            fz = Mth.floor(entity.getBoundingBox().maxZ) + 1;
         } else if (side == 3) {
            fx = Mth.floor(entity.getX());
            fy = Mth.floor(entity.getBoundingBox().minY);
            fz = Mth.floor(entity.getBoundingBox().minZ) - 1;
         } else if (side == 4) {
            fx = Mth.floor(entity.getBoundingBox().maxX) + 1;
            fy = Mth.floor(entity.getBoundingBox().minY);
            fz = Mth.floor(entity.getZ());
         } else if (side == 5) {
            fx = Mth.floor(entity.getBoundingBox().minX) - 1;
            fy = Mth.floor(entity.getBoundingBox().minY);
            fz = Mth.floor(entity.getZ());
         } else {
            fx = Mth.floor(entity.getX());
            fy = Mth.floor(entity.getBoundingBox().minY) - 1;
            fz = Mth.floor(entity.getZ());
         }

         float friction = 0.91F;
         if (entity.onGround) {
            friction *= entity.level.getBlockState(fx, fy, fz).slipperiness;
         }

         float f3 = 0.16277136F / (friction * friction * friction);
         float speed;
         if (entity.onGround) {
            speed = entity.getAIMoveSpeed() * f3;
         } else {
            speed = entity.speed;
         }

         if (side == 0) {
            entity.moveFlying(-strafe, forward, speed / 1.5F);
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
               float pitch = Mth.clamp(entity.xRot * 1.5F, -90.0F, 90.0F) * (float) Math.PI / 180.0F;
               float sinYaw = Mth.sin(entity.yRot * (float) Math.PI / 180.0F);
               float cosYaw = Mth.cos(entity.yRot * (float) Math.PI / 180.0F);
               float sinPitch = Mth.sin(pitch);
               float cosPitch = Mth.cos(pitch);
               entity.getDeltaMovement().x += strafe * cosYaw - cosPitch * forward * sinYaw;
               entity.getDeltaMovement().z += cosPitch * forward * cosYaw + strafe * sinYaw;
               entity.getDeltaMovement().y -= sinPitch * forward * 1.5F;
            }
         }

         friction = 0.91F;
         if (entity.onGround) {
            friction *= entity.level.getBlockState(fx, fy, fz).slipperiness;
         }

         move(entity, entity.getDeltaMovement().x, entity.getDeltaMovement().y, entity.getDeltaMovement().z);
         if (entity.level.isClientSide
            && (
               !entity.level.hasChunkAt((int)entity.getX(), 0, (int)entity.getZ())
                  || !entity.level.getChunkAt((int)entity.getX(), (int)entity.getZ()).isChunkLoaded
            )) {
            if (entity.getY() > 0.0) {
               entity.motionY = -0.1;
            } else {
               entity.motionY = 0.0;
            }
         } else {
            double d = 0.08;
            entity.motionX = entity.getDeltaMovement().x - dir.offsetX * d;
            entity.motionY = entity.getDeltaMovement().y - dir.offsetY * d;
            entity.motionZ = entity.getDeltaMovement().z - dir.offsetZ * d;
         }

         entity.getDeltaMovement().y *= side == 0 ? 0.98 : friction;
         entity.getDeltaMovement().x *= friction;
         entity.getDeltaMovement().z *= friction;
         entity.prevLimbSwingAmount = entity.limbSwingAmount;
         double dx = entity.getX() - entity.xo;
         double dy = entity.getY() - entity.yo;
         double dz = entity.getZ() - entity.zo;
         f3 = Math.min(Mth.sqrt(dx * dx + dy * dy + dz * dz) * 4.0F, 1.0F);
         entity.limbSwingAmount = entity.limbSwingAmount + (f3 - entity.limbSwingAmount) * 0.4F;
         entity.limbSwing = entity.limbSwing + entity.limbSwingAmount;
         return true;
      } else {
         return false;
      }
   }
}
