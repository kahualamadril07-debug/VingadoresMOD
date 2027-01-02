package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.client.gui.book.PageCharacter;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.common.book.Book;
import com.fiskmods.heroes.common.book.Chapter;
import com.fiskmods.heroes.common.book.Clickable;
import com.fiskmods.heroes.common.book.ClickablePageLink;
import com.fiskmods.heroes.common.book.Page;
import com.fiskmods.heroes.common.book.PageItemList;
import com.fiskmods.heroes.common.book.json.JsonClickable;
import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.common.book.widget.Widget;
import com.fiskmods.heroes.common.book.widget.WidgetType;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.player.EntityBookPlayer;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.network.MessageItemTrigger;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.common.collect.Lists;
import io.netty.buffer.ByteBufOutputStream;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import com.mojang.blaze3d.platform.InputConstants;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import java.lang.reflect.Field;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/**
 * Port fiel de GuiSuperheroesBook (1.7.10): tela do livro de super-herois.
 *
 * <p>NOTAS (1.21.1): GuiScreen vira Screen (initGui-&gt;init, drawScreen-&gt;render com
 * GuiGraphics, onGuiClosed-&gt;removed, doesGuiPauseGame-&gt;isPauseScreen); o fundo
 * (renderBackground) e vazio como no original, que nao desenhava fundo alem da
 * textura do livro, e os widgets sao renderizados pelo super.render ao fim, como o
 * func_73863_a original. O setUnicodeFlag do FontRenderer nao existe mais: todo texto
 * usa drawString sem sombra (o func_78276_b original). O GL imediato (blend,
 * alphaFunc, zLevel, scissor manual) vira o pipeline do GuiGraphics (blit/fill/
 * scissor); os glColor4f do original viram setColor com resets explicitos (o estado
 * de cor vaza entre chamadas no pipeline moderno). O preview 3D de RenderManager
 * vira InventoryScreen.renderEntityInInventory (sem o scissor do Fancy de 1.7). O
 * SHRenderHooks.renderItemIntoGUI nao existe no port: GuiGraphics.renderItem (que,
 * diferentemente do de 1.7, nao tolera stack nulo — guardas onde o original podia
 * passar null). listFormattedStringToWidth e reimplementado (greedy, ciente de
 * codigos §) porque o Font.split moderno trata § como glifo literal. Tooltips usam
 * componentes montados por parser §-&gt;Style (renderTooltip nao aceita String crua).
 * Os cliques de pagina (Mouse.isButtonDown) viram InputConstants.isKeyDown + GLFW.
 */
@OnlyIn(Dist.CLIENT)
public class GuiSuperheroesBook extends Screen {
   public static final ResourceLocation BOOK_TEXTURES = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/gui/metahuman_log.png");
   public static final float CHAPTER_TEXT_SCALE = 1.5F;
   public static final int BOOK_WIDTH = 278;
   public static final int BOOK_HEIGHT = 180;
   public static EntityBookPlayer fakePlayer;
   public final Set<Integer> bookmarks = new TreeSet<>();
   public final ItemStack bookStack;
   public Book book;
   public int currPage;
   private GuiButtonNextPage buttonNextPage;
   private GuiButtonNextPage buttonPreviousPage;
   private Button buttonDone;
   private boolean hasInit = false;
   private boolean leftMouseDown;
   private boolean rightMouseDown;
   private boolean chestOpen;

   // fiel: ItemStack.field_111284_a original (DECIMALFORMAT de 1.7)
   private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");
   // fiel: setCurrentItemOrArmor(4 - var93, ...) — slots 1.7: 4=cabeca, 3=peito, 2=pernas, 1=pes
   private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

   public GuiSuperheroesBook(Player player, ItemStack stack, Book book) {
      super(Component.empty());
      this.bookStack = stack;
      this.book = book;
   }

