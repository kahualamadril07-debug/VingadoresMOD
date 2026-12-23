package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelMartianManhunter;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.GameProfileHelper;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class HeroRendererMartianManhunterJson extends HeroRendererJson {
   private final ModelBiped playerModel = new ModelBiped();

   public HeroRendererMartianManhunterJson(String domain, JsonHeroRenderer json) {
      super(domain, json, new ModelMartianManhunter());
   }

   @Override
   public boolean shouldRenderDefaultModel(EntityPlayer player, HeroIteration iter, boolean body) {
      return false;
   }

   @Override
   public boolean preRenderArm(EntityPlayer player, ItemStack stack, HeroIteration iter, int slot, int pass) {
      String disguise = Vars.DISGUISE.get(player);
      if (Vars.SHAPE_SHIFT_TIMER.get(player) == 0.0F) {
         if (disguise != null) {
            this.mc.func_110434_K().func_110577_a(GameProfileHelper.getSkinTexture(disguise));
            ModelBipedMultiLayer.sync(this.model.field_78112_f, this.playerModel.field_78112_f);
            this.playerModel.field_78112_f.func_78785_a(0.0625F);
            return false;
         }
      } else {
         float t = Vars.SHAPE_SHIFT_TIMER.get(player);
         t = 1.0F - (t > 0.5F ? 1.0F - t : t) * 2.0F;
         GL11.glPushMatrix();
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glAlphaFunc(516, 0.003921569F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, t);
         if (disguise != null) {
            this.mc.func_110434_K().func_110577_a(GameProfileHelper.getSkinTexture(disguise));
            ModelBipedMultiLayer.sync(this.model.field_78112_f, this.playerModel.field_78112_f);
            this.playerModel.field_78112_f.func_78785_a(0.0625F);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glPopMatrix();
            return false;
         }

         GL11.glAlphaFunc(516, 0.1F);
         GL11.glPopMatrix();
      }

      return true;
   }
}
