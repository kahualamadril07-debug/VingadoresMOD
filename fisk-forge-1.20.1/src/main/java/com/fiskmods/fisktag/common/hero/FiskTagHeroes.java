package com.fiskmods.fisktag.common.hero;

import com.fiskmods.fisktag.FiskTagHeroPack;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroSupplier;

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
