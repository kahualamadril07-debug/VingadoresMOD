package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelSphere;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.compat.SubscribeEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.ClientTickEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.TileEntityRendererDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import com.fiskmods.heroes.client.compat.event.RenderWorldLastEvent;
import com.fiskmods.heroes.client.compat.GL11;

public enum FTExplosionRenderer {
   INSTANCE;

   private static final ModelSphere SPHERE = new ModelSphere(1.0F, 36, 18);
   private final Minecraft mc = Minecraft.getInstance();
   private final List<FTExplosionRenderer.FTExplosion> explosions = new ArrayList<>();

   FTExplosionRenderer() {
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END && !this.mc.isGamePaused() && this.mc.theWorld != null) {
         this.explosions.removeIf(FTExplosionRenderer.FTExplosion::tick);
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

      for (FTExplosionRenderer.FTExplosion explosion : this.explosions) {
         float f = explosion.progress();
         float scale = f * explosion.radius;
         int color = 16759552;
         ScoreTeam team;
         if (explosion.thrower instanceof Player && (team = ScoreTeam.get((Player)explosion.thrower)) != null) {
            color = team.getTeam(this.mc.theWorld).map(FTTeam::getGameColor).orElse(color);
         }

         SHRenderHelper.setGlColor(color, 1.0F - f * f);
         GL11.glPushMatrix();
         GL11.glTranslated(explosion.x, explosion.y, explosion.z);
         GL11.glScalef(scale, scale, scale);
         SPHERE.render(1.0F);
         GL11.glPopMatrix();
      }

      GL11.glEnable(2884);
      SHRenderHelper.finishRenderLightning();
      RenderHelper.disableStandardItemLighting();
      this.mc.entityRenderer.disableLightmap(event.partialTicks);
   }

   public static void addExplosion(double x, double y, double z, float radius, Entity thrower) {
      INSTANCE.explosions.add(new FTExplosionRenderer.FTExplosion(x, y, z, radius, 6, thrower));
   }

   private static class FTExplosion {
      private final double x;
      private final double y;
      private final double z;
      private final float radius;
      private final int maxTicks;
      private final Entity thrower;
      private int ticks;

      public FTExplosion(double x, double y, double z, float radius, int maxTicks, Entity thrower) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.radius = radius;
         this.maxTicks = maxTicks;
         this.thrower = thrower;
      }

      public boolean tick() {
         return ++this.ticks > this.maxTicks;
      }

      public float progress() {
         return (this.ticks + FiskHeroes.proxy.getRenderTick()) / this.maxTicks;
      }
   }
}
