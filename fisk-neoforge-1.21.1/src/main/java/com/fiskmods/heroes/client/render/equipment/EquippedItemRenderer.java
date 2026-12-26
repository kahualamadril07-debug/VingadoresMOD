// Port fiel do original 1.7.10 (Fase 6o) - itens equipados renderizados sobre o modelo.
// NOTA (1.21.1): matriz GL vira PoseStack (getPart(...).translateAndRotate =
// o func_78794_c(0.0625) original, conversao de pixels interna ao ModelPart);
// EQUIPPED_SUIT sem equivalente builtin (ver RenderItemTachyonDevice) usa-se
// ItemDisplayContext.NONE; multipass/tint de item 1.7 sem equivalente - passe unico.
package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEquippedItem;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.VecMath.Point3f;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import org.joml.Quaternionf;

public enum EquippedItemRenderer implements EquipmentRenderer {
   INSTANCE;

   EquippedItemRenderer() {
   }

   @Override
   public boolean test(Player player, HeroIteration iter) {
      return iter != null && SHHelper.getEquippedWeapons(player, iter.hero) != null;
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, ModelBipedMultiLayer model, float partialTicks) {
      return new float[3];
   }

   @Override
   public void render(Player player, HeroIteration iter, ModelBipedMultiLayer model, RenderEquipmentEvent event, float partialTicks, PoseStack pose, MultiBufferSource buffers) {
      ItemStack[] weapons = SHHelper.getEquippedWeapons(player, iter.hero);
      if (weapons != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, player);

         for (int i = 0; i < weapons.length; i++) {
            if (weapons[i] != null) {
               int index = i;

               for (RenderPropEquippedItem prop : renderer.getProps(RenderPropEquippedItem.class, t -> PropAccess.isActive(t, player) && t.slotIndex == index)) {
                  for (RenderPropEquippedItem.EquippedItem e : PropAccess.getItems(prop)) {
                     float s = e.getScale();
                     float x = e.offset.x;
                     float y = e.offset.y;
                     float z = e.offset.z;

                     for (Entry<EquipmentRenderer, Point3f> e1 : PropAccess.getOffsets(prop).entrySet()) {
                        if (e1.getKey() == this || e1.getKey().test(player, iter)) {
                           x += e1.getValue().x;
                           y += e1.getValue().y;
                           z += e1.getValue().z;
                        }
                     }

                     pose.pushPose();
                     e.getAnchor().getPart(model).translateAndRotate(pose);
                     pose.translate(x * 0.0625F, y * 0.0625F, z * 0.0625F);
                     pose.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(e.rotation.z)));
                     pose.mulPose(new Quaternionf().rotateY((float)Math.toRadians(e.rotation.y)));
                     pose.mulPose(new Quaternionf().rotateX((float)Math.toRadians(e.rotation.x)));
                     if (s != 1.0F) {
                        pose.scale(s, s, s);
                     }

                     renderItem(player, weapons[i], pose, buffers);
                     pose.popPose();
                  }
               }
            }
         }
      }
   }

   public static void renderItem(LivingEntity entity, ItemStack stack, PoseStack pose, MultiBufferSource buffers) {
      float scale = 0.6666667F;
      pose.translate(0.9375F, 0.0625F, 0.0F);
      pose.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(-335.0F)));
      pose.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-50.0F)));
      pose.scale(scale, scale, scale);
      pose.translate(0.0F, 0.3F, 0.0F);
      Minecraft mc = Minecraft.getInstance();
      mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.NONE, packedLight(entity), OverlayTexture.NO_OVERLAY, pose, buffers, mc.level, 0);
   }

   private static int packedLight(LivingEntity entity) {
      int sky = entity.level().getBrightness(LightLayer.SKY, entity.blockPosition());
      int block = entity.level().getBrightness(LightLayer.BLOCK, entity.blockPosition());
      return sky << 20 | block << 4;
   }
}
