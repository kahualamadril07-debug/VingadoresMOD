package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;

public class EntityDisplayStandServer extends FakePlayer implements IHeroTrackedEntity, DisplayEntity {
   private HeroIteration wornSuit;

   public EntityDisplayStandServer(TileEntity tile, GameProfile profile) {
      super((WorldServer)tile.func_145831_w(), profile);
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   public void func_70071_h_() {
      this.wornSuit = HeroTracker.getHeroIter(SHHelper.getEquipment(this), null);
   }

   @Override
   public DisplayEntity.Type getDisplayType() {
      return DisplayEntity.Type.DISPLAY_STAND;
   }
}
