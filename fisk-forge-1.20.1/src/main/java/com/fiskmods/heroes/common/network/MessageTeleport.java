package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.cloud.JsonCloud;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.particle.EntitySHBreachFX;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropTeleportation;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.Vec3Container;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SaveHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class MessageTeleport extends AbstractMessage<MessageTeleport> {
   private int id;
   private DimensionalCoords dest;

   public MessageTeleport() {
   }

   public MessageTeleport(LivingEntity entity, DimensionalCoords coords) {
      this.id = entity.getEntityId();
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
         HeroRenderer renderer = HeroRenderer.get(iter, user);
         RenderPropTeleportation prop = renderer.getProp(RenderPropTeleportation.class, user);
         JsonCloud cloud;
         if (prop != null && (cloud = PropAccess.getCloud(prop)) != null && cloud.color != null) {
            this.doParticles(user, cloud.color, Vec3Container.wrap(user));
            if (this.dest != null) {
               this.doParticles(
                  user,
                  cloud.color,
                  new Vec3Container(
                     () -> this.dest.posX + 0.5, () -> this.dest.posY + user.height / 2.0, () -> this.dest.posZ + 0.5
                  )
               );
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   private void doParticles(LivingEntity user, ParticleColor[] color, Vec3Container pos) {
      Vec3 offset = Vec3.createVectorHelper(0.0, 1.5, 0.0);
      float pitch = user == FiskHeroes.proxy.getPlayer() && Minecraft.getMinecraft().gameSettings.thirdPersonView == 0 ? 5.0F : 10.0F;
      float yaw = pitch * 2.0F;
      float scale = Vars.SCALE.get(user);

      for (int i = 0; i < pitch; i++) {
         offset.rotateAroundX((float)Math.toRadians(180.0F / pitch));
         Vec3 off = Vectors.copy(offset);

         for (int j = 0; j < yaw; j++) {
            off.rotateAroundY((float)Math.toRadians(360.0F / yaw));
            Vec3 v = Vec3.createVectorHelper(
               off.xCoord * user.width, off.yCoord * user.height / 2.0, off.zCoord * user.width
            );
            Minecraft.getMinecraft()
               .effectRenderer
               .addEffect(new EntitySHBreachFX(user.worldObj, pos, color, v.xCoord, v.yCoord, v.zCoord, scale));
         }
      }
   }
}
