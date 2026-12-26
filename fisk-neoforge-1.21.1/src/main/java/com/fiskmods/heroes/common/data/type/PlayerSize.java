package com.fiskmods.heroes.common.data.type;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.network.MessageOnGround;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.SHReflection;
import com.fiskmods.heroes.util.WorldHelper;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de PlayerSize (1.7.10): escala/tamanho do jogador.
 * NOTA (1.21.1): eyeHeight do apply nao aplicado — as dimensoes governam a altura do olho.
 */
public class PlayerSize {
   public float width;
   public float prevWidth;
   public float height;
   public float prevHeight;
   public float eyeHeight;
   public float prevEyeHeight;

   private PlayerSize(float scale) {
      this.width = this.height = this.eyeHeight = scale;
   }

   public static PlayerSize create(float scale) {
      return new PlayerSize(scale);
   }

   public void updateTick(Player player, float scale) {
      this.prevWidth = this.width;
      this.prevHeight = this.height;
      this.prevEyeHeight = this.eyeHeight;
      this.width = this.height = scale;
      float eye = 1.0F;
      float f = Vars.GLIDING_TIMER.get(player);
      if (f > 0.0F || (f = Vars.FLIGHT_BOOST_TIMER.get(player)) > 0.0F) {
         this.height *= 0.33333334F * f + (1.0F - f);
      } else if (WallCrawling.getCrawlSide(player) == 0) {
         this.width *= 1.4999999F;
         eye = 0.65F;
      } else {
         f = Vars.SHADOWFORM_TIMER.get(player);
         this.width *= 0.3333333F * f + (1.0F - f);
         this.height *= 0.11111112F * f + (1.0F - f);
      }

      this.eyeHeight = this.height * eye;
   }

   public void apply(Player player) {
      float h0 = player.getBbHeight();
      double x0 = player.getX();
      double z0 = player.getZ();
      SHReflection.setSize(player, 0.6F * this.width, 1.8F * this.height);
      float dh = player.getBbHeight() - h0;
      player.setPos(x0, player.getY() - dh / 2.0F, z0);
      if (player.onGround()) {
         player.move(MoverType.SELF, new Vec3(0.0, dh / 2.0F, 0.0));
      } else {
         AABB aabb = player.getBoundingBox();
         AABB shifted = new AABB(aabb.minX, aabb.minY - dh / 2.0F, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ);
         if (!WorldHelper.getCollidingBoundingBoxes(player, shifted).isEmpty()) {
            player.move(MoverType.SELF, new Vec3(0.0, dh / 2.0F, 0.0));
         }

         aabb = player.getBoundingBox();
         shifted = new AABB(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY - dh / 2.0F, aabb.maxZ);
         if (!WorldHelper.getCollidingBoundingBoxes(player, shifted).isEmpty()) {
            player.move(MoverType.SELF, new Vec3(0.0, -dh / 2.0F, 0.0));
         }
      }

      if (!player.level().isClientSide()) {
         SHNetworkManager.wrapper.sendToDimension(new MessageOnGround(player), player.level().dimension());
      }

      // NOTA (1.21.1): player.eyeHeight original — sem campo equivalente (dimensoes governam)
   }

   public boolean shouldOverrideScale() {
      return this.width != this.prevWidth || this.height != this.prevHeight || this.eyeHeight != this.prevEyeHeight;
   }

   public static PlayerSize get(Player player) {
      SHPlayerData data = SHPlayerData.getData(player);
      if (data.size == null) {
         data.size = new PlayerSize(Vars.SCALE.get(player));
      }

      return data.size;
   }
}
