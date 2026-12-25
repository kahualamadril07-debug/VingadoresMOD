package com.fiskmods.heroes.util;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.util.connection.WebConnection;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.player.Player;

/**
 * Port fiel de RewardHelper (1.7.10): recompensas de contribuidores — estrutura original integral
 * (COLLABORATORS UUIDs originais, StatsJson, Ranking). Ícones IIcon → render fase 4.
 */
public class RewardHelper {
   private static final String STATS_URL = "https://raw.githubusercontent.com/FiskFille/Superheroes/master/stats.json";
   private static final ImmutableSet<String> COLLABORATORS;
   private static RewardHelper.StatsJson stats;

   public RewardHelper() {
   }

   // fiel: fetchStats — baixa o stats.json original
   public static void fetchStats() {
      try {
         stats = WebConnection.start("https://raw.githubusercontent.com/FiskFille/Superheroes/master/stats.json")
            .readJson(new Gson(), RewardHelper.StatsJson.class);
      } catch (Exception e) {
         FiskHeroes.LOGGER.warn("Caught exception fetching stats json:");
         e.printStackTrace();
      }
   }

   // fiel: hasRewardClient — ícones na fase 4
   public static boolean hasRewardClient(Player player) {
      return isDonatorClient(player) || isPatronClient(player) || isCollaboratorClient(player);
   }

   public static boolean hasReward(Player player) {
      return isDonator(player) || isPatron(player) || isCollaborator(player);
   }

   public static boolean isCollaboratorClient(Player player) {
      return !DisplayEntity.isInanimate(player) && COLLABORATORS.contains(SHClientUtils.getDisguisedUUID(player));
   }

   public static boolean isCollaborator(Player player) {
      return COLLABORATORS.contains(player.getUUID().toString());
   }

   public static boolean isDonatorClient(Player player) {
      return stats != null && !DisplayEntity.isInanimate(player) && stats.originalDonators.contains(SHClientUtils.getDisguisedUUID(player));
   }

   public static boolean isDonator(Player player) {
      return stats != null && stats.originalDonators.contains(player.getUUID().toString());
   }

   public static boolean isPatronClient(Player player) {
      return stats != null && !DisplayEntity.isInanimate(player) && stats.patreonDonators.contains(SHClientUtils.getDisguisedUUID(player));
   }

   public static boolean isPatron(Player player) {
      return stats != null && stats.patreonDonators.contains(player.getUUID().toString());
   }

   public static boolean inPatreonClubClient(Player player) {
      return stats != null && !DisplayEntity.isInanimate(player) && stats.patreonClub.contains(SHClientUtils.getDisguisedUUID(player));
   }

   public static boolean inPatreonClub(Player player) {
      return stats != null && stats.patreonClub.contains(player.getUUID().toString());
   }

   public static boolean isConquestTop(Player player) {
      return stats != null && !DisplayEntity.isInanimate(player) && stats.conquestTop.equals(SHClientUtils.getDisguisedUUID(player));
   }

   public static int getConquestRanking(Player player, RewardHelper.Ranking ranking) {
      return stats != null && !DisplayEntity.isInanimate(player) ? stats.getConquestRanking(SHClientUtils.getDisguisedUUID(player), ranking) : 0;
   }

   public static boolean hasConquestRanking(Player player) {
      return stats != null && !DisplayEntity.isInanimate(player) && stats.hasConquestRanking(SHClientUtils.getDisguisedUUID(player));
   }

   static {
      Builder<String> builder = ImmutableSet.builder();
      builder.add("2c11a791-174b-4122-b5ea-aa404231e2bd");
      builder.add("83d7474e-d33b-44b3-959c-1339e4ce06e0");
      builder.add("b055fc86-8a06-4b03-96b4-3a30460f10ea");
      builder.add("c3ed4d52-fb4f-4964-ba1b-9cda2453741e");
      builder.add("9203def4-97a9-4766-b269-c31b7c37207d");
      builder.add("0ae79d7a-85e8-44c6-a8b1-af5ab452a242");
      builder.add("f9a9c7bc-c73a-4f0e-af73-133468513bb9");
      builder.add("16d4ddfa-6a5a-4bb0-92ab-9238bfbc8fe9");
      builder.add("010b1a1d-6de7-4cce-bd0f-d45e72d235ae");
      builder.add("6060a012-5d08-4ed2-be25-90fe9dacd8e2");
      COLLABORATORS = builder.build();
   }

   public enum Ranking {
      @SerializedName("gold")
      GOLD,
      @SerializedName("silver")
      SILVER,
      @SerializedName("bronze")
      BRONZE;

      Ranking() {
      }
   }

   private static class StatsJson {
      private Map<RewardHelper.Ranking, Map<String, Integer>> conquest;
      private String conquestTop;
      private List<String> patreonDonators;
      private List<String> patreonClub;
      private List<String> originalDonators;

      private StatsJson() {
      }

      private int getConquestRanking(String uuid, RewardHelper.Ranking ranking) {
         return this.conquest != null ? this.conquest.computeIfAbsent(ranking, k -> new HashMap<>()).getOrDefault(uuid, 0) : 0;
      }

      private boolean hasConquestRanking(String uuid) {
         return this.conquest != null && this.conquest.values().stream().anyMatch(t -> t.containsKey(uuid));
      }
   }
}
