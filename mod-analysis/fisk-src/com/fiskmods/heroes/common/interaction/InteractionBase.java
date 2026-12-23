package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.google.common.collect.ImmutableList;
import cpw.mods.fml.relauncher.Side;
import java.util.function.BiPredicate;
import net.minecraft.entity.player.EntityPlayer;

public abstract class InteractionBase extends Interaction {
   protected final ImmutableList<InteractionType> reqTypes;
   protected BiPredicate<EntityPlayer, Hero> predicate = (e, h) -> h != null;

   public InteractionBase(InteractionType... types) {
      this.reqTypes = ImmutableList.builder().add(types).build();
   }

   public InteractionBase() {
      this(InteractionType.RIGHT_CLICK_AIR);
   }

   public void setPredicate(BiPredicate<EntityPlayer, Hero> pred) {
      this.predicate = pred;
   }

   public void requireModifier(Modifier modifier) {
      this.predicate = this.predicate.and((e, h) -> h != null && h.hasEnabledModifier(e, modifier));
   }

   @Override
   public boolean listen(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (!this.reqTypes.contains(info.type)) {
         return false;
      } else {
         Hero hero = HeroTracker.get(sender);
         if (!this.predicate.test(sender, hero)) {
            return false;
         } else {
            return side.isClient() && sender == clientPlayer && !this.clientRequirements(sender, hero, info)
               ? false
               : this.serverRequirements(sender, hero, info);
         }
      }
   }

   public abstract boolean serverRequirements(EntityPlayer var1, Hero var2, InteractionInfo var3);

   public abstract boolean clientRequirements(EntityPlayer var1, Hero var2, InteractionInfo var3);
}
