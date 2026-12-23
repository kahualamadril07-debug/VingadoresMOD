package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropLivery;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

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

   static void render(Entity entity, ItemStack stack, String type, Runnable render, TexturePair defTexture) {
      if (entity != null) {
         HeroIteration iter = HeroTracker.iter(entity);
         if (iter != null) {
            HeroRenderer renderer = HeroRenderer.get(iter, entity);
            RenderPropLivery livery = get(renderer, entity, type);
            if (livery != null) {
               TexturePair.from(renderer, entity, livery.texture).orElse(defTexture).render(render, stack != null && stack.hasEffect(0));
               return;
            }
         }
      }

      defTexture.render(render, stack != null && stack.hasEffect(0));
   }

   static void render(Entity entity, ItemStack stack, String type, Runnable render, ResourceLocation defTexture) {
      render(entity, stack, type, render, TexturePair.of(defTexture));
   }

   static TexturePair getLivery(Entity entity, HeroRenderer renderer, String type) {
      RenderPropLivery livery = get(renderer, entity, type);
      return livery != null ? TexturePair.from(renderer, entity, livery.texture) : TexturePair.NULL;
   }

   static TexturePair getLivery(Entity entity, HeroIteration iter, String type) {
      return getLivery(entity, HeroRenderer.get(iter, entity), type);
   }
}
