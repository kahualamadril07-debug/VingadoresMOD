package com.fiskmods.heroes.common.achievement;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.proxy.CommonProxy;
import com.fiskmods.heroes.util.SHFormatHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraft.util.EnumChatFormatting;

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
         x + (parent != null ? parent.field_75993_a : 0),
         y + (parent != null ? parent.field_75991_b : 0),
         display,
         parent
      );
      this.func_75971_g();
      if (parent == null) {
         this.func_75966_h();
      }

      CommonProxy.ACHIEVEMENTS.put(this.field_75975_e, this);
      SHAchievements.PAGE.getAchievements().add(this);
   }

   @SideOnly(Side.CLIENT)
   public String func_75989_e() {
      StringBuilder s = new StringBuilder(super.func_75989_e());
      if (VANITY_UNLOCKS.values().contains(this)) {
         s.append("\n\n" + I18n.func_135052_a("achievement.fiskheroes.vanity", new Object[0]));
         VANITY_UNLOCKS.entrySet()
            .stream()
            .filter(e -> e.getValue() == this)
            .forEach(e -> s.append("\n" + EnumChatFormatting.YELLOW + SHFormatHelper.formatHero(e.getKey())));
      }

      return s.toString();
   }
}
