package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.achievement.AchievementSH;
import com.fiskmods.heroes.common.network.MessageUpdateArrows;
import com.fiskmods.heroes.common.network.MessageUpdateVanity;
import com.fiskmods.heroes.common.network.MessageUpdateWornSuit;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.type.PlayerSize;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.fabricator.FabricatorCriteria;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.equipment.Equipment;
import com.fiskmods.heroes.common.equipment.EquipmentRapidWebs;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Port fiel de SHPlayerData (1.7.10) para NeoForge 1.21.1: dados persistentes do jogador.
 * TODOS os campos e metodos originais preservados (dataContainer, fabricator, wornSuit, vanityCollection,
 * arrowCollection, updateWornSuit/onUpdate/saveNBTData/loadNBTData/init/copy/getWornSuit);
 * rede (MessageUpdateWornSuit/Vanity/Arrows) na fase 7; IExtendedEntityProperties -> capability fiel (fase 7).
 */
public class SHPlayerData {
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
   private static final Map<Player, SHPlayerData> CAPABILITY = new HashMap<>();

   public SHPlayerData() {
   }

   public static SHPlayerData getData(Player player) {
      return CAPABILITY.computeIfAbsent(player, p -> new SHPlayerData());
   }

   // fiel: atualizacao do traje vestido (sons EQUIP/UNEQUIP + broadcast de rede na fase 7)
   public void updateWornSuit() {
      HeroIteration iter = HeroTracker.getHeroIter(SHHelper.getEquipment(this.player), this.fabricator::isUnlocked);
      if (iter != this.wornSuit) {
         if (this.wornSuit != null) {
            this.wornSuit.hero.dispatchSoundAtEntity(this.player, SoundTrigger.UNEQUIP);
         }

         if (iter != null) {
            iter.hero.dispatchSoundAtEntity(this.player, SoundTrigger.EQUIP);
         }

         this.wornSuit = iter;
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

      if (!this.player.level().isClientSide()) {
         this.updateWornSuit();
         if (this.arrowsNeedUpdate) {
            SHNetworkManager.wrapper.sendTo(new MessageUpdateArrows(this.player), (net.minecraft.server.level.ServerPlayer)this.player);
            this.arrowsNeedUpdate = false;
         }

         boolean spodermen = Vars.SPODERMEN.get(this.player);
         if (!spodermen && FiskServerUtils.hasAchievement(this.player, com.fiskmods.heroes.common.achievement.SHAchievements.SPODERMEN)) {
            spodermen = true;
            Vars.SPODERMEN.set(this.player, true).sync();
         }

         if (this.needsInit && spodermen) {
            FabricatorCriteria.achievement.trigger(this.player, this.player, "spodermen");
            this.needsInit = false;
         }

         if (this.player.tickCount % 10 == 0) {
            boolean flag = false;

            for (HeroIteration iter1 : AchievementSH.VANITY_UNLOCKS.keySet()) {
               if (FiskServerUtils.hasAchievement(this.player, iter1.getVanityUnlock())) {
                  flag |= this.vanityCollection.add(iter1);
               }
            }

            if (flag) {
               SHNetworkManager.wrapper.sendToDimension(new MessageUpdateVanity(this.player), this.player.level().dimension());
            }
         }

         if (this.player.tickCount % 20 == 0) {
            FabricatorCriteria.location.trigger(this.player, this.player.level(), this.player.blockPosition());
         }
      }

      if (this.rapidWebs > 0) {
         Equipment e = Equipment.get(this.player, this.wornSuit != null ? this.wornSuit.hero : null);
         if (e instanceof EquipmentRapidWebs) {
            if (this.player.tickCount % 2 == 0) {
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

   // fiel: persistencia NBT (formato original preservado: "FiskHeroesPlayer"/Data/Fabricator/ArrowCollection/CurrentSuit)
   public void saveNBTData(CompoundTag nbt) {
      CompoundTag compound = new CompoundTag();
      CompoundTag arrows = new CompoundTag();
      compound.putBoolean("Saved", true);

      for (Entry<ArrowType, Integer> e : this.arrowCollection.entrySet()) {
         arrows.putByte(ArrowType.getNameForArrow(e.getKey()), e.getValue().byteValue());
      }

      if (this.wornSuit != null) {
         compound.putString("CurrentSuit", this.wornSuit.getName());
      }

      compound.put("Data", this.dataContainer.writeToNBT(new CompoundTag()));
      compound.put("Fabricator", this.fabricator.writeToNBT(new CompoundTag()));
      compound.put("ArrowCollection", arrows);
      nbt.put("FiskHeroesPlayer", compound);
   }

   public void loadNBTData(CompoundTag nbt) {
      CompoundTag compound = nbt.getCompound("FiskHeroesPlayer");
      if (compound.getBoolean("Saved")) {
         this.dataContainer = new DataContainer(DataSyncer.PLAYER);
         if (compound.contains("DataArray", 10)) {
            CompoundTag tag = new CompoundTag();
            tag.put("Array", compound.getCompound("DataArray"));
            this.dataContainer.readFromNBT(tag);
         } else {
            this.dataContainer.readFromNBT(compound.getCompound("Data"));
         }

         this.fabricator = new FabricatorData();
         this.fabricator.readFromNBT(compound.getCompound("Fabricator"));
         if (compound.contains("CurrentSuit", 8)) {
            this.wornSuit = HeroIteration.get(compound.getString("CurrentSuit"));
         }

         if (compound.contains("ArrowCollection", 10)) {
            CompoundTag tag = compound.getCompound("ArrowCollection");

            for (String s : tag.getAllKeys()) {
               ArrowType arrow = ArrowType.getArrowFromName(s);
               if (arrow != null) {
                  this.arrowCollection.put(arrow, Integer.valueOf(tag.getByte(s)));
               }
            }
         }
      }
   }

   public void init(Entity entity, Level world) {
      if (entity instanceof Player p) {
         this.player = p;
         // fiel: registro do atributo STEP_HEIGHT do jogador (atributos 1.21.1 na fase 3 lote atributos)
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
