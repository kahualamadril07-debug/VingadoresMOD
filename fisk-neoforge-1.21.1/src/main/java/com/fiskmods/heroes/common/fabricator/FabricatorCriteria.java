package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.accessor.JSBlock;
import com.fiskmods.heroes.pack.accessor.JSCoords;
import com.fiskmods.heroes.pack.accessor.JSDamageSource;
import com.fiskmods.heroes.pack.accessor.JSItem;
import com.fiskmods.heroes.pack.accessor.JSLocation;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.pack.accessor.entity.JSPlayer;
import com.google.common.collect.ImmutableSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Port fiel de FabricatorCriteria (1.7.10): critérios do fabricador (18 critérios originais + registro) —
 * lógica original integral; rede (MessageCompleteObjective) na fase 7; bindings JS na fase 5.
 */
public class FabricatorCriteria {
   private static final Map<String, FabricatorCriteria> REGISTRY = new HashMap<>();
   public static final FabricatorCriteria achievement = new FabricatorCriteria(JSPlayer.class, "PLAYER_GETTING_ACHIEVEMENT", String.class, "ACHIEVEMENT_GAINED");
   public static final FabricatorCriteria block_broken = new FabricatorCriteria(JSPlayer.class, "PLAYER_BREAKING_BLOCK", JSBlock.class, "BLOCK_BEING_BROKEN");
   public static final FabricatorCriteria block_placed = new FabricatorCriteria(JSPlayer.class, "PLAYER_PLACING_BLOCK", JSBlock.class, "BLOCK_BEING_PLACED");
   public static final FabricatorCriteria ender_teleport = new FabricatorCriteria(JSPlayer.class, "PLAYER_TELEPORTING", JSCoords.class, "TELEPORT_DESTINATION");
   public static final FabricatorCriteria entity_hurt = new FabricatorCriteria(
      JSPlayer.class, "PLAYER_ATTACKING", JSEntity.class, "ENTITY_HURT", JSDamageSource.class, "DAMAGE_SOURCE"
   );
   public static final FabricatorCriteria entity_killed = new FabricatorCriteria(
      JSPlayer.class, "PLAYER_KILLING", JSEntity.class, "ENTITY_KILLED", JSDamageSource.class, "DAMAGE_SOURCE"
   );
   public static final FabricatorCriteria item_consumed = new FabricatorCriteria(JSPlayer.class, "PLAYER_CONSUMING_ITEM", JSItem.class, "ITEM_BEING_CONSUMED");
   public static final FabricatorCriteria item_crafted = new FabricatorCriteria(JSPlayer.class, "PLAYER_CRAFTING_ITEM", JSItem.class, "ITEM_BEING_CRAFTED");
   public static final FabricatorCriteria item_destroyed = new FabricatorCriteria(
      JSPlayer.class, "PLAYER_DESTROYING_ITEM", JSItem.class, "ITEM_BEING_DESTROYED"
   );
   public static final FabricatorCriteria item_dropped = new FabricatorCriteria(JSPlayer.class, "PLAYER_DROPPING_ITEM", JSItem.class, "ITEM_BEING_DROPPED");
   public static final FabricatorCriteria item_picked_up = new FabricatorCriteria(
      JSPlayer.class, "PLAYER_PICKING_UP_ITEM", JSItem.class, "ITEM_BEING_PICKED_UP", JSPlayer.class, "PLAYER_TOSSING_ITEM"
   );
   public static final FabricatorCriteria item_smelted = new FabricatorCriteria(JSPlayer.class, "PLAYER_SMELTING_ITEM", JSItem.class, "ITEM_BEING_SMELTED");
   public static final FabricatorCriteria item_used = new FabricatorCriteria(JSPlayer.class, "PLAYER_USING_ITEM", JSItem.class, "ITEM_BEING_USED");
   public static final FabricatorCriteria location = new FabricatorCriteria(JSPlayer.class, "PLAYER_IN_LOCATION", JSLocation.class, "LOCATION_PLAYER_IS_IN");
   public static final FabricatorCriteria player_hurt = new FabricatorCriteria(JSPlayer.class, "PLAYER_HURT", JSDamageSource.class, "DAMAGE_SOURCE");
   public static final FabricatorCriteria player_killed = new FabricatorCriteria(JSPlayer.class, "PLAYER_KILLED", JSDamageSource.class, "DAMAGE_SOURCE");
   public static final FabricatorCriteria struck_by_lightning = new FabricatorCriteria(JSPlayer.class, "PLAYER_STRUCK");
   public static final FabricatorCriteria suit_tier = new FabricatorCriteria(JSPlayer.class, "PLAYER_UNLOCKING", Integer.class, "MAX_TIER_UNLOCKED");
   public static final FabricatorCriteria tick = new FabricatorCriteria(JSPlayer.class, "PLAYER_TICKING");
   private final String[] keyArray;
   private final Class[] typeArray;

