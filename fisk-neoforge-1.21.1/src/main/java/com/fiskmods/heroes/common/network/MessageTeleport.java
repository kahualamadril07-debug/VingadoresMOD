package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.Vec3Container;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de MessageTeleport (1.7.10): particulas de teleporte (servidor -> cliente).
 *  NOTA (1.21.1): HeroRenderer/RenderPropTeleportation e EntitySHBreachFX nao existem no port
 *  (lote hero-render); doParticles fica adiado com NOTA, mantendo o codec e a resolucao do alvo. */
public class MessageTeleport extends AbstractMessage<MessageTeleport> {
   private int id;
   private DimensionalCoords dest;

   public MessageTeleport() {
   }

   public MessageTeleport(LivingEntity entity, DimensionalCoords coords) {
      this.id = entity.getId();
      this.dest = coords;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.dest = SaveHelper.fromBytes(buf, DimensionalCoords.class);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      SaveHelper.toBytes(buf, this.dest);
   }

   @Override
   public void receive() {
      LivingEntity user;
      HeroIteration iter;
      if ((user = this.getEntity(LivingEntity.class, this.id)) != null && (iter = HeroTracker.iter(user)) != null) {
         // NOTA (1.21.1): renderer/prop de teleporte e particulas breach adiados (lote hero-render);
         // o original resolve HeroRenderer.get(iter, user) -> RenderPropTeleportation -> JsonCloud.color
         // e dispara doParticles na origem e no destino.
      }
   }

   @OnlyIn(Dist.CLIENT)
   private void doParticles(LivingEntity user, Vec3Container pos) {
      // NOTA (1.21.1): EntitySHBreachFX adiado (lote hero-render) — o anel de particulas breach
      // (pitch/yaw sobre o offset, escala Vars.SCALE) volta com o FX; sem referencias cliente aqui.
   }
}
