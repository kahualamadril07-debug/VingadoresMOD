package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.fisktag.common.world.FiskTagExplosion;
import com.fiskmods.heroes.common.network.MessageSFX;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.world.GrenadeExplosion;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

public enum SFXType {
   DWARF_STAR_EXPLODE(DwarfStarExplosion::executeClient),
   SMOKE_EXPLOSION(SmokeExplosion::executeClient),
   BULLET_IMPACT_ENTITY(SFXBulletImpact::executeClientEntity),
   BULLET_IMPACT_BLOCK(SFXBulletImpact::executeClientBlock),
   GUN_SHOOT(SFXGunShoot::executeClient),
   GRENADE_EXPLODE(GrenadeExplosion::executeClient),
   FISKTAG_EXPLODE(FiskTagExplosion::executeClient);

   public final BiConsumer<World, ByteBuf> handler;

   SFXType(BiConsumer<World, ByteBuf> func) {
      this.handler = func;
   }

   public void execute(EntityPlayerMP player, Consumer<ByteBuf> c) {
      ByteBuf buf = Unpooled.buffer();
      c.accept(buf);
      SHNetworkManager.wrapper.sendTo(new MessageSFX(this, buf.array()), player);
      this.handler.accept(player.field_70170_p, buf);
   }

   public void execute(World world, double x, double y, double z, double range, Consumer<ByteBuf> c) {
      ByteBuf buf = Unpooled.buffer();
      c.accept(buf);
      SHNetworkManager.wrapper.sendToAllAround(new MessageSFX(this, buf.array()), new TargetPoint(world.field_73011_w.field_76574_g, x, y, z, range));
      this.handler.accept(world, buf);
   }
}
