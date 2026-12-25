package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.BlockPos;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Port fiel de SFXBulletImpact (1.7.10): impacto de bala — partículas cliente na fase 4. */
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
      if (world.isClientSide()) {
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
      if (world.isClientSide()) {
         float x = buf.readFloat();
         float y = buf.readFloat();
         float z = buf.readFloat();
         BlockPos pos = BlockPos.fromBytes(buf);
         int side = buf.readByte();
         if (!world.getBlockState(new BlockPos(pos.x, pos.y, pos.z)).isAir()) {
            // fiel: partículas de crack do bloco + som — fase 4 (render/sons cliente)
         }
      }
   }
}
