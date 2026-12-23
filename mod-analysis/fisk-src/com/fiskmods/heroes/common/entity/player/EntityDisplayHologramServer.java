package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataHolderProxy;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;

public class EntityDisplayHologramServer extends FakePlayer implements IDataHolder, DataHolderProxy.Interface, IHeroTrackedEntity, DisplayEntity {
   public final DataContainer data = new DataHolderProxy(DataSyncer.NONE, this);
   private HeroIteration wornSuit;

   public EntityDisplayHologramServer(TileEntity tile, GameProfile profile) {
      super((WorldServer)tile.func_145831_w(), profile);
   }

   @Override
   public DataContainer getData() {
      return this.data;
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   @Override
   public DisplayEntity.Type getDisplayType() {
      return DisplayEntity.Type.HOLOGRAM;
   }

   public void func_70071_h_() {
      this.wornSuit = HeroTracker.getHeroIter(SHHelper.getEquipment(this), null);
   }

   @Override
   public <T> void set(DataVar<T> data, T value) {
   }

   @Override
   public <T> T get(DataVar<T> data) {
      return data.getDefault();
   }
}
