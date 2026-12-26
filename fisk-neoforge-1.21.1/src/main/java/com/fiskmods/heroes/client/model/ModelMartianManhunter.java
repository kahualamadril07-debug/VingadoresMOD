// Port fiel de ModelMartianManhunter (1.7.10) — modelo do Caçador de Marte com shape-shift.
// NOTA (1.21.1): renderBody moderno (PoseStack/VertexConsumer) — o ramo DISGUISE do original
// (renderNormal: desenha o modelo player vanilla com a skin do disguise, poses sincronizadas
// via sync de ModelParts e alpha condicional) exige bake/desenho de PlayerModel por frame —
// adiado p/ lote de render proprio; aqui o corpo desenha via super (divergencia documentada).
// NOTA: SHRenderHelper.setAlpha e inerte no port (alpha real por RenderType, lote hero-render).
package com.fiskmods.heroes.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class ModelMartianManhunter extends ModelBipedMultiLayer {
   public ModelMartianManhunter(ModelPart root) {
      super(root);
   }

   @Override
   public void renderBody(Entity entity, int pass, float scale, PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      if (entity instanceof Player player) {
         float opacity = SHClientUtils.getInvisibility(player, Minecraft.getInstance().player, HeroTracker.iter(player));
         float t = Vars.SHAPE_SHIFT_TIMER.get(player);
         if (pass != 2 && pass != 3 && (Vars.INVISIBLE.get(player) ? opacity < 1.0F : opacity < 0.4F)) {
            com.mojang.blaze3d.systems.RenderSystem.depthMask(false);
         }

         if (t > 0.0F) {
            opacity *= 1.0F - (float)Math.sin(t * Math.PI);
         }

         SHRenderHelper.setAlpha(SHRenderHelper.getAlpha() * opacity);
         if (Vars.DISGUISE.get(player) != null) {
            // NOTA (1.21.1): renderNormal original (modelo player com skin do disguise +
            // alpha 0 por from/to) adiado — ver cabecalho da classe
         }
      }

      super.renderBody(entity, pass, scale, pose, consumer, packedLight, packedOverlay, color);
   }
}
