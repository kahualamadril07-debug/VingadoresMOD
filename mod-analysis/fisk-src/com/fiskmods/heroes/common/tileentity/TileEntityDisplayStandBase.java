package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.IEquipmentItem;
import com.fiskmods.heroes.common.network.MessageTileTrigger;
import com.fiskmods.heroes.common.network.MessageUpdateArmor;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.SHTileHelper;
import com.mojang.authlib.GameProfile;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.Random;
import java.util.UUID;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public abstract class TileEntityDisplayStandBase extends TileEntityContainer implements MessageTileTrigger.ITileDataCallback {
   protected UUID owner;
   protected GameProfile internalProfile;
   public EntityPlayer fakePlayer;
   private boolean isRedstonePowered;

   public TileEntityDisplayStandBase() {
   }

   public void func_145845_h() {
      if (!this.field_145850_b.field_72995_K && this.fakePlayer == null && this.internalProfile != null) {
         this.fakePlayer = this.createServerPlayer();
      }

      if (this.fakePlayer != null) {
         this.fakePlayer.field_70173_aa++;
      }

      if (!(this instanceof IMultiTile) || SHTileHelper.getTileBase(this) == this) {
         if (this.field_145850_b.field_72995_K) {
            this.clientTick();
         }

         if (this.fakePlayer != null) {
            this.fakePlayer.func_70071_h_();
         }
      }
   }

   protected abstract EntityPlayer createServerPlayer();

   @SideOnly(Side.CLIENT)
   protected abstract EntityPlayer createClientPlayer();

   @SideOnly(Side.CLIENT)
   protected void clientTick() {
      if (this.fakePlayer == null && this.internalProfile != null) {
         this.fakePlayer = this.createClientPlayer();
      }
   }

   public void func_145829_t() {
      super.func_145829_t();
      if (this.internalProfile == null) {
         DimensionalCoords coords = new DimensionalCoords(this);
         Random rand = new Random(coords.hashCode());
         this.internalProfile = new GameProfile(new UUID(rand.nextLong(), rand.nextLong()), String.format("DisplayStand[%s]", coords));
      }
   }

   public void func_145843_s() {
      super.func_145843_s();
      if (this.fakePlayer != null) {
         this.fakePlayer.func_70106_y();
         ASMHooks.onEntityRemoved(this.field_145850_b, this.fakePlayer);
      }
   }

   public UUID getOwner() {
      return this.owner;
   }

   public void setOwner(EntityLivingBase entity) {
      if (entity instanceof EntityPlayer) {
         GameProfile profile = ((EntityPlayer)entity).func_146103_bH();
         if (profile != null && profile.getId() != null) {
            this.owner = profile.getId();
         }
      } else if (entity != null) {
         this.owner = entity.func_110124_au();
      }
   }

   public boolean isOwner(EntityLivingBase entity) {
      if (this.owner == null) {
         return false;
      }

      if (entity instanceof EntityPlayer) {
         GameProfile profile = ((EntityPlayer)entity).func_146103_bH();
         if (profile != null && profile.getId() != null) {
            return this.owner.equals(profile.getId());
         }
      } else if (entity != null) {
         return this.owner.equals(entity.func_110124_au());
      }

      return false;
   }

   public void swapArmor(EntityPlayer player) {
      if (!this.field_145850_b.field_72995_K) {
         boolean dirty = false;

         for (int i = 0; i < 4; i++) {
            ItemStack stack1 = player.func_82169_q(i);
            ItemStack stack2 = this.func_70301_a(3 - i);
            if (!ItemStack.func_77989_b(stack1, stack2)) {
               HeroIteration iter = HeroTracker.getHeroIterFromArmor(stack2);
               if (iter == null || !ItemHeroArmor.isSurvival(stack2) || FabricatorData.get(player).isUnlocked(iter.hero)) {
                  player.func_70062_b(1 + i, ItemStack.func_77944_b(stack2));
                  this.func_70299_a(3 - i, ItemStack.func_77944_b(stack1));
                  dirty = true;
               }
            }
         }

         if (dirty) {
            SHNetworkManager.wrapper.sendTo(new MessageUpdateArmor(player), (EntityPlayerMP)player);
            this.func_70296_d();
         }
      }
   }

   public void swapItem(EntityPlayer player, int backSlot, int handSlot) {
      ItemStack heldItem = player.func_70694_bm();
      ItemStack displayEquipped = this.func_70301_a(backSlot);
      ItemStack displayHeld = this.func_70301_a(handSlot);
      if (heldItem == null && displayHeld == null
         || heldItem != null
            && heldItem.func_77973_b() instanceof IEquipmentItem
            && ((IEquipmentItem)heldItem.func_77973_b()).canEquip(heldItem, this)
            && (displayEquipped == null || displayHeld != null)) {
         if (!ItemStack.func_77989_b(displayEquipped, heldItem)) {
            player.func_70062_b(0, ItemStack.func_77944_b(displayEquipped));
            this.func_70299_a(backSlot, ItemStack.func_77944_b(heldItem));
            this.func_70296_d();
         }
      } else if (!ItemStack.func_77989_b(displayHeld, heldItem)) {
         player.func_70062_b(0, ItemStack.func_77944_b(displayHeld));
         this.func_70299_a(handSlot, ItemStack.func_77944_b(heldItem));
         this.func_70296_d();
      }
   }

   public boolean isRedstonePowered() {
      return this.isRedstonePowered;
   }

   public void updateRedstonePower() {
      if (!this.field_145850_b.field_72995_K) {
         boolean flag = this.field_145850_b.func_72864_z(this.field_145851_c, this.field_145848_d, this.field_145849_e);
         if (this.isRedstonePowered != flag) {
            this.isRedstonePowered = flag;
            this.markBlockForUpdate();
         }
      }
   }

   @Override
   public void readCustomNBT(NBTTagCompound nbt) {
      super.readCustomNBT(nbt);
      this.isRedstonePowered = nbt.func_74767_n("Powered");
      if (nbt.func_150297_b("Owner", 10)) {
         NBTTagCompound compound = nbt.func_74775_l("Owner");
         if (compound.func_150297_b("UUIDMost", 4) && compound.func_150297_b("UUIDLeast", 4)) {
            this.owner = new UUID(compound.func_74763_f("UUIDMost"), compound.func_74763_f("UUIDLeast"));
         }
      }
   }

   @Override
   public void writeCustomNBT(NBTTagCompound nbt) {
      super.writeCustomNBT(nbt);
      nbt.func_74757_a("Powered", this.isRedstonePowered);
      if (this.owner != null) {
         NBTTagCompound compound = new NBTTagCompound();
         compound.func_74772_a("UUIDMost", this.owner.getMostSignificantBits());
         compound.func_74772_a("UUIDLeast", this.owner.getLeastSignificantBits());
         nbt.func_74782_a("Owner", compound);
      }
   }

   @Override
   public void receive(EntityPlayer sender, ByteBuf buf) {
      if (!this.field_145850_b.field_72995_K) {
         if (sender.field_71075_bZ.field_75098_d && sender.func_70093_af()) {
            boolean flag = false;

            for (int i = 0; i < 4; i++) {
               ItemStack stack1 = sender.func_82169_q(3 - i);
               ItemStack stack2 = this.func_70301_a(i);
               if (!ItemStack.func_77989_b(stack1, stack2)) {
                  sender.func_70062_b(4 - i, ItemStack.func_77944_b(this.func_70301_a(i)));
                  flag = true;
               }
            }

            if (flag) {
               SHNetworkManager.wrapper.sendTo(new MessageUpdateArmor(sender), (EntityPlayerMP)sender);
            }
         }
      }
   }
}
