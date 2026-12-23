package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.BlockPos;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class SFXBulletImpact {
   public SFXBulletImpact() {
   }

   public static void executeEntity(World world, Vec3 hitVec, Vec3 dir) {
      SFXType.BULLET_IMPACT_ENTITY.execute(world, hitVec.field_72450_a, hitVec.field_72448_b, hitVec.field_72449_c, 64.0, buf -> {
         buf.writeFloat((float)hitVec.field_72450_a);
         buf.writeFloat((float)hitVec.field_72448_b);
         buf.writeFloat((float)hitVec.field_72449_c);
         buf.writeFloat((float)dir.field_72450_a);
         buf.writeFloat((float)dir.field_72448_b);
         buf.writeFloat((float)dir.field_72449_c);
      });
   }

   public static void executeBlock(World world, Vec3 hitVec, BlockPos pos, int side) {
      SFXType.BULLET_IMPACT_BLOCK.execute(world, hitVec.field_72450_a, hitVec.field_72448_b, hitVec.field_72449_c, 64.0, buf -> {
         buf.writeFloat((float)hitVec.field_72450_a);
         buf.writeFloat((float)hitVec.field_72448_b);
         buf.writeFloat((float)hitVec.field_72449_c);
         BlockPos.toBytes(buf, pos);
         buf.writeByte(side);
      });
   }

   public static void executeClientEntity(World world, ByteBuf buf) {
      if (world.field_72995_K) {
         float x = buf.readFloat();
         float y = buf.readFloat();
         float z = buf.readFloat();
         float mx = buf.readFloat();
         float my = buf.readFloat();
         float mz = buf.readFloat();
         double d = 0.2;

         for (int i = 0; i < 6; i++) {
            SHParticleType.BULLET_SPARK.spawn(x, y, z, mx * d, my * d, mz * d);
         }
      }
   }

   public static void executeClientBlock(World world, ByteBuf buf) {
      if (world.field_72995_K) {
         float x = buf.readFloat();
         float y = buf.readFloat();
         float z = buf.readFloat();
         BlockPos pos = BlockPos.fromBytes(buf);
         Block block = world.func_147439_a(pos.x, pos.y, pos.z);
         int side = buf.readByte();
         if (block.func_149688_o() != Material.field_151579_a) {
            for (int i = 0; i < 4; i++) {
               world.func_72869_a("blockcrack_" + Block.func_149682_b(block) + "_" + world.func_72805_g(pos.x, pos.y, pos.z), x, y, z, 0.0, 0.0, 0.0);
            }

            world.func_72980_b(
               x,
               y,
               z,
               block.field_149762_H.func_150498_e(),
               (block.field_149762_H.func_150497_c() + 1.0F) / 4.0F,
               block.field_149762_H.func_150494_d() * 0.5F,
               false
            );
         }
      }
   }
}
