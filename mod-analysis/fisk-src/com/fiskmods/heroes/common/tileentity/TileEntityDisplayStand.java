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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.StringUtils;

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
   protected EntityPlayer createServerPlayer() {
      return new EntityDisplayStandServer(this, this.internalProfile);
   }

   @SideOnly(Side.CLIENT)
   @Override
   protected EntityPlayer createClientPlayer() {
      return new EntityDisplayStandClient(this, this.internalProfile);
   }

   @Override
   public void func_145845_h() {
      ItemDisplayCase.DisplayCase casing = this.getCasing();
      if (!Objects.equals(casing, this.prevCasing)) {
         this.prevCasing = casing;
         this.func_70296_d();
      }

      if (!this.field_145850_b.field_72995_K) {
         Block block = this.func_145838_q();
         if (block instanceof BlockDisplayStand
            && BlockDisplayStand.isTop(this.func_145832_p())
            && this.func_145838_q() != ((BlockDisplayStand)block).getTopHalf()) {
            BlockDisplayStand.migrate(
               this.field_145850_b, this.field_145851_c, this.field_145848_d, this.field_145849_e, ((BlockDisplayStand)block).getTopHalf()
            );
         }
      }

      if (this.fakePlayer != null) {
         for (int i = 0; i < 4; i++) {
            this.fakePlayer.func_70062_b(4 - i, this.func_70301_a(i));
         }
      }

      super.func_145845_h();
      if (this.fakePlayer != null) {
         this.fakePlayer.func_70062_b(0, this.func_70301_a(6));
         if (!this.field_145850_b.field_72995_K && SHTileHelper.getTileBase(this) == this) {
            ItemStack equipped = this.func_70301_a(4);
            if (equipped != null && equipped.func_77973_b() == ModItems.tachyonPrototype && this.fakePlayer.field_70173_aa % 20 == 0) {
               Hero hero = HeroTracker.get(this.fakePlayer);
               if (hero != null && hero.getEnabledModifier(this.fakePlayer, Modifier.SUPER_SPEED, PowerProperty.CAN_USE_TACHYONS.isValue(true)) != null) {
                  int charge = ItemTachyonDevice.getCharge(equipped);
                  boolean shouldDrain = false;
                  if (charge > 0) {
                     for (int i = 0; i < 4; i++) {
                        ItemStack stack = this.func_70301_a(i);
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
         ItemStack equipped = this.func_70301_a(4);
         if (equipped != null && equipped.func_77973_b() == ModItems.tachyonPrototype && ItemTachyonDevice.getCharge(equipped) > 0) {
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
      return ItemDisplayCase.getCasing(this.func_70301_a(5));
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
      if (!this.field_145850_b.field_72995_K) {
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
         && !StringUtils.func_151246_b(this.displayProfile.getName())
         && (!this.displayProfile.isComplete() || !this.displayProfile.getProperties().containsKey("textures"))) {
         String name = this.displayProfile.getName();
         GameProfile profile = MinecraftServer.func_71276_C().func_152358_ax().func_152655_a(name);
         if (profile != null) {
            Property property = (Property)Iterables.getFirst(profile.getProperties().get("textures"), null);
            if (property == null) {
               profile = MinecraftServer.func_71276_C().func_147130_as().fillProfileProperties(profile, true);
            }

            this.displayProfile = profile;
            this.func_70296_d();
         } else if (this.displayProfile != null) {
            this.displayProfile = new GameProfile(null, name);
            this.func_70296_d();
         }
      }
   }

   public boolean hasUsername() {
      return this.displayProfile != null && this.displayProfile.getName() != null;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.func_72330_a(
            this.field_145851_c, this.field_145848_d, this.field_145849_e, this.field_145851_c + 1, this.field_145848_d + 2, this.field_145849_e + 1
         )
         .func_72314_b(1.0, 1.0, 1.0);
   }

   public int func_70302_i_() {
      return 7;
   }

   public String func_145825_b() {
      return "gui.display_stand";
   }

   @Override
   public void readCustomNBT(NBTTagCompound nbt) {
      super.readCustomNBT(nbt);
      this.displayColor = nbt.func_74771_c("Color");
      if (nbt.func_150297_b("Username", 10)) {
         this.displayProfile = NBTUtil.func_152459_a(nbt.func_74775_l("Username"));
      } else {
         this.displayProfile = null;
      }
   }

   @Override
   public void writeCustomNBT(NBTTagCompound nbt) {
      super.writeCustomNBT(nbt);
      nbt.func_74774_a("Color", (byte)this.displayColor);
      if (this.displayProfile != null) {
         NBTTagCompound tag = new NBTTagCompound();
         NBTUtil.func_152460_a(tag, this.displayProfile);
         nbt.func_74782_a("Username", tag);
      }
   }

   @Override
   public boolean func_94041_b(int slot, ItemStack stack) {
      if (!BlockDisplayStand.isTop(this.func_145832_p()) && (slot == 6 || this.func_70301_a(slot) == null)) {
         switch (slot) {
            case 4:
               return stack.func_77973_b() instanceof IEquipmentItem && ((IEquipmentItem)stack.func_77973_b()).canEquip(stack, this);
            case 5:
               return stack.func_77973_b() == ModItems.displayCase;
            default:
               return slot == 6 || stack.func_77973_b().isValidArmor(stack, slot, this.fakePlayer);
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
