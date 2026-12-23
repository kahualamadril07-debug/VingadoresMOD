package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.Entity;

public class GunEffectManager {
   private static final WeakHashMap<Entity, GunEffectManager.GunEffectTimers> EFFECT_MAP = new WeakHashMap<>();
   private static float recoil;
   private static float prevRecoil;
   private static float shake;
   private static float prevShake;

   public GunEffectManager() {
   }

   @SideOnly(Side.CLIENT)
   public static void rotateCamera(GLProxy gl, float partialTicks) {
      if (Minecraft.getMinecraft().gameSettings.thirdPersonView == 0) {
         float f = SHRenderHelper.interpolate(shake, prevShake);
         float f1 = SHRenderHelper.interpolate(recoil, prevRecoil);
         float f2 = Vars.SCOPE_TIMER.interpolate(Minecraft.getMinecraft().thePlayer, partialTicks);
         gl.rotate(-f * 0.25F * (1.0F - f2), 0.0, 0.0, 1.0);
         gl.rotate(f * 0.25F * (1.0F - f2), 0.0, 1.0, 0.0);
         gl.rotate(-f1 * 1.5F * (1.0F - f2 * 0.4F), 1.0, 0.0, 0.0);
      }
   }

   public static void update() {
      prevRecoil = recoil;
      prevShake = shake;
      recoil *= 0.5F;
      shake *= 0.5F;
      EFFECT_MAP.values().forEach(rec$ -> rec$.update());
   }

   public static void shake(int ordinal, float amount) {
      recoil += amount;
      shake += amount * (ordinal * 2 - 1);
   }

   public static GunEffectManager.GunEffectTimers getTimers(Entity entity) {
      return EFFECT_MAP.computeIfAbsent(entity, k -> new GunEffectManager.GunEffectTimers());
   }

   public static void shoot(Entity entity, int ordinal, float amount) {
      GunEffectManager.GunEffectTimers t = getTimers(entity);
      t.addRecoil(entity, ordinal, amount);
      t.addFlash(entity, ordinal);
   }

   public static class GunEffectTimers {
      private float[] recoil = new float[4];
      private int[] flash = new int[2];

      private GunEffectTimers() {
      }

      private void update() {
         for (int i = 0; i < 2; i++) {
            this.recoil[i * 2 + 1] = this.recoil[i * 2];
            this.recoil[i * 2] = this.recoil[i * 2] * 0.35F;
            if (this.flash[i] > 0) {
               this.flash[i]--;
            }
         }
      }

      public void addRecoil(Entity entity, int ordinal, float amount) {
         this.recoil[ordinal * 2] = this.recoil[ordinal * 2] + amount;
      }

      public float getRecoil(Entity entity, SplitShort side) {
         return SHRenderHelper.interpolate(this.recoil[side.ordinal() * 2], this.recoil[side.ordinal() * 2 + 1]);
      }

      public void addFlash(Entity entity, int ordinal) {
         this.flash[ordinal] = 3;
      }

      public float getFlash(Entity entity, SplitShort side) {
         int i = this.flash[side.ordinal()];
         return i > 0 ? (i - ClientRenderHandler.renderTick) / 3.0F : 0.0F;
      }
   }
}
