package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.JSAnimal;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.animal.EntitySheep;

@Accessor
public class JSSheep extends JSAnimal {
   public static final JSSheep NULL = new JSSheep.Null();
   private final EntitySheep entity;

   protected JSSheep(EntitySheep entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSSheep wrap(Entity entity) {
      return entity instanceof EntitySheep ? new JSSheep((EntitySheep)entity) : NULL;
   }

   @Override
   public String type() {
      return AccessorType.SHEEP.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.SHEEP.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return AccessorType.SHEEP.matches(type) ? this : super.as(type);
   }

   @Accessor.Desc("Checks if this sheep has been sheared.")
   public boolean isSheared() {
      return this.entity.getSheared();
   }

   @Accessor.Desc(
      "Gets the wool color of this sheep as an integer metadata value. Consistent with the metadatas of dyes, wool blocks, stained glass/clay, and other dyed items."
   )
   public int getWoolColor() {
      return this.entity.getFleeceColor();
   }

   private static class Null extends JSSheep {
      public Null() {
         super(null);
      }

      @Override
      public boolean isSheared() {
         return false;
      }

      @Override
      public int getWoolColor() {
         return 0;
      }
   }
}
