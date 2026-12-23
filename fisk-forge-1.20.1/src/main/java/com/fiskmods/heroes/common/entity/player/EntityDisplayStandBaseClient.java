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
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.EntityOtherPlayerMP;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;

@SideOnly(Side.CLIENT)
public abstract class EntityDisplayStandBaseClient<T extends TileEntityDisplayStandBase>
   extends EntityOtherPlayerMP
   implements IDataHolder,
   DataHolderProxy.Interface,
   IHeroTrackedEntity,
   DisplayEntity {
   public final DataContainer data = new DataHolderProxy(DataSyncer.NONE, this);
   public final T displayStand;
   private int maskOpenTimer;
   private float maskOpenAnim;
   private float prevMaskOpenAnim;
   private HeroIteration wornSuit;

   public EntityDisplayStandBaseClient(T tile, GameProfile profile) {
      super(tile.getWorld(), profile);
      this.displayStand = tile;
      this.width = 0.6F;
      this.height = 1.8F;
      this.yOffset = 0.0F;
      this.capabilities.isFlying = true;
      this.rotationYawHead = 0.0F;
      this.setLocationAndAngles(tile.xCoord + 0.5F, tile.yCoord, tile.zCoord + 0.5F, 0.0F, 0.0F);
      this.setDead();
   }

   @Override
   public DataContainer getData() {
      return this.data;
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   public void onUpdate() {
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

      this.maskOpenAnim = Mth.clamp_float(this.maskOpenAnim, 0.0F, 1.0F);
   }

   public boolean isInvisibleToPlayer(Player player) {
      return true;
   }

   public boolean isInvisible() {
      return true;
   }

   @Override
   public <U> void set(DataVar<U> data, U value) {
   }

   @Override
   public <U> U get(DataVar<U> data) {
      if (data == Vars.MASK_OPEN) {
         return (U)this.displayStand.isRedstonePowered();
      } else if (data == Vars.MASK_OPEN_TIMER) {
         return (U)(byte)this.maskOpenTimer;
      } else if (data == Vars.MASK_OPEN_TIMER2) {
         return (U)this.maskOpenAnim;
      } else {
         return (U)(data == Vars.MASK_OPEN_TIMER2.getPrevData() ? this.prevMaskOpenAnim : data.getDefault());
      }
   }
}
