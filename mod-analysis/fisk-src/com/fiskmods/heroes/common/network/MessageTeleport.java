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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;

public class MessageTeleport extends AbstractMessage<MessageTeleport> {
   private int id;
   private DimensionalCoords dest;

   public MessageTeleport() {
   }

   public MessageTeleport(EntityLivingBase entity, DimensionalCoords coords) {
      this.id = entity.func_145782_y();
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
      EntityLivingBase user;
      HeroIteration iter;
      if ((user = this.getEntity(EntityLivingBase.class, this.id)) != null && (iter = HeroTracker.iter(user)) != null) {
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
                     () -> this.dest.field_71574_a + 0.5, () -> this.dest.field_71572_b + user.field_70131_O / 2.0, () -> this.dest.field_71573_c + 0.5
                  )
               );
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   private void doParticles(EntityLivingBase user, ParticleColor[] color, Vec3Container pos) {
      Vec3 offset = Vec3.func_72443_a(0.0, 1.5, 0.0);
      float pitch = user == FiskHeroes.proxy.getPlayer() && Minecraft.func_71410_x().field_71474_y.field_74320_O == 0 ? 5.0F : 10.0F;
      float yaw = pitch * 2.0F;
      float scale = Vars.SCALE.get(user);

      for (int i = 0; i < pitch; i++) {
         offset.func_72440_a((float)Math.toRadians(180.0F / pitch));
         Vec3 off = Vectors.copy(offset);

         for (int j = 0; j < yaw; j++) {
            off.func_72442_b((float)Math.toRadians(360.0F / yaw));
            Vec3 v = Vec3.func_72443_a(
               off.field_72450_a * user.field_70130_N, off.field_72448_b * user.field_70131_O / 2.0, off.field_72449_c * user.field_70130_N
            );
            Minecraft.func_71410_x()
               .field_71452_i
               .func_78873_a(new EntitySHBreachFX(user.field_70170_p, pos, color, v.field_72450_a, v.field_72448_b, v.field_72449_c, scale));
         }
      }
   }
}
