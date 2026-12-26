// Port fiel de HeroRendererMartianManhunterJson (1.7.10) — renderer do Caçador de Marte (JSON).
// NOTA (1.21.1): o desenho fiel do braço com a skin do disguise (sync de pose no ModelBiped
// do jogador) e o crossfade GL da transição pertencem ao RenderPlayerHand (lote ASM) — aqui
// fica a decisão fiel de preRenderArm; a variante JS (HeroRendererMartianManhunter) segue
// adiada com a engine JS (o loader cai no JSON como no fallback original).
package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelMartianManhunter;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class HeroRendererMartianManhunterJson extends HeroRendererJson {
   public HeroRendererMartianManhunterJson(String domain, JsonHeroRenderer json) {
      super(domain, json);
   }

   @Override
   public void bakeModel() {
      if (this.model == null) {
         ModelPart root = ModelBipedMultiLayer.createBodyLayer().bakeRoot();
         this.model = new ModelMartianManhunter(root);
         this.model.renderer = this;
      }
   }

   @Override
   public boolean shouldRenderDefaultModel(Player player, HeroIteration iter, boolean body) {
      return false;
   }

   @Override
   public boolean preRenderArm(Player player, ItemStack stack, HeroIteration iter, int slot, int pass) {
      String disguise = Vars.DISGUISE.get(player);
      if (Vars.SHAPE_SHIFT_TIMER.get(player) == 0.0F) {
         if (disguise != null) {
            // fiel: bind da skin do disguise + sync da pose do braço (RenderPlayerHand/ASM)
            return false;
         }
      } else {
         float t = Vars.SHAPE_SHIFT_TIMER.get(player);
         t = 1.0F - (t > 0.5F ? 1.0F - t : t) * 2.0F;
         // fiel: crossfade GL da transição (push/blend/alphaFunc/color4f) — RenderPlayerHand (ASM)
         if (disguise != null) {
            return false;
         }
      }

      return true;
   }
}
