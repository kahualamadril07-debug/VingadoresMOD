// Port fiel de DisplayEntity (1.7.10) — interface das entidades de exibição (stands/hologramas/previews).
package com.fiskmods.heroes.common.entity.player;

import java.util.Optional;
import net.minecraft.world.entity.Entity;

public interface DisplayEntity {
   DisplayEntity.Type getDisplayType();

   static Optional<DisplayEntity.Type> get(Entity entity) {
      return entity instanceof DisplayEntity ? Optional.of(((DisplayEntity)entity).getDisplayType()) : Optional.empty();
   }

   static boolean isInanimate(Entity entity) {
      return entity instanceof DisplayEntity;
   }

   public static boolean isStatic(Entity entity) {
      return get(entity).map(DisplayEntity.Type::isStatic).orElse(false);
   }

   enum Type {
      BOOK_PREVIEW(false),
      DATABASE_PREVIEW(true),
      DISPLAY_STAND(true),
      FABRICATOR_PREVIEW(true),
      FABRICATOR_RESULT(true),
      HOLOGRAM(false),
      ITERATOR_PREVIEW(true),
      MINI_SUIT_ITEM(true);

      private boolean isStatic;

      Type(boolean isStatic) {
         this.isStatic = isStatic;
      }

      public boolean isStatic() {
         return this.isStatic;
      }
   }
}
