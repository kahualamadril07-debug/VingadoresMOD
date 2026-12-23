package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.fisktag.common.world.FiskTagExplosion;
import com.fiskmods.heroes.common.network.MessageSFX;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.world.GrenadeExplosion;
import com.fiskmods.heroes.common.network.NetworkRegistry.TargetPoint;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public enum SFXType {
   DWARF_STAR_EXPLODE(DwarfStarExplosion::executeClient),
   SMOKE_EXPLOSION(SmokeExplosion::executeClient),
   BULLET_IMPACT_ENTITY(SFXBulletImpact::executeClientEntity),
   BULLET_IMPACT_BLOCK(SFXBulletImpact::executeClientBlock),
   GUN_SHOOT(SFXGunShoot::executeClient),
   GRENADE_EXPLODE(GrenadeExplosion::executeClient),
   FISKTAG_EXPLODE(FiskTagExplosion::executeClient);

   public final BiConsumer<Level, ByteBuf> handler;

   SFXType(BiConsumer<Level, ByteBuf> func) {
      this.handler = func;
   }

   public void execute(ServerPlayer player, Consumer<ByteBuf> c) {
      ByteBuf buf = Unpooled.buffer();
      c.accept(buf);
      SHNetworkManager.wrapper.sendTo(new MessageSFX(this, buf.array()), player);
      this.handler.accept(player.worldObj, buf);
   }

   public void execute(Level world, double x, double y, double z, double range, Consumer<ByteBuf> c) {
      ByteBuf buf = Unpooled.buffer();
      c.accept(buf);
      SHNetworkManager.wrapper.sendToAllAround(new MessageSFX(this, buf.array()), new TargetPoint(world.provider.dimensionId, x, y, z, range));
      this.handler.accept(world, buf);
   }
}
