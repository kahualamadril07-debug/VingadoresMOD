package com.fiskmods.heroes.nei;

import com.fiskmods.heroes.client.compat.GuiDraw;
import com.fiskmods.heroes.common.compat.PositionedStack;
import com.fiskmods.heroes.common.compat.GuiRecipe;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler.CachedRecipe;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler.RecipeTransferRect;
import com.fiskmods.heroes.client.gui.GuiBulletPress;
import com.fiskmods.heroes.common.bullet.BulletCasing;
import com.fiskmods.heroes.common.bullet.BulletComponentRegistry;
import com.fiskmods.heroes.common.bullet.BulletPropellant;
import com.fiskmods.heroes.common.bullet.BulletTip;
import com.fiskmods.heroes.common.bullet.modifier.BulletModifier;
import com.fiskmods.heroes.common.item.ItemBullet;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import com.fiskmods.heroes.client.compat.GuiContainer;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.I18n;

public abstract class RecipeHandlerBulletComponent<T extends BulletComponentRegistry.BulletComponent<T>> extends TemplateRecipeHandler {
   public RecipeHandlerBulletComponent() {
   }

   public abstract BulletComponentRegistry<T> registry();

   public abstract void addStats(List<String> var1, T var2);

   public void loadTransferRects() {
      this.transferRects.add(new RecipeTransferRect(new Rectangle(71, 10, 24, 18), "bullet_component", new Object[0]));
   }

   public Class<? extends GuiContainer> getGuiClass() {
      return GuiBulletPress.class;
   }

   public List<String> handleTooltip(GuiRecipe gui, List<String> currenttip, int recipe) {
      return currenttip;
   }

   public boolean mouseClicked(GuiRecipe gui, int button, int recipe) {
      return false;
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("bullet_component")) {
         this.registry().forEach(t -> this.arecipes.add(new RecipeHandlerBulletComponent.ComponentPair((T)t)));
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      RecipeHandlerBulletComponent<T>.ComponentPair pair = null;

      for (T t : this.registry()) {
         RecipeHandlerBulletComponent<T>.ComponentPair recipe = new RecipeHandlerBulletComponent.ComponentPair(t);
         if (t.getItem() == ingredient.getItem()) {
            pair = recipe;
         } else {
            this.arecipes.add(recipe);
         }
      }

      if (pair != null) {
         this.arecipes.add(0, pair);
      } else {
         this.arecipes.clear();
      }
   }

   public int recipiesPerPage() {
      return 1;
   }

   public String getGuiTexture() {
      return "missingno";
   }

   public String getRecipeName() {
      return Language.translateToLocal("recipe." + this.getOverlayIdentifier());
   }

   public void drawBackground(int recipe) {
      RecipeHandlerBulletComponent<T>.ComponentPair pair = (RecipeHandlerBulletComponent.ComponentPair)this.arecipes.get(recipe);
      if (pair != null) {
         int c1 = -11184811;
         int c2 = -14606047;
         int w = 8 + GuiDraw.getStringWidth(pair.component.getLocalizedName());
         int y = 5;
         GuiDraw.renderGradientBackground(5, 3, 18, 18, c1, 0);
         GuiDraw.fill(23, y - 2, w - 1, 12, c1);
         GuiDraw.fill(23, y - 1, w, 10, c2);
         if (!pair.stats.isEmpty()) {
            int h = 8 + 10 * pair.stats.size();
            int x = 2;
            y += 22;
            int var9 = 162;
            GuiDraw.fill(x + 1, y, var9 - 2, h, c1);
            GuiDraw.fill(x, y + 1, var9, h - 2, c1);
            GuiDraw.fill(x + 1, y + 1, var9 - 2, h - 2, c2);
         }
      }
   }

   public void drawForeground(int recipe) {
      RecipeHandlerBulletComponent<T>.ComponentPair pair = (RecipeHandlerBulletComponent.ComponentPair)this.arecipes.get(recipe);
      if (pair != null) {
         int y = 5;
         GuiDraw.drawString(pair.component.getLocalizedName(), 28, y, -1, false);
         if (!pair.stats.isEmpty()) {
            int x = 8;
            y += 27;

            for (int i = 0; i < pair.stats.size(); i++) {
               GuiDraw.drawString(pair.stats.get(i), x, y + i * 10, -5592406, false);
            }
         }
      }
   }

