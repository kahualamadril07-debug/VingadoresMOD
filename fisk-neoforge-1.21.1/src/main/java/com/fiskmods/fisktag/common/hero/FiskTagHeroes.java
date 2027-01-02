package com.fiskmods.fisktag.common.hero;

import com.fiskmods.fisktag.FiskTagHeroPack;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroSupplier;

/**
 * Port fiel de FiskTagHeroes (fisktag 1.7.10): fornecedor nativo dos heróis do fisktag.
 * NOTA (1.21.1): a descoberta de `@HeroSupplier` por reflexão segue adiada no
 * `HeroRegistry` do port (lote heropacks) — os campos são populados quando ela aterrissar.
 */
@HeroSupplier(value = "fisktag", packClass = FiskTagHeroPack.class)
public class FiskTagHeroes {
   public static Hero assassin;
   public static Hero demolitionist;
   public static Hero infantry;
   public static Hero scout;
   public static Hero support;
   public static Hero tank;

   public FiskTagHeroes() {
   }
}
