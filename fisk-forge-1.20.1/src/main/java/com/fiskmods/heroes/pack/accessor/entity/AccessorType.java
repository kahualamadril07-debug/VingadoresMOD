package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.common.entity.EntityCactus;
import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.fiskmods.heroes.common.entity.effect.EntityShadowDome;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.pack.accessor.JSAnimal;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.IEntityOwnable;
import net.minecraft.world.level.entity.monster.EntitySkeleton;
import net.minecraft.world.level.entity.monster.EntitySlime;
import net.minecraft.world.level.entity.animal.EntityAnimal;
import net.minecraft.world.level.entity.animal.EntitySheep;
import net.minecraft.world.level.entity.animal.EntityTameable;
import net.minecraft.world.level.entity.player.Player;

public enum AccessorType {
   ENTITY(t -> true, JSEntity.class, JSEntity::wrap),
   LIVING(LivingEntity.class::isInstance, JSEntity.class, JSEntity::wrap),
   PLAYER(Player.class::isInstance, JSPlayer.class, JSPlayer::wrapPlayer),
   TENTACLE(EntityTentacle.class::isInstance, JSTentacle.class, JSTentacle::wrap),
   ANIMAL(Animal.class::isInstance, JSAnimal.class, JSAnimal::wrap),
   OWNABLE(IEntityOwnable.class::isInstance, JSOwnable.class, JSOwnable::wrap),
   TAMEABLE(TamableAnimal.class::isInstance, JSTameable.class, JSTameable::wrap),
   SHEEP(EntitySheep.class::isInstance, JSSheep.class, JSSheep::wrap),
   SKELETON(AbstractSkeleton.class::isInstance, JSSkeleton.class, JSSkeleton::wrap),
   SLIME(EntitySlime.class::isInstance, JSSlime.class, JSSlime::wrap),
   CACTUS(EntityCactus.class::isInstance, JSCactus.class, JSCactus::wrap),
   SHADOWDOME(EntityShadowDome.class::isInstance, JSShadowDome.class, JSShadowDome::wrap),
   DISPLAY(DisplayEntity.class::isInstance, JSDisplayEntity.class, JSDisplayEntity::wrap);

   private final Predicate<Object> pred;
   private final Function<Entity, JSEntity> func;
   public final Class type;

   AccessorType(Predicate<Object> p, Class c, Function<Entity, JSEntity> f) {
      this.pred = p;
      this.func = f;
      this.type = c;
   }

   public boolean is(Object obj) {
      return this.pred.test(obj);
   }

   public JSEntity as(Entity entity) {
      return this.func.apply(entity);
   }

   public boolean matches(String type) {
      return this.name().equals(type);
   }

   public static AccessorType get(String type) {
      try {
         return valueOf(type);
      } catch (IllegalArgumentException e) {
         throw new IllegalArgumentException(String.format("Unknown accessor type: '%s'", type));
      }
   }

   public static Entity getEntity(JSEntity entity) {
      return (Entity)(entity instanceof JSEntityLiving
         ? ((JSEntityLiving)entity).entity
         : (entity instanceof JSEntityGeneric ? ((JSEntityGeneric)entity).entity : null));
   }
}
