// Port fiel do onRenderPlayerSpecialsPost original (Fase 6q) - camada de specials do jogador.
// NOTA (1.21.1): RenderPlayerEvent.Specials.Post nao expoe PoseStack/buffers
// no 1.21.1; o equivalente fiel e esta RenderLayer (registrada via AddLayers,
// apos a armadura como os specials), recebendo o modelo do jogador
// embrulhado em ModelBipedMultiLayer.wrap.
package com.fiskmods.heroes.client.render.layer;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.equipment.EquipmentRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

public class HeroPlayerLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

   private final LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer;

   public HeroPlayerLayer(LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer) {
      super(renderer);
      this.renderer = renderer;
   }

   @Override
   public void render(PoseStack pose, MultiBufferSource buffers, int packedLight, AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
      // fiel: cancel do Specials.Pre original quando disfarçado (shape-shifting suprime os specials)
      if (Vars.DISGUISE.get(player) != null) {
         return;
      }

      HeroIteration iter = HeroTracker.iter(player);
      PlayerModel<AbstractClientPlayer> model = this.renderer.getModel();
      ModelBipedMultiLayer biped = ModelBipedMultiLayer.wrap(model.head, model.hat, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg);
      SHRenderHooks.renderItemIn3rdPerson(player, biped, partialTicks, pose, buffers);
      EquipmentRenderer.render(player, iter, biped, partialTicks, pose, buffers);
   }
}
