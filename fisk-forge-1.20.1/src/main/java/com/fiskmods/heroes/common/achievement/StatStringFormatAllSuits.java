package com.fiskmods.heroes.common.achievement;

import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.stats.StatFormatter;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;

@SideOnly(Side.CLIENT)
public enum StatStringFormatAllSuits implements IStatStringFormat {
   INSTANCE;

   private final Minecraft mc = Minecraft.getMinecraft();

   StatStringFormatAllSuits() {
   }

   public String formatString(String s) {
      if (this.mc.thePlayer != null) {
         List<Hero> heroes = FabricatorData.get(this.mc.thePlayer).getUnlockedSuits().filter(t -> !t.isHidden()).collect(Collectors.toList());
         long max = Hero.REGISTRY.getValues().stream().filter(t -> !t.isHidden() && t.getDomain().equals("fiskheroes")).count();
         int progress = Math.min(Mth.floor_float(heroes.size() / (float)max * 100.0F), 100);
         String var9 = s
            + "\n\n"
            + (heroes.size() < max ? "" : EnumChatFormatting.GREEN)
            + I18n.format(SHAchievements.ALL_SUITS.statId + ".progress", new Object[]{progress});
         if (heroes.size() < max) {
            if (GuiScreen.isShiftKeyDown()) {
               StringJoiner j = new StringJoiner("\n");
               Hero[] missing = Hero.REGISTRY
                  .getValues()
                  .stream()
                  .filter(t -> !t.isHidden() && t.getDomain().equals("fiskheroes") && !heroes.contains(t))
                  .sorted(Hero.COMPARING_TIER)
                  .toArray(Hero[]::new);
               j.add(I18n.format(SHAchievements.ALL_SUITS.statId + ".missing.shown", new Object[0]) + EnumChatFormatting.RED);

               for (int i = 0; i < Math.min(missing.length, 5); i++) {
                  j.add("- " + SHFormatHelper.formatHero(missing[i].getDefault()));
               }

               if (missing.length > 5) {
                  j.add(
                     EnumChatFormatting.DARK_GRAY
                        + EnumChatFormatting.ITALIC.toString()
                        + I18n.format(SHAchievements.ALL_SUITS.statId + ".missing.more", new Object[]{missing.length - 5})
                        + EnumChatFormatting.RESET
                  );
               }

               s = var9 + "\n\n" + j.toString() + EnumChatFormatting.GRAY;
            } else {
               s = var9
                  + "\n"
                  + EnumChatFormatting.DARK_GRAY
                  + EnumChatFormatting.ITALIC
                  + I18n.format(SHAchievements.ALL_SUITS.statId + ".missing.hidden", new Object[0])
                  + EnumChatFormatting.GRAY;
            }
         } else {
            s = var9 + EnumChatFormatting.GRAY;
         }
      }

      return s;
   }
}
