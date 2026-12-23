package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.client.GunEffectManager;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.network.MessageSFX;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

public class SFXGunShoot {
   public SFXGunShoot() {
   }

   public static void execute(World world, Entity entity, SplitShort side, float amount) {
      if (world.field_72995_K) {
         executeClient(world, entity, side.ordinal(), amount);
      } else {
         float range = 128.0F;

         for (EntityPlayer player : world.field_73010_i) {
            if (player != entity && player.func_70068_e(entity) < range * range) {
               ByteBuf buf = Unpooled.buffer();
               buf.writeInt(entity.func_145782_y());
               buf.writeByte(side.ordinal());
               buf.writeFloat(amount);
               SHNetworkManager.wrapper.sendTo(new MessageSFX(SFXType.GUN_SHOOT, buf.array()), (EntityPlayerMP)player);
            }
         }
      }
   }

   public static void executeClient(World world, ByteBuf buf) {
      executeClient(world, world.func_73045_a(buf.readInt()), buf.readByte() % SplitShort.values().length, buf.readFloat());
   }

   @SideOnly(Side.CLIENT)
   public static void executeClient(World world, Entity entity, int ordinal, float amount) {
      GunEffectManager.shoot(entity, ordinal, amount);
   }
}
