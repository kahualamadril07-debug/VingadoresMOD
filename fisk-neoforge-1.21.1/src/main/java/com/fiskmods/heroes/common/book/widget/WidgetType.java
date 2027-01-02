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
import net.minecraft.client.gui.Font;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLEnvironment;

/** Port fiel de WidgetType (1.7.10): tipos de widget do livro, com initType integral.
 *  NOTA (1.21.1): receitas via RecipeManager moderno (getAllRecipesFor + getResultItem);
 *  ShapedOreRecipe e ShapelessOreRecipe do Forge 1.7 nao existem no vanilla moderno —
 *  Ingredient ja encapsula as alternativas (getItems()[0], como o List.get(0) das ore);
 *  ITEM: hasSubtypes e getSubItems (metadata 1.7) sem equivalente moderno — itens
 *  IItemListEntry usam getListItems, os demais o stack padrao (mesma via de IPageParser);
 *  chamadas de cliente (font, textura, RecipeManager do nivel cliente) isoladas em
 *  helpers OnlyIn com guarda de dist (molde F7g), pois WidgetType carrega dos dois lados
 *  via Widget.Adapter do Gson. */
public enum WidgetType {
   UNKNOWN,
   ITEM(18, 18) {
      @Override
      public void initType(Widget widget) {
         List<ItemStack> list = new ArrayList<>();
         ItemStack stack = Book.parseItem((String) widget.type.handleObject(widget, this));
         if (stack != null) {
            // NOTA (1.21.1): sem hasSubtypes/getSubItems (subtipos por metadata 1.7) — ver nota da classe
            if (stack.getItem() instanceof IItemListEntry) {
               ((IItemListEntry) stack.getItem()).getListItems(stack.getItem(), null, list);
            } else {
               list.add(stack);
            }
         }

         widget.stacks = new ItemStack[][] {list.toArray(new ItemStack[list.size()])};
      }
   },
   RECIPE(113, 60) {
      @Override
      public void initType(Widget widget) {
         ItemStack stack = Book.parseItem((String) widget.type.handleObject(widget, this));
         if (stack != null) {
            if (RECIPE_CACHE.containsKey(stack)) {
               widget.stacks = RECIPE_CACHE.get(stack);
            } else {
               List<ItemStack[]> list = new ArrayList<>();
               RegistryAccess registries = clientRegistryAccess();

               if (registries != null) {
                  for (RecipeHolder<?> holder : clientCraftingRecipes()) {
                     ItemStack output = holder.value().getResultItem(registries);
                     if (output != null && output.getItem() == stack.getItem()) {
                        ItemStack[] stacks = new ItemStack[10];
                        if (holder.value() instanceof ShapedRecipe shaped) {
                           for (int i = 0; i < Math.min(stacks.length, shaped.getIngredients().size()); i++) {
                              stacks[i] = firstItem(shaped.getIngredients().get(i));
                           }

                           stacks[9] = output;
                           list.add(stacks);
                        } else if (holder.value() instanceof ShapelessRecipe shapeless) {
                           for (int i = 0; i < Math.min(stacks.length, shapeless.getIngredients().size()); i++) {
                              int j = STACK_ORDER[i][0];
                              int k = STACK_ORDER[i][1];
                              stacks[k * 3 + j] = firstItem(shapeless.getIngredients().get(i));
                           }

                           stacks[9] = output;
                           list.add(stacks);
                        }
                        // NOTA (1.21.1): ramos ShapedOreRecipe/ShapelessOreRecipe (Forge 1.7) sem equivalente vanilla
                     }
                  }
               }

               for (IManualRecipe recipe : MANUAL_RECIPES) {
                  ItemStack output = recipe.getRecipeOutput();
                  if (output != null && output.getItem() == stack.getItem()) {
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
         clientLoadImage((String) widget.type.handleObject(widget, this));
      }

      @Override
      public Dimension getSize(Widget widget) {
         return clientImageSize((String) widget.type.handleObject(widget, this));
      }
   },
   TEXT(0, 0, false) {
      @Override
      public Dimension getSize(Widget widget) {
         return clientTextSize((String) widget.type.handleObject(widget, this));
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
         if (type == TEXT && widget.stacks != null && widget.stacks.length > 0 && widget.stacks[0] != null && widget.stacks[0].length > 0 && widget.stacks[0][0] != null) {
            ItemStack stack = widget.stacks[0][0];
            // fiel: func_77977_a (getDisplayName) + func_82833_r (getItemStackDisplayName) do 1.7
            return String.format("<link=%s>%s</link>", stack.getHoverName().getString(), stack.getItem().getName(stack).getString());
         } else {
            return widget.value;
         }
      }

      @Override
      public Point offset(Widget widget, WidgetType type) {
         return type == TEXT ? clientItemLinkOffset(widget) : OFFSET_ZERO;
      }

      @Override
      public float scale(Widget widget, WidgetType type) {
         return type == ITEM ? widget.scale * 0.5F : 1.0F;
      }
   };

   private static final Point OFFSET_ZERO = new Point();
   private static final List<IManualRecipe> MANUAL_RECIPES = new ArrayList<>();
   public static final Map<ItemStack, ItemStack[][]> RECIPE_CACHE = new HashMap<>();
   public static final int[][] STACK_ORDER = new int[][] {{0, 0}, {1, 0}, {0, 1}, {1, 1}, {0, 2}, {1, 2}, {2, 0}, {2, 1}, {2, 2}};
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

   // ---- helpers de cliente (molde F7g: guarda de dist + impl OnlyIn) ----

   private static Dimension clientTextSize(String s) {
      return FMLEnvironment.dist.isClient() ? clientTextSizeClient(s) : new Dimension(0, 0);
   }

   @OnlyIn(Dist.CLIENT)
   private static Dimension clientTextSizeClient(String s) {
      Font font = Minecraft.getInstance().font;
      return new Dimension(font.width(s), font.lineHeight);
   }

   private static Point clientItemLinkOffset(Widget widget) {
      return FMLEnvironment.dist.isClient() ? clientItemLinkOffsetClient(widget) : OFFSET_ZERO;
   }

   @OnlyIn(Dist.CLIENT)
   private static Point clientItemLinkOffsetClient(Widget widget) {
      Font font = Minecraft.getInstance().font;
      return new Point(Math.round(12.0F * widget.scale), Math.round(font.lineHeight / 2 * (widget.scale - 1.0F)));
   }

   private static List<RecipeHolder<?>> clientCraftingRecipes() {
      return FMLEnvironment.dist.isClient() ? clientCraftingRecipesClient() : new ArrayList<>();
   }

   @OnlyIn(Dist.CLIENT)
   private static List<RecipeHolder<?>> clientCraftingRecipesClient() {
      Minecraft mc = Minecraft.getInstance();
      if (mc == null || mc.level == null) {
         return new ArrayList<>();
      }

      return new ArrayList<>(mc.level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING));
   }

   private static RegistryAccess clientRegistryAccess() {
      return FMLEnvironment.dist.isClient() ? clientRegistryAccessClient() : null;
   }

   @OnlyIn(Dist.CLIENT)
   private static RegistryAccess clientRegistryAccessClient() {
      Minecraft mc = Minecraft.getInstance();
      return mc == null || mc.level == null ? null : mc.level.registryAccess();
   }

   private static void clientLoadImage(String path) {
      if (FMLEnvironment.dist.isClient()) {
         clientLoadImageClient(path);
      }
   }

   @OnlyIn(Dist.CLIENT)
   private static void clientLoadImageClient(String path) {
      LazyCachedImage.getOrLoad(path);
   }

   private static Dimension clientImageSize(String path) {
      return FMLEnvironment.dist.isClient() ? clientImageSizeClient(path) : new Dimension(0, 0);
   }

   @OnlyIn(Dist.CLIENT)
   private static Dimension clientImageSizeClient(String path) {
      return TextureHelper.getImageSize(path);
   }

   private static ItemStack firstItem(Ingredient ingredient) {
      if (ingredient != null) {
         ItemStack[] items = ingredient.getItems();
         if (items != null && items.length > 0 && items[0] != null) {
            return items[0].copy();
         }
      }

      return ItemStack.EMPTY;
   }
}
