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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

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
      super(tile.func_145831_w(), profile);
      this.displayStand = tile;
      this.field_70130_N = 0.6F;
      this.field_70131_O = 1.8F;
      this.field_70129_M = 0.0F;
      this.field_71075_bZ.field_75100_b = true;
      this.field_70759_as = 0.0F;
      this.func_70012_b(tile.field_145851_c + 0.5F, tile.field_145848_d, tile.field_145849_e + 0.5F, 0.0F, 0.0F);
      this.func_70106_y();
   }

   @Override
   public DataContainer getData() {
      return this.data;
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   public void func_70071_h_() {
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

      this.maskOpenAnim = MathHelper.func_76131_a(this.maskOpenAnim, 0.0F, 1.0F);
   }

   public boolean func_98034_c(EntityPlayer player) {
      return true;
   }

   public boolean func_82150_aj() {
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
