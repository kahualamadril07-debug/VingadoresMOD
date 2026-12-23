package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.util.FakePlayer;

public class EntityDisplayStandServer extends FakePlayer implements IHeroTrackedEntity, DisplayEntity {
   private HeroIteration wornSuit;

   public EntityDisplayStandServer(BlockEntity tile, GameProfile profile) {
      super((ServerLevel)tile.getWorld(), profile);
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   public void onUpdate() {
      this.wornSuit = HeroTracker.getHeroIter(SHHelper.getEquipment(this), null);
   }

   @Override
   public DisplayEntity.Type getDisplayType() {
      return DisplayEntity.Type.DISPLAY_STAND;
   }
}
