package com.fiskmods.heroes.common.hero.modifier;

import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;

/** Port fiel de ModifierIcon (1.7.10): icone de HUD do modificador (predicado + posicao — fiel). */
public class ModifierIcon {
   public final Predicate<Entity> predicate;
   public final int x;
   public final int y;

   public ModifierIcon(Predicate<Entity> predicate, int x, int y) {
      this.predicate = predicate;
      this.x = x;
      this.y = y;
   }
}
