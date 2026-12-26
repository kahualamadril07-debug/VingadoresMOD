// Port fiel de EntityDisplayStandServer (1.7.10) — fake player do stand no servidor.
// NOTA (1.21.1): FakePlayer do NeoForge (common/util) substitui o Forge 1.7.
package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.util.FakePlayer;

public class EntityDisplayStandServer extends FakePlayer implements IHeroTrackedEntity, DisplayEntity {
   private HeroIteration wornSuit;

   public EntityDisplayStandServer(ServerLevel level, GameProfile profile) {
      super(level, profile);
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   // fiel: onUpdate original (func_70071_h_) — atualizado pela tile a cada tick
   @Override
   public void tick() {
      this.wornSuit = HeroTracker.getHeroIter(SHHelper.getEquipment(this), null);
   }

   @Override
   public DisplayEntity.Type getDisplayType() {
      return DisplayEntity.Type.DISPLAY_STAND;
   }
}
