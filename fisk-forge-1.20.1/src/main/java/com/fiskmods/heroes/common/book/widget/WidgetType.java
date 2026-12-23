package com.fiskmods.heroes.common.book.widget;

import com.fiskmods.heroes.client.texture.LazyCachedImage;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.common.book.Book;
import java.awt.Dimension;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingManager;
import net.minecraft.world.item.crafting.IRecipe;
import net.minecraft.world.item.crafting.ShapedRecipes;
import net.minecraft.world.item.crafting.ShapelessRecipes;
import net.minecraftforge.registries.ShapedOreRecipe;
import net.minecraftforge.registries.ShapelessOreRecipe;

public enum WidgetType {
   UNKNOWN,
   ITEM(18, 18) {
      @Override
      public void initType(Widget widget) {
         List<ItemStack> list = new ArrayList<>();
         ItemStack stack = Book.parseItem((String)widget.type.handleObject(widget, this));
         if (stack != null) {
            Item item = stack.getItem();
            if (item.getHasSubtypes()) {
               List<Integer> addedMetas = new ArrayList<>();
               List<ItemStack> list1 = new ArrayList<>();
               item.getSubItems(item, item.getCreativeTab(), list1);

               for (ItemStack stack1 : list1) {
                  if (stack.getMetadata() == 32767) {
                     if (!addedMetas.contains(stack1.getMetadata())) {
                        list.add(stack1);
                        addedMetas.add(stack1.getMetadata());
                     }
                  } else if (stack.getMetadata() == stack1.getMetadata()) {
                     list.add(stack1);
                  }
               }
            } else {
               stack.setMetadata(Math.max(stack.getMetadata(), 0));
               list.add(stack);
            }
         }

         widget.stacks = new ItemStack[][]{list.toArray(new ItemStack[list.size()])};
      }
   },
   RECIPE(113, 60) {
      @Override
      public void initType(Widget widget) {
         ItemStack stack = Book.parseItem((String)widget.type.handleObject(widget, this));
         if (stack != null) {
            if (RECIPE_CACHE.containsKey(stack)) {
               widget.stacks = RECIPE_CACHE.get(stack);
            } else {
               List<IRecipe> recipes = CraftingManager.getInstance().getRecipeList();
               List<ItemStack[]> list = new ArrayList<>();

               for (IRecipe recipe : recipes) {
                  ItemStack output = recipe.getRecipeOutput();
                  if (output != null
                     && output.getItem() == stack.getItem()
                     && (stack.getMetadata() == 32767 || output.getMetadata() == stack.getMetadata())) {
                     ItemStack[] stacks = new ItemStack[10];
                     if (recipe instanceof ShapedRecipes) {
                        ShapedRecipes shapedRecipe = (ShapedRecipes)recipe;

                        for (int i = 0; i < Math.min(stacks.length, shapedRecipe.recipeItems.length); i++) {
                           stacks[i] = shapedRecipe.recipeItems[i];
                        }

                        stacks[9] = output;
                        list.add(stacks);
                     } else if (recipe instanceof ShapelessRecipes) {
                        ShapelessRecipes shapelessRecipe = (ShapelessRecipes)recipe;

                        for (int i = 0; i < Math.min(stacks.length, shapelessRecipe.recipeItems.size()); i++) {
                           int j = STACK_ORDER[i][0];
                           int k = STACK_ORDER[i][1];
                           stacks[k * 3 + j] = (ItemStack)shapelessRecipe.recipeItems.get(i);
                        }

                        stacks[9] = output;
                        list.add(stacks);
                     } else if (recipe instanceof ShapedOreRecipe) {
                        ShapedOreRecipe shapedRecipe = (ShapedOreRecipe)recipe;

                        for (int i = 0; i < Math.min(stacks.length, shapedRecipe.getRecipeSize()); i++) {
                           Object obj = shapedRecipe.getInput()[i];
                           if (obj instanceof ItemStack) {
                              stacks[i] = (ItemStack)obj;
                           } else if (obj instanceof List) {
                              stacks[i] = (ItemStack)((List)obj).get(0);
                           }
                        }

                        stacks[9] = output;
                        list.add(stacks);
                     } else if (recipe instanceof ShapelessOreRecipe) {
                        ShapelessOreRecipe shapelessRecipe = (ShapelessOreRecipe)recipe;

                        for (int i = 0; i < Math.min(stacks.length, shapelessRecipe.getRecipeSize()); i++) {
                           Object obj = shapelessRecipe.getInput().get(i);
                           int j = STACK_ORDER[i][0];
                           int k = STACK_ORDER[i][1];
                           if (obj instanceof ItemStack) {
                              stacks[k * 3 + j] = (ItemStack)obj;
                           } else if (obj instanceof List) {
                              stacks[k * 3 + j] = (ItemStack)((List)obj).get(0);
                           }
                        }

                        stacks[9] = output;
                        list.add(stacks);
                     }
                  }
               }

               for (IManualRecipe recipe : WidgetType.MANUAL_RECIPES) {
                  ItemStack output = recipe.getRecipeOutput();
                  if (output != null
                     && output.getItem() == stack.getItem()
                     && (stack.getMetadata() == 32767 || output.getMetadata() == stack.getMetadata())) {
                     ItemStack[] stacks = new ItemStack[10];
                     recipe.putStacks(output, stacks);
                     stacks[9] = output;
                     list.add(stacks);
                     break;
                  }
               }

               widget.stacks = list.toArray(new ItemStack[list.size()][]);
               RECIPE_CACHE.put(stack, widget.stacks);
            }
         }
      }
   },
   IMAGE(0, 0, false) {
      @Override
      public void initType(Widget widget) {
         LazyCachedImage.getOrLoad((String)widget.type.handleObject(widget, this));
      }

      @Override
      public Dimension getSize(Widget widget) {
         return TextureHelper.getImageSize((String)widget.type.handleObject(widget, this));
      }
   },
   TEXT(0, 0, false) {
      @Override
      public Dimension getSize(Widget widget) {
         return new Dimension(
            Minecraft.getMinecraft().fontRendererObj.getStringWidth((String)widget.type.handleObject(widget, this)),
            Minecraft.getMinecraft().fontRendererObj.FONT_HEIGHT
         );
      }

      @Override
      public float scale(Widget widget, WidgetType type) {
         return 1.0F;
      }
   },
   ITEMLINK(0, 0, false) {
      @Override
      public boolean handleType(WidgetType type) {
         return type == ITEM || type == TEXT;
      }

      @Override
      public Object handleObject(Widget widget, WidgetType type) {
         if (type == TEXT && widget.stacks.length > 0 && widget.stacks[0].length > 0) {
            ItemStack stack = widget.stacks[0][0];
            return String.format("<link=%s>%s</link>", stack.getUnlocalizedName(), stack.getDisplayName());
         } else {
            return widget.value;
         }
      }

      @Override
      public Point offset(Widget widget, WidgetType type) {
         return type == TEXT
            ? new Point(Math.round(12.0F * widget.scale), Math.round(Minecraft.getMinecraft().fontRendererObj.FONT_HEIGHT / 2 * (widget.scale - 1.0F)))
            : WidgetType.OFFSET_ZERO;
      }

      @Override
      public float scale(Widget widget, WidgetType type) {
         return type == ITEM ? widget.scale * 0.5F : 1.0F;
      }
   };

