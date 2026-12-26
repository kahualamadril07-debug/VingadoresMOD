// Port fiel do trecho de flechas do onRenderPlayerSpecialsPre original (Fase 6w) - flechas cravadas no jogador.
// NOTA (1.21.1): RenderPlayerEvent.Specials.Pre nao existe no 1.21.1; o equivalente fiel e esta
// RenderLayer (registrada antes da HeroPlayerLayer, como os specials originais).
package com.fiskmods.heroes.client.render.layer;

import com.fiskmods.heroes.common.data.arrow.IArrowData;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.player.Player;

public class HeroArrowsLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

   private final LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer;

   public HeroArrowsLayer(LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer) {
      super(renderer);
      this.renderer = renderer;
   }

   @Override
   public void render(PoseStack pose, MultiBufferSource buffers, int packedLight, AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
      Player me = Minecraft.getInstance().player;
      if (me == null) {
         return;
      }

      // fiel: cancel do Specials.Pre original quando disfarçado (shape-shifting suprime os specials)
      if (Vars.DISGUISE.get(player) != null) {
         return;
      }

      if ((Vars.INVISIBLE.get(player) || Vars.SHADOWFORM_TIMER.get(player) >= 1.0F) && !SHHelper.canPlayerSeeMartianInvis(me)) {
         return;
      }

      // NOTA (Fase 6w): supressao da capa vanilla (event.renderCape) e a capa de disfarce
      // (shape-shifting) do handler original ficam adiadas — sem toggle de capa na 1.21.1 (lote capa);
      // NOTA: display stands (EntityDisplayStandBaseClient) nao portados

      Random random = new Random(player.getId() + 1);
      PlayerModel<AbstractClientPlayer> model = this.renderer.getModel();
      ModelPart[] parts = new ModelPart[] {model.head, model.hat, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg};

      for (IArrowData data : DataManager.getArrowsInEntity(player)) {
         if (data != null) {
            EntityTrickArrow arrow = data.getEntity(player.level());
            if (arrow != null) {
               pose.pushPose();
               // fiel: parte aleatoria do modelo + ponto aleatorio dentro da parte
               // NOTA (1.21.1): ModelPart nao expoe os cubos — ponto aleatorio aproximado na caixa da parte
               ModelPart part = parts[random.nextInt(parts.length)];
               part.translateAndRotate(pose);
               float f1 = random.nextFloat();
               float f2 = random.nextFloat();
               float f3 = random.nextFloat();
               pose.translate(f1 * 0.5F - 0.25F, f2 * 0.5F - 0.25F, f3 * 0.5F - 0.25F);
               f1 = f1 * 2.0F - 1.0F;
               f2 = f2 * 2.0F - 1.0F;
               f3 = f3 * 2.0F - 1.0F;
               f1 *= -1.0F;
               f2 *= -1.0F;
               f3 *= -1.0F;
               float f7 = (float)Math.sqrt(f1 * f1 + f3 * f3);
               arrow.setYRot((float)(Math.atan2(f1, f3) * 180.0 / Math.PI));
               arrow.setXRot((float)(Math.atan2(f2, f7) * 180.0 / Math.PI));
               // fiel: RenderManager.renderEntityWithPosYaw(arrow, 0, 0, 0, yaw, 85.0F + partialRenderTick)
               Minecraft.getInstance().getEntityRenderDispatcher().render(arrow, 0.0, 0.0, 0.0, arrow.getYRot(), 85.0F + partialTicks, pose, buffers, packedLight);
               pose.popPose();
            }
         }
      }
   }
}
