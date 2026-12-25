package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.hero.Hero;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de HeroPack (1.7.10) — pacote de herois (nativo ou externo).
 * Estrutura fiel (getHeroes/reload/inject); carregamento real no lote heropacks da fase 3.
 */
public class HeroPack {
   private Map<ResourceLocation, Hero> heroes;

   public HeroPack() {
   }

   public Map<ResourceLocation, Hero> getHeroes() {
      return this.heroes;
   }

   public void reload(HeroPack parent, ReloadContainer reload) throws HeroPackException {
      // fiel: recarga dos herois do pack (fase 3 — lote heropacks)
   }
}