   @Override
   protected void init() {
      super.init();
      int x = (this.width - 278) / 2;
      int y = 3;
      this.buttonDone = this.addRenderableWidget(
         Button.builder(Component.translatable("gui.done"), button -> this.onClose()).bounds(this.width / 2 - 100, 199, 200, 20).build()
      );
      this.buttonNextPage = this.addRenderableWidget(new GuiButtonNextPage(x + 278 - 46, y + 153, true, this));
      this.buttonPreviousPage = this.addRenderableWidget(new GuiButtonNextPage(x + 22, y + 153, false, this));
      if (this.bookStack.has(DataComponents.CUSTOM_DATA) && !this.hasInit) {
         this.readFromNBT(this.bookStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
         this.hasInit = true;
      }

      this.updateButtons();
   }

   public void updateButtons() {
      this.buttonNextPage.visible = this.currPage < this.book.getTotalPagePairs() - 1;
      this.buttonPreviousPage.visible = this.currPage > 0;
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      boolean result = super.mouseClicked(mouseX, mouseY, button);
      int mx = (int)mouseX;
      int my = (int)mouseY;
      int currPage1 = (this.currPage + 1) * 2 - 1;
      int currPage2 = (this.currPage + 1) * 2;

      for (Page page : this.book.pages) {
         if ((page.pageNumber == currPage1 || page.pageNumber == currPage2) && page.clickables != null && button == 0) {
            for (Clickable clickable : page.clickables) {
               for (Rectangle rect : clickable.bounds) {
                  if (rect.contains(mx, my)) {
                     this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                     clickable.execute(button);
                     break;
                  }
               }
            }
         }
      }

      return result;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   // fiel: original nao desenhava fundo (a textura do livro cobre o centro da tela)
   @Override
   public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
   }

   @Override
   public void removed() {
      super.removed();
      if (this.minecraft.player != null) {
         CompoundTag tag = this.bookStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
         this.writeToNBT(tag);
         this.bookStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
         MessageItemTrigger.IItemDataCallback.sendDataToServer(
            this.bookStack,
            buf -> {
               try {
                  NbtIo.writeCompressed(tag, new ByteBufOutputStream(buf));
               } catch (IOException e) {
                  throw new RuntimeException(e);
               }
            }
         );
      }
   }

   public void readFromNBT(CompoundTag tag) {
      this.currPage = Mth.clamp(tag.getInt("Page"), 0, this.book.getTotalPagePairs());
      if (tag.contains("Bookmarks", Tag.TAG_LIST)) {
         ListTag list = tag.getList("Bookmarks", Tag.TAG_STRING);

         for (int i = 0; i < list.size(); i++) {
            Page page = this.book.getPageFromId(list.getString(i));
            if (page != null) {
               this.bookmarks.add((page.pageNumber - 1) / 2);
            }
         }
      } else if (tag.contains("Bookmarks", Tag.TAG_INT_ARRAY)) {
         int[] aint = tag.getIntArray("Bookmarks");

         for (int pagePair : aint) {
            if (pagePair < this.book.getTotalPagePairs()) {
               this.bookmarks.add(pagePair);
            }
         }

         tag.remove("Bookmarks");
      }
   }

   public void writeToNBT(CompoundTag tag) {
      tag.putInt("Page", this.currPage);
      if (!this.bookmarks.isEmpty()) {
         ListTag list = new ListTag();

         for (int pagePair : this.bookmarks) {
            list.add(StringTag.valueOf(this.book.getPageAt(pagePair * 2 + 1).pageId));
         }

         tag.put("Bookmarks", list);
      }
   }

   @Override
   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      int x = (this.width - 278) / 2;
      int y = 3;
      int currPage1 = (this.currPage + 1) * 2 - 1;
      int currPage2 = (this.currPage + 1) * 2;
      ItemStack hoverItem = null;
      List<String> hoverText = null;
      boolean leftClick = this.isMouseDown(GLFW.GLFW_MOUSE_BUTTON_LEFT) && !this.leftMouseDown;
      boolean rightClick = this.isMouseDown(GLFW.GLFW_MOUSE_BUTTON_RIGHT) && !this.rightMouseDown;
      boolean mousePressed = false;
      this.drawTexturedModalRect(guiGraphics, x, y, 0, 0, 278, 180);
      this.drawString(guiGraphics, currPage1 + "", x + 16, y + 10, 0);
      this.drawString(guiGraphics, currPage2 + "", x - 16 + 278 - this.font.width(currPage2 + ""), y + 10, 0);

      for (Page page : this.book.pages) {
         page.clickables.clear();
         if (page.pageNumber == currPage1 || page.pageNumber == currPage2) {
            String[] header = page.getHeader();
            String text = page instanceof PageCharacter ? "" : this.formatText(page.text);
            boolean isChapter = page instanceof Chapter;
            int left = (page.pageNumber == currPage1 ? x + 16 : x + 146) + (isChapter ? 15 : 0);
            int top = isChapter ? y + 45 : y + 25;
            if (!isNullOrEmpty(header[0])) {
               String s = ChatFormatting.BOLD + this.formatText(header[0]);
               this.drawString(guiGraphics, s, left + 58 - this.font.width(s) / 2, top, 0);
               top += 15;
               if (!isNullOrEmpty(header[1])) {
                  top += 5;
                  s = this.formatText(header[1]);
                  this.drawString(guiGraphics, s, left + 58 - this.font.width(s) / 2, top - 12, 0);
                  top += 5;
               }
            }

            int pageWidth = isChapter ? (int)(this.book.getPageWidth() / 1.5F) - 20 : this.book.getPageWidth();
            int pageHeight = 180 + Math.min(top - y, -29) - top + y;
            List<ChatFormatting> lineColors = new ArrayList<>();
            List<Rectangle> widgetBounds = new ArrayList<>();
            if (!isChapter) {
               if (page instanceof PageCharacter) {
                  PageCharacter pageCharacter = (PageCharacter)page;
                  Hero hero = pageCharacter.hero;
                  if (hero != null) {
                     if (!pageCharacter.stats) {
                        List<ItemStack> armor = new ArrayList<>(Arrays.asList(hero.getDefault().createArmorStacks()));
                        List<ItemStack> equipment = hero.getEquipmentStacks();
                        int i = 0;
                        if (hero.getVersion() != null) {
                           String s = ChatFormatting.ITALIC + I18n.get(hero.getVersion());
                           this.drawString(guiGraphics, s, left + 58 - this.font.width(s) / 2, y + 15, 0);
                        }

                        if (!equipment.isEmpty()) {
                           armor.add(new ItemStack(Items.CHEST));
                           Rectangle rect = new Rectangle(left + 8 + 18, 49 + (armor.size() - equipment.size()) * 18, 18, equipment.size() * 18);
                           this.chestOpen = new Rectangle(left + 8, 49 + (armor.size() - 1) * 18, 18, 18).contains(mouseX, mouseY)
                              || this.chestOpen && rect.contains(mouseX, mouseY);
                           if (this.chestOpen) {
                              guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

                              for (int j = 0; j < equipment.size(); j++) {
                                 guiGraphics.blit(BOOK_TEXTURES, rect.x, rect.y + j * 18, 28, 206, 18, 18, 512, 256);
                              }
                           }
                        }

                        SHRenderHelper.setupRenderItemIntoGUI();

                        for (ItemStack stack : armor) {
                           if (stack != null) {
                              guiGraphics.renderItem(stack, left + 9, 50 + i * 18);
                              if (stack.is(Items.CHEST) && this.chestOpen) {
                                 for (int j = equipment.size() - 1; j >= 0; j--) {
                                    ItemStack stack1 = equipment.get(j);
                                    Rectangle rect = new Rectangle(left + 8 + 18, 49 + (i - j) * 18, 18, 18);
                                    page.clickables.add(new ClickablePageLink(this, this.getPageForItem(stack1)).setBounds(rect));
                                    if (rect.contains(mouseX, mouseY)) {
                                       hoverItem = stack1;
                                    }

                                    guiGraphics.renderItem(stack1, rect.x + 1, rect.y + 1);
                                 }
                              }
                           }

                           i++;
                        }

                        SHRenderHelper.finishRenderItemIntoGUI();
                        if (fakePlayer != null) {
                           fakePlayer.wornSuit = hero.getDefault();

                           for (int var93 = 0; var93 < Math.min(armor.size(), 4); var93++) {
                              ItemStack worn = armor.get(var93);
                              fakePlayer.setItemSlot(ARMOR_SLOTS[var93], worn != null ? worn : ItemStack.EMPTY);
                           }

                           Rectangle rect = new Rectangle(left + pageWidth, top - 5, 80, 0);
                           rect.height = pageHeight + 10;
                           rect.x = rect.x - rect.width;
                           float spin = (fakePlayer.tickCount + partialTicks) * 2.0F * ((float)Math.PI / 180.0F);
                           Quaternionf quaternion = new Quaternionf()
                              .rotateZ((float)Math.PI)
                              .rotateX(10.0F * ((float)Math.PI / 180.0F))
                              .rotateY(spin);
                           // NOTA (1.21.1): renderEntityInInventoryFancy (1.7) nao existe; renderEntityInInventory
                           // desenha a entidade sem scissor — o gesto/spin sao os mesmos do original
                           // (Z invertido, X 10 graus, Y girando com o tick).
                           InventoryScreen.renderEntityInInventory(
                              guiGraphics,
                              (float)(rect.x + rect.width / 2),
                              (float)(rect.y + rect.height),
                              50.0F * fakePlayer.getBbHeight(),
                              new Vector3f(0.0F, fakePlayer.getBbHeight() / 2.0F, 0.0F),
                              quaternion,
                              null,
                              fakePlayer
                           );
                        }
                     } else {
                        List<String> list = new ArrayList<>();
                        list.add(I18n.get("tooltip.suit.tier", hero.getTier().tier));
                        if (!hero.getPowers().isEmpty()) {
                           list.add("");
                        }

                        hero.getPowers()
                           .stream()
                           .sorted()
                           .forEach(t -> list.add(String.format("<link=%s?c=%s>%s</link>", t.getUnlocalizedName(), "DARK_GREEN", t.getLocalizedName())));
                        if (!hero.getPowers().isEmpty()) {
                           list.add("");
                        }

                        page.text = "";
                        hero.getAttributeProfile(fakePlayer)
                           .forEach(
                              t -> {
                                 ArmorAttribute attribute = t.getAttribute();
                                 double d = t.value();
                                 int op = t.operator();
                                 if (d != 0.0 && list.size() <= 1) {
                                    list.add("");
                                 }

                                 if (op == 1 || op == 2) {
                                    d *= 100.0;
                                 }

                                 if (d > 0.0) {
                                    list.add(
                                       ChatFormatting.BLUE
                                          + I18n.get(
                                             "attribute.modifier.plus." + op,
                                             DECIMAL_FORMAT.format(d),
                                             I18n.get("attribute.name." + attribute.func_111108_a())
                                          )
                                    );
                                 } else if (d < 0.0) {
                                    d *= -1.0;
                                    list.add(
                                       ChatFormatting.RED
                                          + I18n.get(
                                             "attribute.modifier.take." + op,
                                             DECIMAL_FORMAT.format(d),
                                             I18n.get("attribute.name." + attribute.func_111108_a())
                                          )
                                    );
                                 }
                              }
                           );

                        for (String s : list) {
                           boolean flag = false;

                           for (ChatFormatting format : ChatFormatting.values()) {
                              if (s.startsWith(format.toString())) {
                                 s = s.substring(2);
                                 lineColors.add(format);
                                 flag = true;
                                 break;
                              }
                           }

                           if (!flag) {
                              lineColors.add(ChatFormatting.RESET);
                           }

                           page.text = page.text + s + "\n";
                        }

                        text = this.formatText(page.text);
                        List<GuiSuperheroesBook.PropertyButton> buttons = new ArrayList<>();
                        int index = 0;

                        for (Hero.Property p : Hero.Property.values()) {
                           if (hero.hasProperty(fakePlayer, p) && (p != Hero.Property.MASK_TOGGLE || !hero.getDefault().disableMask)) {
                              GuiSuperheroesBook.PropertyButton b = new GuiSuperheroesBook.PropertyButton(
                                 p.name().toLowerCase(Locale.ROOT), p.iconIndex, p.dataHook
                              );
                              buttons.add(b);
                              if (p == Hero.Property.MASK_TOGGLE) {
                                 b.onPress = t -> hero.onToggleMask(fakePlayer, t);
                              }
                           }
                        }

                        for (Hero.Toggle t : Hero.Toggle.values()) {
                           if (t.dataHook.legalUpdate(fakePlayer) && hero.isKeyBindEnabled(fakePlayer, t.keybind)) {
                              buttons.add(
                                 new GuiSuperheroesBook.PropertyButton("toggle." + t.name().toLowerCase(Locale.ROOT), t.iconIndex, t.dataHook, t.cooldown)
                              );
                           }
                        }

                        buttons.sort(Comparator.comparing(t -> t.dataHook == null ? 1 : 0));

                        for (GuiSuperheroesBook.PropertyButton button : buttons) {
                           Rectangle rect = new Rectangle(left, top, 13, 13);
                           rect.x = rect.x + (pageWidth - rect.width);
                           rect.y = rect.y + index * (rect.height + 2);
                           boolean hover = (hoverText == null || hoverText.isEmpty())
                              && new Rectangle(rect.x - 1, rect.y - 1, rect.width + 2, rect.height + 2).contains(mouseX, mouseY);
                           boolean pressed = button.dataHook != null && button.dataHook.get(fakePlayer);
                           if (hover) {
                              int i = -1;
                              if (button.cooldown != null && (i = button.cooldown.apply(fakePlayer, hero)) >= 0) {
                                 hoverText = Arrays.asList(
                                    I18n.get("gui.metahuman_log.hero." + button.name), ticksToElapsedTime(i)
                                 );
                              } else {
                                 hoverText = Arrays.asList(I18n.get("gui.metahuman_log.hero." + button.name));
                              }

                              if (leftClick && button.dataHook != null) {
                                 boolean state = !button.dataHook.get(fakePlayer);
                                 if (button.onPress != null) {
                                    button.onPress.accept(state);
                                 }

                                 button.dataHook.set(fakePlayer, state);
                                 mousePressed = true;
                              }
                           }

                           guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                           this.drawTexturedModalRect(
                              guiGraphics,
                              rect.x,
                              rect.y,
                              278 + (hover ? rect.width : 0),
                              (button.dataHook != null ? 44 : 18) + (pressed ? rect.height : 0),
                              rect.width,
                              rect.height
                           );
                           if (pressed) {
                              guiGraphics.setColor(1.0F, 1.0F, 1.0F, 0.5F);
                           }

                           this.drawTexturedModalRect(guiGraphics, rect.x, rect.y, 304 + button.iconX * rect.width, 18 + button.iconY * rect.height, rect.width, rect.height);
                           index++;
                        }

                        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                     }
                  }
               } else if (page instanceof PageItemList) {
                  PageItemList itemList = (PageItemList)page;
                  itemList.widgets.clear();
                  int itemX = 0;
                  int itemY = 0;
                  int maxItemColumns = pageWidth / 18 - 1;
                  int maxItemRows = pageHeight / 18 - 1;
                  List<ItemStack> list = Lists.newArrayList(itemList.itemList);
                  ItemStack[] stacks = new ItemStack[(list.size() / 42 + 1) * 42];

                  for (int i = 0; i < stacks.length; i++) {
                     if (i < list.size()) {
                        stacks[i] = list.get(i);
                     }
                  }

                  for (int index = 0; index < stacks.length; index++) {
                     ItemStack stack = stacks[index];
                     if (index >= itemList.startIndex) {
                        Rectangle rect = new Rectangle(left + itemX * 18 + (pageWidth - 108) / 2, top + itemY * 18, 18, 18);
                        Widget widget = new Widget(WidgetType.ITEM, null, rect.x - left, rect.y - top, 1.0F, true);
                        if (stack != null) {
                           String transferId = this.getPageForItem(stack);
                           page.clickables.add(new ClickablePageLink(this, transferId).setBounds(rect));
                           if (rect.contains(mouseX, mouseY)) {
                              hoverItem = stack;
                           }
                        }

                        widget.stacks = new ItemStack[][]{{stack}};
                        page.widgets.add(widget);
                        if (itemX < maxItemColumns) {
                           itemX++;
                        } else {
                           itemX = 0;
                           if (++itemY > maxItemRows) {
                              break;
                           }
                        }
                     }
                  }
               }

               this.updateWidgetBounds(left, top, pageWidth, page.widgets, widgetBounds);
               this.drawParsedText(guiGraphics, text, left, top, pageWidth, widgetBounds, page.clickables, lineColors);
            } else {
               String s2 = ChatFormatting.BOLD + I18n.get("book.metahumanLog.chapter", this.book.chapters.indexOf(page) + 1);
               this.drawString(guiGraphics, s2, left, top, 0);
               guiGraphics.pose().pushPose();
               guiGraphics.pose().translate(left, top + 20, 0);
               guiGraphics.pose().scale(CHAPTER_TEXT_SCALE, CHAPTER_TEXT_SCALE, 1.0F);
               int cy = 0;

               for (String chapterLine : this.listFormattedStringToWidth(ChatFormatting.BOLD + text, pageWidth)) {
                  this.drawString(guiGraphics, chapterLine, 0, cy, 0);
                  cy += this.font.lineHeight;
               }

               guiGraphics.pose().popPose();
               this.updateWidgetBounds(left, top, pageWidth, page.widgets, widgetBounds);
            }

            for (Widget widget : page.widgets) {
               if (widget.type.handleType(WidgetType.IMAGE)) {
                  Point pos = this.offset(widget, WidgetType.IMAGE, left, top, pageWidth);
                  TextureHelper.drawImage(
                     (String)widget.type.handleObject(widget, WidgetType.IMAGE),
                     pos.x,
                     pos.y,
                     0.0F,
                     widget.getScale(WidgetType.IMAGE),
                     new Dimension(pageWidth - (pos.x - left), pageHeight - (pos.y - top))
                  );
               }

               if (widget.type.handleType(WidgetType.TEXT)) {
                  Point pos = this.offset(widget, WidgetType.TEXT, left, top, pageWidth);
                  float scale = widget.getScale(WidgetType.TEXT);
                  guiGraphics.pose().pushPose();
                  guiGraphics.pose().translate(pos.x, pos.y, 0);
                  guiGraphics.pose().scale(scale, scale, 1.0F);
                  guiGraphics.pose().translate(-pos.x, -pos.y, 0);
                  this.drawParsedText(
                     guiGraphics,
                     this.formatText((String)widget.type.handleObject(widget, WidgetType.TEXT)),
                     pos.x,
                     pos.y,
                     pageWidth,
                     widgetBounds,
                     page.clickables,
                     new ArrayList<>()
                  );
                  guiGraphics.pose().popPose();
               }
            }

            guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

            for (Widget widget : page.widgets) {
               if (widget.background) {
                  guiGraphics.pose().pushPose();
                  if (widget.type.handleType(WidgetType.ITEM)) {
                     Point pos = this.offset(widget, WidgetType.ITEM, left, top, pageWidth);
                     float scale = widget.getScale(WidgetType.ITEM);
                     guiGraphics.pose().translate(pos.x, pos.y, 0);
                     guiGraphics.pose().scale(scale, scale, 1.0F);
                     this.drawTexturedModalRect(guiGraphics, 0, 0, 28, 206, 18, 18);
                  }

                  if (widget.type.handleType(WidgetType.RECIPE)) {
                     Point pos = this.offset(widget, WidgetType.RECIPE, left, top, pageWidth);
                     float scale = widget.getScale(WidgetType.RECIPE);
                     guiGraphics.pose().translate(pos.x, pos.y, 0);
                     guiGraphics.pose().scale(scale, scale, 1.0F);
                     this.drawTexturedModalRect(guiGraphics, 0, 0, 46, 180, 113, 60);
                  }

                  guiGraphics.pose().popPose();
               }
            }

            SHRenderHelper.setupRenderItemIntoGUI();

            for (Widget widget : page.widgets) {
               guiGraphics.pose().pushPose();
               if (widget.stacks != null) {
                  if (widget.type.handleType(WidgetType.ITEM) && widget.stacks.length > 0 && widget.stacks[0].length > 0) {
                     Point pos = this.offset(widget, WidgetType.ITEM, left, top, pageWidth);
                     float scale = widget.getScale(WidgetType.ITEM);
                     ItemStack[] stacks = widget.stacks[0];
                     ItemStack stack = stacks[0];
                     if (stacks.length > 1) {
                        int cycle = this.minecraft.player.tickCount / 20;
                        stack = stacks[cycle % stacks.length];
                     }

                     guiGraphics.pose().translate(pos.x, pos.y, 0);
                     guiGraphics.pose().scale(scale, scale, 1.0F);
                     if (stack != null) {
                        guiGraphics.renderItem(stack, 1, 1);
                     }
                  }

                  if (widget.type.handleType(WidgetType.RECIPE) && widget.stacks.length > 0 && widget.stacks[0].length > 9) {
                     Point pos = this.offset(widget, WidgetType.RECIPE, left, top, pageWidth);
                     float scale = widget.getScale(WidgetType.RECIPE);
                     guiGraphics.pose().translate(pos.x, pos.y, 0);
                     guiGraphics.pose().scale(scale, scale, 1.0F);
                     ItemStack[] stacks = widget.stacks[0];
                     if (stacks.length > 1) {
                        int cycle = this.minecraft.player.tickCount / 20;
                        stacks = widget.stacks[cycle % widget.stacks.length];
                     }

                     for (int i = 0; i < 9; i++) {
                        ItemStack stack = stacks[i];
                        if (stack != null) {
                           Rectangle rect = new Rectangle(3 + i % 3 * 18 + pos.x, 3 + i / 3 * 18 + top + widget.y, 18, 18);
                           guiGraphics.renderItem(stack, rect.x - pos.x + 1, rect.y - (top + widget.y) + 1);
                           String transferId = this.getPageForItem(stack);
                           if (this.book.getPageFromId(transferId) != null) {
                              page.clickables.add(new ClickablePageLink(this, transferId).setBounds(rect).setColor(ChatFormatting.BLUE));
                           }

                           if (rect.contains(mouseX, mouseY)) {
                              hoverItem = stack;
                           }
                        }
                     }

                     Rectangle rect = new Rectangle(91, 21, 18, 18);
                     if (rect.contains(mouseX - pos.x, mouseY - (top + widget.y))) {
                        hoverItem = stacks[9];
                     }

                     if (stacks[9] != null) {
                        guiGraphics.renderItem(stacks[9], rect.x + 1, rect.y + 1);
                     }
                  }
               }

               guiGraphics.pose().popPose();
            }

            for (JsonClickable jsonClickable : page.jsonClickables) {
               Clickable clickable = new ClickablePageLink(this, jsonClickable.getLink()).setColor(jsonClickable.getColor());

               for (Rectangle rect : jsonClickable.getBounds()) {
                  Rectangle rect1 = new Rectangle(this.getOffset(jsonClickable, left, top, pageWidth));
                  rect1.setSize(rect.width, rect.height);
                  clickable.bounds.add(rect1);
               }

               page.clickables.add(clickable);
            }

            SHRenderHelper.finishRenderItemIntoGUI();
         }

         for (Clickable clickable : page.clickables) {
            for (Rectangle rect : clickable.bounds) {
               if (rect.contains(mouseX, mouseY)) {
                  for (Rectangle rect1 : clickable.bounds) {
                     guiGraphics.fill(rect1.x, rect1.y + rect1.height - 1, rect1.x + rect1.width, rect1.y + rect1.height, 0xFF000000);
                  }
                  break;
               }
            }
         }
      }

      guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      Rectangle rect = new Rectangle(x + 8, y + 27, 22, 8);
      rect.x = rect.x - rect.width;
      if (rect.contains(mouseX, mouseY)) {
         hoverText = this.getBookmarkText(0);
         if (leftClick) {
            this.currPage = 0;
            this.updateButtons();
            mousePressed = true;
         }
      }

      this.drawTexturedModalRect(guiGraphics, rect.x, rect.y, 278, rect.contains(mouseX, mouseY) ? rect.height : 0, rect.width, rect.height);
      rect = new Rectangle(x + 139, y + 172, 131, 8);
      int x1 = 0;
      int y1 = rect.y;
      int spacing = 3;
      int index = 0;
      List<Integer> list = new ArrayList<>(this.bookmarks);
      list.add(-1);

      for (; x1 - 3 <= rect.x; x1 = rect.x + rect.width / 2 - (8 + spacing) * list.size() / 2) {
         if (x1 != 0) {
            spacing--;
         }
      }

      for (int pageNum : list) {
         boolean hover = hoverText == null || hoverText.isEmpty();
         boolean createNew = index == this.bookmarks.size();
         if (!createNew
            || this.currPage > 0
               && !this.bookmarks.contains(this.currPage)
               && (
                  this.currPage * 2 < this.book.pages.size() && !isNullOrEmpty(this.book.pages.get(this.currPage * 2).getSummaryTitle())
                     || this.currPage * 2 + 1 < this.book.pages.size()
                        && !isNullOrEmpty(this.book.pages.get(this.currPage * 2 + 1).getSummaryTitle())
               )) {
            Rectangle rect1 = new Rectangle(
               x1,
               y1,
               8
                  + (
                     !createNew && (this.currPage > 0 && !this.bookmarks.contains(this.currPage) || index != this.bookmarks.size() - 1)
                        ? spacing
                        : Math.max(spacing, 0)
                  ),
               18
            );
            hover &= rect1.contains(mouseX, mouseY);
            if (hover) {
               if (createNew) {
                  hoverText = Arrays.asList(I18n.get("gui.metahuman_log.bookmark.new"));
                  if (leftClick) {
                     this.bookmarks.add(this.currPage);
                     mousePressed = true;
                  }
               } else {
                  hoverText = this.getBookmarkText(pageNum);
                  if (leftClick) {
                     this.currPage = pageNum;
                     this.updateButtons();
                     mousePressed = true;
                  } else if (rightClick) {
                     this.bookmarks.remove(pageNum);
                     mousePressed = true;
                     continue;
                  }
               }
            }

            float shade = !hover && spacing <= 0
               ? 1.0F - (1.0F - (float)index / this.bookmarks.size()) * Mth.clamp(0.25F - spacing / 8.0F, 0.0F, 0.5F)
               : 1.0F;
            guiGraphics.setColor(shade, shade, shade, 1.0F);
            this.drawTexturedModalRect(guiGraphics, x1, y1, 300 + (hover ? 8 : 0) + (createNew ? 16 : 0), 0, 8, 18);
            x1 += 8 + spacing;
         }

         index++;
      }

      guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      super.render(guiGraphics, mouseX, mouseY, partialTicks);
      if (hoverText != null && !hoverText.isEmpty()) {
         guiGraphics.renderTooltip(
            this.font, hoverText.stream().map(t -> GuiSuperheroesBook.legacyToComponent(t).getVisualOrderText()).toList(), mouseX, mouseY
         );
      } else if (hoverItem != null) {
         guiGraphics.renderItem(hoverItem, mouseX, mouseY);
         guiGraphics.renderTooltip(this.font, hoverItem, mouseX, mouseY);
      }

      if (mousePressed) {
         this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      }

      this.leftMouseDown = this.isMouseDown(GLFW.GLFW_MOUSE_BUTTON_LEFT);
      this.rightMouseDown = this.isMouseDown(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
   }

   public String getPageForItem(ItemStack stack) {
      return stack.getItem() instanceof IItemListEntry ? ((IItemListEntry)stack.getItem()).getPageLink(stack) : stack.getItem().getDescriptionId(stack);
   }

   public List<String> getBookmarkText(int pageIndex) {
      List<String> hoverText = new ArrayList<>();
      Page prevPage = null;

      for (int i = 0; i < 2; i++) {
         if (pageIndex * 2 + i < this.book.pages.size()) {
            Page page = this.book.pages.get(pageIndex * 2 + i);
            if (prevPage == null || !page.pageId.equals(prevPage.pageId)) {
               String s = page.getSummaryTitle();
               if (!isNullOrEmpty(s)) {
                  hoverText.add(
                     ChatFormatting.GRAY
                        + I18n.get(
                           "gui.metahuman_log.bookmark.page.long", ChatFormatting.WHITE + s + ChatFormatting.GRAY, page.pageNumber
                        )
                  );
               }
            }

            prevPage = page;
         }
      }

      return hoverText;
   }

   public boolean intersects(Rectangle rect, List<Rectangle> list) {
      for (Rectangle rect1 : list) {
         if (rect.intersects(rect1)) {
            return true;
         }
      }

      return false;
   }

   public Point offset(Widget widget, WidgetType type, int left, int top, int pageWidth) {
      Point pos = widget.alignment.offset(widget, left, top, pageWidth);
      Point pos1 = widget.type.offset(widget, type);
      pos.translate(pos1.x, pos1.y);
      return pos;
   }

   public Point getOffset(JsonClickable jsonClickable, int left, int top, int pageWidth) {
      String alignment = jsonClickable.getAlignment();
      Rectangle bounds = new Rectangle(-1, -1);

      for (Rectangle rect : jsonClickable.getBounds()) {
         bounds.add(rect);
      }

      if (alignment.equals("right")) {
         bounds.x *= -1;
         bounds.x = bounds.x + (left + pageWidth - bounds.width);
      } else if (alignment.equals("center")) {
         bounds.x = bounds.x + left + (pageWidth - bounds.width) / 2;
      } else {
         bounds.x += left;
      }

      return new Point(bounds.x, bounds.y + top);
   }

   public String formatText(String text) {
      text = text.replace("\\n", "\n");
      text = text.replaceAll("&([a-f0-9rklmnor])", "§$1");
      if (text.contains("<") && text.contains(">")) {
         // NOTA (1.21.1): sem API publica de enumeracao (KeyMapping.ALL e privado) — universo do
         // original (gameSettings.keyBinds) = campos KeyMapping publicos de Options (via reflexao)
         // + as 7 teclas do mod. Nomes de teclas de poder (key.aim etc.) nunca tiveram KeyMapping
         // proprio nem no 1.7 (so mapas id->slot em JSHero.addKeyBind): ficam literais, como no original.
         java.util.List<KeyMapping> binds = new java.util.ArrayList<KeyMapping>(java.util.List.of(SHKeyBinds.KEY_MAPPINGS));

         for (Field f : Options.class.getFields()) {
            if (KeyMapping.class.isAssignableFrom(f.getType())) {
               try {
                  binds.add((KeyMapping)f.get(this.minecraft.options));
               } catch (IllegalAccessException e) {
                  // inalcancavel: campos publicos
               }
            }
         }

         for (KeyMapping keyBind : binds) {
            String s = String.format("<%s>", keyBind.getName());
            if (text.contains(s)) {
               text = text.replace(s, keyBind.getKey().getDisplayName().getString());
            }
         }
      }

      return text;
   }

   public void drawParsedText(
      GuiGraphics guiGraphics, String text, int left, int top, int pageWidth, List<Rectangle> widgetBounds, List<Clickable> clickables, List<ChatFormatting> lineColors
   ) {
      String newText = text;
      String linkStart = "<link=";
      String linkEnd = "</link>";
      Map<Integer[], String> links = new HashMap<>();
      Map<Integer[], ChatFormatting> colors = new HashMap<>();

      while (newText.contains(linkStart) && newText.contains(linkEnd)) {
         int index = newText.indexOf(linkStart);
         int startIndex = index;
         int endIndex = index;
         int totalIndex = index;
         int indexColorStart = -1;
         ChatFormatting color = null;
         String transferId = "";

         for (int i = index + linkStart.length(); i < newText.length(); i++) {
            String s = newText.substring(i);
            if (s.startsWith(">")) {
               transferId = newText.substring(index + linkStart.length(), i);
               startIndex = i + 1;
               if (indexColorStart >= 0) {
                  String colorName = newText.substring(indexColorStart + 3, i);

                  for (ChatFormatting format : ChatFormatting.values()) {
                     if (format.name().equals(colorName)) {
                        color = format;
                        break;
                     }
                  }

                  transferId = transferId.substring(0, transferId.length() - (colorName.length() + 3));
               }
               break;
            }

            if (s.startsWith("?c=")) {
               indexColorStart = i;
            }
         }

         int i = startIndex;

         while (true) {
            if (i < newText.length()) {
               if (!newText.substring(i).startsWith(linkEnd)) {
                  i++;
                  continue;
               }

               endIndex = i;
               totalIndex = i + linkEnd.length();
            }

            String s = newText.substring(startIndex, endIndex);
            Integer[] aint = new Integer[]{index, index + s.length()};
            links.put(aint, transferId);
            colors.put(aint, color);
            newText = newText.substring(0, index) + s + newText.substring(totalIndex, newText.length());
            break;
         }
      }

      List<String> lines = new ArrayList<>();
      List<String> list = new ArrayList<>();
      int lineNum = -1;

      for (String s : newText.replace("\n", " \n").split("\n")) {
         if (s.endsWith(" ")) {
            s = s.substring(0, s.length() - 1);
         }

         list.add(s);
      }

      for (String s : list) {
         int index = 0;
         lineNum++;
         if (s.isEmpty()) {
            lines.add(s);
         }

         while (index < s.length() && lineNum < 30) {
            Rectangle rect = new Rectangle(left, top + lineNum * this.font.lineHeight, 1, this.font.lineHeight);

            while (!this.intersects(rect, widgetBounds) && rect.width < pageWidth) {
               rect.width++;
            }

            if (rect.width < 5) {
               lineNum++;
            } else {
               String s1 = s.substring(index);
               List<String> list1 = this.listFormattedStringToWidth(s1, rect.width < pageWidth ? rect.width - 3 : rect.width);
               if (!list1.isEmpty()) {
                  String lineText = list1.get(0);
                  index += lineText.length();
                  if (lineText.startsWith(" ") && !lineText.startsWith("  ")) {
                     lineText = lineText.substring(1);
                  }

                  lines.add(lineText);
                  lineNum++;
               }
            }
         }
      }

      Map<Integer[], Clickable> map = new HashMap<>();
      int column = 0;
      int yPos = top;

      for (String line : lines) {
         String line1 = line;

         for (Entry<Integer[], String> e : links.entrySet()) {
            int startIndex = Mth.clamp(e.getKey()[0] - column, 0, line.length());
            int endIndex = Mth.clamp(e.getKey()[1] - column, 0, line.length());
            if (endIndex - startIndex > 0) {
               Clickable clickable = map.get(e.getKey());
               if (clickable == null) {
                  ChatFormatting color = colors.get(e.getKey());
                  clickable = new ClickablePageLink(this, e.getValue());
                  if (color != null) {
                     clickable.setColor(color);
                  }

                  map.put(e.getKey(), clickable);
                  clickables.add(clickable);
               }

               clickable.bounds
                  .add(
                     new Rectangle(
                        left + this.font.width(line.substring(0, startIndex)),
                        yPos,
                        this.font.width(line.substring(startIndex, endIndex)),
                        this.font.lineHeight
                     )
                  );
               line1 = line.substring(0, startIndex)
                  + clickable.color
                  + line.substring(startIndex, endIndex)
                  + ChatFormatting.RESET
                  + line.substring(endIndex);
            }
         }

         String prefix = "";
         if (lines.indexOf(line) < lineColors.size()) {
            prefix = prefix + lineColors.get(lines.indexOf(line));
         }

         this.drawString(guiGraphics, prefix + line1, left, yPos, 0);
         column += line.length() + 1;
         yPos += this.font.lineHeight;
      }
   }

   public void updateWidgetBounds(int left, int top, int pageWidth, List<Widget> widgets, List<Rectangle> bounds) {
      bounds.clear();

      for (Widget widget : widgets) {
         if (widget.background) {
            List<Rectangle> list = widget.getBounds(left, top, pageWidth);
            Point offset = widget.alignment.offset(widget, left, top, pageWidth);

            for (Rectangle rect : list) {
               rect.translate(offset.x, offset.y);
               bounds.add(rect);
            }
         }
      }
   }

   public void drawTexturedModalRect(GuiGraphics guiGraphics, int x, int y, int u, int v, int width, int height) {
      guiGraphics.blit(this.book.getBackground(), x, y, u, v, width, height, 512, 256);
   }

   // NOTA (1.21.1): equivalente ao drawString (func_78276_b) original — sem sombra.
   private void drawString(GuiGraphics guiGraphics, String text, int x, int y, int color) {
      guiGraphics.drawString(this.font, text, x, y, color, false);
   }

   private boolean isMouseDown(int button) {
      return InputConstants.isKeyDown(this.minecraft.getWindow().getWindow(), button);
   }

   // fiel: StringUtils.func_151246_b (isNullOrEmpty) de 1.7
   private static boolean isNullOrEmpty(String s) {
      return s == null || s.length() == 0;
   }

   // fiel: StringUtils.func_76337_a (ticksToElapsedTime) de 1.7 — formato "m:ss"
   private static String ticksToElapsedTime(int ticks) {
      int seconds = ticks / 20;
      return String.format("%d:%02d", seconds / 60, seconds % 60);
   }

   // NOTA (1.21.1): reimplementacao greedy do listFormattedStringToWidth de 1.7 —
   // quebra no ultimo espaco dentro da largura (ou no meio da palavra), ignorando
   // codigos § na medicao mas mantendo-os na string retornada.
   private List<String> listFormattedStringToWidth(String s, int maxWidth) {
      List<String> lines = new ArrayList<>();
      int length = s.length();
      int start = 0;

      while (start < length) {
         int width = 0;
         int lastSpace = -1;
         int i = start;
         int end = length;
         boolean broke = false;

         while (i < length) {
            int cp = s.codePointAt(i);
            if (cp == '§') {
               i++;
               if (i < length) {
                  i += Character.charCount(s.codePointAt(i));
               }
               continue;
            }

            int step = Character.charCount(cp);
            int cw = this.font.width(s.substring(i, i + step));
            if (width + cw > maxWidth && i > start) {
               end = lastSpace > start ? lastSpace : i;
               broke = true;
               break;
            }

            width += cw;
            if (cp == ' ') {
               lastSpace = i;
            }

            i += step;
         }

         if (!broke) {
            end = length;
         }

         lines.add(s.substring(start, end));
         start = end;
      }

      if (lines.isEmpty()) {
         lines.add("");
      }

      return lines;
   }

   // NOTA (1.21.1): §code -> Style para o renderTooltip (que nao aceita String crua);
   // o drawString moderno ja interpreta os codigos, mas tooltips nao.
   private static Component legacyToComponent(String text) {
      MutableComponent component = Component.empty();
      Style style = Style.EMPTY;
      StringBuilder sb = new StringBuilder();

      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         if (c == '§' && i + 1 < text.length()) {
            char code = Character.toLowerCase(text.charAt(++i));
            if (sb.length() > 0) {
               component.append(Component.literal(sb.toString()).withStyle(style));
               sb.setLength(0);
            }

            if (code == 'r') {
               style = Style.EMPTY;
            } else {
               ChatFormatting format = ChatFormatting.getByCode(code);
               if (format != null) {
                  if (format.isColor()) {
                     style = style.withColor(format);
                  } else {
                     style = switch (format) {
                        case BOLD -> style.withBold(true);
                        case ITALIC -> style.withItalic(true);
                        case UNDERLINE -> style.withUnderlined(true);
                        case STRIKETHROUGH -> style.withStrikethrough(true);
                        case OBFUSCATED -> style.withObfuscated(true);
                        default -> style;
                     };
                  }
               }
            }
            continue;
         }

         sb.append(c);
      }

      if (sb.length() > 0) {
         component.append(Component.literal(sb.toString()).withStyle(style));
      }

      return component;
   }

   private class PropertyButton {
      public final BiFunction<LivingEntity, Hero, Integer> cooldown;
      public final DataVar<Boolean> dataHook;
      public Consumer<Boolean> onPress;
      public final String name;
      public final int iconX;
      public final int iconY;

      public PropertyButton(String s, int iconIndex, DataVar<Boolean> data, BiFunction<LivingEntity, Hero, Integer> f) {
         this.name = s;
         this.iconX = iconIndex % 5;
         this.iconY = iconIndex / 5;
         this.dataHook = data;
         this.cooldown = f;
      }

      public PropertyButton(String s, int iconIndex, DataVar<Boolean> data) {
         this(s, iconIndex, data, (t, u) -> -1);
      }
   }
}
