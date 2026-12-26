// Port fiel de EntityDisplayStandBaseClient (1.7.10) — fake player cliente dos stands (máscara/redstone).
// NOTA (1.21.1): EntityOtherPlayerMP -> RemotePlayer; setDead -> discard; dimensões 0.6x1.8 sao
// o default de Player (campos field_70130_N/O sem setter moderno).
package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataHolderProxy;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import com.fiskmods.heroes.util.SHHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public abstract class EntityDisplayStandBaseClient<T extends TileEntityDisplayStandBase> extends RemotePlayer implements IDataHolder, DataHolderProxy.Interface, IHeroTrackedEntity, DisplayEntity {
   public final DataContainer data = new DataHolderProxy(DataSyncer.NONE, this);
   public final T displayStand;
   private int maskOpenTimer;
   private float maskOpenAnim;
   private float prevMaskOpenAnim;
   private HeroIteration wornSuit;

   public EntityDisplayStandBaseClient(T tile, GameProfile profile) {
      super((ClientLevel)tile.getLevel(), profile);
      this.displayStand = tile;
      this.fallDistance = 0.0F;
      this.getAbilities().mayfly = true;
      this.yBodyRot = 0.0F;
      this.setPos(tile.getBlockPos().getX() + 0.5F, tile.getBlockPos().getY(), tile.getBlockPos().getZ() + 0.5F);
      this.setYRot(0.0F);
      this.setXRot(0.0F);
      this.discard();
   }

   @Override
   public DataContainer getData() {
      return this.data;
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   // fiel: onUpdate original (func_70071_h_) — tick manual da tile
   @Override
   public void tick() {
      this.prevMaskOpenAnim = this.maskOpenAnim;
      this.wornSuit = HeroTracker.getHeroIter(SHHelper.getEquipment(this), null);
      int max = this.wornSuit != null ? this.wornSuit.maskToggleTicks : 5;
      if (this.displayStand.isRedstonePowered()) {
         if (this.maskOpenTimer < max) {
            this.maskOpenTimer++;
         }

         if (this.maskOpenAnim < 1.0F) {
            this.maskOpenAnim += 1.0F / max;
         }
      } else {
         if (this.maskOpenTimer > 0) {
            this.maskOpenTimer--;
         }

         if (this.maskOpenAnim > 0.0F) {
            this.maskOpenAnim -= 1.0F / max;
         }
      }

      this.maskOpenAnim = Mth.clamp(this.maskOpenAnim, 0.0F, 1.0F);
   }

   // fiel: func_98034_c (isInvisibleToPlayer) — sempre visível ao jogador
   @Override
   public boolean isInvisibleTo(Player player) {
      return true;
   }

   // fiel: func_82150_aj (isInvisible)
   @Override
   public boolean isInvisible() {
      return true;
   }

   @Override
   public <U> void set(DataVar<U> data, U value) {
   }

   @SuppressWarnings("unchecked")
   @Override
   public <U> U get(DataVar<U> data) {
      if (data == Vars.MASK_OPEN) {
         return (U)(Object)this.displayStand.isRedstonePowered();
      } else if (data == Vars.MASK_OPEN_TIMER) {
         return (U)(Object)(byte)this.maskOpenTimer;
      } else if (data == Vars.MASK_OPEN_TIMER2) {
         return (U)(Object)this.maskOpenAnim;
      } else {
         return (U)(data == Vars.MASK_OPEN_TIMER2.getPrevData() ? (Object)this.prevMaskOpenAnim : data.getDefault());
      }
   }
}
