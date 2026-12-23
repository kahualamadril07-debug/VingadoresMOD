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
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.common.util.ForgeDirection;

public class ModifierWallCrawling extends Modifier {
   private boolean prevJumping;

   public ModifierWallCrawling() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         WallCrawling crawling = Vars.WALL_CRAWLING.get(entity);
         if (!crawling.enabled) {
            if (!entity.field_70170_p.field_72995_K && entity.func_70093_af() && Vars.WEB_RAPPEL_TIMER.get(entity) == 0.0F) {
               MovingObjectPosition mop = Raytrace.rayTraceBlocks(entity, 3.0, 0, 1.0F);
               if (mop != null && mop.field_72313_a == MovingObjectType.BLOCK && mop.field_72310_e == 0 && entity.field_70124_G && !entity.field_70122_E) {
                  crawling.setWallCrawling(entity, mop.field_72310_e);
                  SHNetworkManager.wrapper.sendToDimension(new MessageWallCrawl(entity, mop.field_72310_e, true), entity.field_71093_bK);
                  entity.field_70159_w = entity.field_70181_x = entity.field_70179_y = 0.0;
                  entity.field_70160_al = true;
                  entity.field_70132_H = true;
               }
            }
         } else if (!entity.field_70170_p.field_72995_K) {
            if (crawling.timer >= 1.0F && !entity.field_70122_E) {
               crawling.setWallCrawling(entity, 1);
               SHNetworkManager.wrapper.sendToDimension(new MessageWallCrawl(entity, 1, true), entity.field_71093_bK);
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

   public static boolean moveEntity(EntityLivingBase entity, double x, double y, double z) {
      int side = WallCrawling.getCrawlSide(entity);
      entity.field_70170_p.field_72984_F.func_76320_a("move");
      entity.field_70139_V *= 0.4F;
      double d3 = entity.field_70165_t;
      double d4 = entity.field_70163_u;
      double d5 = entity.field_70161_v;
      double x0 = x;
      double y0 = y;
      double z0 = z;
      AxisAlignedBB aabb0 = entity.field_70121_D.func_72329_c();
      boolean flag = entity.field_70122_E && entity.func_70093_af() && entity instanceof EntityPlayer;
      if (side == 0 && y < 0.0) {
         y = 0.0;
      } else if ((side != 2 || !(z < 0.0)) && (side != 3 || !(z > 0.0))) {
         if (side == 4 && x < 0.0 || side == 5 && x > 0.0) {
            x = 0.0;
         }
      } else {
         z = 0.0;
      }

      List<AxisAlignedBB> list = entity.field_70170_p.func_72945_a(entity, entity.field_70121_D.func_72321_a(x, y, z));

      for (AxisAlignedBB aabb : list) {
         y = aabb.func_72323_b(entity.field_70121_D, y);
      }

      entity.field_70121_D.func_72317_d(0.0, y, 0.0);
      if (!entity.field_70135_K && y0 != y) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      boolean flag1 = entity.field_70122_E || y0 != y && y0 > 0.0;

      for (AxisAlignedBB aabb : list) {
         x = aabb.func_72316_a(entity.field_70121_D, x);
      }

      entity.field_70121_D.func_72317_d(x, 0.0, 0.0);
      if (!entity.field_70135_K && x0 != x) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      for (AxisAlignedBB aabb : list) {
         z = aabb.func_72322_c(entity.field_70121_D, z);
      }

      entity.field_70121_D.func_72317_d(0.0, 0.0, z);
      if (!entity.field_70135_K && z0 != z) {
         z = 0.0;
         y = 0.0;
         x = 0.0;
      }

      if (entity.field_70138_W > 0.0F && side == 0 && flag1 && (flag || entity.field_70139_V < 0.05F)) {
         if (y0 == y || y0 <= 0.0) {
            double d10 = y;
            y = entity.field_70138_W;

            for (AxisAlignedBB aabb : entity.field_70170_p.func_72945_a(entity, entity.field_70121_D.func_72321_a(x0, y, z0))) {
               y = aabb.func_72323_b(entity.field_70121_D, y);
            }

            if (!entity.field_70135_K && y0 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            } else if (y < entity.field_70138_W) {
               entity.field_70121_D.func_72317_d(0.0, y, 0.0);
            } else {
               y = d10;
            }
         } else if (x0 != x || z0 != z) {
            double d12 = x;
            double d10 = y;
            double d11 = z;
            x = x0;
            y = -entity.field_70138_W;
            z = z0;
            AxisAlignedBB prevAABB = entity.field_70121_D.func_72329_c();
            entity.field_70121_D.func_72328_c(aabb0);
            list = entity.field_70170_p.func_72945_a(entity, entity.field_70121_D.func_72321_a(x0, y, z0));

            for (AxisAlignedBB aabb : list) {
               y = aabb.func_72323_b(entity.field_70121_D, y);
            }

            entity.field_70121_D.func_72317_d(0.0, y, 0.0);
            if (!entity.field_70135_K && y0 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            for (AxisAlignedBB aabb : list) {
               x = aabb.func_72316_a(entity.field_70121_D, x);
            }

            entity.field_70121_D.func_72317_d(x, 0.0, 0.0);
            if (!entity.field_70135_K && x0 != x) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            for (AxisAlignedBB aabb : list) {
               z = aabb.func_72322_c(entity.field_70121_D, z);
            }

            entity.field_70121_D.func_72317_d(0.0, 0.0, z);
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
               y = entity.field_70138_W;

               for (AxisAlignedBB aabb : list) {
                  y = aabb.func_72323_b(entity.field_70121_D, y);
               }

               entity.field_70121_D.func_72317_d(0.0, y, 0.0);
            }

            if (d12 * d12 + d11 * d11 >= x * x + z * z) {
               x = d12;
               y = d10;
               z = d11;
               entity.field_70121_D.func_72328_c(prevAABB);
            }
         }
      }

      entity.field_70170_p.field_72984_F.func_76319_b();
      entity.field_70170_p.field_72984_F.func_76320_a("rest");
      entity.field_70165_t = (entity.field_70121_D.field_72340_a + entity.field_70121_D.field_72336_d) / 2.0;
      entity.field_70163_u = entity.field_70121_D.field_72338_b + entity.field_70129_M - entity.field_70139_V;
      entity.field_70161_v = (entity.field_70121_D.field_72339_c + entity.field_70121_D.field_72334_f) / 2.0;
      entity.field_70123_F = x0 != x || z0 != z;
      entity.field_70124_G = y0 != y;
      if (side == 0) {
         entity.field_70122_E = y0 != y && y0 > 0.0;
      } else if (side == 2) {
         entity.field_70122_E = z0 != z && z0 > 0.0;
      } else if (side == 3) {
         entity.field_70122_E = z0 != z && z0 < 0.0;
      } else if (side == 4) {
         entity.field_70122_E = x0 != x && x0 > 0.0;
      } else if (side == 5) {
         entity.field_70122_E = x0 != x && x0 < 0.0;
      }

      entity.field_70132_H = entity.field_70123_F || entity.field_70124_G;
      entity.field_70143_R = 0.0F;
      if (x0 != x) {
         entity.field_70159_w = 0.0;
      }

      if (y0 != y) {
         entity.field_70181_x = 0.0;
      }

      if (z0 != z) {
         entity.field_70179_y = 0.0;
      }

      double d12 = entity.field_70165_t - d3;
      double d10 = entity.field_70163_u - d4;
      double d11 = entity.field_70161_v - d5;
      if (SHReflection.canTriggerWalking(entity) && !flag && entity.field_70154_o == null) {
         entity.field_70140_Q = entity.field_70140_Q + MathHelper.func_76133_a(d12 * d12 + d11 * d11) * 0.6F;
         entity.field_82151_R = entity.field_82151_R + MathHelper.func_76133_a(d12 * d12 + d10 * d10 + d11 * d11) * 0.6F;
         if (entity.field_82151_R > SHReflection.nextStepDistanceField.get(entity).intValue()) {
            SHReflection.nextStepDistanceField.set(entity, (int)entity.field_82151_R + 1);
         }
      }

      entity.field_70170_p.field_72984_F.func_76319_b();
      return true;
   }

   public static boolean moveEntityWithHeading(EntityLivingBase entity, float strafe, float forward) {
      WallCrawling crawling = Vars.WALL_CRAWLING.get(entity);
      if (crawling.enabled) {
         int side = crawling.side;
         ForgeDirection dir = ForgeDirection.getOrientation(side);
         int fx;
         int fy;
         int fz;
         if (side == 0) {
            fx = MathHelper.func_76128_c(entity.field_70165_t);
            fy = MathHelper.func_76128_c(entity.field_70121_D.field_72337_e) + 1;
            fz = MathHelper.func_76128_c(entity.field_70161_v);
         } else if (side == 2) {
            fx = MathHelper.func_76128_c(entity.field_70165_t);
            fy = MathHelper.func_76128_c(entity.field_70121_D.field_72338_b);
            fz = MathHelper.func_76128_c(entity.field_70121_D.field_72334_f) + 1;
         } else if (side == 3) {
            fx = MathHelper.func_76128_c(entity.field_70165_t);
            fy = MathHelper.func_76128_c(entity.field_70121_D.field_72338_b);
            fz = MathHelper.func_76128_c(entity.field_70121_D.field_72339_c) - 1;
         } else if (side == 4) {
            fx = MathHelper.func_76128_c(entity.field_70121_D.field_72336_d) + 1;
            fy = MathHelper.func_76128_c(entity.field_70121_D.field_72338_b);
            fz = MathHelper.func_76128_c(entity.field_70161_v);
         } else if (side == 5) {
            fx = MathHelper.func_76128_c(entity.field_70121_D.field_72340_a) - 1;
            fy = MathHelper.func_76128_c(entity.field_70121_D.field_72338_b);
            fz = MathHelper.func_76128_c(entity.field_70161_v);
         } else {
            fx = MathHelper.func_76128_c(entity.field_70165_t);
            fy = MathHelper.func_76128_c(entity.field_70121_D.field_72338_b) - 1;
            fz = MathHelper.func_76128_c(entity.field_70161_v);
         }

         float friction = 0.91F;
         if (entity.field_70122_E) {
            friction *= entity.field_70170_p.func_147439_a(fx, fy, fz).field_149765_K;
         }

         float f3 = 0.16277136F / (friction * friction * friction);
         float speed;
         if (entity.field_70122_E) {
            speed = entity.func_70689_ay() * f3;
         } else {
            speed = entity.field_70747_aH;
         }

         if (side == 0) {
            entity.func_70060_a(-strafe, forward, speed / 1.5F);
         } else {
            float f = strafe * strafe + forward * forward;
            if (f >= 1.0E-4F) {
               f = MathHelper.func_76129_c(f);
               if (f < 1.0F) {
                  f = 1.0F;
               }

               f = speed / f;
               strafe *= f;
               forward *= f;
               float pitch = MathHelper.func_76131_a(entity.field_70125_A * 1.5F, -90.0F, 90.0F) * (float) Math.PI / 180.0F;
               float sinYaw = MathHelper.func_76126_a(entity.field_70177_z * (float) Math.PI / 180.0F);
               float cosYaw = MathHelper.func_76134_b(entity.field_70177_z * (float) Math.PI / 180.0F);
               float sinPitch = MathHelper.func_76126_a(pitch);
               float cosPitch = MathHelper.func_76134_b(pitch);
               entity.field_70159_w += strafe * cosYaw - cosPitch * forward * sinYaw;
               entity.field_70179_y += cosPitch * forward * cosYaw + strafe * sinYaw;
               entity.field_70181_x -= sinPitch * forward * 1.5F;
            }
         }

         friction = 0.91F;
         if (entity.field_70122_E) {
            friction *= entity.field_70170_p.func_147439_a(fx, fy, fz).field_149765_K;
         }

         moveEntity(entity, entity.field_70159_w, entity.field_70181_x, entity.field_70179_y);
         if (entity.field_70170_p.field_72995_K
            && (
               !entity.field_70170_p.func_72899_e((int)entity.field_70165_t, 0, (int)entity.field_70161_v)
                  || !entity.field_70170_p.func_72938_d((int)entity.field_70165_t, (int)entity.field_70161_v).field_76636_d
            )) {
            if (entity.field_70163_u > 0.0) {
               entity.field_70181_x = -0.1;
            } else {
               entity.field_70181_x = 0.0;
            }
         } else {
            double d = 0.08;
            entity.field_70159_w = entity.field_70159_w - dir.offsetX * d;
            entity.field_70181_x = entity.field_70181_x - dir.offsetY * d;
            entity.field_70179_y = entity.field_70179_y - dir.offsetZ * d;
         }

         entity.field_70181_x *= side == 0 ? 0.98 : friction;
         entity.field_70159_w *= friction;
         entity.field_70179_y *= friction;
         entity.field_70722_aY = entity.field_70721_aZ;
         double dx = entity.field_70165_t - entity.field_70169_q;
         double dy = entity.field_70163_u - entity.field_70167_r;
         double dz = entity.field_70161_v - entity.field_70166_s;
         f3 = Math.min(MathHelper.func_76133_a(dx * dx + dy * dy + dz * dz) * 4.0F, 1.0F);
         entity.field_70721_aZ = entity.field_70721_aZ + (f3 - entity.field_70721_aZ) * 0.4F;
         entity.field_70754_ba = entity.field_70754_ba + entity.field_70721_aZ;
         return true;
      } else {
         return false;
      }
   }
}
