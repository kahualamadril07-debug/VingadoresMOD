// Port fiel de TileEntityDisplayStand (1.7.10) — stand do fabricador (fake player vestido, casing, tachyon).
// NOTA (1.21.1): migração de bloco multi-tile (BlockDisplayStand.migrate) adiada; getCasing
// (parse do ItemDisplayCase) segue stub vazio; validateUsername usa o cache de perfis do servidor
// sem o fillProfileProperties da authlib antiga.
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
import com.mojang.authlib.GameProfile;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class TileEntityDisplayStand extends TileEntityDisplayStandBase implements IMultiTile {
   private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   public static final int SLOT_BACK = 4;
   public static final int SLOT_CASING = 5;
   public static final int SLOT_HAND = 6;
   private ItemDisplayCase.DisplayCase prevCasing;
   private GameProfile displayProfile;
   private int displayColor;
   public boolean fixHatLayer;

   public TileEntityDisplayStand(BlockPos pos, BlockState state) {
      super(createType(), pos, state);
   }

   private static BlockEntityType<?> createType() {
      return com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityDisplayStand");
   }

   @Override
   protected Player createServerPlayer() {
      return new EntityDisplayStandServer((ServerLevel)this.level, this.internalProfile);
   }

   @Override
   protected Player createClientPlayer() {
      return new EntityDisplayStandClient(this, this.internalProfile);
   }

   // fiel: func_145845_h (update) — casing, sync do fake player e carga tachyon no servidor
   @Override
   public void tick() {
      ItemDisplayCase.DisplayCase casing = this.getCasing();
      if (!Objects.equals(casing, this.prevCasing)) {
         this.prevCasing = casing;
         this.setChanged();
      }

      // NOTA: migração multi-tile (BlockDisplayStand.migrate) adiada — ver cabeçalho

      if (this.fakePlayer != null) {
         for (int i = 0; i < 4; i++) {
            this.fakePlayer.setItemSlot(ARMOR_SLOTS[i], this.getItemStack(i));
         }
      }

      super.tick();
      if (this.fakePlayer != null) {
         this.fakePlayer.setItemSlot(EquipmentSlot.MAINHAND, this.getItemStack(6));
         if (this.level != null && !this.level.isClientSide() && SHTileHelper.getTileBase(this) == this) {
            ItemStack equipped = this.getItemStack(4);
            if (!equipped.isEmpty() && equipped.getItem() == ModItems.tachyonPrototype && this.fakePlayer.tickCount % 20 == 0) {
               Hero hero = HeroTracker.get(this.fakePlayer);
               if (hero != null && hero.getEnabledModifier(this.fakePlayer, Modifier.SUPER_SPEED, PowerProperty.CAN_USE_TACHYONS.isValue(true)) != null) {
                  int charge = ItemTachyonDevice.getCharge(equipped);
                  boolean shouldDrain = false;
                  if (charge > 0) {
                     for (int i = 0; i < 4; i++) {
                        ItemStack stack = this.getItemStack(i);
                        if (!stack.isEmpty()) {
                           int before = ItemTachyonDevice.getCharge(stack);
                           ItemTachyonDevice.setCharge(stack, before + 1);
                           if (ItemTachyonDevice.getCharge(stack) != before) {
                              shouldDrain = true;
                           }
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

   // fiel: clientTick original — fixHatLayer, raios persistentes e aura de tachyon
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
         ItemStack equipped = this.getItemStack(4);
         if (!equipped.isEmpty() && equipped.getItem() == ModItems.tachyonPrototype && ItemTachyonDevice.getCharge(equipped) > 0) {
            HeroIteration iter = HeroTracker.iter(this.fakePlayer);
            if (iter != null
               && SpeedsterHelper.getTachyonCharge(this.fakePlayer, iter) < 1.0F
               && iter.hero.getEnabledModifier(this.fakePlayer, Modifier.SUPER_SPEED, PowerProperty.CAN_USE_TACHYONS.isValue(true)) != null) {
               SHRenderHooks.doLightningAura(this.fakePlayer, SpeedsterHelper.getTrailLightning(this.fakePlayer).getVecColor(), 16, 1.0F, 0.1F);
               EffectRenderHandler.addPersistent(this.fakePlayer, EffectTrail.INSTANCE);
            }
         }
      }
   }

   // fiel: casing do slot 5 — NOTA: parse do ItemDisplayCase adiado (devolve casing vazio)
   public ItemDisplayCase.DisplayCase getCasing() {
      return new ItemDisplayCase.DisplayCase();
   }

   public boolean setColor(int color) {
      if (this.displayColor != color) {
         this.displayColor = color;
         return true;
      }

      return false;
   }

   public int getColor() {
      return this.displayColor;
   }

   public GameProfile getUsername() {
      return this.displayProfile;
   }

   public void setUsername(GameProfile profile) {
      this.displayProfile = profile;
      if (this.level != null && !this.level.isClientSide()) {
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

   // fiel: validateUsername original — cache de perfis do servidor (sem fillProfileProperties)
   private void validateUsername() {
      if (this.displayProfile != null
         && this.displayProfile.getName() != null
         && !this.displayProfile.getName().isEmpty()
         && (this.displayProfile.getId() == null || !this.displayProfile.getProperties().containsKey("textures"))) {
         String name = this.displayProfile.getName();
         MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
         Optional<GameProfile> found = server != null ? server.getProfileCache().get(name) : Optional.empty();
         if (found.isPresent()) {
            this.displayProfile = found.get();
            this.setChanged();
         } else if (this.displayProfile != null) {
            this.displayProfile = new GameProfile(null, name);
            this.setChanged();
         }
      }
   }

   public boolean hasUsername() {
      return this.displayProfile != null && this.displayProfile.getName() != null;
   }

   @Override
   public AABB getRenderBoundingBox() {
      return new AABB(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.worldPosition.getX() + 1, this.worldPosition.getY() + 2, this.worldPosition.getZ() + 1)
         .inflate(1.0, 1.0, 1.0);
   }

   @Override
   public int getSizeInventory() {
      return 7;
   }

   @Override
   public Component getDisplayName() {
      return Component.translatable("gui.display_stand");
   }

   @Override
   protected void loadAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries) {
      super.loadAdditional(compound, registries);
      this.displayColor = compound.getByte("Color");
      this.displayProfile = compound.contains("Username", 10) ? readGameProfile(compound.getCompound("Username")) : null;
   }

   @Override
   protected void saveAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries) {
      super.saveAdditional(compound, registries);
      compound.putByte("Color", (byte)this.displayColor);
      if (this.displayProfile != null) {
         compound.put("Username", writeGameProfile(new CompoundTag(), this.displayProfile));
      }
   }

   // fiel: formato NBTUtil 1.7 (Name/UUIDMost/UUIDLeast/Properties) — NbtUtils moderno nao tem os metodos
   private static GameProfile readGameProfile(CompoundTag tag) {
      String name = tag.getString("Name");
      java.util.UUID id = tag.contains("UUIDMost", 4) && tag.contains("UUIDLeast", 4)
         ? new java.util.UUID(tag.getLong("UUIDMost"), tag.getLong("UUIDLeast"))
         : null;
      GameProfile profile = new GameProfile(id, name);
      if (tag.contains("Properties", 10)) {
         CompoundTag properties = tag.getCompound("Properties");
         for (String key : properties.getAllKeys()) {
            net.minecraft.nbt.ListTag list = properties.getList(key, 10);
            for (int i = 0; i < list.size(); i++) {
               CompoundTag entry = list.getCompound(i);
               String value = entry.getString("Value");
               String signature = entry.contains("Signature", 8) ? entry.getString("Signature") : null;
               profile.getProperties().put(key, new com.mojang.authlib.properties.Property(key, value, signature));
            }
         }
      }

      return profile;
   }

   private static CompoundTag writeGameProfile(CompoundTag tag, GameProfile profile) {
      tag.putString("Name", profile.getName() != null ? profile.getName() : "");
      if (profile.getId() != null) {
         tag.putLong("UUIDMost", profile.getId().getMostSignificantBits());
         tag.putLong("UUIDLeast", profile.getId().getLeastSignificantBits());
      }

      CompoundTag properties = new CompoundTag();
      for (java.util.Map.Entry<String, com.mojang.authlib.properties.Property> entry : profile.getProperties().entries()) {
         com.mojang.authlib.properties.Property property = entry.getValue();
         CompoundTag propertyTag = new CompoundTag();
         propertyTag.putString("Value", property.value());
         if (property.hasSignature()) {
            propertyTag.putString("Signature", property.signature());
         }

         net.minecraft.nbt.ListTag list = properties.contains(property.name(), 9) ? properties.getList(property.name(), 10) : new net.minecraft.nbt.ListTag();
         list.add(propertyTag);
         properties.put(property.name(), list);
      }

      tag.put("Properties", properties);
      return tag;
   }

   // fiel: func_94041_b (isItemValidForSlot)
   @Override
   public boolean canPlaceItem(int slot, ItemStack stack) {
      boolean top = this.getBlockState().getBlock() instanceof BlockDisplayStand stand && stand.isTopHalf();
      if (!top && (slot == 6 || this.getItemStack(slot).isEmpty())) {
         switch (slot) {
            case 4:
               return stack.getItem() instanceof IEquipmentItem equipmentItem && equipmentItem.canEquip(stack, this);
            case 5:
               return stack.getItem() == ModItems.displayCase;
            default:
               return slot == 6 || isValidArmor(stack, slot);
         }
      }

      return false;
   }

   // fiel: isValidArmor(stack, slot, entity) 1.7 (armorType 0=helmet..3=boots == slot do stand)
   private boolean isValidArmor(ItemStack stack, int slot) {
      if (!(stack.getItem() instanceof ArmorItem armor)) {
         return false;
      }

      int armorType = switch (armor.getEquipmentSlot()) {
         case HEAD -> 0;
         case CHEST -> 1;
         case LEGS -> 2;
         case FEET -> 3;
         default -> -1;
      };
      return armorType == slot;
   }

   @Override
   public int[] getBaseOffsets(int metadata) {
      boolean top = this.getBlockState().getBlock() instanceof BlockDisplayStand stand && stand.isTopHalf();
      return new int[]{0, top ? -1 : 0, 0};
   }
}
