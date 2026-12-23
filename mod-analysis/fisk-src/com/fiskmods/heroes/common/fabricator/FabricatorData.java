package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.network.MessageUpdateUnlockedSuits;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.accessor.entity.JSPlayer;
import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

public class FabricatorData implements Iterable<Entry<String, FabricatorData.NodeEntry>> {
   private final Map<String, FabricatorData.NodeEntry> data = new HashMap<>();
   private final Set<String> unlocked = new HashSet<>();
   private boolean needsUpdate;
   private int maxTier;

   public FabricatorData() {
   }

   public static FabricatorData get(EntityPlayer player) {
      return SHPlayerData.getData(player).fabricator;
   }

   public void onUpdate(EntityPlayer player) {
      HeroPackLoader.loaded().ifPresent(() -> this.onUpdateUnsafe(player));
   }

   private void onUpdateUnsafe(EntityPlayer player) {
      boolean flag = this.needsUpdate;
      if (this.needsUpdate) {
         if (!player.field_70170_p.field_72995_K) {
            SHNetworkManager.wrapper.sendTo(new MessageUpdateUnlockedSuits(this.unlocked), (EntityPlayerMP)player);
         }

         this.needsUpdate = false;
      }

      for (FabricatorData.NodeEntry e : this.data.values()) {
         FabricatorNode node = FabricatorRegistry.get(e.nodeName);
         if (node != null && node.autoUnlock) {
            e.unlocked = true;
         }
      }

      if (flag || this.maxTier == 0 && this.unlocked.size() > 0) {
         int i = this.maxTier;
         this.maxTier = this.getUnlockedSuits().mapToInt(t -> t.getTier().tier).max().orElse(0);
         if (i != this.maxTier) {
            FabricatorCriteria.suit_tier.trigger(player, JSPlayer.wrap(player), this.maxTier);
         }

         if (!player.field_70170_p.field_72995_K) {
            if (i == 0 && this.maxTier > 0) {
               player.func_71029_a(SHAchievements.TIER1);
            }

            if (i < 10 && this.maxTier >= 10) {
               player.func_71029_a(SHAchievements.TIER10);
            }

            flag = true;

            for (Hero hero : Hero.REGISTRY) {
               if (!hero.isHidden() && hero.getDomain().equals("fiskheroes") && !this.unlocked.contains(hero.getName())) {
                  flag = false;
                  break;
               }
            }

            if (flag) {
               player.func_71029_a(SHAchievements.ALL_SUITS);
            }
         }
      }
   }

   public FabricatorData.NodeEntry get(String key) {
      return this.data.computeIfAbsent(key, FabricatorData.NodeEntry::new);
   }

   public void put(String key, FabricatorData.NodeEntry e) {
      this.data.put(key, e);
      if (e.isUnlocked()) {
         FabricatorNode node = FabricatorRegistry.get(key);
         if (node != null && node.getSuit() != null) {
            this.unlocked.add(node.getSuit().getName());
            this.needsUpdate = true;
         }
      }
   }

   public void remove(FabricatorNode node) {
      FabricatorData.NodeEntry e = this.data.get(node.getName());
      if (e != null) {
         this.data.remove(node.getName());
         if (node.getSuit() != null) {
            this.unlocked.remove(node.getSuit().getName());
            this.needsUpdate = true;
         }
      }
   }

   public void clear() {
      this.data.clear();
      this.unlocked.clear();
      this.needsUpdate = true;
   }

   public boolean isUnlocked(Hero hero) {
      return this.unlocked.contains(hero.getName());
   }

   public void setUnlocks(Set<String> set) {
      this.unlocked.clear();
      this.unlocked.addAll(set);
      this.needsUpdate = true;
   }

   public Set<String> getUnlocks() {
      return this.unlocked;
   }

   public Stream<Hero> getUnlockedSuits() {
      return this.unlocked.stream().map(Hero::getHeroFromName).filter(Objects::nonNull);
   }

