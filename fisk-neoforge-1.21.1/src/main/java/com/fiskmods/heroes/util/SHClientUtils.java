package com.fiskmods.heroes.util;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.function.TriFunction;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockdamage.DestroyBlockProgress;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

// fiel: SHClientUtils original (1.7.10) integral — utilitarios de cliente: UUID disfarcado,
// velocidade horizontal, reload de renderers (invisibilidade/shadowform), timer do web-swing,
// altura de olho default, movimento interpolado (PREV_MOTION WeakHashMap) e progresso de quebra.
// NOTA (1.21.1): o campo estatico MC do original vira Minecraft.getInstance() pontual nos metodos
// de cliente (evita init estatica precoce); reloadRenderers usa LevelRenderer.allChanged() — o
// caminho 1.7 (AngelicaCompat ausente + WorldRenderer[] unico no 1.21.1) nao existe mais;
// getInvisibility sem a variante HeroRendererMartianManhunter (nao-Json) do original — so a Json
// existe no port (ver corpo); getDefaultEyeHeight/getVelocity/getBlockDestroyProgress sem
// chamadores ate aqui no port (API preservada fiel).
public class SHClientUtils {
   private static final Map<Player, Vec3> PREV_MOTION = new WeakHashMap<>();

   public SHClientUtils() {
   }

   // fiel: getDisguisedUUID — UUID do disfarce (Vars.DISGUISE) ou do proprio jogador
   public static String getDisguisedUUID(Player player) {
      String disguise = Vars.DISGUISE.get(player);
      if (disguise != null) {
         com.mojang.authlib.GameProfile profile = GameProfileHelper.getProfile(disguise);
         java.util.UUID uuid;
         if (profile != null && (uuid = profile.getId()) != null) {
            return uuid.toString();
         }
      }

      return player.getUUID().toString();
   }

   // fiel: getVelocity original — velocidade horizontal (jogador: pelo movimento interpolado)
   public static double getVelocity(LivingEntity entity) {
      if (entity instanceof Player player) {
         Vec3 v = getMotion(player);
         return Math.sqrt(v.x * v.x + v.z * v.z);
      } else {
         return Math.sqrt(
            (entity.getX() - entity.xo) * (entity.getX() - entity.xo) + (entity.getZ() - entity.zo) * (entity.getZ() - entity.zo)
         );
      }
   }

   // fiel: reloadRenderers original — reconstrucao dos chunks (invisibilidade pede o rebuild);
   // NOTA (1.21.1): AngelicaCompat/WorldRenderer[] 1.7 sem equivalente — ver NOTA no cabecalho
   public static void reloadRenderers() {
      if (Minecraft.getInstance().levelRenderer != null) {
         Minecraft.getInstance().levelRenderer.allChanged();
      }
   }

   // fiel: timer efetivo do web swing (fase 6a — Mocap/ModelHelper)
   public static float getWebSwingTimer(LivingEntity entity) {
      return Vars.WEB_SWINGING_TIMER.interpolate(entity) * (1.0F - Vars.WEB_RAPPEL_TIMER.interpolate(entity));
   }

   // fiel: getDefaultEyeHeight original — 1.62 * (scale - 1) com +1 p/ jogadores remotos no cliente
   public static double getDefaultEyeHeight(LivingEntity entity, float scale) {
      if (entity instanceof Player && entity.level().isClientSide() && !FiskHeroes.proxy.isClientPlayer(entity)) {
         scale++;
      }

      return 1.62F * (scale - 1.0F);
   }

   // fiel: registra o movimento do tick anterior (getMotion interpolado)
   public static void updatePrevMotion(Player player) {
      PREV_MOTION.put(player, new Vec3(player.getX() - player.xo, player.getY() - player.yo, player.getZ() - player.zo));
   }

   // fiel: movimento por tick da entidade (animacoes de modelo — fase 6a)
   public static Vec3 getCurrMotion(Entity entity) {
      return new Vec3(entity.getX() - entity.xo, entity.getY() - entity.yo, entity.getZ() - entity.zo);
   }

   // fiel: getMotion original (entidade generica — jogadores interpolam com o tick anterior)
   public static Vec3 getMotion(Entity entity) {
      Vec3 curr = getCurrMotion(entity);
      if (entity instanceof Player player) {
         Vec3 prev = PREV_MOTION.getOrDefault(player, curr);
         return new Vec3(
            SHRenderHelper.interpolate((float)curr.x, (float)prev.x),
            SHRenderHelper.interpolate((float)curr.y, (float)prev.y),
            SHRenderHelper.interpolate((float)curr.z, (float)prev.z)
         );
      } else {
         return curr;
      }
   }

   // fiel: getMotion original (sobrecarga de jogador — mesmo calculo interpolado)
   public static Vec3 getMotion(Player player) {
      Vec3 curr = getCurrMotion(player);
      Vec3 prev = PREV_MOTION.getOrDefault(player, curr);
      return new Vec3(
         SHRenderHelper.interpolate((float)curr.x, (float)prev.x),
         SHRenderHelper.interpolate((float)curr.y, (float)prev.y),
         SHRenderHelper.interpolate((float)curr.z, (float)prev.z)
      );
   }

   // fiel: ponderacao de invisibilidade do jogador (render) — retorna 0..1 (1 = visivel)
   // fiel: opacidade de visibilidade — quem pode ver a invisibilidade marciana vê 0.4;
   // o Caçador de Marte fica proporcional ao movimento (variante JS adiada c/ a engine JS)
   public static float getInvisibility(LivingEntity entity, Player clientPlayer, HeroIteration iter) {
      float f = Vars.INVISIBILITY_TIMER.interpolate(entity);
      float invis = 1.0F;
      if (SHHelper.canPlayerSeeMartianInvis(clientPlayer)) {
         invis = 0.4F;
      } else {
         if (!(HeroRenderer.get(iter, entity) instanceof com.fiskmods.heroes.client.render.hero.HeroRendererMartianManhunterJson)) {
            return f > 0.0F ? 0.0F : 1.0F;
         }

         invis = Mth.clamp((float)getMotion(entity).length() / 20.0F, 0.0F, 0.1F);
      }

      return FiskMath.lerp(1.0F, invis, f);
   }

   // fiel: getBlockDestroyProgress original — progresso de quebra nas coordenadas que o predicado aceitar
   // NOTA (1.21.1): damagedBlocksField pode ser null (overlay sem o campo — ver SHReflection); sem
   // chamadores no port ate aqui (API preservada).
   public static int getBlockDestroyProgress(
      Function<TriFunction<Integer, Integer, Integer, Predicate<DestroyBlockProgress>>, Predicate<DestroyBlockProgress>> func
   ) {
      if (SHReflection.damagedBlocksField == null) {
         return -1;
      }

      Map<?, DestroyBlockProgress> damagedBlocks = SHReflection.damagedBlocksField.get(Minecraft.getInstance().levelRenderer);
      if (damagedBlocks != null && !damagedBlocks.isEmpty()) {
         TriFunction<Integer, Integer, Integer, Predicate<DestroyBlockProgress>> f = (x, y, z) -> t -> x == t.getX() && y == t.getY() && z == t.getZ();

         for (DestroyBlockProgress progress : damagedBlocks.values()) {
            if (func.apply(f).test(progress)) {
               return progress.getProgress();
            }
         }
      }

      return -1;
   }
}
