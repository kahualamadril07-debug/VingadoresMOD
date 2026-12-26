// Port fiel do original 1.7.10 (Fase 6p) - texturas de livery (skins de arma/acessorio por heroi).
// NOTA (1.21.1): os render(...) estaticos ganham PoseStack/buffers/draw (o
// TexturePair.render(Runnable, enchanted) 1.7 virou buffers por RenderType) e
// o passe enchanted (SHRenderHooks.renderEnchanted) fica omitido - sem hook
// de glint no TexturePair.draw do port (mesma NOTA dos equipment renderers).
package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropLivery;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public interface LiveryRenderer {
   String KATANA = "KATANA";
   String SHIELD = "SHIELD";
   String TONFA = "TONFA";
   String BO_STAFF = "BO_STAFF";
   String COMPOUND_BOW = "COMPOUND_BOW";
   String GRAPPLING_GUN = "GRAPPLING_GUN";
   String RUPTURES_SCYTHE = "RUPTURES_SCYTHE";
   String CHRONOS_RIFLE = "CHRONOS_RIFLE";
   String RIPS_GUN = "RIPS_GUN";
   String COLD_GUN = "COLD_GUN";
   String HEAT_GUN = "HEAT_GUN";
   String ARROW = "ARROW";
   String QUIVER = "QUIVER";
   String DESERT_EAGLE = "DESERT_EAGLE";
   String BERETTA_93R = "BERETTA_93R";
   String CHOKUTO = "CHOKUTO";
   String AMMO_BAG = "AMMO_BAG";
   String SCIMITAR = "SCIMITAR";

   static RenderPropLivery get(HeroRenderer renderer, Entity entity, String type) {
      return renderer.getProp(RenderPropLivery.class, t -> type.equals(t.weaponType) && PropAccess.isActive(t, entity));
   }

   static void render(Entity entity, ItemStack stack, String type, PoseStack pose, MultiBufferSource buffers, int packedLight, int packedOverlay, BiConsumer<VertexConsumer, Integer> draw, TexturePair defTexture) {
      if (entity != null) {
         HeroIteration iter = HeroTracker.iter(entity);
         if (iter != null) {
            HeroRenderer renderer = HeroRenderer.get(iter, entity);
            RenderPropLivery livery = get(renderer, entity, type);
            if (livery != null) {
               TexturePair.from(renderer, entity, livery.texture).orElse(defTexture).render(pose, buffers, packedLight, packedOverlay, draw);
               return;
            }
         }
      }

      defTexture.render(pose, buffers, packedLight, packedOverlay, draw);
   }

   static void render(Entity entity, ItemStack stack, String type, PoseStack pose, MultiBufferSource buffers, int packedLight, int packedOverlay, BiConsumer<VertexConsumer, Integer> draw, ResourceLocation defTexture) {
      render(entity, stack, type, pose, buffers, packedLight, packedOverlay, draw, TexturePair.of(defTexture));
   }

   static TexturePair getLivery(Entity entity, HeroRenderer renderer, String type) {
      RenderPropLivery livery = get(renderer, entity, type);
      return livery != null ? TexturePair.from(renderer, entity, livery.texture) : TexturePair.NULL;
   }

   static TexturePair getLivery(Entity entity, HeroIteration iter, String type) {
      return getLivery(entity, HeroRenderer.get(iter, entity), type);
   }
}
