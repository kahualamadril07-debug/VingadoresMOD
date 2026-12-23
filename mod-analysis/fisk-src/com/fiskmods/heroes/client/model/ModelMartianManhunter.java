package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.GameProfileHelper;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.StringUtils;
import org.lwjgl.opengl.GL11;

public class ModelMartianManhunter extends ModelBipedMultiLayer {
   protected static final ModelBiped MODEL_PLAYER = new ModelBiped();

   public ModelMartianManhunter() {
   }

   @Override
   public void renderBody(Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float f5) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         float opacity = SHClientUtils.getInvisibility(player, Minecraft.func_71410_x().field_71439_g, HeroTracker.iter(player));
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
            if (!StringUtils.func_151246_b(from) && !StringUtils.func_151246_b(to)
               || !StringUtils.func_151246_b(from) && StringUtils.func_151246_b(to) && t > 0.5F
               || t < 0.5F) {
               SHRenderHelper.setAlpha(0.0F);
            }

            return;
         }
      }

      super.renderBody(entity, pass, f, f1, f2, f3, f4, f5);
   }

   private void renderNormal(EntityPlayer player, int pass, float f, float f1, float f2, float f3, float f4, float f5) {
      if (pass != 2) {
         Minecraft.func_71410_x().func_110434_K().func_110577_a(GameProfileHelper.getSkinTexture(Vars.DISGUISE.get(player)));
         MODEL_PLAYER.field_78118_o = this.field_78118_o;
         MODEL_PLAYER.field_78119_l = this.field_78119_l;
         MODEL_PLAYER.field_78120_m = this.field_78120_m;
         MODEL_PLAYER.field_78091_s = this.field_78091_s;
         MODEL_PLAYER.field_78093_q = this.field_78093_q;
         MODEL_PLAYER.field_78117_n = this.field_78117_n;
         MODEL_PLAYER.field_78095_p = this.field_78095_p;
         sync(this.field_78116_c, MODEL_PLAYER.field_78116_c);
         sync(this.field_78114_d[0], MODEL_PLAYER.field_78114_d);
         sync(this.field_78115_e, MODEL_PLAYER.field_78115_e);
         sync(this.field_78112_f, MODEL_PLAYER.field_78112_f);
         sync(this.field_78113_g, MODEL_PLAYER.field_78113_g);
         sync(this.field_78123_h, MODEL_PLAYER.field_78123_h);
         sync(this.field_78124_i, MODEL_PLAYER.field_78124_i);
         sync(this.field_78121_j, MODEL_PLAYER.field_78121_j);
         sync(this.field_78122_k, MODEL_PLAYER.field_78122_k);
         MODEL_PLAYER.field_78115_e.field_78806_j = this.armorSlot == 1;
         MODEL_PLAYER.func_78088_a(player, f, f1, f2, f3, f4, f5);
      }
   }
}
