package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.GameProfileHelper;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ModelBiped;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.StringUtil;
import com.fiskmods.heroes.client.compat.GL11;

public class ModelMartianManhunter extends ModelBipedMultiLayer {
   protected static final HumanoidModel MODEL_PLAYER = new HumanoidModel();

   public ModelMartianManhunter() {
   }

   @Override
   public void renderBody(Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float f5) {
      if (entity instanceof Player) {
         Player player = (Player)entity;
         float opacity = SHClientUtils.getInvisibility(player, Minecraft.getMinecraft().thePlayer, HeroTracker.iter(player));
         float t = Vars.SHAPE_SHIFT_TIMER.get(player);
         if (pass != 2 && pass != 3 && (Vars.INVISIBLE.get(player) ? opacity < 1.0F : opacity < 0.4F)) {
            GL11.glDepthMask(false);
         }

         if (t > 0.0F) {
            opacity *= 1.0F - (float)Math.sin(t * Math.PI);
         }

         SHRenderHelper.setAlpha(SHRenderHelper.getAlpha() * opacity);
         if (Vars.DISGUISE.get(player) != null) {
            String from = Vars.SHAPE_SHIFTING_FROM.get(player);
            String to = Vars.SHAPE_SHIFTING_TO.get(player);
            this.renderNormal(player, pass, f, f1, f2, f3, f4, f5);
            if (!StringUtils.isNullOrEmpty(from) && !StringUtils.isNullOrEmpty(to)
               || !StringUtils.isNullOrEmpty(from) && StringUtils.isNullOrEmpty(to) && t > 0.5F
               || t < 0.5F) {
               SHRenderHelper.setAlpha(0.0F);
            }

            return;
         }
      }

      super.renderBody(entity, pass, f, f1, f2, f3, f4, f5);
   }

   private void renderNormal(Player player, int pass, float f, float f1, float f2, float f3, float f4, float f5) {
      if (pass != 2) {
         Minecraft.getMinecraft().getTextureManager().bindTexture(GameProfileHelper.getSkinTexture(Vars.DISGUISE.get(player)));
         MODEL_PLAYER.aimedBow = this.aimedBow;
         MODEL_PLAYER.heldItemLeft = this.heldItemLeft;
         MODEL_PLAYER.heldItemRight = this.heldItemRight;
         MODEL_PLAYER.isChild = this.isChild;
         MODEL_PLAYER.isRiding = this.isRiding;
         MODEL_PLAYER.isSneak = this.isSneak;
         MODEL_PLAYER.swingProgress = this.swingProgress;
         sync(this.bipedHead, MODEL_PLAYER.bipedHead);
         sync(this.bipedHeadwear[0], MODEL_PLAYER.bipedHeadwear);
         sync(this.bipedBody, MODEL_PLAYER.bipedBody);
         sync(this.bipedRightArm, MODEL_PLAYER.bipedRightArm);
         sync(this.bipedLeftArm, MODEL_PLAYER.bipedLeftArm);
         sync(this.bipedRightLeg, MODEL_PLAYER.bipedRightLeg);
         sync(this.bipedLeftLeg, MODEL_PLAYER.bipedLeftLeg);
         sync(this.bipedEars, MODEL_PLAYER.bipedEars);
         sync(this.bipedCloak, MODEL_PLAYER.bipedCloak);
         MODEL_PLAYER.bipedBody.showModel = this.armorSlot == 1;
         MODEL_PLAYER.render(player, f, f1, f2, f3, f4, f5);
      }
   }
}
