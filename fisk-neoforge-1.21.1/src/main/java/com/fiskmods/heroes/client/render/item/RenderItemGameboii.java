package com.fiskmods.heroes.client.render.item;

import com.fiskmods.gameboii.IGame;
import com.fiskmods.heroes.client.gui.GuiGameboii;
import com.fiskmods.heroes.client.model.item.ModelGameboii;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.gameboii.GameboiiButtons;
import com.fiskmods.heroes.common.gameboii.GameboiiColor;
import com.fiskmods.heroes.common.gameboii.MCDisplayScreen;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderItemGameboii (1.7.10): o console portatil com textura
 * por cor, letras 3D dos botoes Z/X/C/V e a tela do jogo em uso.
 *
 * <p>NOTAS: (1) a cor vai na tag do stack (GameboiiColor) — sem metadata no
 * 1.21.1. (2) Os bracos falsos do jogador em primeira pessoa (RenderPlayer
 * do original) seguem adiados (camada do jogador, lote hero). (3) A tela do
 * jogo e desenhada no quad do MCDisplayScreen sob a pose do item (quad
 * POSITION_TEX dispensa o setLighting fullbright do original).
 */
public enum RenderItemGameboii {
   INSTANCE;

   private final ResourceLocation[] texture;
   private final ModelGameboii model = new ModelGameboii(ModelGameboii.createBodyLayer().bakeRoot());

   RenderItemGameboii() {
      this.texture = new ResourceLocation[GameboiiColor.values().length];
      for (int i = 0; i < this.texture.length; i++) {
         this.texture[i] = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/gameboii/gameboii_" + GameboiiColor.values()[i].name().toLowerCase(Locale.ROOT) + ".png");
      }
   }

   private static void drawLetter(Font font, PoseStack pose, MultiBufferSource buffers, String text, float x, float y, float z, int light) {
      pose.pushPose();
      pose.translate(0.0F, 0.0F, z);
      font.drawInBatch(text, x, y, -1, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
      pose.popPose();
   }

   public BuiltinItemRenderer renderer() {
      RenderItemGameboii self = this;
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            float scale = 0.0625F;
            Ctx kind = kind(context);
            pose.pushPose();
            if (kind == Ctx.FIRST_PERSON) {
               compensateHalf(pose);
               rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
               pose.translate(0.0F, -0.175F, 0.15F);
               scale *= 0.625F;
            } else if (kind == Ctx.GUI) {
               guiSetup(pose);
               scale *= -9.0F;
               pose.translate(8.0F, 7.5F, 0.0F);
            } else if (kind == Ctx.THIRD_PERSON) {
               compensateHalf(pose);
               rotateDeg(pose, 45.0F, 0.0F, 1.0F, 0.0F);
               pose.translate(-0.2F, 0.0F, 1.1F);
               rotateDeg(pose, -70.0F, 1.0F, 0.0F, 0.0F);
               rotateDeg(pose, 100.0F, 0.0F, 1.0F, 0.0F);
            } else {
               compensateHalf(pose);
               scale *= 0.5F;
               rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
               pose.translate(0.0F, 0.05F, -0.05F);
            }
            pose.scale(-scale, -scale, scale);
            VertexConsumer consumer = modelTexture(buffers, self.texture[GameboiiColor.get(stack).ordinal()]);
            boolean animate = SHClientConfig.gameboiiAnimations && kind == Ctx.FIRST_PERSON;
            self.model.render(pose, consumer, light, overlay, -1, animate);

            if (kind != Ctx.GUI) {
               pose.pushPose();
               pose.translate(8.75F, 0.65F, -0.86F);
               pose.scale(-0.1F, -0.1F, -0.1F);
               pose.mulPose(new Quaternionf().rotateZ((float) Math.PI));
               Font font = Minecraft.getInstance().font;
               if (animate) {
                  float max = 0.2F / 0.1F;
                  drawLetter(font, pose, buffers, "Z", 0.0F, 0.0F, -max * GameboiiButtons.z(), light);
                  drawLetter(font, pose, buffers, "X", 15.0F, 15.0F, -max * GameboiiButtons.x(), light);
                  drawLetter(font, pose, buffers, "C", 15.0F, -15.0F, -max * GameboiiButtons.c(), light);
                  drawLetter(font, pose, buffers, "V", 30.0F, 0.0F, -max * GameboiiButtons.v(), light);
               } else {
                  drawLetter(font, pose, buffers, "Z", 0.0F, 0.0F, 0.0F, light);
                  drawLetter(font, pose, buffers, "X", 15.0F, 15.0F, 0.0F, light);
                  drawLetter(font, pose, buffers, "C", 15.0F, -15.0F, 0.0F, light);
                  drawLetter(font, pose, buffers, "V", 30.0F, 0.0F, 0.0F, light);
               }
               pose.popPose();
            }

            Minecraft mc = Minecraft.getInstance();
            if (mc.screen instanceof GuiGameboii gui) {
               IGame game = gui.game;
               self.model.screen.render(pose, consumer, light, overlay, -1);
               pose.pushPose();
               pose.scale(16.0F, 16.0F, 16.0F);
               MCDisplayScreen.activePose = pose;
               game.draw(ClientRenderHandler.renderTick);
               MCDisplayScreen.activePose = null;
               pose.popPose();
            }

            pose.popPose();
         }
      };
   }
}
