package com.fiskmods.heroes.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * Animacoes de item das armas de fogo chamadas pelos renderers de arma
 * (Beretta 93R, Desert Eagle). Port fiel do overload GL de
 * ItemGun.applyItemAnimations do 1.7.10.
 *
 * <p>NOTA: o overload que manipulava os bracos do ModelBiped (reload
 * cruzando os bracos) nao tem equivalente aqui: no 1.21.1 os bracos sao
 * animados pela camada de render do jogador (lote hero). Este helper cobre
 * apenas a parte de transform do item desenhado.</p>
 */
public final class GunAnim {

   private GunAnim() {
   }

   /** Fiel: applyItemAnimations(entity, stack, reload, recoil, m, mirrored, isFirstPerson) — overload GL. */
   public static void applyItemAnimations(PoseStack pose, float reload, float recoil, boolean firstPerson) {
      if (!firstPerson) {
         BuiltinItemRenderer.rotateDeg(pose, -10.0F * recoil, 1.0F, 0.0F, 0.0F);
      } else if (reload > 0.0F) {
         float f = Math.min(Mth.sin((float)Math.PI * reload) * 1.5F, 1.0F);
         pose.translate(0.0F, f * 0.8F, 0.0F);
      }
   }

   /** Fiel: SHRenderHooks.getSwingProgress do 1.7.10 (ausente no port; usado pela Tonfa no braco espelhado). */
   public static float getSwingProgress(LivingEntity entity, float partialTicks) {
      float f = com.fiskmods.heroes.common.data.var.Vars.SWING_PROGRESS.get(entity) - com.fiskmods.heroes.common.data.var.Vars.SWING_PROGRESS.getPrev(entity);
      return com.fiskmods.heroes.common.data.var.Vars.SWING_PROGRESS.getPrev(entity) + (f < 0.0F ? ++f : f) * partialTicks;
   }
}
