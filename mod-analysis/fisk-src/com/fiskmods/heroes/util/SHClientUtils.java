package com.fiskmods.heroes.util;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererMartianManhunter;
import com.fiskmods.heroes.client.render.hero.HeroRendererMartianManhunterJson;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.compat.AngelicaCompat;
import com.fiskmods.heroes.util.function.TriFunction;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DestroyBlockProgress;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class SHClientUtils {
   private static final Map<EntityPlayer, Vec3> PREV_MOTION = new WeakHashMap<>();
   private static final Minecraft MC = Minecraft.func_71410_x();

   public SHClientUtils() {
   }

   public static String getDisguisedUUID(EntityPlayer player) {
      String disguise = Vars.DISGUISE.get(player);
      if (disguise != null) {
         GameProfile profile = GameProfileHelper.getProfile(disguise);
         UUID uuid;
         if (profile != null && (uuid = profile.getId()) != null) {
            return uuid.toString();
         }
      }

      return player.func_110124_au().toString();
   }

   public static double getVelocity(EntityLivingBase entity) {
      if (entity instanceof EntityPlayer) {
         Vec3 v = getMotion((EntityPlayer)entity);
         return Math.sqrt(v.field_72450_a * v.field_72450_a + v.field_72449_c * v.field_72449_c);
      } else {
         return Math.sqrt(
            (entity.field_70169_q - entity.field_70165_t) * (entity.field_70169_q - entity.field_70165_t)
               + (entity.field_70166_s - entity.field_70161_v) * (entity.field_70166_s - entity.field_70161_v)
         );
      }
   }

   public static void reloadRenderers() {
      if (AngelicaCompat.isLoaded()) {
         if (AngelicaCompat.isEnabled()) {
            AngelicaCompat.scheduleTerrainUpdate(MC.field_71438_f);
         }
      } else {
         WorldRenderer[] worldRenderers = SHReflection.worldRenderersField.get(MC.field_71438_f);
         List list = SHReflection.getWorldRenderersToUpdate(MC.field_71438_f);

         for (int i = 0; i < worldRenderers.length; i++) {
            if (worldRenderers[i] != null && !worldRenderers[i].field_78939_q) {
               list.add(worldRenderers[i]);
               worldRenderers[i].func_78914_f();
            }
         }
      }
   }

   public static float getWebSwingTimer(EntityLivingBase entity) {
      return Vars.WEB_SWINGING_TIMER.interpolate(entity) * (1.0F - Vars.WEB_RAPPEL_TIMER.interpolate(entity));
   }

   public static double getDefaultEyeHeight(EntityLivingBase entity, float scale) {
      if (entity instanceof EntityPlayer && entity.field_70170_p.field_72995_K && !FiskHeroes.proxy.isClientPlayer(entity)) {
         scale++;
      }

      return 1.62F * (scale - 1.0F);
   }

   public static void updatePrevMotion(EntityPlayer player) {
      PREV_MOTION.put(
         player,
         Vec3.func_72443_a(
            player.field_70165_t - player.field_70169_q, player.field_70163_u - player.field_70167_r, player.field_70161_v - player.field_70166_s
         )
      );
   }

   public static Vec3 getCurrMotion(Entity entity) {
      return Vec3.func_72443_a(
         entity.field_70165_t - entity.field_70169_q, entity.field_70163_u - entity.field_70167_r, entity.field_70161_v - entity.field_70166_s
      );
   }

   public static Vec3 getMotion(Entity entity) {
      Vec3 curr = getCurrMotion(entity);
      if (entity instanceof EntityPlayer) {
         Vec3 prev = PREV_MOTION.getOrDefault(entity, curr);
         return Vec3.func_72443_a(
            SHRenderHelper.interpolate(curr.field_72450_a, prev.field_72450_a),
            SHRenderHelper.interpolate(curr.field_72448_b, prev.field_72448_b),
            SHRenderHelper.interpolate(curr.field_72449_c, prev.field_72449_c)
         );
      } else {
         return curr;
      }
   }

   public static Vec3 getMotion(EntityPlayer player) {
      Vec3 curr = getCurrMotion(player);
      Vec3 prev = PREV_MOTION.getOrDefault(player, curr);
      return Vec3.func_72443_a(
         SHRenderHelper.interpolate(curr.field_72450_a, prev.field_72450_a),
         SHRenderHelper.interpolate(curr.field_72448_b, prev.field_72448_b),
         SHRenderHelper.interpolate(curr.field_72449_c, prev.field_72449_c)
      );
   }

   public static float getInvisibility(EntityLivingBase entity, EntityPlayer clientPlayer, HeroIteration iter) {
      float f = Vars.INVISIBILITY_TIMER.interpolate(entity);
      float invis = 1.0F;
      if (SHHelper.canPlayerSeeMartianInvis(clientPlayer)) {
         invis = 0.4F;
      } else {
         HeroRenderer renderer;
         if (!((renderer = HeroRenderer.get(iter, entity)) instanceof HeroRendererMartianManhunterJson) && !(renderer instanceof HeroRendererMartianManhunter)) {
            return f > 0.0F ? 0.0F : 1.0F;
         }

         invis = MathHelper.func_76131_a((float)getMotion(entity).func_72433_c() / 20.0F, 0.0F, 0.1F);
      }

      return FiskMath.lerp(1.0F, invis, f);
   }

   public static int getBlockDestroyProgress(
      Function<TriFunction<Integer, Integer, Integer, Predicate<DestroyBlockProgress>>, Predicate<DestroyBlockProgress>> func
   ) {
      Map damagedBlocks = SHReflection.damagedBlocksField.get(MC.field_71438_f);
      if (!damagedBlocks.isEmpty()) {
         TriFunction<Integer, Integer, Integer, Predicate<DestroyBlockProgress>> f = (x, y, z) -> t -> x == t.func_73110_b()
            && y == t.func_73109_c()
            && z == t.func_73108_d();

         for (DestroyBlockProgress progress : damagedBlocks.values()) {
            if (func.apply(f).test(progress)) {
               return progress.func_73106_e();
            }
         }
      }

      return -1;
   }
}