   public static void register(String key, FabricatorCriteria value) {
      REGISTRY.put(key, value);
   }

   public static FabricatorCriteria get(String key) {
      FabricatorCriteria crit = REGISTRY.get(key);
      if (crit == null) {
         throw new IllegalArgumentException(String.format("Unknown fabricator criteria: '%s'", key));
      } else {
         return crit;
      }
   }

   public static ImmutableSet<String> getKeys() {
      return ImmutableSet.copyOf(REGISTRY.keySet());
   }

   public FabricatorCriteria(Object... args) {
      this.keyArray = new String[args.length / 2];
      this.typeArray = new Class[this.keyArray.length];

      for (int i = 0; i < args.length; i++) {
         this.typeArray[i / 2] = (Class)args[i];
         this.keyArray[i / 2] = (String)args[++i];
      }
   }

   public String[] getKeyArray() {
      return this.keyArray;
   }

   public Class[] getTypeArray() {
      return this.typeArray;
   }

   public void trigger(Player player, Object... args) {
      if (!HeroPackLoader.isReloading()) {
         this.triggerUnsafe(player, args);
      }
   }

   // fiel: dispara critério nos nós (lógica original integral) — rede (MessageCompleteObjective) na fase 7
   private void triggerUnsafe(Player player, Object... args) {
      for (FabricatorNode node : FabricatorRegistry.nodes()) {
         List<Condition> list = node.getConditions(this);
         if (!list.isEmpty()) {
            FabricatorData.NodeEntry e = node.get(player);
            boolean open = e.isOpen(player);

            for (Condition c : list) {
               if ((open || c.ignoreRequirements) && e.getSuccessCount(c.key) < c.minSuccessCount) {
                  for (int i = 0; i < args.length; i++) {
                     c.bind(this.keyArray[i], args[i]);
                  }

                  int var12;
                  if ((var12 = c.test()) > 0) {
                     int s = e.getSuccessCount(c.key);
                     int var13;
                     e.criteria.put(c.key, var13 = Math.min(s + var12, c.minSuccessCount));
                     if (s < c.minSuccessCount && var13 >= c.minSuccessCount && !player.level().isClientSide()) {
                        com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendTo(new com.fiskmods.heroes.common.network.MessageCompleteObjective(node, c), (net.minecraft.server.level.ServerPlayer)player);
                     }
                  }
               }
            }
         }
      }
   }

   public static void register() {
      register("fiskheroes:achievement", achievement);
      register("fiskheroes:block_broken_by_player", block_broken);
      register("fiskheroes:block_placed_by_player", block_placed);
      register("fiskheroes:ender_pearl_teleport", ender_teleport);
      register("fiskheroes:entity_hurt_by_player", entity_hurt);
      register("fiskheroes:entity_killed_by_player", entity_killed);
      register("fiskheroes:item_consumed_by_player", item_consumed);
      register("fiskheroes:item_crafted", item_crafted);
      register("fiskheroes:item_destroyed_by_player", item_destroyed);
      register("fiskheroes:item_dropped_by_player", item_dropped);
      register("fiskheroes:item_picked_up_by_player", item_picked_up);
      register("fiskheroes:item_smelted", item_smelted);
      register("fiskheroes:location", location);
      register("fiskheroes:player_hurt", player_hurt);
      register("fiskheroes:player_killed", player_killed);
      register("fiskheroes:player_struck_by_lightning", struck_by_lightning);
      register("fiskheroes:suit_tier", suit_tier);
      register("fiskheroes:tick", tick);
      register("fiskheroes:using_item", item_used);
   }
}
