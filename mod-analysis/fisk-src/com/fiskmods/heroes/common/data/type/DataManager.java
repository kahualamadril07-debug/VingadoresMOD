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
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public class DataManager {
   public static int serverArrows = ArrowType.REGISTRY.func_148742_b().size();

   public DataManager() {
   }

   public static double getVelocity(EntityPlayer player) {
      if (player.field_70173_aa == 0) {
         player.field_70142_S = player.field_70165_t;
         player.field_70137_T = player.field_70163_u;
         player.field_70136_U = player.field_70161_v;
      }

      double diffX = player.field_70165_t - player.field_70142_S;
      double diffY = player.field_70163_u - player.field_70137_T;
      double diffZ = player.field_70161_v - player.field_70136_U;
      double blocksMoved = Math.sqrt(diffX * diffX + diffY * diffY + diffZ * diffZ);
      return blocksMoved / 50.0 * 60.0 * 60.0;
   }

   public static Set<IArrowData> getArrowsInEntity(EntityLivingBase entity) {
      return SHEntityData.getData(entity).arrowsInEntity;
   }

   public static void addArrowToEntity(EntityLivingBase entity, ArrowType<EntityTrickArrow> type, EntityTrickArrow arrow) {
      IArrowData data = type.getDataFactory().apply(type, arrow);
      if (data != null) {
         getArrowsInEntity(entity).add(data);
         if (!entity.field_70170_p.field_72995_K) {
            SHNetworkManager.wrapper.sendToDimension(new MessageAddArrowToEntity(entity, arrow), arrow.field_71093_bK);
         }
      }
   }

   public static int speedXpBarCap(EntityPlayer player) {
      return 20 + (int)(6.0F * MathHelper.func_76129_c(Vars.SPEED_EXPERIENCE_LEVEL.get(player).byteValue()));
   }

   public static void addSpeedExperience(EntityPlayer player, int amount) {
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

   public static void addSpeedExperienceLevel(EntityPlayer player, int amount) {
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

         if (amount > 0 && Vars.SPEED_LEVEL_UP_COOLDOWN.get(player).intValue() < player.field_70173_aa - 20.0F) {
            float f = speedExperienceLevel > 30 ? 1.0F : speedExperienceLevel / 30.0F;
            player.field_70170_p.func_72956_a(player, "random.levelup", f * 0.75F, 1.0F);
            Vars.SPEED_LEVEL_UP_COOLDOWN.set(player, player.field_70173_aa);
         }
      }

      Vars.SPEED_EXPERIENCE_LEVEL.set(player, (byte)MathHelper.func_76125_a(speedExperienceLevel, 0, 30)).sync();
      Vars.SPEED_EXPERIENCE_TOTAL.set(player, Math.max(speedExperienceTotal, 0)).sync();
      Vars.SPEED_EXPERIENCE_BAR.set(player, speedExperience).sync();
   }

   public static int getArrowsCollected(EntityPlayer player) {
      return (int)SHPlayerData.getData(player).arrowCollection.entrySet().stream().filter(e -> e.getValue() >= 32).count();
   }
}
