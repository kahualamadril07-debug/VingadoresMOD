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
import com.fiskmods.heroes.common.compat.DestroyBlockProgress;
import com.fiskmods.heroes.client.compat.WorldRenderer;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class SHClientUtils {
   private static final Map<Player, Vec3> PREV_MOTION = new WeakHashMap<>();
   private static final Minecraft MC = Minecraft.getMinecraft();

   public SHClientUtils() {
   }

   public static String getDisguisedUUID(Player player) {
      String disguise = Vars.DISGUISE.get(player);
      if (disguise != null) {
         GameProfile profile = GameProfileHelper.getProfile(disguise);
         UUID uuid;
         if (profile != null && (uuid = profile.getId()) != null) {
            return uuid.toString();
         }
      }

      return player.getUniqueID().toString();
   }

   public static double getVelocity(LivingEntity entity) {
      if (entity instanceof Player) {
         Vec3 v = getMotion((Player)entity);
         return Math.sqrt(v.xCoord * v.xCoord + v.zCoord * v.zCoord);
      } else {
         return Math.sqrt(
            (entity.prevPosX - entity.posX) * (entity.prevPosX - entity.posX)
               + (entity.prevPosZ - entity.posZ) * (entity.prevPosZ - entity.posZ)
         );
      }
   }

   public static void reloadRenderers() {
      if (AngelicaCompat.isLoaded()) {
         if (AngelicaCompat.isEnabled()) {
            AngelicaCompat.scheduleTerrainUpdate(MC.renderGlobal);
         }
      } else {
         WorldRenderer[] worldRenderers = SHReflection.worldRenderersField.get(MC.renderGlobal);
         List list = SHReflection.getWorldRenderersToUpdate(MC.renderGlobal);

         for (int i = 0; i < worldRenderers.length; i++) {
            if (worldRenderers[i] != null && !worldRenderers[i].needsUpdate) {
               list.add(worldRenderers[i]);
               worldRenderers[i].markDirty();
            }
         }
      }
   }

   public static float getWebSwingTimer(LivingEntity entity) {
      return Vars.WEB_SWINGING_TIMER.interpolate(entity) * (1.0F - Vars.WEB_RAPPEL_TIMER.interpolate(entity));
   }

   public static double getDefaultEyeHeight(LivingEntity entity, float scale) {
      if (entity instanceof Player && entity.worldObj.isRemote && !FiskHeroes.proxy.isClientPlayer(entity)) {
         scale++;
      }

      return 1.62F * (scale - 1.0F);
   }

   public static void updatePrevMotion(Player player) {
      PREV_MOTION.put(
         player,
         Vec3.createVectorHelper(
            player.posX - player.prevPosX, player.posY - player.prevPosY, player.posZ - player.prevPosZ
         )
      );
   }

   public static Vec3 getCurrMotion(Entity entity) {
      return Vec3.createVectorHelper(
         entity.posX - entity.prevPosX, entity.posY - entity.prevPosY, entity.posZ - entity.prevPosZ
      );
   }

   public static Vec3 getMotion(Entity entity) {
      Vec3 curr = getCurrMotion(entity);
      if (entity instanceof Player) {
         Vec3 prev = PREV_MOTION.getOrDefault(entity, curr);
         return Vec3.createVectorHelper(
            SHRenderHelper.interpolate(curr.xCoord, prev.xCoord),
            SHRenderHelper.interpolate(curr.yCoord, prev.yCoord),
            SHRenderHelper.interpolate(curr.zCoord, prev.zCoord)
         );
      } else {
         return curr;
      }
   }

   public static Vec3 getMotion(Player player) {
      Vec3 curr = getCurrMotion(player);
      Vec3 prev = PREV_MOTION.getOrDefault(player, curr);
      return Vec3.createVectorHelper(
         SHRenderHelper.interpolate(curr.xCoord, prev.xCoord),
         SHRenderHelper.interpolate(curr.yCoord, prev.yCoord),
         SHRenderHelper.interpolate(curr.zCoord, prev.zCoord)
      );
   }

   public static float getInvisibility(LivingEntity entity, Player clientPlayer, HeroIteration iter) {
      float f = Vars.INVISIBILITY_TIMER.interpolate(entity);
      float invis = 1.0F;
      if (SHHelper.canPlayerSeeMartianInvis(clientPlayer)) {
         invis = 0.4F;
      } else {
         HeroRenderer renderer;
         if (!((renderer = HeroRenderer.get(iter, entity)) instanceof HeroRendererMartianManhunterJson) && !(renderer instanceof HeroRendererMartianManhunter)) {
            return f > 0.0F ? 0.0F : 1.0F;
         }

         invis = Mth.clamp_float((float)getMotion(entity).lengthVector() / 20.0F, 0.0F, 0.1F);
      }

      return FiskMath.lerp(1.0F, invis, f);
   }

   public static int getBlockDestroyProgress(
      Function<TriFunction<Integer, Integer, Integer, Predicate<DestroyBlockProgress>>, Predicate<DestroyBlockProgress>> func
   ) {
      Map damagedBlocks = SHReflection.damagedBlocksField.get(MC.renderGlobal);
      if (!damagedBlocks.isEmpty()) {
         TriFunction<Integer, Integer, Integer, Predicate<DestroyBlockProgress>> f = (x, y, z) -> t -> x == t.getPartialBlockX()
            && y == t.getPartialBlockY()
            && z == t.getPartialBlockZ();

         for (DestroyBlockProgress progress : damagedBlocks.values()) {
            if (func.apply(f).test(progress)) {
               return progress.getPartialBlockDamage();
            }
         }
      }

      return -1;
   }
}
