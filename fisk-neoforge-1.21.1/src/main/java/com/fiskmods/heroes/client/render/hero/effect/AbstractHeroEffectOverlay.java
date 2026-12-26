// Port fiel do original 1.7.10 (Fase 6h) - efeito overlay que re-renderiza o corpo no passe 4 (+ efeitos incluidos).
// NOTA (1.21.1): pose/consumer explicitos (GL implicito do 1.7); o passe 4 e
// o OVERLAY do HeroRenderer.Pass.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public abstract class AbstractHeroEffectOverlay extends HeroEffectJson {
   protected Predicate<HeroEffectJson> include = t -> false;

   public AbstractHeroEffectOverlay() {
   }

   @Override
   public void postRenderBody(
      ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float f5,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.render(model, entity, model.getArmorStack(entity), pass, () -> {
         if (this.json != null && this.json.effects != null) {
            this.renderBody(model, entity, 4, f, f1, f2, f3, f4, f5, pose, consumer, packedLight, packedOverlay, color);
            this.getEligibleEffects(model, entity)
               .forEach(t -> t.postRenderBody(model, entity, 4, f, f1, f2, f3, f4, f5, pose, consumer, packedLight, packedOverlay, color));
         }
      });
   }

   @Override
   public void postRenderArm(
      ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.render(model, player, stack, pass, () -> {
         if (this.json != null && this.json.effects != null) {
            this.renderArm(model, player, stack, iter, pass, 0.0625F, pose, consumer, packedLight, packedOverlay, color);
            this.getEligibleEffects(model, player).forEach(t -> t.postRenderArm(model, player, stack, iter, 4, pose, consumer, packedLight, packedOverlay, color));
         }
      });
   }

   protected void renderBody(
      ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float f5,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      model.renderBody(entity, pass, f5, pose, consumer, packedLight, packedOverlay, color);
   }

   protected void renderArm(
      ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      model.renderArm(player, pass, scale, pose, consumer, packedLight, packedOverlay, color);
   }

   protected abstract void render(ModelBipedMultiLayer var1, Entity var2, ItemStack var3, int var4, Runnable var5);

   protected List<HeroEffectJson> getEligibleEffects(ModelBipedMultiLayer model, Entity entity) {
      return this.json
         .effects
         .values()
         .stream()
         .filter(
            this.include
               .and(t -> t.provideContext(this.renderer).shouldRenderPass(model, entity, 4) && t.applicable.contains(SlotType.values()[model.armorSlot]))
         )
         .collect(Collectors.toList());
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("includeEffects") && in.peek() == JsonToken.BEGIN_ARRAY) {
         in.beginArray();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.STRING) {
               String s = in.nextString();
               this.include = this.include.or(t -> t.id.equals(s));
            } else {
               in.skipValue();
            }
         }

         in.endArray();
      } else {
         in.skipValue();
      }
   }
}
