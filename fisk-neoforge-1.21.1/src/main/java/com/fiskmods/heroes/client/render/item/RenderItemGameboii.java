package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.model.item.ModelGameboii;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.gameboii.GameboiiColor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import java.util.Locale;

/**
 * Port fiel de RenderItemGameboii (1.7.10): o console portatil com textura
 * por cor e animacao dos botoes em primeira pessoa.
 *
 * <p>NOTAS: (1) a cor por NBT (GameboiiColor.get) nao existe no port — usa-se
 * RED ate o lote gameboii. (2) O desenho dos bracos falsos em primeira
 * pessoa (RenderPlayer) e adiado (camada do jogador, lote hero). (3) Os
 * textos 3D dos botoes Z/X/C/V e a tela do jogo (GuiGameboii/IGame) sao
 * adiados para o lote gameboii.</p>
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
            VertexConsumer consumer = modelTexture(buffers, self.texture[GameboiiColor.RED.ordinal()]);
            boolean animate = SHClientConfig.gameboiiAnimations && kind == Ctx.FIRST_PERSON;
            self.model.render(pose, consumer, light, overlay, -1, animate);
            pose.popPose();
         }
      };
   }
}
