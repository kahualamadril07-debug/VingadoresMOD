// Port fiel do original 1.7.10 (Fase 6o) - aljava nas costas com flechas.
// NOTA (1.21.1): clausula EntityDisplayStandBaseClient omitida (entidade nao
// portada); field_78806_j/field_78807_k (showModel/isHidden) viram o visible
// unico do ModelPart; o truque textureOffsetY -256 nao tem equivalente
// (offsets baked); passe enchanted do TexturePair 1.7 (quiver.isEnchanted)
// segue ausente no port.
package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.item.ModelQuiver;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJson;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectArchery;
import com.fiskmods.heroes.client.render.arrow.ArrowRenderer;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.ModItems;
import java.util.Random;
import com.fiskmods.heroes.common.quiver.Quiver;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import org.joml.Quaternionf;

public enum QuiverRenderer implements EquipmentRenderer {
   INSTANCE;

   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/heroes/quiver/quiver.png");
   private static final ModelQuiver MODEL = new ModelQuiver(ModelQuiver.createBodyLayer().bakeRoot());

   QuiverRenderer() {
   }

   @Override
   public boolean test(Player player, HeroIteration iter) {
      ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
      return QuiverHelper.hasQuiver(player) && (stack.isEmpty() || stack.getItem() != ModItems.quiver);
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, ModelBipedMultiLayer model, float partialTicks) {
      return new float[3];
   }

   @Override
   public void render(Player player, HeroIteration iter, ModelBipedMultiLayer model, RenderEquipmentEvent event, float partialTicks, PoseStack pose, MultiBufferSource buffers) {
      Quiver quiver = com.fiskmods.heroes.common.data.var.Vars.EQUIPPED_QUIVER.get(player);
      TexturePair texture = TexturePair.NULL;
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, player);
         // NOTA: truque textureOffsetY -256 do original omitido (sem equivalente ModelPart)
         if (renderer instanceof HeroRendererJson) {
            HeroEffectArchery effect = renderer.getEffect(HeroEffectArchery.class, player);
            if (effect != null) {
               texture = TexturePair.from(renderer, player, effect.textureQuiver);
            }
         } else {
            texture = com.fiskmods.heroes.client.render.item.weapon.LiveryRenderer.getLivery(player, renderer, "QUIVER");
         }
      }

      // NOTA: glDisable(GL_RESCALE_NORMAL) sem equivalente no pipeline 1.21
      ModelBipedMultiLayer.sync(model.body, MODEL.body);
      ModelBipedMultiLayer.sync(model.rightArm, MODEL.rightArm);
      ModelBipedMultiLayer.sync(model.leftArm, MODEL.leftArm);
      MODEL.body.visible = true;
      texture.orElse(TexturePair.of(TEXTURE)).render(pose, buffers, packedLight(player), OverlayTexture.NO_OVERLAY, (consumer, light) -> MODEL.render(pose, consumer, light, OverlayTexture.NO_OVERLAY, -1));
      MODEL.body.translateAndRotate(pose);
      MODEL.quiver.translateAndRotate(pose);
      pose.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(180.0F)));
      // fiel: loop das flechas dos 5 slots (GL do original -> PoseStack)
      Random rand = new Random();

      for (int slot = 0; slot < 5; slot++) {
         Pair<ArrowType, Integer> p = quiver.get(slot);
         int amount = p.getValue();
         if (amount > 0) {
            ArrowType type = p.getKey();
            ArrowRenderer r = ArrowRenderer.get(type);
            pose.pushPose();
            pose.translate(0.0075F, 0.0F, -0.022F);

            for (int i = 0; i < amount; i++) {
               pose.pushPose();

               try {
                  rand.setSeed((i + 1) * 1000000000);
                  pose.translate((rand.nextFloat() - 0.5F) / 20.0F, rand.nextFloat() / 10.0F - 0.075F, (rand.nextFloat() - 0.5F) / 20.0F);
                  rand.setSeed(slot * 100000000);
                  pose.translate((rand.nextFloat() - 0.5F) / 10.0F, 0.0F, (rand.nextFloat() - 0.5F) / 10.0F);
                  float scale = 0.7F;
                  pose.scale(scale, scale, scale);
                  r.render(type.getDummyEntity(player), pose, buffers, packedLight(player), partialTicks, true);
               } catch (Exception e) {
                  e.printStackTrace();
               }

               pose.popPose();
            }

            pose.popPose();
         }
      }
   }

   private static int packedLight(Player player) {
      int sky = player.level().getBrightness(LightLayer.SKY, player.blockPosition());
      int block = player.level().getBrightness(LightLayer.BLOCK, player.blockPosition());
      return sky << 20 | block << 4;
   }
}
