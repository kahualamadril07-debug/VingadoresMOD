package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelSphere;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix3f;

/**
 * Port fiel de FTExplosionRenderer (1.7.10): onda esferica das explosoes
 * fisktag. RenderWorldLastEvent vira RenderLevelStageEvent (AFTER_ENTITIES) e
 * o TickEvent de cliente vira ClientTickEvent.Post.
 *
 * <p>NOTA (1.21.1): RenderHelper/setupRenderLightning e os toggles de cull do
 * GL imediato nao tem equivalente no pipeline — a cor (setGlColor) vira a
 * cor por vertice do ModelSphere sobre a textura de glint (a esfera original
 * desenhava sem textura explicita).</p>
 */
public enum FTExplosionRenderer {
   INSTANCE;

   private static final ModelSphere SPHERE = new ModelSphere(1.0F, 36, 18);
   private final Minecraft mc = Minecraft.getInstance();
   private final List<FTExplosionRenderer.FTExplosion> explosions = new ArrayList<>();

   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      if (!this.mc.isPaused() && this.mc.level != null) {
         this.explosions.removeIf(FTExplosionRenderer.FTExplosion::tick);
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
         return;
      }

      PoseStack pose = event.getPoseStack();
      Vec3 view = this.mc.gameRenderer.getMainCamera().getPosition();
      MultiBufferSource buffers = this.mc.renderBuffers().bufferSource();

      for (FTExplosionRenderer.FTExplosion explosion : this.explosions) {
         float f = explosion.progress();
         float scale = f * explosion.radius;
         int color = 16759552;
         ScoreTeam team;
         if (explosion.thrower instanceof Player player && (team = ScoreTeam.get(player)) != null) {
            color = team.getTeam(this.mc.level).map(FTTeam::getGameColor).orElse(color);
         }

         float r = ((color >> 16) & 255) / 255.0F;
         float g = ((color >> 8) & 255) / 255.0F;
         float b = (color & 255) / 255.0F;
         float a = 1.0F - f * f;
         VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(TextureHelper.RES_ITEM_GLINT));
         pose.pushPose();
         pose.translate((float)(explosion.x - view.x), (float)(explosion.y - view.y), (float)(explosion.z - view.z));
         pose.scale(scale, scale, scale);
         SPHERE.render(pose, consumer, 1.0F, new Matrix3f(), r, g, b, a);
         pose.popPose();
      }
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
