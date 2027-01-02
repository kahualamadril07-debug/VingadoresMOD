package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import net.minecraft.network.chat.Component;

/** Port fiel de TutorialElementAbility (fisktag 1.7.10): passo de scroll de habilidade. */
public class TutorialElementAbility extends TutorialElementKeybind {
   public TutorialElementAbility() {
      super(null, true, () -> Component.translatable("fisktag.tutorial.ability", createScrollTranslation()));
      this.child = TutorialElementTimed.wrap(new TutorialElementText(Component.translatable("fisktag.tutorial.ability.desc")), 100, 10);
   }

   @Override
   public boolean shouldTrigger(TutorialHandler handler) {
      HeroIteration iter = HeroTracker.iter(MC.player);
      return iter != null && iter.hero.getFuncBoolean(MC.player, "fisktagScroll", false);
   }
}
