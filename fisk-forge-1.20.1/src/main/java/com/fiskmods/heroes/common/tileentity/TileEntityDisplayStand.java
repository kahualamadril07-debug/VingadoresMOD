package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.client.render.effect.EffectTrail;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.block.BlockDisplayStand;
import com.fiskmods.heroes.common.entity.player.EntityDisplayStandClient;
import com.fiskmods.heroes.common.entity.player.EntityDisplayStandServer;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.common.item.IEquipmentItem;
import com.fiskmods.heroes.common.item.ItemDisplayCase;
import com.fiskmods.heroes.common.item.ItemTachyonDevice;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.SHTileHelper;
import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.Objects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.AABB;
import org.apache.commons.lang3.StringUtils;

public class TileEntityDisplayStand extends TileEntityDisplayStandBase implements IMultiTile {
   public static final int SLOT_BACK = 4;
   public static final int SLOT_CASING = 5;
   public static final int SLOT_HAND = 6;
   private ItemDisplayCase.DisplayCase prevCasing;
   private GameProfile displayProfile;
   private int displayColor;
   public boolean fixHatLayer;

   public TileEntityDisplayStand() {
   }

   @Override
   protected Player createServerPlayer() {
      return new EntityDisplayStandServer(this, this.internalProfile);
   }

   @SideOnly(Side.CLIENT)
   @Override
   protected Player createClientPlayer() {
      return new EntityDisplayStandClient(this, this.internalProfile);
   }