   public int getMaxTier() {
      return this.maxTier;
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      NBTTagCompound nodes = new NBTTagCompound();

      for (FabricatorData.NodeEntry e : this.data.values()) {
         NBTTagCompound node = new NBTTagCompound();
         NBTTagCompound criteria = new NBTTagCompound();
         e.criteria.forEach((k, v) -> criteria.func_74777_a(k, v.shortValue()));
         node.func_74782_a("Criteria", criteria);
         node.func_74757_a("Unlocked", e.isUnlocked());
         nodes.func_74782_a(e.nodeName, node);
      }

      nbt.func_74782_a("Nodes", nodes);
      return nbt;
   }

   public void readFromNBT(NBTTagCompound nbt) {
      this.clear();
      NBTTagCompound nodes = nbt.func_74775_l("Nodes");

      for (String key : nodes.func_150296_c()) {
         NBTTagCompound node = nodes.func_74775_l(key);
         FabricatorData.NodeEntry e = new FabricatorData.NodeEntry(key, node.func_74767_n("Unlocked"));
         if (node.func_150297_b("Criteria", 10)) {
            NBTTagCompound criteria = node.func_74775_l("Criteria");

            for (String s : criteria.func_150296_c()) {
               e.criteria.put(s, criteria.func_74765_d(s) & 65535);
            }
         }

         this.put(key, e);
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeShort(this.data.size());

      for (FabricatorData.NodeEntry e : this.data.values()) {
         ByteBufUtils.writeUTF8String(buf, e.nodeName);
         buf.writeBoolean(e.isUnlocked());
         buf.writeByte(e.criteria.size() & 0xFF);

         for (Entry<String, Integer> e1 : e.criteria.entrySet()) {
            ByteBufUtils.writeUTF8String(buf, e1.getKey());
            buf.writeShort(e1.getValue());
         }
      }
   }

   public void fromBytes(ByteBuf buf) {
      this.clear();
      int size = buf.readShort();

      for (int i = 0; i < size; i++) {
         FabricatorData.NodeEntry e = new FabricatorData.NodeEntry(ByteBufUtils.readUTF8String(buf), buf.readBoolean());
         int j = buf.readByte() & 255;

         for (int k = 0; k < j; k++) {
            e.criteria.put(ByteBufUtils.readUTF8String(buf), buf.readShort() & 65535);
         }

         this.put(e.nodeName, e);
      }
   }

   @Override
   public Iterator<Entry<String, FabricatorData.NodeEntry>> iterator() {
      return this.data.entrySet().iterator();
   }

   public static class NodeEntry {
      public final String nodeName;
      public final Map<String, Integer> criteria = new HashMap<>();
      private boolean unlocked;

      public NodeEntry(String name, boolean isUnlocked) {
         this.nodeName = name;
         this.unlocked = isUnlocked;
      }

      public NodeEntry(String name) {
         this(name, false);
      }

      public int getSuccessCount(String key) {
         return this.criteria.getOrDefault(key, 0);
      }

      public boolean isOpen(EntityPlayer player) {
         FabricatorNode node = FabricatorRegistry.get(this.nodeName);
         return node != null && node.requirements.stream().map(FabricatorRegistry::get).allMatch(t -> t != null && t.get(player).unlocked);
      }

      public boolean canUnlock(EntityPlayer player) {
         if (!this.unlocked && this.isOpen(player)) {
            FabricatorNode node = FabricatorRegistry.get(this.nodeName);

            for (PriceType type : PriceType.values()) {
               int max = node.getPriceRequirement(type);
               if (max > 0 && type.get(player) < max) {
                  return false;
               }
            }

            return node.getConditions().stream().allMatch(t -> this.getSuccessCount(t.key) >= t.minSuccessCount);
         } else {
            return false;
         }
      }

      public boolean unlock(EntityPlayer player) {
         if (this.canUnlock(player)) {
            FabricatorNode node = FabricatorRegistry.get(this.nodeName);

            for (PriceType type : PriceType.values()) {
               int max = node.getPriceRequirement(type);
               if (max > 0) {
                  type.consume(player, max);
               }
            }

            this.unlocked = true;
            FabricatorData.get(player).put(this.nodeName, this);
            return true;
         } else {
            return false;
         }
      }

      public boolean isUnlocked() {
         return this.unlocked;
      }
   }
}
