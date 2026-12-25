package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de PowerContainer (1.7.10): container de poderes do heroi (add/bake fiel preservado). */
public class PowerContainer implements Iterable<Power> {
   private Set<String> bakery = new HashSet<>();
   private ImmutableSet<Power> powers = ImmutableSet.of();
   private ImmutableSet<Modifier> modifiers = ImmutableSet.of();

   public PowerContainer() {
   }

   public void add(String key) {
      if (this.bakery == null) {
         throw new IllegalStateException("Cannot add elements to an already baked PowerContainer!");
      }

      this.bakery.add(key);
   }

   public void bake() {
      if (this.bakery == null) {
         throw new IllegalStateException("Cannot bake an already baked PowerContainer!");
      }

      Builder<Power> powerBuilder = ImmutableSet.builder();
      Builder<Modifier> modifierBuilder = ImmutableSet.builder();
      this.bakery.forEach(key -> {
         Power power = PowerRegistry.get(key);
         if (power == null) {
            HeroPackEngine.warnWithPath("Unknown Power '{}'", key);
         } else {
            powerBuilder.add(power);
         }
      });
      this.powers = powerBuilder.build();
      this.powers.forEach(t -> t.forEach(u -> modifierBuilder.add(u.modifier)));
      this.modifiers = modifierBuilder.build();
      this.bakery = null;
   }

   public void updateModifiers(LivingEntity entity, Hero hero, TickPhase phase) {
      this.forEach(p -> p.updateModifiers(entity, hero, phase));
   }

   public ImmutableSet<Power> getPowers() {
      return this.powers;
   }

   public ImmutableSet<Modifier> getModifiers() {
      return this.modifiers;
   }

   public Stream<Power> stream() {
      return this.powers.stream();
   }

   @Override
   public Iterator<Power> iterator() {
      return this.powers.iterator();
   }
}
