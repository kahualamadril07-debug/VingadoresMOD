package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.item.FTItems;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.compat.SubscribeEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.ClientTickEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.TileEntityRendererDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.event.RenderWorldLastEvent;
import com.fiskmods.heroes.common.compat.ForgeDirection;
import com.fiskmods.heroes.client.compat.GL11;

public enum LaserImpactRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.getInstance();
   private final List<LaserImpactRenderer.ImpactPoint> impacts = new ArrayList<>();

   LaserImpactRenderer() {
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END && !this.mc.isGamePaused() && this.mc.theWorld != null) {
         this.impacts.removeIf(LaserImpactRenderer.ImpactPoint::tick);
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      this.mc.entityRenderer.enableLightmap(event.partialTicks);
      RenderHelper.enableStandardItemLighting();
      SHRenderHelper.setupRenderLightning();
      GL11.glTranslated(
         -TileEntityRendererDispatcher.staticPlayerX, -TileEntityRendererDispatcher.staticPlayerY, -TileEntityRendererDispatcher.staticPlayerZ
      );
      GL11.glDisable(2884);

      for (LaserImpactRenderer.ImpactPoint impact : this.impacts) {
         float f = impact.progress();
         float scale = f * Mth.sqrt(impact.radius / 10.0F);
         GL11.glPushMatrix();
         GL11.glTranslated(impact.pos.x, impact.pos.y, impact.pos.z);
         SHRenderHelper.faceVec(impact.dir);
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         this.drawCircle(impact.color(), Mth.sin((float)(Math.PI * (1.0 - Math.pow(1.0F - f, 2.0)))), scale);
         GL11.glPopMatrix();
      }

      GL11.glEnable(2884);
      SHRenderHelper.finishRenderLightning();
      RenderHelper.disableStandardItemLighting();
      this.mc.entityRenderer.disableLightmap(event.partialTicks);
   }

   private void drawCircle(int color, float fade, float scale) {
      Tessellator tessellator = Tessellator.instance;
      int corners = 24;
      float angle = (float)Math.toRadians(15.0);
      int a1 = Math.round(190.0F * fade);
      tessellator.startDrawing(6);
      tessellator.setColorRGBA_I(color, 0);
      tessellator.addVertex(0.0, 0.0, 0.0);
      tessellator.setColorRGBA_I(color, a1);

      for (int i = 0; i <= 24; i++) {
         float a = (i - 0.5F) * angle;
         double xPos = 0.0F + Mth.cos(a) * scale;
         double zPos = 0.0F + Mth.sin(a) * scale;
         tessellator.addVertex(xPos, 0.0, zPos);
      }

      tessellator.setColorRGBA_I(color, 0);
      tessellator.addVertex(0.0, 0.0, 0.0);
      tessellator.draw();
   }

   public static void addImpact(Vec3 pos, Vec3 dir, float size, Entity thrower) {
      INSTANCE.impacts.add(new LaserImpactRenderer.ImpactPoint(pos, dir, size, 6, thrower));
   }

   public static void addImpact(Vec3 pos, int side, float size, Entity thrower) {
      float f = 0.05F;
      ForgeDirection dir = ForgeDirection.getOrientation(side);
      pos = pos.addVector(dir.offsetX * f, dir.offsetY * f, dir.offsetZ * f);
      addImpact(pos, Vec3.create(dir.offsetX, dir.offsetY, dir.offsetZ), size, thrower);
   }

   private static class ImpactPoint {
      private final Vec3 pos;
      private final Vec3 dir;
      private final float radius;
      private final int maxTicks;
      private final Entity thrower;
      private Integer color;
      private int ticks;

      public ImpactPoint(Vec3 pos, Vec3 dir, float radius, int maxTicks, Entity thrower) {
         this.pos = pos;
         this.dir = dir;
         this.radius = radius;
         this.maxTicks = maxTicks;
         this.thrower = thrower;
      }

      public boolean tick() {
         return ++this.ticks >= this.maxTicks;
      }

      public float progress() {
         return (this.ticks + FiskHeroes.proxy.getRenderTick()) / this.maxTicks;
      }

      public int color() {
         if (this.color != null) {
            return this.color;
         }

         if (!(this.thrower instanceof LivingEntity)) {
            return -1;
         }

         ItemStack stack = ((LivingEntity)this.thrower).getMainHandItem();
         WeaponRenderer renderer;
         return stack != null && stack.getItem() == FTItems.weapon && (renderer = WeaponRenderer.get(ItemFTWeapon.get(stack))) != null
            ? this.color = renderer.getBeamColor(this.thrower)
            : -1;
      }
   }
}
