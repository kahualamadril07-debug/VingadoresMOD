package com.fiskmods.gameboii.games.batfish.level();

import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.level.Level;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BatfishLevel extends Level {
   public final List<BatfishSection> sections = new ArrayList<>();

   public BatfishLevel(Random random) {
      super(random);
   }

   public BatfishLevel(long seed) {
      super(seed);
   }

   public BatfishLevel() {
   }

   public BatfishLevel reset() {
      super.reset();
      this.sections.forEach(t -> t.removeFrom(this));
      new BatfishSection(this.random, 0, true).addTo(this);
      new BatfishSection(this.random, -1, false).addTo(this);
      this.addObject(Batfish.INSTANCE.player);
      return this;
   }

   @Override
   public void onUpdate() {
      for (BatfishSection section : new ArrayList<>(this.sections)) {
         section.onUpdate();
      }

      this.sections.removeIf(BatfishSection::isEmpty);
      super.onUpdate();
   }
}
