package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.BlockPos;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class SFXBulletImpact {
   public SFXBulletImpact() {
   }

   public static void executeEntity(Level world, Vec3 hitVec, Vec3 dir) {
      SFXType.BULLET_IMPACT_ENTITY.execute(world, hitVec.x, hitVec.y, hitVec.z, 64.0, buf -> {
         buf.writeFloat((float)hitVec.x);
         buf.writeFloat((float)hitVec.y);
         buf.writeFloat((float)hitVec.z);
         buf.writeFloat((float)dir.x);
         buf.writeFloat((float)dir.y);
         buf.writeFloat((float)dir.z);
      });
   }

   public static void executeBlock(Level world, Vec3 hitVec, BlockPos pos, int side) {
      SFXType.BULLET_IMPACT_BLOCK.execute(world, hitVec.x, hitVec.y, hitVec.z, 64.0, buf -> {
         buf.writeFloat((float)hitVec.x);
         buf.writeFloat((float)hitVec.y);
         buf.writeFloat((float)hitVec.z);
         BlockPos.toBytes(buf, pos);
         buf.writeByte(side);
      });
   }

   public static void executeClientEntity(Level world, ByteBuf buf) {
      if (world.isClientSide) {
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

   public static void executeClientBlock(Level world, ByteBuf buf) {
      if (world.isClientSide) {
         float x = buf.readFloat();
         float y = buf.readFloat();
         float z = buf.readFloat();
         BlockPos pos = BlockPos.fromBytes(buf);
         Block block = world.getBlockState(pos.x, pos.y, pos.z);
         int side = buf.readByte();
         if (block.defaultBlockState() != Material.air) {
            for (int i = 0; i < 4; i++) {
               world.spawnParticle("blockcrack_" + Block.getIdFromBlock(block) + "_" + world.getBlockMetadata(pos.x, pos.y, pos.z), x, y, z, 0.0, 0.0, 0.0);
            }

            world.playSound(
               x,
               y,
               z,
               block.stepSound.getStepSound(),
               (block.stepSound.getVolume() + 1.0F) / 4.0F,
               block.stepSound.getFrequency() * 0.5F,
               false
            );
         }
      }
   }
}
