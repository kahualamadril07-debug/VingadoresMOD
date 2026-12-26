package com.fiskmods.heroes.util;

/** Port fiel de SHClientUtils (1.7.10): utilitarios de cliente — reloadRenderers original; cliente na fase 4. */
public class SHClientUtils {
   public SHClientUtils() {
   }

   // fiel: recarrega renderizadores (cliente — fase 4)
   public static void reloadRenderers() {
   }

   // fiel: getDisguisedUUID — UUID do disfarce (Vars.DISGUISE) ou do próprio jogador
   public static String getDisguisedUUID(net.minecraft.world.entity.player.Player player) {
      String disguise = com.fiskmods.heroes.common.data.var.Vars.DISGUISE.get(player);
      if (disguise != null) {
         com.mojang.authlib.GameProfile profile = GameProfileHelper.getProfile(disguise);
         java.util.UUID uuid;
         if (profile != null && (uuid = profile.getId()) != null) {
            return uuid.toString();
         }
      }

      return player.getUUID().toString();
   }

   // NOTA (1.21.1): PREV_MOTION era atualizado no tick do cliente original —
   // ponto de update nao portado; ate la getMotion cai no movimento atual
   private static final java.util.Map<net.minecraft.world.entity.Entity, net.minecraft.world.phys.Vec3> PREV_MOTION = new java.util.HashMap<>();

   // fiel: movimento por tick da entidade (animacoes de modelo — fase 6a)
   public static net.minecraft.world.phys.Vec3 getCurrMotion(net.minecraft.world.entity.Entity entity) {
      return new net.minecraft.world.phys.Vec3(
         entity.getX() - entity.xo, entity.getY() - entity.yo, entity.getZ() - entity.zo
      );
   }

   public static net.minecraft.world.phys.Vec3 getMotion(net.minecraft.world.entity.Entity entity) {
      net.minecraft.world.phys.Vec3 curr = getCurrMotion(entity);
      if (entity instanceof net.minecraft.world.entity.player.Player) {
         net.minecraft.world.phys.Vec3 prev = PREV_MOTION.getOrDefault(entity, curr);
         return new net.minecraft.world.phys.Vec3(
            SHRenderHelper.interpolate((float) curr.x, (float) prev.x),
            SHRenderHelper.interpolate((float) curr.y, (float) prev.y),
            SHRenderHelper.interpolate((float) curr.z, (float) prev.z)
         );
      } else {
         return curr;
      }
   }

   // fiel: timer efetivo do web swing (fase 6a — Mocap/ModelHelper)
   public static float getWebSwingTimer(net.minecraft.world.entity.LivingEntity entity) {
      return com.fiskmods.heroes.common.data.var.Vars.WEB_SWINGING_TIMER.interpolate(entity)
         * (1.0F - com.fiskmods.heroes.common.data.var.Vars.WEB_RAPPEL_TIMER.interpolate(entity));
   }

   // fiel: registra o movimento do tick anterior (getMotion interpolado)
   public static void updatePrevMotion(net.minecraft.world.entity.player.Player player) {
      PREV_MOTION.put(player, getCurrMotion(player));
   }

   // fiel: ponderacao de invisibilidade do jogador (render) — retorna 0..1 (1 = visivel)
   // fiel: opacidade de visibilidade — quem pode ver a invisibilidade marciana vê 0.4;
   // o Caçador de Marte fica proporcional ao movimento (variante JS adiada c/ a engine JS)
   public static float getInvisibility(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.entity.player.Player clientPlayer, com.fiskmods.heroes.common.hero.HeroIteration iter) {
      float f = com.fiskmods.heroes.common.data.var.Vars.INVISIBILITY_TIMER.interpolate(entity);
      float invis = 1.0F;
      if (com.fiskmods.heroes.util.SHHelper.canPlayerSeeMartianInvis(clientPlayer)) {
         invis = 0.4F;
      } else {
         if (!(com.fiskmods.heroes.client.render.hero.HeroRenderer.get(iter, entity) instanceof com.fiskmods.heroes.client.render.hero.HeroRendererMartianManhunterJson)) {
            return f > 0.0F ? 0.0F : 1.0F;
         }

         invis = net.minecraft.util.Mth.clamp((float)getMotion(entity).length() / 20.0F, 0.0F, 0.1F);
      }

      return com.fiskmods.heroes.util.FiskMath.lerp(1.0F, invis, f);
   }
}
