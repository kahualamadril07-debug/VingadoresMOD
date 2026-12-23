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
import net.minecraftforge.event.TickEvent.Phase;
import java.util.List;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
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
            if (!entity.worldObj.isRemote && entity.isSneaking() && Vars.WEB_RAPPEL_TIMER.get(entity) == 0.0F) {
               MovingObjectPosition mop = Raytrace.rayTraceBlocks(entity, 3.0, 0, 1.0F);
               if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK && mop.sideHit == 0 && entity.isCollidedVertically && !entity.onGround) {
                  crawling.setWallCrawling(entity, mop.sideHit);
                  SHNetworkManager.wrapper.sendToDimension(new MessageWallCrawl(entity, mop.sideHit, true), entity.dimension);
                  entity.motionX = entity.motionY = entity.motionZ = 0.0;
                  entity.isAirBorne = true;
                  entity.isCollided = true;
               }
            }
         } else if (!entity.worldObj.isRemote) {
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

   public static boolean moveEntity(LivingEntity entity, double x, double y, double z) {
      int side = WallCrawling.getCrawlSide(entity);
      entity.worldObj.theProfiler.startSection("move");
      entity.yOffset2 *= 0.4F;
      double d3 = entity.posX;
      double d4 = entity.posY;
      double d5 = entity.posZ;
      double x0 = x;
      double y0 = y;
      double z0 = z;
      AABB aabb0 = entity.boundingBox.copy();
      boolean flag = entity.onGround && entity.isSneaking() && entity instanceof Player;
      if (side == 0 && y < 0.0) {
         y = 0.0;
      } else if ((side != 2 || !(z < 0.0)) && (side != 3 || !(z > 0.0))) {
         if (side == 4 && x < 0.0 || side == 5 && x > 0.0) {
            x = 0.0;
         }
      } else {
         z = 0.0;
      }

      List<AABB> list = entity.worldObj.getCollidingBoundingBoxes(entity, entity.boundingBox.addCoord(x, y, z));

      for (AABB aabb : list) {
         y = aabb.calculateYOffset(entity.boundingBox, y);
      }

      entity.boundingBox.offset(0.0, y, 0.0);
      if (!entity.field_70135_K && y0 != y) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      boolean flag1 = entity.onGround || y0 != y && y0 > 0.0;

      for (AABB aabb : list) {
         x = aabb.calculateXOffset(entity.boundingBox, x);
      }

      entity.boundingBox.offset(x, 0.0, 0.0);
      if (!entity.field_70135_K && x0 != x) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      for (AABB aabb : list) {
         z = aabb.calculateZOffset(entity.boundingBox, z);
      }

      entity.boundingBox.offset(0.0, 0.0, z);
      if (!entity.field_70135_K && z0 != z) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      if (entity.stepHeight > 0.0F && side == 0 && flag1 && (flag || entity.yOffset2 < 0.05F)) {
         if (y0 == y || y0 <= 0.0) {
            double d10 = y;
            y = entity.stepHeight;

            for (AABB aabb : entity.worldObj.getCollidingBoundingBoxes(entity, entity.boundingBox.addCoord(x0, y, z0))) {
               y = aabb.calculateYOffset(entity.boundingBox, y);
            }

            if (!entity.field_70135_K && y0 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            } else if (y < entity.stepHeight) {
               entity.boundingBox.offset(0.0, y, 0.0);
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
            AABB prevAABB = entity.boundingBox.copy();
            entity.boundingBox.setBB(aabb0);
            list = entity.worldObj.getCollidingBoundingBoxes(entity, entity.boundingBox.addCoord(x0, y, z0));

            for (AABB aabb : list) {
               y = aabb.calculateYOffset(entity.boundingBox, y);
            }

            entity.boundingBox.offset(0.0, y, 0.0);
            if (!entity.field_70135_K && y0 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            for (AABB aabb : list) {
               x = aabb.calculateXOffset(entity.boundingBox, x);
            }

            entity.boundingBox.offset(x, 0.0, 0.0);
            if (!entity.field_70135_K && x0 != x) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            for (AABB aabb : list) {
               z = aabb.calculateZOffset(entity.boundingBox, z);
            }

            entity.boundingBox.offset(0.0, 0.0, z);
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
                  y = aabb.calculateYOffset(entity.boundingBox, y);
               }

               entity.boundingBox.offset(0.0, y, 0.0);
            }

            if (d12 * d12 + d11 * d11 >= x * x + z * z) {
               x = d12;
               y = d10;
               z = d11;
               entity.boundingBox.setBB(prevAABB);
            }
         }
      }

      entity.worldObj.theProfiler.endSection();
      entity.worldObj.theProfiler.startSection("rest");
      entity.posX = (entity.boundingBox.minX + entity.boundingBox.maxX) / 2.0;
      entity.posY = entity.boundingBox.minY + entity.yOffset - entity.yOffset2;
      entity.posZ = (entity.boundingBox.minZ + entity.boundingBox.maxZ) / 2.0;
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

      double d12 = entity.posX - d3;
      double d10 = entity.posY - d4;
      double d11 = entity.posZ - d5;
      if (SHReflection.canTriggerWalking(entity) && !flag && entity.ridingEntity == null) {
         entity.distanceWalkedModified = entity.distanceWalkedModified + Mth.sqrt_double(d12 * d12 + d11 * d11) * 0.6F;
         entity.distanceWalkedOnStepModified = entity.distanceWalkedOnStepModified + Mth.sqrt_double(d12 * d12 + d10 * d10 + d11 * d11) * 0.6F;
         if (entity.distanceWalkedOnStepModified > SHReflection.nextStepDistanceField.get(entity).intValue()) {
            SHReflection.nextStepDistanceField.set(entity, (int)entity.distanceWalkedOnStepModified + 1);
         }
      }

      entity.worldObj.theProfiler.endSection();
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
            fx = Mth.floor_double(entity.posX);
            fy = Mth.floor_double(entity.boundingBox.maxY) + 1;
            fz = Mth.floor_double(entity.posZ);
         } else if (side == 2) {
            fx = Mth.floor_double(entity.posX);
            fy = Mth.floor_double(entity.boundingBox.minY);
            fz = Mth.floor_double(entity.boundingBox.maxZ) + 1;
         } else if (side == 3) {
            fx = Mth.floor_double(entity.posX);
            fy = Mth.floor_double(entity.boundingBox.minY);
            fz = Mth.floor_double(entity.boundingBox.minZ) - 1;
         } else if (side == 4) {
            fx = Mth.floor_double(entity.boundingBox.maxX) + 1;
            fy = Mth.floor_double(entity.boundingBox.minY);
            fz = Mth.floor_double(entity.posZ);
         } else if (side == 5) {
            fx = Mth.floor_double(entity.boundingBox.minX) - 1;
            fy = Mth.floor_double(entity.boundingBox.minY);
            fz = Mth.floor_double(entity.posZ);
         } else {
            fx = Mth.floor_double(entity.posX);
            fy = Mth.floor_double(entity.boundingBox.minY) - 1;
            fz = Mth.floor_double(entity.posZ);
         }

         float friction = 0.91F;
         if (entity.onGround) {
            friction *= entity.worldObj.getBlock(fx, fy, fz).slipperiness;
         }

         float f3 = 0.16277136F / (friction * friction * friction);
         float speed;
         if (entity.onGround) {
            speed = entity.getAIMoveSpeed() * f3;
         } else {
            speed = entity.jumpMovementFactor;
         }

         if (side == 0) {
            entity.moveFlying(-strafe, forward, speed / 1.5F);
         } else {
            float f = strafe * strafe + forward * forward;
            if (f >= 1.0E-4F) {
               f = Mth.sqrt_float(f);
               if (f < 1.0F) {
                  f = 1.0F;
               }

               f = speed / f;
               strafe *= f;
               forward *= f;
               float pitch = Mth.clamp_float(entity.rotationPitch * 1.5F, -90.0F, 90.0F) * (float) Math.PI / 180.0F;
               float sinYaw = Mth.sin(entity.rotationYaw * (float) Math.PI / 180.0F);
               float cosYaw = Mth.cos(entity.rotationYaw * (float) Math.PI / 180.0F);
               float sinPitch = Mth.sin(pitch);
               float cosPitch = Mth.cos(pitch);
               entity.motionX += strafe * cosYaw - cosPitch * forward * sinYaw;
               entity.motionZ += cosPitch * forward * cosYaw + strafe * sinYaw;
               entity.motionY -= sinPitch * forward * 1.5F;
            }
         }

         friction = 0.91F;
         if (entity.onGround) {
            friction *= entity.worldObj.getBlock(fx, fy, fz).slipperiness;
         }

         moveEntity(entity, entity.motionX, entity.motionY, entity.motionZ);
         if (entity.worldObj.isRemote
            && (
               !entity.worldObj.blockExists((int)entity.posX, 0, (int)entity.posZ)
                  || !entity.worldObj.getChunkFromBlockCoords((int)entity.posX, (int)entity.posZ).isChunkLoaded
            )) {
            if (entity.posY > 0.0) {
               entity.motionY = -0.1;
            } else {
               entity.motionY = 0.0;
            }
         } else {
            double d = 0.08;
            entity.motionX = entity.motionX - dir.offsetX * d;
            entity.motionY = entity.motionY - dir.offsetY * d;
            entity.motionZ = entity.motionZ - dir.offsetZ * d;
         }

         entity.motionY *= side == 0 ? 0.98 : friction;
         entity.motionX *= friction;
         entity.motionZ *= friction;
         entity.prevLimbSwingAmount = entity.limbSwingAmount;
         double dx = entity.posX - entity.prevPosX;
         double dy = entity.posY - entity.prevPosY;
         double dz = entity.posZ - entity.prevPosZ;
         f3 = Math.min(Mth.sqrt_double(dx * dx + dy * dy + dz * dz) * 4.0F, 1.0F);
         entity.limbSwingAmount = entity.limbSwingAmount + (f3 - entity.limbSwingAmount) * 0.4F;
         entity.limbSwing = entity.limbSwing + entity.limbSwingAmount;
         return true;
      } else {
         return false;
      }
   }
}
