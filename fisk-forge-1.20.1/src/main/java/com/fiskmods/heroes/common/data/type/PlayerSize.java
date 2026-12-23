package com.fiskmods.heroes.common.data.type;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.network.MessageOnGround;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.WorldHelper;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.phys.AABB;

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
      float h0 = player.height;
      double x0 = player.posX;
      double z0 = player.posZ;
      SHReflection.setSize(player, 0.6F * this.width, 1.8F * this.height);
      float dh = player.height - h0;
      player.setPosition(x0, player.posY - dh / 2.0F, z0);
      if (player.onGround) {
         player.moveEntity(0.0, dh / 2.0F, 0.0);
      } else {
         AABB aabb = player.boundingBox.copy();
         aabb.maxY -= dh / 2.0F;
         if (!WorldHelper.getCollidingBoundingBoxes(player, aabb).isEmpty()) {
            player.moveEntity(0.0, dh / 2.0F, 0.0);
         }

         aabb = player.boundingBox.copy();
         aabb.minY -= dh / 2.0F;
         if (!WorldHelper.getCollidingBoundingBoxes(player, aabb).isEmpty()) {
            player.moveEntity(0.0, -dh / 2.0F, 0.0);
         }
      }

      if (!player.worldObj.isRemote) {
         SHNetworkManager.wrapper.sendToDimension(new MessageOnGround(player), player.dimension);
      }

      player.eyeHeight = (this.eyeHeight - 1.0F) * 1.62F + player.getDefaultEyeHeight();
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
