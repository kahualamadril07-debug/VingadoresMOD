package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.BlockPos;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class SFXBulletImpact {
   public SFXBulletImpact() {
   }

   public static void executeEntity(Level world, Vec3 hitVec, Vec3 dir) {
      SFXType.BULLET_IMPACT_ENTITY.execute(world, hitVec.xCoord, hitVec.yCoord, hitVec.zCoord, 64.0, buf -> {
         buf.writeFloat((float)hitVec.xCoord);
         buf.writeFloat((float)hitVec.yCoord);
         buf.writeFloat((float)hitVec.zCoord);
         buf.writeFloat((float)dir.xCoord);
         buf.writeFloat((float)dir.yCoord);
         buf.writeFloat((float)dir.zCoord);
      });
   }

   public static void executeBlock(Level world, Vec3 hitVec, BlockPos pos, int side) {
      SFXType.BULLET_IMPACT_BLOCK.execute(world, hitVec.xCoord, hitVec.yCoord, hitVec.zCoord, 64.0, buf -> {
         buf.writeFloat((float)hitVec.xCoord);
         buf.writeFloat((float)hitVec.yCoord);
         buf.writeFloat((float)hitVec.zCoord);
         BlockPos.toBytes(buf, pos);
         buf.writeByte(side);
      });
   }

   public static void executeClientEntity(Level world, ByteBuf buf) {
      if (world.isRemote) {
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
      if (world.isRemote) {
         float x = buf.readFloat();
         float y = buf.readFloat();
         float z = buf.readFloat();
         BlockPos pos = BlockPos.fromBytes(buf);
         Block block = world.getBlock(pos.x, pos.y, pos.z);
         int side = buf.readByte();
         if (block.getMaterial() != Material.air) {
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
