package com.fiskmods.heroes.common.achievement;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.proxy.CommonProxy;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.Achievement;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

public class AchievementSH extends Achievement {
   public static final BackupMap<HeroIteration, AchievementSH> VANITY_UNLOCKS = new BackupMap<>();

   public AchievementSH(String name, int x, int y, Block display, Achievement parent) {
      this(name, x, y, new ItemStack(display), parent);
   }

   public AchievementSH(String name, int x, int y, Item display, Achievement parent) {
      this(name, x, y, new ItemStack(display), parent);
   }

   public AchievementSH(String name, int x, int y, ItemStack display, Achievement parent) {
      super(
         "achievement.fiskheroes." + name,
         "fiskheroes." + name,
         x + (parent != null ? parent.displayColumn : 0),
         y + (parent != null ? parent.displayRow : 0),
         display,
         parent
      );
      this.registerStat();
      if (parent == null) {
         this.initIndependentStat();
      }

      CommonProxy.ACHIEVEMENTS.put(this.statId, this);
      SHAchievements.PAGE.getAchievements().add(this);
   }

   @SideOnly(Side.CLIENT)
   public String getDescription() {
      StringBuilder s = new StringBuilder(super.getDescription());
      if (VANITY_UNLOCKS.values().contains(this)) {
         s.append("\n\n" + I18n.format("achievement.fiskheroes.vanity", new Object[0]));
         VANITY_UNLOCKS.entrySet()
            .stream()
            .filter(e -> e.getValue() == this)
            .forEach(e -> s.append("\n" + EnumChatFormatting.YELLOW + SHFormatHelper.formatHero(e.getKey())));
      }

      return s.toString();
   }
}
