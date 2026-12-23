package com.fiskmods.heroes.util;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.util.connection.WebConnection;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IIcon;

public class RewardHelper {
   private static final String STATS_URL = "https://raw.githubusercontent.com/FiskFille/Superheroes/master/stats.json";
   private static final ImmutableSet<String> COLLABORATORS;
   private static RewardHelper.StatsJson stats;
   public static IIcon[] conquestIcons;
   public static IIcon collaboratorIcon;
   public static IIcon patreonIcon;
   public static IIcon cactutIcon;

   public RewardHelper() {
   }

   public static void registerIcons(IIconRegister iconRegister) {
      conquestIcons = new IIcon[RewardHelper.Ranking.values().length];
      collaboratorIcon = iconRegister.func_94245_a("fiskheroes:collaborator_gem");
      patreonIcon = iconRegister.func_94245_a("fiskheroes:patreon_gem");
      cactutIcon = iconRegister.func_94245_a("fiskheroes:conquest_top");

      for (RewardHelper.Ranking ranking : RewardHelper.Ranking.values()) {
         conquestIcons[ranking.ordinal()] = iconRegister.func_94245_a("fiskheroes:conquest_" + ranking.name().toLowerCase(Locale.ROOT));
      }
   }

   public static void fetchStats() {
      try {
         stats = WebConnection.start("https://raw.githubusercontent.com/FiskFille/Superheroes/master/stats.json")
            .readJson(new Gson(), RewardHelper.StatsJson.class);
      } catch (Exception e) {
         FiskHeroes.LOGGER.warn("Caught exception fetching stats json:");
         e.printStackTrace();
      }
   }

   @SideOnly(Side.CLIENT)
   public static boolean hasRewardClient(EntityPlayer player) {
      return isDonatorClient(player) || isPatronClient(player) || isCollaboratorClient(player);
   }

   public static boolean hasReward(EntityPlayer player) {
      return isDonator(player) || isPatron(player) || isCollaborator(player);
   }

   @SideOnly(Side.CLIENT)
   public static boolean isCollaboratorClient(EntityPlayer player) {
      return !DisplayEntity.isInanimate(player) && COLLABORATORS.contains(SHClientUtils.getDisguisedUUID(player));
   }

   public static boolean isCollaborator(EntityPlayer player) {
      return COLLABORATORS.contains(player.func_110124_au().toString());
   }

   @SideOnly(Side.CLIENT)
   public static boolean isDonatorClient(EntityPlayer player) {
      return stats != null && !DisplayEntity.isInanimate(player) && stats.originalDonators.contains(SHClientUtils.getDisguisedUUID(player));
   }

   public static boolean isDonator(EntityPlayer player) {
      return stats != null && stats.originalDonators.contains(player.func_110124_au().toString());
   }

   @SideOnly(Side.CLIENT)
   public static boolean isPatronClient(EntityPlayer player) {
      return stats != null && !DisplayEntity.isInanimate(player) && stats.patreonDonators.contains(SHClientUtils.getDisguisedUUID(player));
   }

   public static boolean isPatron(EntityPlayer player) {
      return stats != null && stats.patreonDonators.contains(player.func_110124_au().toString());
   }

   @SideOnly(Side.CLIENT)
   public static boolean inPatreonClubClient(EntityPlayer player) {
      return stats != null && !DisplayEntity.isInanimate(player) && stats.patreonClub.contains(SHClientUtils.getDisguisedUUID(player));
   }

   public static boolean inPatreonClub(EntityPlayer player) {
      return stats != null && stats.patreonClub.contains(player.func_110124_au().toString());
   }

   @SideOnly(Side.CLIENT)
   public static boolean isConquestTop(EntityPlayer player) {
      return stats != null && !DisplayEntity.isInanimate(player) && stats.conquestTop.equals(SHClientUtils.getDisguisedUUID(player));
   }

   @SideOnly(Side.CLIENT)
   public static int getConquestRanking(EntityPlayer player, RewardHelper.Ranking ranking) {
      return stats != null && !DisplayEntity.isInanimate(player) ? stats.getConquestRanking(SHClientUtils.getDisguisedUUID(player), ranking) : 0;
   }

   @SideOnly(Side.CLIENT)
   public static boolean hasConquestRanking(EntityPlayer player) {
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
