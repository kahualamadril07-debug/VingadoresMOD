package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.achievement.AchievementSH;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.type.PlayerSize;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.equipment.Equipment;
import com.fiskmods.heroes.common.equipment.EquipmentRapidWebs;
import com.fiskmods.heroes.common.fabricator.FabricatorCriteria;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.network.MessageUpdateArrows;
import com.fiskmods.heroes.common.network.MessageUpdateVanity;
import com.fiskmods.heroes.common.network.MessageUpdateWornSuit;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.accessor.JSLocation;
import com.fiskmods.heroes.pack.accessor.entity.JSPlayer;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.IExtendedEntityProperties;

public class SHPlayerData implements IExtendedEntityProperties {
   public static final String IDENTIFIER = "FiskHeroesPlayer";
   public DataContainer dataContainer = new DataContainer(DataSyncer.PLAYER);
   public FabricatorData fabricator = new FabricatorData();
   public HeroIteration wornSuit;
   public Set<HeroIteration> vanityCollection = new HashSet<>();
   public Map<ArrowType, Integer> arrowCollection = new HashMap<>();
   public boolean arrowsNeedUpdate;
   public PlayerSize size;
   public int rapidWebs;
   public Player player;
   private boolean needsInit;

   public SHPlayerData() {
   }

   public static SHPlayerData getData(Player player) {
      return com.fiskmods.heroes.common.compat.ExtendedEntityProps.get((SHPlayerData)player, "FiskHeroesPlayer");
   }

   public void updateWornSuit() {
      HeroIteration iter = HeroTracker.getHeroIter(SHHelper.getEquipment(this.player), this.fabricator::isUnlocked);
      if (iter != this.wornSuit) {
         if (this.wornSuit != null) {
            this.wornSuit.hero.dispatchSoundAtEntity(this.player, SoundTrigger.UNEQUIP);
         }

         if (iter != null) {
            iter.hero.dispatchSoundAtEntity(this.player, SoundTrigger.EQUIP);
         }

         SHNetworkManager.wrapper.sendToAll(new MessageUpdateWornSuit(this.player, this.wornSuit = iter));
      }
   }

   public void onUpdate() {
      HeroPackLoader.loaded().ifPresent(this::onUpdateUnsafe);
   }

   private void onUpdateUnsafe() {
      if (Vars.SCALE.get(this.player) <= 0.0F) {
         Vars.SCALE.set(this.player, 1.0F);
      }

      if (!this.player.worldObj.isRemote) {
         this.updateWornSuit();
         if (this.arrowsNeedUpdate) {
            SHNetworkManager.wrapper.sendTo(new MessageUpdateArrows(this.player), (ServerPlayer)this.player);
            this.arrowsNeedUpdate = false;
         }

         boolean spodermen = Vars.SPODERMEN.get(this.player);
         if (!spodermen && FiskServerUtils.hasAchievement(this.player, SHAchievements.SPODERMEN)) {
            spodermen = true;
            Vars.SPODERMEN.set(this.player, true).sync();
         }

         if (this.needsInit && spodermen) {
            FabricatorCriteria.achievement.trigger(this.player, JSPlayer.wrap(this.player), SHAchievements.SPODERMEN.statId);
            this.needsInit = false;
         }

         if (this.player.ticksExisted % 10 == 0) {
            boolean flag = false;

            for (HeroIteration iter1 : AchievementSH.VANITY_UNLOCKS.keySet()) {
               if (FiskServerUtils.hasAchievement(this.player, iter1.getVanityUnlock())) {
                  flag |= this.vanityCollection.add(iter1);
               }
            }

            if (flag) {
               SHNetworkManager.wrapper.sendToDimension(new MessageUpdateVanity(this.player), this.player.dimension);
            }
         }

         if (this.player.ticksExisted % 20 == 0) {
            FabricatorCriteria.location
               .trigger(
                  this.player,
                  JSPlayer.wrap(this.player),
                  JSLocation.wrap(this.player.worldObj, (int)this.player.posX, (int)this.player.posY, (int)this.player.posZ)
               );
         }
      }

      if (this.rapidWebs > 0) {
         Equipment e = Equipment.get(this.player, this.wornSuit != null ? this.wornSuit.hero : null);
         if (e instanceof EquipmentRapidWebs) {
            if (this.player.ticksExisted % 2 == 0) {
               ((EquipmentRapidWebs)e).shoot(this.player);
               this.rapidWebs--;
            }
         } else {
            this.rapidWebs = 0;
         }
      }

      this.dataContainer.onUpdate(this.player);
      this.fabricator.onUpdate(this.player);
   }

   public void saveNBTData(CompoundTag nbt) {
      CompoundTag compound = new CompoundTag();
      CompoundTag arrows = new CompoundTag();
      compound.setBoolean("Saved", true);

      for (Entry<ArrowType, Integer> e : this.arrowCollection.entrySet()) {
         arrows.setByte(ArrowType.getNameForArrow(e.getKey()), e.getValue().byteValue());
      }

      if (this.wornSuit != null) {
         compound.setString("CurrentSuit", this.wornSuit.getName());
      }

      compound.setTag("Data", this.dataContainer.writeToNBT(new CompoundTag()));
      compound.setTag("Fabricator", this.fabricator.writeToNBT(new CompoundTag()));
      compound.setTag("ArrowCollection", arrows);
      nbt.setTag("FiskHeroesPlayer", compound);
   }

   public void loadNBTData(CompoundTag nbt) {
      CompoundTag compound = nbt.getCompoundTag("FiskHeroesPlayer");
      if (compound.getBoolean("Saved")) {
         this.dataContainer = new DataContainer(DataSyncer.PLAYER);
         if (compound.hasKey("DataArray", 10)) {
            CompoundTag tag = new CompoundTag();
            tag.setTag("Array", compound.getCompoundTag("DataArray"));
            this.dataContainer.readFromNBT(tag);
         } else {
            this.dataContainer.readFromNBT(compound.getCompoundTag("Data"));
         }

         this.fabricator = new FabricatorData();
         this.fabricator.readFromNBT(compound.getCompoundTag("Fabricator"));
         if (compound.hasKey("CurrentSuit", 8)) {
            this.wornSuit = HeroIteration.get(compound.getString("CurrentSuit"));
         }

         if (compound.hasKey("ArrowCollection", 10)) {
            CompoundTag tag = compound.getCompoundTag("ArrowCollection");

            for (String s : tag.getKeySet()) {
               ArrowType arrow = ArrowType.getArrowFromName(s);
               if (arrow != null) {
                  this.arrowCollection.put(arrow, Integer.valueOf(tag.getByte(s)));
               }
            }
         }
      }
   }

   public void init(Entity entity, Level world) {
      if (entity instanceof Player) {
         this.player = (Player)entity;
         if (this.player.getAttributeMap().getAttributeInstanceByName(ArmorAttribute.STEP_HEIGHT.getAttributeUnlocalizedName()) == null) {
            this.player.getAttributeMap().registerAttribute(ArmorAttribute.STEP_HEIGHT);
         }

         this.needsInit = true;
      }
   }

   public void copy(SHPlayerData data) {
      this.dataContainer = data.dataContainer;
      this.fabricator = data.fabricator;
      this.wornSuit = data.wornSuit;
      this.arrowCollection = data.arrowCollection;
      this.vanityCollection = data.vanityCollection;
   }

   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }
}
