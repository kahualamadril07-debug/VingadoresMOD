package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.common.entity.effect.EntityShadowDome;
import com.fiskmods.heroes.mapper.Accessor;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/** Port fiel de JSShadowDome (1.7.10): accessor JS da shadow dome. */
@Accessor
public class JSShadowDome extends JSEntityGeneric {
   public static final JSShadowDome NULL = new JSShadowDome.Null();
   private final EntityShadowDome entity;

   private JSShadowDome(EntityShadowDome entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSShadowDome wrap(Entity entity) {
      return entity instanceof EntityShadowDome ? new JSShadowDome((EntityShadowDome) entity) : NULL;
   }

   @Override
   public String type() {
      return AccessorType.SHADOWDOME.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.SHADOWDOME.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return AccessorType.SHADOWDOME.matches(type) ? this : super.as(type);
   }

   @Accessor.Desc("Gets the entity who created this shadow dome.")
   public JSEntity getCaster() {
      return JSEntityLiving.wrap(this.entity.getCaster());
   }

   @Accessor.Desc("Gets the radius of this shadow dome, in blocks.")
   public float getRadius() {
      return this.entity.getRadius();
   }

   @Accessor.Desc("Gets the maximum amount of time that this shadow dome can last starting from the moment it's created, in ticks.")
   public int getMaxDuration() {
      return this.entity.getDuration();
   }

   @Accessor.Desc("Checks if this shadow dome is currently dissolving.")
   public boolean isDissolving() {
      return this.entity.isDissolving();
   }

   @Accessor.Desc(
      "Gets a list of all the entities currently within this shadow dome, if any. NOTE: This is a computationally expensive lookup, so use it sparingly. Calling it every tick or every frame is NOT a good idea."
   )
   public List<JSEntity> getContainedEntities() {
      float r = this.entity.getRadius();
      AABB aabb = this.entity.getBoundingBox().inflate(r - 0.5F);
      List<Entity> list = this.entity.level().getEntities(this.entity, aabb);
      return !list.isEmpty()
         ? list.stream().filter(t -> t.distanceToSqr(this.entity) < r * r).map(JSEntity::wrap).collect(Collectors.toList())
         : Collections.emptyList();
   }

   private static class Null extends JSShadowDome {
      public Null() {
         super(null);
      }

      @Override
      public JSEntity getCaster() {
         return JSEntity.NULL;
      }

      @Override
      public float getRadius() {
         return 0.0F;
      }

      @Override
      public int getMaxDuration() {
         return 0;
      }

      @Override
      public boolean isDissolving() {
         return false;
      }

      @Override
      public List<JSEntity> getContainedEntities() {
         return Collections.emptyList();
      }
   }
}
