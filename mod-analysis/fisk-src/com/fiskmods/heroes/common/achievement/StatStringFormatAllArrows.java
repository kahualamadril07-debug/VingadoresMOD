package com.fiskmods.heroes.common.achievement;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.type.DataManager;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.stats.IStatStringFormat;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;

@SideOnly(Side.CLIENT)
public enum StatStringFormatAllArrows implements IStatStringFormat {
   INSTANCE;

   private final Minecraft mc = Minecraft.func_71410_x();

   StatStringFormatAllArrows() {
   }

   public String func_74535_a(String s) {
      if (this.mc.field_71439_g != null) {
         int amount = DataManager.getArrowsCollected(this.mc.field_71439_g);
         int total = SHPlayerData.getData(this.mc.field_71439_g).arrowCollection.values().stream().reduce(0, Integer::sum);
         int progress = MathHelper.func_76141_d((float)total / (DataManager.serverArrows * 32) * 100.0F);
         s = s
            + "\n\n"
            + StatCollector.func_74837_a(SHAchievements.ALL_ARROWS.field_75975_e + ".progress", new Object[]{progress, amount, DataManager.serverArrows});
      }

      return s;
   }
}