   public static class Casing extends RecipeHandlerBulletComponent<BulletCasing> {
      public Casing() {
      }

      @Override
      public BulletComponentRegistry<BulletCasing> registry() {
         return BulletCasing.REGISTRY;
      }

      public void addStats(List<String> stats, BulletCasing casing) {
         stats.add(
            I18n.format(
               "gui.bullet_press.tolerance",
               new Object[]{ItemBullet.BAR_COLORS[casing.tolerance - 1].toString() + casing.tolerance + ItemBullet.getStrengthString(casing.tolerance)}
            )
         );
         ItemBullet.addFormattedString("tooltip.bullet.damage", casing.damage - 1.0F, stats);
         ItemBullet.addFormattedString("tooltip.bullet.accuracy", casing.accuracy - 1.0F, stats);
         ItemBullet.addFormattedString("tooltip.bullet.range", casing.range - 1.0F, stats);
         if (stats.size() > 1) {
            stats.add(1, "");
         }
      }

      public String getOverlayIdentifier() {
         return "bullet_casing";
      }
   }

   private class ComponentPair extends CachedRecipe {
      private T component;
      private final PositionedStack result;
      private final List<String> stats = new ArrayList<>();

      public ComponentPair(T comp) {
         super(RecipeHandlerBulletComponent.this);
         this.result = new PositionedStack(new ItemStack(comp.getItem(), 1, 32767), 6, 4, true);
         RecipeHandlerBulletComponent.this.addStats(this.stats, this.component = comp);
      }

      public PositionedStack getResult() {
         this.result.setPermutationToRender(RecipeHandlerBulletComponent.this.cycleticks / 20 % this.result.items.length);
         return this.result;
      }
   }

   public static class Propellant extends RecipeHandlerBulletComponent<BulletPropellant> {
      public Propellant() {
      }

      @Override
      public BulletComponentRegistry<BulletPropellant> registry() {
         return BulletPropellant.REGISTRY;
      }

      public void addStats(List<String> stats, BulletPropellant propellant) {
         stats.add(
            I18n.format(
               "gui.bullet_press.power",
               new Object[]{ItemBullet.BAR_COLORS[propellant.power - 1].toString() + propellant.power + ItemBullet.getStrengthString(propellant.power)}
            )
         );
         ItemBullet.addFormattedString("tooltip.bullet.damage", propellant.damage - 1.0F, stats);
         ItemBullet.addFormattedString("tooltip.bullet.range", propellant.range - 1.0F, stats);
         ItemBullet.addFormattedString("tooltip.bullet.speed", propellant.speed - 1.0F, stats);
         ItemBullet.addRecoilString(propellant.getRecoil(), stats);
         if (stats.size() > 1) {
            stats.add(1, "");
         }
      }

      public String getOverlayIdentifier() {
         return "bullet_propellant";
      }
   }

   public static class Tip extends RecipeHandlerBulletComponent<BulletTip> {
      public Tip() {
      }

      @Override
      public BulletComponentRegistry<BulletTip> registry() {
         return BulletTip.REGISTRY;
      }

      public void addStats(List<String> stats, BulletTip tip) {
         ItemBullet.addDamageString(tip.damage, stats);
         if (tip.getModifiers().length > 0) {
            stats.add("");

            for (BulletModifier modifier : tip.getModifiers()) {
               stats.add(modifier.color.toString() + EnumChatFormatting.ITALIC + modifier.getLocalizedName());
               List<String> list = GuiDraw.fontRenderer.listFormattedStringToWidth(modifier.getLocalizedDesc(), 140);

               for (int i = 0; i < list.size(); i++) {
                  stats.add(EnumChatFormatting.ITALIC + (i == 0 ? "- " : "  ") + list.get(i));
               }
            }
         }
      }

      public String getOverlayIdentifier() {
         return "bullet_tip";
      }
   }
}
