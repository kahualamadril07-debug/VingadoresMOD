package com.fiskmods.heroes.common.achievement;

import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.util.SHFormatHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.stats.IStatStringFormat;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;

@SideOnly(Side.CLIENT)
public enum StatStringFormatAllSuits implements IStatStringFormat {
   INSTANCE;

   private final Minecraft mc = Minecraft.func_71410_x();

   StatStringFormatAllSuits() {
   }

   public String func_74535_a(String s) {
      if (this.mc.field_71439_g != null) {
         List<Hero> heroes = FabricatorData.get(this.mc.field_71439_g).getUnlockedSuits().filter(t -> !t.isHidden()).collect(Collectors.toList());
         long max = Hero.REGISTRY.getValues().stream().filter(t -> !t.isHidden() && t.getDomain().equals("fiskheroes")).count();
         int progress = Math.min(MathHelper.func_76141_d(heroes.size() / (float)max * 100.0F), 100);
         String var9 = s
            + "\n\n"
            + (heroes.size() < max ? "" : EnumChatFormatting.GREEN)
            + I18n.func_135052_a(SHAchievements.ALL_SUITS.field_75975_e + ".progress", new Object[]{progress});
         if (heroes.size() < max) {
            if (GuiScreen.func_146272_n()) {
               StringJoiner j = new StringJoiner("\n");
               Hero[] missing = Hero.REGISTRY
                  .getValues()
                  .stream()
                  .filter(t -> !t.isHidden() && t.getDomain().equals("fiskheroes") && !heroes.contains(t))
                  .sorted(Hero.COMPARING_TIER)
                  .toArray(Hero[]::new);
               j.add(I18n.func_135052_a(SHAchievements.ALL_SUITS.field_75975_e + ".missing.shown", new Object[0]) + EnumChatFormatting.RED);

               for (int i = 0; i < Math.min(missing.length, 5); i++) {
                  j.add("- " + SHFormatHelper.formatHero(missing[i].getDefault()));
               }

               if (missing.length > 5) {
                  j.add(
                     EnumChatFormatting.DARK_GRAY
                        + EnumChatFormatting.ITALIC.toString()
                        + I18n.func_135052_a(SHAchievements.ALL_SUITS.field_75975_e + ".missing.more", new Object[]{missing.length - 5})
                        + EnumChatFormatting.RESET
                  );
               }

               s = var9 + "\n\n" + j.toString() + EnumChatFormatting.GRAY;
            } else {
               s = var9
                  + "\n"
                  + EnumChatFormatting.DARK_GRAY
                  + EnumChatFormatting.ITALIC
                  + I18n.func_135052_a(SHAchievements.ALL_SUITS.field_75975_e + ".missing.hidden", new Object[0])
                  + EnumChatFormatting.GRAY;
            }
         } else {
            s = var9 + EnumChatFormatting.GRAY;
         }
      }

      return s;
   }
}
