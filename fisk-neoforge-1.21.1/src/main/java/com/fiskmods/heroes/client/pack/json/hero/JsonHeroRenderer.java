package com.fiskmods.heroes.client.pack.json.hero;

import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/** NOTA (Fase 6d): JsonHeroRenderer completo (parser do renderer.json dos
 * packs, 356l) entra no lote json/hero-renderer — stub apenas com os
 * membros declarados usados neste lote (variables do Conditionals,
 * getResource do Provider); resolucao real fica null ate la. */
public class JsonHeroRenderer implements ResourceMap.Provider {
   public Map<String, JsonHeroVar> variables;

   public JsonHeroRenderer() {
   }

   @Override
   public ResourceLocation getResource(Entity entity, ItemStack stack, String key) {
      // NOTA: resolucao via ResourceMap do renderer — lote json/hero-renderer
      return null;
   }
}
