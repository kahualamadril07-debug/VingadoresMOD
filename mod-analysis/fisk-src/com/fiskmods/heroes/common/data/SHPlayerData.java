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
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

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
   public EntityPlayer player;
   private boolean needsInit;

   public SHPlayerData() {
   }

   public static SHPlayerData getData(EntityPlayer player) {
      return (SHPlayerData)player.getExtendedProperties("FiskHeroesPlayer");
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

      if (!this.player.field_70170_p.field_72995_K) {
         this.updateWornSuit();
         if (this.arrowsNeedUpdate) {
            SHNetworkManager.wrapper.sendTo(new MessageUpdateArrows(this.player), (EntityPlayerMP)this.player);
            this.arrowsNeedUpdate = false;
         }

         boolean spodermen = Vars.SPODERMEN.get(this.player);
         if (!spodermen && FiskServerUtils.hasAchievement(this.player, SHAchievements.SPODERMEN)) {
            spodermen = true;
            Vars.SPODERMEN.set(this.player, true).sync();
         }

         if (this.needsInit && spodermen) {
            FabricatorCriteria.achievement.trigger(this.player, JSPlayer.wrap(this.player), SHAchievements.SPODERMEN.field_75975_e);
            this.needsInit = false;
         }

         if (this.player.field_70173_aa % 10 == 0) {
            boolean flag = false;

            for (HeroIteration iter1 : AchievementSH.VANITY_UNLOCKS.keySet()) {
               if (FiskServerUtils.hasAchievement(this.player, iter1.getVanityUnlock())) {
                  flag |= this.vanityCollection.add(iter1);
               }
            }

            if (flag) {
               SHNetworkManager.wrapper.sendToDimension(new MessageUpdateVanity(this.player), this.player.field_71093_bK);
            }
         }

         if (this.player.field_70173_aa % 20 == 0) {
            FabricatorCriteria.location
               .trigger(
                  this.player,
                  JSPlayer.wrap(this.player),
                  JSLocation.wrap(this.player.field_70170_p, (int)this.player.field_70165_t, (int)this.player.field_70163_u, (int)this.player.field_70161_v)
               );
         }
      }

      if (this.rapidWebs > 0) {
         Equipment e = Equipment.get(this.player, this.wornSuit != null ? this.wornSuit.hero : null);
         if (e instanceof EquipmentRapidWebs) {
            if (this.player.field_70173_aa % 2 == 0) {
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

   public void saveNBTData(NBTTagCompound nbt) {
      NBTTagCompound compound = new NBTTagCompound();
      NBTTagCompound arrows = new NBTTagCompound();
      compound.func_74757_a("Saved", true);

      for (Entry<ArrowType, Integer> e : this.arrowCollection.entrySet()) {
         arrows.func_74774_a(ArrowType.getNameForArrow(e.getKey()), e.getValue().byteValue());
      }

      if (this.wornSuit != null) {
         compound.func_74778_a("CurrentSuit", this.wornSuit.getName());
      }

      compound.func_74782_a("Data", this.dataContainer.writeToNBT(new NBTTagCompound()));
      compound.func_74782_a("Fabricator", this.fabricator.writeToNBT(new NBTTagCompound()));
      compound.func_74782_a("ArrowCollection", arrows);
      nbt.func_74782_a("FiskHeroesPlayer", compound);
   }

   public void loadNBTData(NBTTagCompound nbt) {
      NBTTagCompound compound = nbt.func_74775_l("FiskHeroesPlayer");
      if (compound.func_74767_n("Saved")) {
         this.dataContainer = new DataContainer(DataSyncer.PLAYER);
         if (compound.func_150297_b("DataArray", 10)) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.func_74782_a("Array", compound.func_74775_l("DataArray"));
            this.dataContainer.readFromNBT(tag);
         } else {
            this.dataContainer.readFromNBT(compound.func_74775_l("Data"));
         }

         this.fabricator = new FabricatorData();
         this.fabricator.readFromNBT(compound.func_74775_l("Fabricator"));
         if (compound.func_150297_b("CurrentSuit", 8)) {
            this.wornSuit = HeroIteration.get(compound.func_74779_i("CurrentSuit"));
         }

         if (compound.func_150297_b("ArrowCollection", 10)) {
            NBTTagCompound tag = compound.func_74775_l("ArrowCollection");

            for (String s : tag.func_150296_c()) {
               ArrowType arrow = ArrowType.getArrowFromName(s);
               if (arrow != null) {
                  this.arrowCollection.put(arrow, Integer.valueOf(tag.func_74771_c(s)));
               }
            }
         }
      }
   }

   public void init(Entity entity, World world) {
      if (entity instanceof EntityPlayer) {
         this.player = (EntityPlayer)entity;
         if (this.player.func_110140_aT().func_111152_a(ArmorAttribute.STEP_HEIGHT.func_111108_a()) == null) {
            this.player.func_110140_aT().func_111150_b(ArmorAttribute.STEP_HEIGHT);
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
