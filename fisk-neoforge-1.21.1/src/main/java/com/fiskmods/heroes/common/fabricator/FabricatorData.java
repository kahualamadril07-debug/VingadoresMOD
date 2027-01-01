package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.network.MessageUpdateUnlockedSuits;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * Port fiel de FabricatorData (1.7.10): dados do fabricador por jogador (nós/critérios/desbloqueios) —
 * lógica original integral (NBT fiel "Nodes"/"Criteria"/"Unlocked"); rede (MessageUpdateUnlockedSuits) na fase 7;
 * criteria trigger com JSPlayer na fase 5.
 */
public class FabricatorData implements Iterable<Entry<String, FabricatorData.NodeEntry>> {
   private final Map<String, FabricatorData.NodeEntry> data = new HashMap<>();
   private final Set<String> unlocked = new HashSet<>();
   private boolean needsUpdate;
   private int maxTier;

   public FabricatorData() {
   }

   public static FabricatorData get(Player player) {
      return SHPlayerData.getData(player).fabricator;
   }

   public void onUpdate(Player player) {
      if (!HeroPackLoader.isReloading()) {
         this.onUpdateUnsafe(player);
      }
   }

   public void setUnlocks(Set<String> set) {
      this.unlocked.clear();
      this.unlocked.addAll(set);
   }

   private void onUpdateUnsafe(Player player) {
      boolean flag = this.needsUpdate;
      if (this.needsUpdate) {
         SHNetworkManager.wrapper.sendTo(new MessageUpdateUnlockedSuits(this.unlocked), (net.minecraft.server.level.ServerPlayer)player);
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
            // fiel: FabricatorCriteria.suit_tier.trigger(player, JSPlayer.wrap(player), this.maxTier) — JS na fase 5
         }

         if (!player.level().isClientSide()) {
            if (i == 0 && this.maxTier > 0) {
               SHAchievements.TIER1.award(player);
            }

            if (i < 10 && this.maxTier >= 10) {
               SHAchievements.TIER10.award(player);
            }

            flag = true;

            for (Hero hero : Hero.REGISTRY) {
               if (!hero.isHidden() && hero.getDomain().equals("fiskheroes") && !this.unlocked.contains(hero.getName())) {
                  flag = false;
                  break;
               }
            }

            if (flag) {
               SHAchievements.ALL_SUITS.award(player);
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

   public CompoundTag writeToNBT(CompoundTag nbt) {
      CompoundTag nodes = new CompoundTag();

      for (FabricatorData.NodeEntry e : this.data.values()) {
         CompoundTag node = new CompoundTag();
         CompoundTag criteria = new CompoundTag();
         e.criteria.forEach((k, v) -> criteria.putShort(k, v.shortValue()));
         node.put("Criteria", criteria);
         node.putBoolean("Unlocked", e.isUnlocked());
         nodes.put(e.nodeName, node);
      }

      nbt.put("Nodes", nodes);
      return nbt;
   }

   public void readFromNBT(CompoundTag nbt) {
      this.clear();
      CompoundTag nodes = nbt.getCompound("Nodes");

      for (String key : nodes.getAllKeys()) {
         CompoundTag node = nodes.getCompound(key);
         FabricatorData.NodeEntry e = new FabricatorData.NodeEntry(key, node.getBoolean("Unlocked"));
         if (node.contains("Criteria")) {
            CompoundTag criteria = node.getCompound("Criteria");

            for (String s : criteria.getAllKeys()) {
               e.criteria.put(s, criteria.getShort(s) & 65535);
            }
         }

         this.put(key, e);
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeShort(this.data.size());

      for (FabricatorData.NodeEntry e : this.data.values()) {
         SaveHelper.writeUTF8String(buf, e.nodeName);
         buf.writeBoolean(e.isUnlocked());
         buf.writeByte(e.criteria.size() & 0xFF);

         for (Entry<String, Integer> e1 : e.criteria.entrySet()) {
            SaveHelper.writeUTF8String(buf, e1.getKey());
            buf.writeShort(e1.getValue());
         }
      }
   }

   public void fromBytes(ByteBuf buf) {
      this.clear();
      int size = buf.readShort();

      for (int i = 0; i < size; i++) {
         FabricatorData.NodeEntry e = new FabricatorData.NodeEntry(SaveHelper.readUTF8String(buf), buf.readBoolean());
         int j = buf.readByte() & 255;

         for (int k = 0; k < j; k++) {
            e.criteria.put(SaveHelper.readUTF8String(buf), buf.readShort() & 65535);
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

      public boolean isOpen(Player player) {
         FabricatorNode node = FabricatorRegistry.get(this.nodeName);
         return node != null && node.requirements.stream().map(FabricatorRegistry::get).allMatch(t -> t != null && t.get(player).unlocked);
      }

      public boolean canUnlock(Player player) {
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

      public boolean unlock(Player player) {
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
