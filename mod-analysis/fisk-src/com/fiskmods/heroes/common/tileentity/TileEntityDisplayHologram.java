package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.EntityDisplayHologramClient;
import com.fiskmods.heroes.common.entity.player.EntityDisplayHologramServer;
import com.fiskmods.heroes.common.item.IEquipmentItem;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityDisplayHologram extends TileEntityDisplayStandBase {
   public static final int SLOT_HAND = 4;
   public static final int SLOT_BACK = 5;
   private final ItemStack[] transitionInventory = new ItemStack[this.func_70302_i_()];
   public float transitionTimer;
   public float prevTransitionTimer;
   public boolean isTransitioning;
   public boolean hasInterference;
   public int interferenceTicks;
   public int updateMarkers;
   public float rotation;
   public boolean normalizeScale;
   public boolean idleAnimations = true;
   private AxisAlignedBB playerBounds;

   public TileEntityDisplayHologram() {
   }

   @Override
   protected EntityPlayer createServerPlayer() {
      return new EntityDisplayHologramServer(this, this.internalProfile);
   }

   @SideOnly(Side.CLIENT)
   @Override
   protected EntityPlayer createClientPlayer() {
      return new EntityDisplayHologramClient(this, this.internalProfile);
   }

   @Override
   public void func_145845_h() {
      this.prevTransitionTimer = this.transitionTimer;
      if (this.fakePlayer != null) {
         if (this.interferenceTicks == 0 && this.isRedstonePowered()) {
            for (int i = 0; i < 5; i++) {
               this.fakePlayer.func_70062_b(4 - i, null);
            }
         } else if (!this.isTransitioning) {
            this.transitionTimer = this.prevTransitionTimer = 0.0F;

            for (int i = 0; i < 5; i++) {
               this.fakePlayer.func_70062_b(4 - i, this.func_70301_a(i));
            }
         } else {
            if (this.transitionTimer < 1.0F) {
               this.transitionTimer += 0.125F;
            }

            if (this.transitionTimer >= 1.0F) {
               this.isTransitioning = false;
            }
         }
      }

      if (this.interferenceTicks > 0) {
         this.interferenceTicks--;
      }

      super.func_145845_h();
      this.updateMarkers = 0;
   }

   @SideOnly(Side.CLIENT)
   @Override
   protected void clientTick() {
      super.clientTick();
      this.hasInterference = false;
      this.playerBounds = AxisAlignedBB.func_72330_a(
         this.field_145851_c, this.field_145848_d, this.field_145849_e, this.field_145851_c, this.field_145848_d, this.field_145849_e
      );
      if (this.fakePlayer != null) {
         float scale = this.normalizeScale ? 1.0F : Vars.SCALE.get(this.fakePlayer);
         this.playerBounds = this.playerBounds
            .func_72314_b(scale * 0.3F, 0.0, scale * 0.3F)
            .func_72321_a(0.0, scale * 1.8F, 0.0)
            .func_72317_d(0.5, 0.0625, 0.5);
         this.hasInterference = this.interferenceTicks > 0
            || !this.field_145850_b.func_147461_a(this.playerBounds).isEmpty()
            || !this.field_145850_b.func_72839_b(this.fakePlayer, this.playerBounds).isEmpty();
         ((EntityDisplayHologramClient)this.fakePlayer).updateEquippedItem(this.func_70301_a(5));
      }
   }

   public ItemStack[] getTransitionInventory() {
      return this.transitionInventory;
   }

   public void setRotation(float rotation) {
      this.rotation = rotation;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return this.playerBounds != null ? this.playerBounds : AxisAlignedBB.func_72330_a(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
   }

   public int func_70302_i_() {
      return 6;
   }

   public String func_145825_b() {
      return "gui.display_hologram";
   }

   @Override
   public void readCustomNBT(NBTTagCompound nbt) {
      super.readCustomNBT(nbt);
      this.rotation = nbt.func_74760_g("Rotation");
      this.normalizeScale = nbt.func_74767_n("NormalizeScale");
      this.idleAnimations = nbt.func_74767_n("IdleAnimations");
   }

   @Override
   public void writeCustomNBT(NBTTagCompound nbt) {
      super.writeCustomNBT(nbt);
      nbt.func_74776_a("Rotation", this.rotation);
      nbt.func_74757_a("NormalizeScale", this.normalizeScale);
      nbt.func_74757_a("IdleAnimations", this.idleAnimations);
   }

   @Override
   public Packet func_145844_m() {
      NBTTagCompound nbt = new NBTTagCompound();
      this.writeCustomNBT(nbt);
      if (this.updateMarkers != 0) {
         nbt.func_74774_a("UpdateMarkers", (byte)this.updateMarkers);
         if ((this.updateMarkers & 2) == 2) {
            NBTTagList list = new NBTTagList();

            for (int i = 0; i < this.transitionInventory.length; i++) {
               if (this.transitionInventory[i] != null) {
                  NBTTagCompound tag = new NBTTagCompound();
                  tag.func_74774_a("Slot", (byte)i);
                  this.transitionInventory[i].func_77955_b(tag);
                  list.func_74742_a(tag);
               }
            }

            nbt.func_74782_a("TransitionItems", list);
         }
      }

      return new S35PacketUpdateTileEntity(this.field_145851_c, this.field_145848_d, this.field_145849_e, 1, nbt);
   }

   @Override
   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
      boolean flag = this.isRedstonePowered();
      ItemStack[] stacks = new ItemStack[this.func_70302_i_()];
      System.arraycopy(this.inventory, 0, stacks, 0, this.inventory.length);
      super.onDataPacket(net, pkt);
      if (flag != this.isRedstonePowered()) {
         this.markBlockForUpdate();
      }

      int markers = pkt.func_148857_g().func_74771_c("UpdateMarkers");
      if ((markers & 1) == 1) {
         this.interferenceTicks = 5;
      } else if (this.isTransitioning) {
         this.transitionTimer = this.prevTransitionTimer = 0.0F;
      } else {
         if ((markers & 2) == 2) {
            NBTTagList list = pkt.func_148857_g().func_150295_c("TransitionItems", 10);
            Arrays.fill(this.transitionInventory, null);

            for (int i = 0; i < list.func_74745_c(); i++) {
               NBTTagCompound tag = list.func_150305_b(i);
               byte slot = tag.func_74771_c("Slot");
               if (slot >= 0 && slot < this.transitionInventory.length) {
                  this.transitionInventory[slot] = ItemStack.func_77949_a(tag);
               }
            }
         }

         for (int i = 0; i < stacks.length; i++) {
            if (!ItemStack.func_77989_b(stacks[i], this.inventory[i])) {
               System.arraycopy(stacks, 0, this.transitionInventory, 0, stacks.length);
               this.isTransitioning = true;
               break;
            }
         }
      }
   }

   @Override
   public boolean func_94041_b(int slot, ItemStack stack) {
      switch (slot) {
         case 4:
            return true;
         case 5:
            return stack.func_77973_b() instanceof IEquipmentItem && ((IEquipmentItem)stack.func_77973_b()).canEquip(stack, this);
         default:
            return stack.func_77973_b().isValidArmor(stack, slot, this.fakePlayer);
      }
   }

   @Override
   public void receive(EntityPlayer sender, ByteBuf buf) {
      int i = buf.readByte() & 255;
      switch (i) {
         case 0:
            super.receive(sender, buf);
            break;
         case 1:
            this.normalizeScale = !this.normalizeScale;
            this.func_70296_d();
            break;
         case 2:
            this.idleAnimations = !this.idleAnimations;
            this.func_70296_d();
      }
   }
}
