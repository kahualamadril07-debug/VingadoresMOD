package com.fiskmods.heroes.common.data.type;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.arrow.IArrowData;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.network.MessageAddArrowToEntity;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import java.util.Set;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;

public class DataManager {
   public static int serverArrows = ArrowType.REGISTRY.getKeys().size();

   public DataManager() {
   }

   public static double getVelocity(Player player) {
      if (player.ticksExisted == 0) {
         player.lastTickPosX = player.posX;
         player.lastTickPosY = player.posY;
         player.lastTickPosZ = player.posZ;
      }

      double diffX = player.posX - player.lastTickPosX;
      double diffY = player.posY - player.lastTickPosY;
      double diffZ = player.posZ - player.lastTickPosZ;
      double blocksMoved = Math.sqrt(diffX * diffX + diffY * diffY + diffZ * diffZ);
      return blocksMoved / 50.0 * 60.0 * 60.0;
   }

   public static Set<IArrowData> getArrowsInEntity(LivingEntity entity) {
      return SHEntityData.getData(entity).arrowsInEntity;
   }

   public static void addArrowToEntity(LivingEntity entity, ArrowType<EntityTrickArrow> type, EntityTrickArrow arrow) {
      IArrowData data = type.getDataFactory().apply(type, arrow);
      if (data != null) {
         getArrowsInEntity(entity).add(data);
         if (!entity.worldObj.isRemote) {
            SHNetworkManager.wrapper.sendToDimension(new MessageAddArrowToEntity(entity, arrow), arrow.dimension);
         }
      }
   }

   public static int speedXpBarCap(Player player) {
      return 20 + (int)(6.0F * Mth.sqrt_float(Vars.SPEED_EXPERIENCE_LEVEL.get(player).byteValue()));
   }

   public static void addSpeedExperience(Player player, int amount) {
      byte speedExperienceLevel = Vars.SPEED_EXPERIENCE_LEVEL.get(player);
      int speedExperienceTotal = Vars.SPEED_EXPERIENCE_TOTAL.get(player);
      float speedExperience = Vars.SPEED_EXPERIENCE_BAR.get(player);
      int j = Integer.MAX_VALUE - speedExperienceTotal;
      if (amount > j) {
         amount = j;
      }

      if (speedExperienceLevel < 30) {
         speedExperience += (float)amount / speedXpBarCap(player);
         speedExperienceTotal += amount;

         while (speedExperience >= 1.0F) {
            speedExperience = (speedExperience - 1.0F) * speedXpBarCap(player);
            addSpeedExperienceLevel(player, 1);
            speedExperience /= speedXpBarCap(player);
         }
      }

      Vars.SPEED_EXPERIENCE_LEVEL.clamp(player, (byte)0, (byte)30).sync();
      Vars.SPEED_EXPERIENCE_TOTAL.set(player, Math.max(speedExperienceTotal, 0)).sync();
      Vars.SPEED_EXPERIENCE_BAR.set(player, speedExperience).sync();
   }

   public static void addSpeedExperienceLevel(Player player, int amount) {
      byte speedExperienceLevel = Vars.SPEED_EXPERIENCE_LEVEL.get(player);
      int speedExperienceTotal = Vars.SPEED_EXPERIENCE_TOTAL.get(player);
      float speedExperience = Vars.SPEED_EXPERIENCE_BAR.get(player);
      if (speedExperienceLevel < 30 || amount < 0) {
         speedExperienceLevel = (byte)(speedExperienceLevel + amount);
         if (speedExperienceLevel < 0) {
            speedExperienceLevel = 0;
            speedExperience = 0.0F;
            speedExperienceTotal = 0;
         }

         if (amount > 0 && Vars.SPEED_LEVEL_UP_COOLDOWN.get(player).intValue() < player.ticksExisted - 20.0F) {
            float f = speedExperienceLevel > 30 ? 1.0F : speedExperienceLevel / 30.0F;
            player.worldObj.playSoundAtEntity(player, "random.levelup", f * 0.75F, 1.0F);
            Vars.SPEED_LEVEL_UP_COOLDOWN.set(player, player.ticksExisted);
         }
      }

      Vars.SPEED_EXPERIENCE_LEVEL.set(player, (byte)Mth.clamp_int(speedExperienceLevel, 0, 30)).sync();
      Vars.SPEED_EXPERIENCE_TOTAL.set(player, Math.max(speedExperienceTotal, 0)).sync();
      Vars.SPEED_EXPERIENCE_BAR.set(player, speedExperience).sync();
   }

   public static int getArrowsCollected(Player player) {
      return (int)SHPlayerData.getData(player).arrowCollection.entrySet().stream().filter(e -> e.getValue() >= 32).count();
   }
}
