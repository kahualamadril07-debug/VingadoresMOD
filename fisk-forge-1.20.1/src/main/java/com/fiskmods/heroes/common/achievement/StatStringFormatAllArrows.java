package com.fiskmods.heroes.common.achievement;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.compat.IStatStringFormat;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.common.compat.I18n;

@SideOnly(Side.CLIENT)
public enum StatStringFormatAllArrows implements IStatStringFormat {
   INSTANCE;

   private final Minecraft mc = Minecraft.getInstance();

   StatStringFormatAllArrows() {
   }

   public String formatString(String s) {
      if (this.mc.player != null) {
         int amount = DataManager.getArrowsCollected(this.mc.player);
         int total = SHPlayerData.getData(this.mc.player).arrowCollection.values().stream().reduce(0, Integer::sum);
         int progress = Mth.floor((float)total / (DataManager.serverArrows * 32) * 100.0F);
         s = s
            + "\n\n"
            + Language.translateToLocalFormatted(SHAchievements.ALL_ARROWS.statId + ".progress", new Object[]{progress, amount, DataManager.serverArrows});
      }

      return s;
   }
}
