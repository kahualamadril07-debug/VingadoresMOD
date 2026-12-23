package com.fiskmods.heroes.common.predicate;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public interface DataPredicate extends BiPredicate<EntityLivingBase, HeroIteration> {
   default DataPredicate and(Predicate<? super EntityLivingBase> p) {
      return this.and((e, h) -> p.test(e));
   }

   default DataPredicate andH(Predicate<? super HeroIteration> p) {
      return this.and((e, h) -> p.test(h));
   }

   default DataPredicate or(Predicate<? super EntityLivingBase> p) {
      return this.or((e, h) -> p.test(e));
   }

   default DataPredicate orH(Predicate<? super HeroIteration> p) {
      return this.or((e, h) -> p.test(h));
   }

   default DataPredicate and(BiPredicate<? super EntityLivingBase, ? super HeroIteration> other) {
      return (e, h) -> this.test(e, h) && other.test(e, h);
   }

   default DataPredicate or(BiPredicate<? super EntityLivingBase, ? super HeroIteration> other) {
      return (e, h) -> this.test(e, h) || other.test(e, h);
   }

   default boolean test(Entity entity, HeroIteration iter) {
      return entity instanceof EntityLivingBase && this.test((EntityLivingBase)entity, iter);
   }

   default boolean test(Entity entity) {
      return this.test(entity, HeroTracker.iter(entity));
   }

   default boolean test(EntityLivingBase entity) {
      return this.test(entity, HeroTracker.iter(entity));
   }
}
