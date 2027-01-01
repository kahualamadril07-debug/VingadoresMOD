package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.asm.ASMHooksClient;
import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.SHHelper;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/**
 * Port de SHEntityRenderer (1.7.10): no original a classe SUBSTITUIA o
 * EntityRenderer do Minecraft (via ASM/coremod), interceptando
 * renderWorldPass (func_78480_b) e getMouseOver (func_78473_a). No 1.21.1 o
 * GameRenderer nao e substituivel sem mixin, entao o comportamento e portado
 * como metodos estaticos fiéis:
 *
 * <ul>
 * <li>orientCamera: o impulso de web-rappel por movimento do mouse (ligado ao
 * RenderFrameEvent.Pre) — o ramo de eyeHeight do PlayerPerspective fica
 * adiado (lote perspective; com o sentinela padrao seria identidade) e o
 * toggle de field_71415_G nao tem equivalente identificado.</li>
 * <li>getMouseOver: a logica completa de mira com alcance estendido por
 * escala/REACH_DISTANCE — NAO ligada (sem hook no 1.21.1 sem mixin; o
 * GameRenderer.pick vanilla segue valendo). O campo pointedEntity do
 * Minecraft 1.7 (field_147125_j) nao existe mais; aqui fica estatico local.</li>
 * </ul>
 *
 * <p>Mapeamentos NOTA: os deltas de mouse do EntityRenderer 1.7
 * (field_74377_a/b, lidos apos func_74374_c) viram deltas por frame de
 * mc.mouseHandler.xpos()/ypos(); field_74326_T = camera em terceira pessoa;
 * field_74338_d = invertYMouse; func_70082_c = push de velocidade.</p>
 */
public final class SHEntityRenderer {
   private static Entity pointedEntity;
   private static double prevMouseX;
   private static double prevMouseY;
   private static boolean mouseInit;

   private SHEntityRenderer() {
   }

   @SubscribeEvent
   public static void onRenderFramePre(RenderFrameEvent.Pre event) {
      float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      ASMHooksClient.orientCameraPre(null, partialTicks); // fiel: hook ASM no inicio de orientCamera
      orientCamera(partialTicks);
   }

   /** Fiel: func_78480_b (renderWorldPass) — impulso de web-rappel, sem a chamada super. */
   public static void orientCamera(float partialTicks) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && !mc.player.isSpectator()) {
         double mx = mc.mouseHandler.xpos();
         double my = mc.mouseHandler.ypos();
         float dx = mouseInit ? (float) (mx - prevMouseX) : 0.0F;
         float dy = mouseInit ? (float) (my - prevMouseY) : 0.0F;
         prevMouseX = mx;
         prevMouseY = my;
         mouseInit = true;
         WallCrawling crawling = Vars.WALL_CRAWLING.get(mc.player);
         // NOTA: Display.isActive() do original (janela focada) — o mouse grab
         // ja implica janela ativa no 1.21.1; a checagem foi omitida
         boolean flag = (Vars.WEB_RAPPEL_TIMER.get(mc.player) > 0.0F || (crawling != null && crawling.inverted))
            && mc.mouseHandler.isMouseGrabbed()
            && mc.options.getCameraType().isFirstPerson();
         if (flag) {
            float f1 = mc.options.fov().get() * 0.6F + 0.2F;
            float f2 = f1 * f1 * f1 * -8.0F;
            float f3 = dx * f2;
            float f4 = dy * f2;
            byte b0 = 1;
            if (mc.options.invertYMouse().get()) {
               b0 = -1;
            }

            mc.player.push(f3, f4 * b0, 0.0);
         }
         // NOTA (lote perspective): eyeHeight do PlayerPerspective adiado —
         // no original: player.eyeHeight = (2 - eyeHeight) * 1.62 antes do
         // super e 1.62 depois; com o sentinela padrao nao muda nada.
      }
   }

   /**
    * Fiel: func_78473_a (getMouseOver) — mira com alcance customizado por
    * escala/atributo. NAO ligada no 1.21.1 (sem hook sem mixin; ver javadoc).
    */
   public static HitResult getMouseOver(float partialTicks) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.getCameraEntity() != null && mc.level != null) {
         Player player = mc.player;
         double dist = SHHelper.getReachDistance(player, player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE));
         double d1 = dist;
         Vec3 eye = mc.getCameraEntity().getEyePosition(partialTicks);
         if (player.isSpectator()) {
            dist = SHHelper.getReachDistance(player, 6.0);
            d1 = SHHelper.getReachDistance(player, 6.0);
         } else {
            if (dist > SHHelper.getReachDistance(player, 3.0)) {
               d1 = SHHelper.getReachDistance(player, 3.0);
            }

            dist = d1;
         }

         Vec3 look = mc.getCameraEntity().getViewVector(partialTicks);
         HitResult objectMouseOver = mc.level.clip(new ClipContext(eye, eye.add(look.x * dist, look.y * dist, look.z * dist), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.getCameraEntity()));
         if (objectMouseOver.getType() != HitResult.Type.MISS) {
            d1 = objectMouseOver.getLocation().distanceTo(eye);
         }

         pointedEntity = null;
         Vec3 vec33 = null;
         float f1 = 1.0F;
         double d2 = d1;
         AABB search = mc.getCameraEntity().getBoundingBox().move(look.x * dist, look.y * dist, look.z * dist).inflate(f1, f1, f1);

         for (Entity entity : mc.level.getEntities(player, search)) {
            if (entity.canBeCollidedWith()) {
               float f2 = entity.getPickRadius();
               AABB aabb = entity.getBoundingBox().inflate(f2, f2, f2);
               Optional<Vec3> mop = aabb.clip(eye, eye.add(look.x * dist, look.y * dist, look.z * dist));
               if (aabb.contains(eye)) {
                  if (0.0 < d2 || d2 == 0.0) {
                     pointedEntity = entity;
                     vec33 = eye;
                     d2 = 0.0;
                  }
               } else if (mop.isPresent()) {
                  double d3 = eye.distanceTo(mop.get());
                  if (d3 < d2 || d2 == 0.0) {
                     if (entity != mc.getCameraEntity().getVehicle() || entity.canRiderInteract()) {
                        pointedEntity = entity;
                        vec33 = mop.get();
                        d2 = d3;
                     } else if (d2 == 0.0) {
                        pointedEntity = entity;
                        vec33 = mop.get();
                     }
                  }
               }
            }
         }

         if (pointedEntity != null && (d2 < d1 || objectMouseOver.getType() == HitResult.Type.MISS)) {
            objectMouseOver = new EntityHitResult(pointedEntity, vec33);
            // NOTA: no original, LivingEntity/ItemFrame tambem iam para
            // mc.pointedEntity (field_147125_j) — campo inexistente no 1.21.1
         }

         return objectMouseOver;
      }

      return null;
   }
}