   private static final Point OFFSET_ZERO = new Point();
   private static final List<IManualRecipe> MANUAL_RECIPES = new ArrayList<>();
   public static final Map<ItemStack, ItemStack[][]> RECIPE_CACHE = new HashMap<>();
   public static final int[][] STACK_ORDER = new int[][]{{0, 0}, {1, 0}, {0, 1}, {1, 1}, {0, 2}, {1, 2}, {2, 0}, {2, 1}, {2, 2}};
   private Dimension size;
   public final boolean backgroundDefault;
   public final float scaleDefault;

   WidgetType(int width, int height, boolean background, float scale) {
      this.size = new Dimension(width, height);
      this.backgroundDefault = background;
      this.scaleDefault = scale;
   }

   WidgetType(int width, int height, boolean background) {
      this(width, height, background, 1.0F);
   }

   WidgetType(int width, int height, float scale) {
      this(width, height, true, scale);
   }

   WidgetType(int width, int height) {
      this(width, height, 1.0F);
   }

   WidgetType() {
      this(0, 0);
   }

   public void initType(Widget widget) {
   }

   public Dimension getSize(Widget widget) {
      return this.size;
   }

   public boolean handleType(WidgetType type) {
      return type == this;
   }

   public Object handleObject(Widget widget, WidgetType type) {
      return widget.value;
   }

   public Point offset(Widget widget, WidgetType type) {
      return OFFSET_ZERO;
   }

   public float scale(Widget widget, WidgetType type) {
      return this.scaleDefault * widget.scale;
   }

   public static WidgetType get(String name) {
      WidgetType type = valueOf(name.toUpperCase(Locale.ROOT));
      return type != null ? type : UNKNOWN;
   }

   public static void registerManualRecipe(IManualRecipe recipe) {
      MANUAL_RECIPES.add(recipe);
   }
}
