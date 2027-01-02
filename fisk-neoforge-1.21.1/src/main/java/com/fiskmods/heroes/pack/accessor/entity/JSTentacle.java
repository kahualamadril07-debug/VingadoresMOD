package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLEnvironment;

/** Port fiel de JSTentacle (1.7.10): accessor JS do tentaculo.
 *  NOTA (1.21.1): timers interpolados so no cliente (original via proxy do cliente);
 *  no servidor retorna o valor corrente. */
@Accessor
public class JSTentacle extends JSEntityGeneric {
   public static final JSTentacle NULL = new JSTentacle.Null();
   private final EntityTentacle entity;

   private JSTentacle(EntityTentacle entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSTentacle wrap(Entity entity) {
      return entity instanceof EntityTentacle ? new JSTentacle((EntityTentacle) entity) : NULL;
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
      return FMLEnvironment.dist == Dist.CLIENT ? this.getAnchorTimerClient() : this.entity.anchorTimer;
   }

   @OnlyIn(Dist.CLIENT)
   private float getAnchorTimerClient() {
      return FiskMath.lerp(this.entity.prevAnchorTimer, this.entity.anchorTimer, ClientRenderHandler.renderTick);
   }

   public float getGrabTimer() {
      return FMLEnvironment.dist == Dist.CLIENT ? this.getGrabTimerClient() : this.entity.grabTimer;
   }

   @OnlyIn(Dist.CLIENT)
   private float getGrabTimerClient() {
      return FiskMath.lerp(this.entity.prevGrabTimer, this.entity.grabTimer, ClientRenderHandler.renderTick);
   }

   public float getStrikeTimer() {
      return FMLEnvironment.dist == Dist.CLIENT ? this.getStrikeTimerClient() : this.entity.strikeTimer;
   }

   @OnlyIn(Dist.CLIENT)
   private float getStrikeTimerClient() {
      return FiskMath.lerp(this.entity.prevStrikeTimer, this.entity.strikeTimer, ClientRenderHandler.renderTick);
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