   @Override
   public void updateEntity() {
      ItemDisplayCase.DisplayCase casing = this.getCasing();
      if (!Objects.equals(casing, this.prevCasing)) {
         this.prevCasing = casing;
         this.markDirty();
      }

      if (!this.worldObj.isRemote) {
         Block block = this.getBlockType();
         if (block instanceof BlockDisplayStand
            && BlockDisplayStand.isTop(this.getBlockMetadata())
            && this.getBlockType() != ((BlockDisplayStand)block).getTopHalf()) {
            BlockDisplayStand.migrate(
               this.worldObj, this.xCoord, this.yCoord, this.zCoord, ((BlockDisplayStand)block).getTopHalf()
            );
         }
      }

      if (this.fakePlayer != null) {
         for (int i = 0; i < 4; i++) {
            this.fakePlayer.setCurrentItemOrArmor(4 - i, this.getStackInSlot(i));
         }
      }

      super.updateEntity();
      if (this.fakePlayer != null) {
         this.fakePlayer.setCurrentItemOrArmor(0, this.getStackInSlot(6));
         if (!this.worldObj.isRemote && SHTileHelper.getTileBase(this) == this) {
            ItemStack equipped = this.getStackInSlot(4);
            if (equipped != null && equipped.getItem() == ModItems.tachyonPrototype && this.fakePlayer.ticksExisted % 20 == 0) {
               Hero hero = HeroTracker.get(this.fakePlayer);
               if (hero != null && hero.getEnabledModifier(this.fakePlayer, Modifier.SUPER_SPEED, PowerProperty.CAN_USE_TACHYONS.isValue(true)) != null) {
                  int charge = ItemTachyonDevice.getCharge(equipped);
                  boolean shouldDrain = false;
                  if (charge > 0) {
                     for (int i = 0; i < 4; i++) {
                        ItemStack stack = this.getStackInSlot(i);
                        if (stack != null && ItemTachyonDevice.setCharge(stack, ItemTachyonDevice.getCharge(stack) + 1)) {
                           shouldDrain = true;
                        }
                     }
                  }

                  if (shouldDrain) {
                     ItemTachyonDevice.setCharge(equipped, --charge);
                  }
               }
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   protected void clientTick() {
      super.clientTick();
      this.fixHatLayer = false;
      if (this.fakePlayer != null) {
         for (int slot = 0; slot < 4; slot++) {
            HeroIteration iter = HeroTracker.getHeroIterFromArmor(this.fakePlayer, 3 - slot);
            if (iter != null) {
               HeroRenderer renderer = HeroRenderer.get(iter, this.fakePlayer);
               if (renderer.fixHatLayer(this.fakePlayer, slot)) {
                  this.fixHatLayer = true;
                  break;
               }
            }
         }

         TrailHandler.tickLightning(this.fakePlayer);
         ItemStack equipped = this.getStackInSlot(4);
         if (equipped != null && equipped.getItem() == ModItems.tachyonPrototype && ItemTachyonDevice.getCharge(equipped) > 0) {
            HeroIteration iter = HeroTracker.iter(this.fakePlayer);
            if (iter != null
               && SpeedsterHelper.getTachyonCharge(this.fakePlayer, iter) < 1.0F
               && iter.hero.getEnabledModifier(this.fakePlayer, Modifier.SUPER_SPEED, PowerProperty.CAN_USE_TACHYONS.isValue(true)) != null) {
               SHRenderHooks.doLightningAura(this.fakePlayer, SpeedsterHelper.getTrailLightning(this.fakePlayer).getVecColor(this.fakePlayer), 16, 1.0F, 0.1F);
               EffectRenderHandler.addPersistent(this.fakePlayer, EffectTrail.INSTANCE);
            }
         }
      }
   }

   public ItemDisplayCase.DisplayCase getCasing() {
      return ItemDisplayCase.getCasing(this.getStackInSlot(5));
   }

   public boolean setColor(int color) {
      if (this.displayColor != color) {
         this.displayColor = color;
         return true;
      } else {
         return false;
      }
   }

   public int getColor() {
      return this.displayColor;
   }

   public GameProfile getUsername() {
      return this.displayProfile;
   }

   public void setUsername(GameProfile profile) {
      this.displayProfile = profile;
      if (!this.worldObj.isRemote) {
         Thread t = new Thread(this::validateUsername, "Display Stand User Profiler");
         t.setDaemon(true);
         t.start();
      }
   }

   public boolean setUsername(String username) {
      if (this.displayProfile != null && Objects.equals(username, this.displayProfile.getName())) {
         return false;
      }

      this.setUsername(new GameProfile(null, username));
      return true;
   }

   private void validateUsername() {
      if (this.displayProfile != null
         && !StringUtils.isNullOrEmpty(this.displayProfile.getName())
         && (!this.displayProfile.isComplete() || !this.displayProfile.getProperties().containsKey("textures"))) {
         String name = this.displayProfile.getName();
         GameProfile profile = MinecraftServer.getServer().getPlayerProfileCache().getGameProfileForUsername(name);
         if (profile != null) {
            Property property = (Property)Iterables.getFirst(profile.getProperties().get("textures"), null);
            if (property == null) {
               profile = MinecraftServer.getServer().getMinecraftSessionService().fillProfileProperties(profile, true);
            }

            this.displayProfile = profile;
            this.markDirty();
         } else if (this.displayProfile != null) {
            this.displayProfile = new GameProfile(null, name);
            this.markDirty();
         }
      }
   }

   public boolean hasUsername() {
      return this.displayProfile != null && this.displayProfile.getName() != null;
   }

   public AABB getRenderBoundingBox() {
      return AABB.getBoundingBox(
            this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 2, this.zCoord + 1
         )
         .expand(1.0, 1.0, 1.0);
   }

   public int getSizeInventory() {
      return 7;
   }

   public String getInventoryName() {
      return "gui.display_stand";
   }

   @Override
   public void readCustomNBT(CompoundTag nbt) {
      super.readCustomNBT(nbt);
      this.displayColor = nbt.getByte("Color");
      if (nbt.hasKey("Username", 10)) {
         this.displayProfile = NBTUtil.readGameProfileFromNBT(nbt.getCompoundTag("Username"));
      } else {
         this.displayProfile = null;
      }
   }

   @Override
   public void writeCustomNBT(CompoundTag nbt) {
      super.writeCustomNBT(nbt);
      nbt.setByte("Color", (byte)this.displayColor);
      if (this.displayProfile != null) {
         CompoundTag tag = new CompoundTag();
         NBTUtil.writeGameProfileToNBT(tag, this.displayProfile);
         nbt.setTag("Username", tag);
      }
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (!BlockDisplayStand.isTop(this.getBlockMetadata()) && (slot == 6 || this.getStackInSlot(slot) == null)) {
         switch (slot) {
            case 4:
               return stack.getItem() instanceof IEquipmentItem && ((IEquipmentItem)stack.getItem()).canEquip(stack, this);
            case 5:
               return stack.getItem() == ModItems.displayCase;
            default:
               return slot == 6 || stack.getItem().isValidArmor(stack, slot, this.fakePlayer);
         }
      } else {
         return false;
      }
   }

   @Override
   public int[] getBaseOffsets(int metadata) {
      return new int[]{0, BlockDisplayStand.isTop(metadata) ? -1 : 0, 0};
   }
}
