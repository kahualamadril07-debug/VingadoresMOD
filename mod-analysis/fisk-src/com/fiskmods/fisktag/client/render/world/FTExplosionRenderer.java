package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelSphere;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;

public enum FTExplosionRenderer {
   INSTANCE;

   private static final ModelSphere SPHERE = new ModelSphere(1.0F, 36, 18);
   private final Minecraft mc = Minecraft.func_71410_x();
   private final List<FTExplosionRenderer.FTExplosion> explosions = new ArrayList<>();

   FTExplosionRenderer() {
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END && !this.mc.func_147113_T() && this.mc.field_71441_e != null) {
         this.explosions.removeIf(FTExplosionRenderer.FTExplosion::tick);
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      this.mc.field_71460_t.func_78463_b(event.partialTicks);
      RenderHelper.func_74519_b();
      SHRenderHelper.setupRenderLightning();
      GL11.glTranslated(
         -TileEntityRendererDispatcher.field_147554_b, -TileEntityRendererDispatcher.field_147555_c, -TileEntityRendererDispatcher.field_147552_d
      );
      GL11.glDisable(2884);

      for (FTExplosionRenderer.FTExplosion explosion : this.explosions) {
         float f = explosion.progress();
         float scale = f * explosion.radius;
         int color = 16759552;
         ScoreTeam team;
         if (explosion.thrower instanceof EntityPlayer && (team = ScoreTeam.get((EntityPlayer)explosion.thrower)) != null) {
            color = team.getTeam(this.mc.field_71441_e).map(FTTeam::getGameColor).orElse(color);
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
      RenderHelper.func_74518_a();
      this.mc.field_71460_t.func_78483_a(event.partialTicks);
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
