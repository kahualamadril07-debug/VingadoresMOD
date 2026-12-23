package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.world.level.entity.Entity;

@Accessor
public class JSTentacle extends JSEntityGeneric {
   public static final JSTentacle NULL = new JSTentacle.Null();
   private final EntityTentacle entity;

   private JSTentacle(EntityTentacle entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSTentacle wrap(Entity entity) {
      return entity instanceof EntityTentacle ? new JSTentacle((EntityTentacle)entity) : NULL;
   }

   @Override
   public String type() {
      return AccessorType.TENTACLE.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.TENTACLE.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return AccessorType.TENTACLE.matches(type) ? this : super.as(type);
   }

   @Accessor.Desc("Gets the entity to whom this tentacle belongs.")
   public JSEntity getCaster() {
      return JSEntityLiving.wrap(this.entity.getCaster());
   }

   public int getIndex() {
      return this.entity.getIndex();
   }

   public float getAnchorTimer() {
      return FiskMath.lerp(this.entity.prevAnchorTimer, this.entity.anchorTimer, FiskHeroes.proxy.getRenderTick());
   }

   public float getGrabTimer() {
      return FiskMath.lerp(this.entity.prevGrabTimer, this.entity.grabTimer, FiskHeroes.proxy.getRenderTick());
   }

   public float getStrikeTimer() {
      return FiskMath.lerp(this.entity.prevStrikeTimer, this.entity.strikeTimer, FiskHeroes.proxy.getRenderTick());
   }

   private static class Null extends JSTentacle {
      public Null() {
         super(null);
      }

      @Override
      public JSEntity getCaster() {
         return JSEntity.NULL;
      }

      @Override
      public int getIndex() {
         return 0;
      }

      @Override
      public float getAnchorTimer() {
         return 0.0F;
      }

      @Override
      public float getGrabTimer() {
         return 0.0F;
      }

      @Override
      public float getStrikeTimer() {
         return 0.0F;
      }
   }
}
