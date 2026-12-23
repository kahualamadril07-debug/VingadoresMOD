package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import net.minecraft.util.ChatComponentTranslation;

public class TutorialElementAbility extends TutorialElementKeybind {
   public TutorialElementAbility() {
      super(null, true, () -> new ChatComponentTranslation("fisktag.tutorial.ability", new Object[]{createScrollTranslation()}));
      this.child = TutorialElementTimed.wrap(new TutorialElementText(new ChatComponentTranslation("fisktag.tutorial.ability.desc", new Object[0])), 100, 10);
   }

   @Override
   public boolean shouldTrigger(TutorialHandler handler) {
      HeroIteration iter = HeroTracker.iter(MC.field_71439_g);
      return iter != null && iter.hero.getFuncBoolean(MC.field_71439_g, "fisktagScroll", false);
   }
}
