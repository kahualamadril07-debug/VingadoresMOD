package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.client.GunEffectManager;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.network.MessageSFX;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.level.Level;

public class SFXGunShoot {
   public SFXGunShoot() {
   }

   public static void execute(Level world, Entity entity, SplitShort side, float amount) {
      if (world.isRemote) {
         executeClient(world, entity, side.ordinal(), amount);
      } else {
         float range = 128.0F;

         for (Player player : world.playerEntities) {
            if (player != entity && player.getDistanceSqToEntity(entity) < range * range) {
               ByteBuf buf = Unpooled.buffer();
               buf.writeInt(entity.getEntityId());
               buf.writeByte(side.ordinal());
               buf.writeFloat(amount);
               SHNetworkManager.wrapper.sendTo(new MessageSFX(SFXType.GUN_SHOOT, buf.array()), (ServerPlayer)player);
            }
         }
      }
   }

   public static void executeClient(Level world, ByteBuf buf) {
      executeClient(world, world.getEntityByID(buf.readInt()), buf.readByte() % SplitShort.values().length, buf.readFloat());
   }

   @SideOnly(Side.CLIENT)
   public static void executeClient(Level world, Entity entity, int ordinal, float amount) {
      GunEffectManager.shoot(entity, ordinal, amount);
   }
}
