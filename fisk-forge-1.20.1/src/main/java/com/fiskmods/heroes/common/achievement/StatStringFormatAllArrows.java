package com.fiskmods.heroes.common.achievement;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.stats.StatFormatter;
import net.minecraft.util.Mth;
import net.minecraft.client.resources.language.I18n;

@SideOnly(Side.CLIENT)
public enum StatStringFormatAllArrows implements IStatStringFormat {
   INSTANCE;

   private final Minecraft mc = Minecraft.getMinecraft();

   StatStringFormatAllArrows() {
   }

   public String formatString(String s) {
      if (this.mc.thePlayer != null) {
         int amount = DataManager.getArrowsCollected(this.mc.thePlayer);
         int total = SHPlayerData.getData(this.mc.thePlayer).arrowCollection.values().stream().reduce(0, Integer::sum);
         int progress = Mth.floor_float((float)total / (DataManager.serverArrows * 32) * 100.0F);
         s = s
            + "\n\n"
            + Language.translateToLocalFormatted(SHAchievements.ALL_ARROWS.statId + ".progress", new Object[]{progress, amount, DataManager.serverArrows});
      }

      return s;
   }
}
