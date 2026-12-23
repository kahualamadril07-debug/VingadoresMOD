package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.client.SHRenderHooks;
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
import com.fiskmods.heroes.common.network.ByteBufUtils;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.RenderManager;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.client.Options;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;
import com.fiskmods.heroes.client.compat.input.Mouse;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiSuperheroesBook extends GuiScreen {
   public static final ResourceLocation BOOK_TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/metahuman_log.png");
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
   private GuiButton buttonDone;
   private boolean hasInit = false;
   private boolean leftMouseDown;
   private boolean rightMouseDown;
   private boolean chestOpen;

   public GuiSuperheroesBook(Player player, ItemStack stack, Book book) {
      this.bookStack = stack;
      this.book = book;
   }

   public void initGui() {
      int x = (this.width - 278) / 2;
      int y = 3;
      this.buttonList.add(this.buttonDone = new GuiButton(0, this.width / 2 - 100, 199, 200, 20, I18n.format("gui.done", new Object[0])));
      this.buttonList.add(this.buttonNextPage = new GuiButtonNextPage(1, x + 278 - 46, y + 153, true, this));
      this.buttonList.add(this.buttonPreviousPage = new GuiButtonNextPage(2, x + 22, y + 153, false, this));
      if (this.bookStack.hasTagCompound() && !this.hasInit) {
         this.readFromNBT(this.bookStack.getTagCompound());
         this.hasInit = true;
      }

      this.updateButtons();
   }

   public void updateButtons() {
      this.buttonNextPage.visible = this.currPage < this.book.getTotalPagePairs() - 1;
      this.buttonPreviousPage.visible = this.currPage > 0;
   }

   protected void actionPerformed(GuiButton button) {
      if (button.enabled) {
         if (button.id == 0) {
            this.mc.displayGuiScreen(null);
         } else if (button.id == 1) {
            if (this.currPage < this.book.getTotalPagePairs() - 1) {
               this.currPage++;
            }
         } else if (button.id == 2 && this.currPage > 0) {
            this.currPage--;
         }

         this.updateButtons();
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int button) {
      super.mouseClicked(mouseX, mouseY, button);
      int currPage1 = (this.currPage + 1) * 2 - 1;
      int currPage2 = (this.currPage + 1) * 2;

      for (Page page : this.book.pages) {
         if ((page.pageNumber == currPage1 || page.pageNumber == currPage2) && page.clickables != null && button == 0) {
            for (Clickable clickable : page.clickables) {
               for (Rectangle rect : clickable.bounds) {
                  if (rect.contains(mouseX, mouseY)) {
                     this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
                     clickable.execute(button);
                     break;
                  }
               }
            }
         }
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void onGuiClosed() {
      if (this.mc.thePlayer != null) {
         if (!this.bookStack.hasTagCompound()) {
            this.bookStack.setTagCompound(new CompoundTag());
         }

         this.writeToNBT(this.bookStack.getTagCompound());
         MessageItemTrigger.IItemDataCallback.sendDataToServer(this.bookStack, buf -> ByteBufUtils.writeTag(buf, this.bookStack.getTagCompound()));
      }
   }

   public void readFromNBT(CompoundTag tag) {
      this.currPage = Mth.clamp_int(tag.getInteger("Page"), 0, this.book.getTotalPagePairs());
      if (tag.hasKey("Bookmarks", 9)) {
         ListTag list = tag.getTagList("Bookmarks", 8);

         for (int i = 0; i < list.tagCount(); i++) {
            Page page = this.book.getPageFromId(list.getStringTagAt(i));
            if (page != null) {
               this.bookmarks.add((page.pageNumber - 1) / 2);
            }
         }
      } else if (tag.hasKey("Bookmarks", 11)) {
         int[] aint = tag.getIntArray("Bookmarks");

         for (int pagePair : aint) {
            if (pagePair < this.book.getTotalPagePairs()) {
               this.bookmarks.add(pagePair);
            }
         }

         tag.removeTag("Bookmarks");
      }
   }

   public void writeToNBT(CompoundTag tag) {
      tag.setInteger("Page", this.currPage);
      if (!this.bookmarks.isEmpty()) {
         ListTag list = new ListTag();

         for (int pagePair : this.bookmarks) {
            list.appendTag(new StringTag(this.book.getPageAt(pagePair * 2 + 1).pageId));
         }

         tag.setTag("Bookmarks", list);
      }
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(this.book.getBackground());
      int x = (this.width - 278) / 2;
      int y = 3;
      int currPage1 = (this.currPage + 1) * 2 - 1;
      int currPage2 = (this.currPage + 1) * 2;
      boolean debug = false;
      ItemStack hoverItem = null;
      List<String> hoverText = null;
      boolean unicode = this.fontRendererObj.getUnicodeFlag();
      boolean leftClick = Mouse.isButtonDown(0) && !this.leftMouseDown;
      boolean rightClick = Mouse.isButtonDown(1) && !this.rightMouseDown;
      boolean mousePressed = false;
      this.drawTexturedModalRect(x, y, 0, 0, 278, 180, 512, 256);
      this.fontRendererObj.setUnicodeFlag(true);
      this.fontRendererObj.drawString(currPage1 + "", x + 16, y + 10, 0);
      this.fontRendererObj.drawString(currPage2 + "", x - 16 + 278 - this.fontRendererObj.getStringWidth(currPage2 + ""), y + 10, 0);

      for (Page page : this.book.pages) {
         page.clickables.clear();
         if (page.pageNumber == currPage1 || page.pageNumber == currPage2) {
            String[] header = page.getHeader();
            String text = page instanceof PageCharacter ? "" : this.formatText(page.text);
            boolean isChapter = page instanceof Chapter;
            int left = (page.pageNumber == currPage1 ? x + 16 : x + 146) + (isChapter ? 15 : 0);
            int top = isChapter ? y + 45 : y + 25;
            if (!StringUtils.isNullOrEmpty(header[0])) {
               String s = EnumChatFormatting.BOLD + this.formatText(header[0]);
               this.fontRendererObj.drawString(s, left + 58 - this.fontRendererObj.getStringWidth(s) / 2, top, 0);
               top += 15;
               if (!StringUtils.isNullOrEmpty(header[1])) {
                  top += 5;
                  s = this.formatText(header[1]);
                  this.fontRendererObj.drawString(s, left + 58 - this.fontRendererObj.getStringWidth(s) / 2, top - 12, 0);
                  top += 5;
               }
            }

            int pageWidth = isChapter ? (int)(this.book.getPageWidth() / 1.5F) - 20 : this.book.getPageWidth();
            int pageHeight = 180 + Math.min(top - y, -29) - top + y;
            List<EnumChatFormatting> lineColors = new ArrayList<>();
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
                           String s = EnumChatFormatting.ITALIC + I18n.format(hero.getVersion(), new Object[0]);
                           this.fontRendererObj.drawString(s, left + 58 - this.fontRendererObj.getStringWidth(s) / 2, y + 15, 0);
                        }

                        if (!equipment.isEmpty()) {
                           armor.add(new ItemStack(Blocks.chest));
                           Rectangle rect = new Rectangle(left + 8 + 18, 49 + (armor.size() - equipment.size()) * 18, 18, equipment.size() * 18);
                           this.chestOpen = new Rectangle(left + 8, 49 + (armor.size() - 1) * 18, 18, 18).contains(mouseX, mouseY)
                              || this.chestOpen && rect.contains(mouseX, mouseY);
                           if (this.chestOpen) {
                              GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                              this.mc.getTextureManager().bindTexture(BOOK_TEXTURES);

                              for (int j = 0; j < equipment.size(); j++) {
                                 this.drawTexturedModalRect(rect.x, rect.y + j * 18, 28, 206, 18, 18, 512, 256);
                              }
                           }
                        }

                        SHRenderHelper.setupRenderItemIntoGUI();

                        for (ItemStack stack : armor) {
                           if (stack != null) {
                              SHRenderHooks.renderItemIntoGUI(left + 9, 50 + i * 18, stack);
                              if (stack.getItem() == Item.getItemFromBlock(Blocks.chest) && this.chestOpen) {
                                 for (int j = equipment.size() - 1; j >= 0; j--) {
                                    ItemStack stack1 = equipment.get(j);
                                    Rectangle rect = new Rectangle(left + 8 + 18, 49 + (i - j) * 18, 18, 18);
                                    page.clickables.add(new ClickablePageLink(this, this.getPageForItem(stack1)).setBounds(rect));
                                    if (rect.contains(mouseX, mouseY)) {
                                       hoverItem = stack1;
                                    }

                                    SHRenderHooks.renderItemIntoGUI(rect.x + 1, rect.y + 1, stack1);
                                 }
                              }
                           }

                           i++;
                        }

                        SHRenderHelper.finishRenderItemIntoGUI();
                        if (fakePlayer != null) {
                           fakePlayer.wornSuit = hero.getDefault();

                           for (int var93 = 0; var93 < Math.min(armor.size(), 4); var93++) {
                              fakePlayer.setCurrentItemOrArmor(4 - var93, armor.get(var93));
                           }

                           Rectangle rect = new Rectangle(left + pageWidth, top - 5, 80, 0);
                           rect.height = pageHeight + 10;
                           rect.x = rect.x - rect.width;
                           float scale = 50.0F;
                           int x1 = rect.x + rect.width / 2;
                           int y1 = rect.y + rect.height;
                           GL11.glEnable(2903);
                           GL11.glPushMatrix();
                           GL11.glTranslatef(x1, y1, scale);
                           GL11.glScalef(-scale, scale, scale);
                           GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                           RenderHelper.enableStandardItemLighting();
                           GL11.glTranslatef(0.0F, fakePlayer.yOffset + 0.075F, 10.0F);
                           GL11.glRotatef(10.0F, 1.0F, 0.0F, 0.0F);
                           GL11.glRotatef((fakePlayer.ticksExisted + partialTicks) * 2.0F, 0.0F, 1.0F, 0.0F);
                           RenderManager.instance.playerViewY = 180.0F;
                           SHRenderHelper.startGlScissor(rect.x, rect.y, rect.width, rect.height);
                           RenderManager.instance.renderEntityWithPosYaw(fakePlayer, 0.0, 0.0, 0.0, 0.0F, 1.0F);
                           SHRenderHelper.endGlScissor();
                           GL11.glPopMatrix();
                           RenderHelper.disableStandardItemLighting();
                           GL11.glDisable(32826);
                           OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
                           GL11.glDisable(3553);
                           OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
                        }
                     } else {
                        List<String> list = new ArrayList<>();
                        list.add(I18n.format("tooltip.suit.tier", new Object[]{hero.getTier().tier}));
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
                                       EnumChatFormatting.BLUE
                                          + I18n.format(
                                             "attribute.modifier.plus." + op,
                                             new Object[]{
                                                ItemStack.field_111284_a.format(d),
                                                I18n.format("attribute.name." + attribute.getAttributeUnlocalizedName(), new Object[0])
                                             }
                                          )
                                    );
                                 } else if (d < 0.0) {
                                    d *= -1.0;
                                    list.add(
                                       EnumChatFormatting.RED
                                          + I18n.format(
                                             "attribute.modifier.take." + op,
                                             new Object[]{
                                                ItemStack.field_111284_a.format(d),
                                                I18n.format("attribute.name." + attribute.getAttributeUnlocalizedName(), new Object[0])
                                             }
                                          )
                                    );
                                 }
                              }
                           );

                        for (String s : list) {
                           boolean flag = false;

                           for (EnumChatFormatting format : EnumChatFormatting.values()) {
                              if (s.startsWith(format.toString())) {
                                 s = s.substring(2);
                                 lineColors.add(format);
                                 flag = true;
                                 break;
                              }
                           }

                           if (!flag) {
                              lineColors.add(EnumChatFormatting.RESET);
                           }

                           page.text = page.text + s + "\n";
                        }

                        text = this.formatText(page.text);
                        this.mc.getTextureManager().bindTexture(this.book.getBackground());
                        GL11.glEnable(3042);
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
                                    I18n.format("gui.metahuman_log.hero." + button.name, new Object[0]), StringUtils.ticksToElapsedTime(i)
                                 );
                              } else {
                                 hoverText = Arrays.asList(I18n.format("gui.metahuman_log.hero." + button.name, new Object[0]));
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

                           GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                           this.drawTexturedModalRect(
                              rect.x,
                              rect.y,
                              278 + (hover ? rect.width : 0),
                              (button.dataHook != null ? 44 : 18) + (pressed ? rect.height : 0),
                              rect.width,
                              rect.height,
                              512,
                              256
                           );
                           if (pressed) {
                              GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
                           }

                           this.drawTexturedModalRect(
                              rect.x, rect.y, 304 + button.iconX * rect.width, 18 + button.iconY * rect.height, rect.width, rect.height, 512, 256
                           );
                           index++;
                        }

                        GL11.glDisable(3042);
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
               this.drawParsedText(text, left, top, pageWidth, widgetBounds, page.clickables, lineColors);
            } else {
               String s2 = EnumChatFormatting.BOLD + I18n.format("book.metahumanLog.chapter", new Object[]{this.book.chapters.indexOf(page) + 1});
               this.fontRendererObj.drawString(s2, left, top, 0);
               GL11.glPushMatrix();
               GL11.glTranslatef(left, top + 20, 0.0F);
               GL11.glScalef(1.5F, 1.5F, 1.5F);
               this.fontRendererObj.drawSplitString(EnumChatFormatting.BOLD + text, 0, 0, pageWidth, 0);
               GL11.glPopMatrix();
               this.updateWidgetBounds(left, top, pageWidth, page.widgets, widgetBounds);
            }

            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glAlphaFunc(516, 0.003921569F);

            for (Widget widget : page.widgets) {
               if (widget.type.handleType(WidgetType.IMAGE)) {
                  Point pos = this.offset(widget, WidgetType.IMAGE, left, top, pageWidth);
                  TextureHelper.drawImage(
                     (String)widget.type.handleObject(widget, WidgetType.IMAGE),
                     pos.x,
                     pos.y,
                     this.zLevel,
                     widget.getScale(WidgetType.IMAGE),
                     new Dimension(pageWidth - (pos.x - left), pageHeight - (pos.y - top))
                  );
               }

               if (widget.type.handleType(WidgetType.TEXT)) {
                  Point pos = this.offset(widget, WidgetType.TEXT, left, top, pageWidth);
                  float scale = widget.getScale(WidgetType.TEXT);
                  GL11.glPushMatrix();
                  GL11.glTranslatef(pos.x, pos.y, 0.0F);
                  GL11.glScalef(scale, scale, scale);
                  GL11.glTranslatef(-pos.x, -pos.y, 0.0F);
                  this.drawParsedText(
                     this.formatText((String)widget.type.handleObject(widget, WidgetType.TEXT)),
                     pos.x,
                     pos.y,
                     pageWidth,
                     widgetBounds,
                     page.clickables,
                     new ArrayList<>()
                  );
                  GL11.glPopMatrix();
               }
            }

            this.mc.getTextureManager().bindTexture(this.book.getBackground());
            this.fontRendererObj.setUnicodeFlag(unicode);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

            for (Widget widget : page.widgets) {
               if (widget.background) {
                  GL11.glPushMatrix();
                  if (widget.type.handleType(WidgetType.ITEM)) {
                     Point pos = this.offset(widget, WidgetType.ITEM, left, top, pageWidth);
                     float scale = widget.getScale(WidgetType.ITEM);
                     GL11.glTranslatef(pos.x, pos.y, 0.0F);
                     GL11.glScalef(scale, scale, scale);
                     this.drawTexturedModalRect(0, 0, 28, 206, 18, 18, 512, 256);
                  }

                  if (widget.type.handleType(WidgetType.RECIPE)) {
                     Point pos = this.offset(widget, WidgetType.RECIPE, left, top, pageWidth);
                     float scale = widget.getScale(WidgetType.RECIPE);
                     GL11.glTranslatef(pos.x, pos.y, 0.0F);
                     GL11.glScalef(scale, scale, scale);
                     this.drawTexturedModalRect(0, 0, 46, 180, 113, 60, 512, 256);
                  }

                  GL11.glPopMatrix();
               }
            }

            SHRenderHelper.setupRenderItemIntoGUI();

            for (Widget widget : page.widgets) {
               GL11.glPushMatrix();
               if (widget.stacks != null) {
                  if (widget.type.handleType(WidgetType.ITEM) && widget.stacks.length > 0 && widget.stacks[0].length > 0) {
                     Point pos = this.offset(widget, WidgetType.ITEM, left, top, pageWidth);
                     float scale = widget.getScale(WidgetType.ITEM);
                     ItemStack[] stacks = widget.stacks[0];
                     ItemStack stack = stacks[0];
                     if (stacks.length > 1) {
                        int cycle = this.mc.thePlayer.ticksExisted / 20;
                        stack = stacks[cycle % stacks.length];
                     }

                     GL11.glTranslatef(pos.x, pos.y, 0.0F);
                     GL11.glScalef(scale, scale, scale);
                     SHRenderHooks.renderItemIntoGUI(1, 1, stack);
                  }

                  if (widget.type.handleType(WidgetType.RECIPE) && widget.stacks.length > 0 && widget.stacks[0].length > 9) {
                     Point pos = this.offset(widget, WidgetType.RECIPE, left, top, pageWidth);
                     float scale = widget.getScale(WidgetType.RECIPE);
                     GL11.glTranslatef(pos.x, pos.y, 0.0F);
                     GL11.glScalef(scale, scale, scale);
                     ItemStack[] stacks = widget.stacks[0];
                     if (stacks.length > 1) {
                        int cycle = this.mc.thePlayer.ticksExisted / 20;
                        stacks = widget.stacks[cycle % widget.stacks.length];
                     }

                     for (int i = 0; i < 9; i++) {
                        ItemStack stack = stacks[i];
                        if (stack != null) {
                           Rectangle rect = new Rectangle(3 + i % 3 * 18 + pos.x, 3 + i / 3 * 18 + top + widget.y, 18, 18);
                           SHRenderHooks.renderItemIntoGUI(rect.x - pos.x + 1, rect.y - (top + widget.y) + 1, stack);
                           String transferId = this.getPageForItem(stack);
                           if (this.book.getPageFromId(transferId) != null) {
                              page.clickables.add(new ClickablePageLink(this, transferId).setBounds(rect).setColor(EnumChatFormatting.BLUE));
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

                     SHRenderHooks.renderItemIntoGUI(rect.x + 1, rect.y + 1, stacks[9]);
                  }
               }

               GL11.glPopMatrix();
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

            this.fontRendererObj.setUnicodeFlag(true);
            SHRenderHelper.finishRenderItemIntoGUI();
         }

         GL11.glDisable(3042);
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glDisable(3553);
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);

         for (Clickable clickable : page.clickables) {
            for (Rectangle rect : clickable.bounds) {
               if (rect.contains(mouseX, mouseY)) {
                  this.fontRendererObj.drawString(clickable.color.toString(), 0, 0, 0);
                  this.zLevel += 100.0F;

                  for (Rectangle rect1 : clickable.bounds) {
                     this.drawTexturedModalRect(rect1.x, rect1.y + rect1.height - 1, 0, 0, rect1.width, 1);
                  }

                  this.zLevel -= 100.0F;
                  break;
               }
            }
         }

         GL11.glEnable(3553);
      }

      this.mc.getTextureManager().bindTexture(this.book.getBackground());
      GL11.glEnable(3042);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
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

      this.drawTexturedModalRect(rect.x, rect.y, 278, rect.contains(mouseX, mouseY) ? rect.height : 0, rect.width, rect.height, 512, 256);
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
                  this.currPage * 2 < this.book.pages.size() && !StringUtils.isNullOrEmpty(this.book.pages.get(this.currPage * 2).getSummaryTitle())
                     || this.currPage * 2 + 1 < this.book.pages.size()
                        && !StringUtils.isNullOrEmpty(this.book.pages.get(this.currPage * 2 + 1).getSummaryTitle())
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
                  hoverText = Arrays.asList(I18n.format("gui.metahuman_log.bookmark.new", new Object[0]));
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
               ? 1.0F - (1.0F - (float)index / this.bookmarks.size()) * Mth.clamp_float(0.25F - spacing / 8.0F, 0.0F, 0.5F)
               : 1.0F;
            GL11.glColor4f(shade, shade, shade, 1.0F);
            this.zLevel += hover ? 100.0F : 0.0F;
            this.drawTexturedModalRect(x1, y1, 300 + (hover ? 8 : 0) + (createNew ? 16 : 0), 0, 8, 18, 512, 256);
            this.zLevel -= hover ? 100.0F : 0.0F;
            x1 += 8 + spacing;
         }

         index++;
      }

      GL11.glDisable(3042);
      this.fontRendererObj.setUnicodeFlag(unicode);
      super.drawScreen(mouseX, mouseY, partialTicks);
      if (hoverText != null && !hoverText.isEmpty()) {
         this.drawHoveringText(hoverText, mouseX, mouseY, this.fontRendererObj);
      } else if (hoverItem != null) {
         this.renderToolTip(hoverItem, mouseX, mouseY);
      }

      if (mousePressed) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
      }

      this.leftMouseDown = Mouse.isButtonDown(0);
      this.rightMouseDown = Mouse.isButtonDown(1);
   }

   public String getPageForItem(ItemStack stack) {
      return stack.getItem() instanceof IItemListEntry ? ((IItemListEntry)stack.getItem()).getPageLink(stack) : stack.getUnlocalizedName();
   }

   public List<String> getBookmarkText(int pageIndex) {
      List<String> hoverText = new ArrayList<>();
      Page prevPage = null;

      for (int i = 0; i < 2; i++) {
         if (pageIndex * 2 + i < this.book.pages.size()) {
            Page page = this.book.pages.get(pageIndex * 2 + i);
            if (prevPage == null || !page.pageId.equals(prevPage.pageId)) {
               String s = page.getSummaryTitle();
               if (!StringUtils.isNullOrEmpty(s)) {
                  hoverText.add(
                     EnumChatFormatting.GRAY
                        + I18n.format(
                           "gui.metahuman_log.bookmark.page.long", new Object[]{EnumChatFormatting.WHITE + s + EnumChatFormatting.GRAY, page.pageNumber}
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
      text = text.replaceAll("&([a-f0-9rklmnor])", "\u00a7$1");
      if (text.contains("<") && text.contains(">")) {
         for (KeyMapping keyBind : this.mc.gameSettings.keyBindings) {
            String s = String.format("<%s>", keyBind.getKeyDescription());
            if (text.contains(s)) {
               text = text.replace(s, GameSettings.getKeyDisplayString(keyBind.getKeyCode()));
            }
         }
      }

      return text;
   }

   public void drawParsedText(
      String text, int left, int top, int pageWidth, List<Rectangle> widgetBounds, List<Clickable> clickables, List<EnumChatFormatting> lineColors
   ) {
      String newText = text;
      String linkStart = "<link=";
      String linkEnd = "</link>";
      Map<Integer[], String> links = new HashMap<>();
      Map<Integer[], EnumChatFormatting> colors = new HashMap<>();

      while (newText.contains(linkStart) && newText.contains(linkEnd)) {
         int index = newText.indexOf(linkStart);
         int startIndex = index;
         int endIndex = index;
         int totalIndex = index;
         int indexColorStart = -1;
         EnumChatFormatting color = null;
         String transferId = "";

         for (int i = index + linkStart.length(); i < newText.length(); i++) {
            String s = newText.substring(i);
            if (s.startsWith(">")) {
               transferId = newText.substring(index + linkStart.length(), i);
               startIndex = i + 1;
               if (indexColorStart >= 0) {
                  String colorName = newText.substring(indexColorStart + 3, i);

                  for (EnumChatFormatting format : EnumChatFormatting.values()) {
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
            Rectangle rect = new Rectangle(left, top + lineNum * this.fontRendererObj.FONT_HEIGHT, 1, this.fontRendererObj.FONT_HEIGHT);

            while (!this.intersects(rect, widgetBounds) && rect.width < pageWidth) {
               rect.width++;
            }

            if (rect.width < 5) {
               lineNum++;
            } else {
               String s1 = s.substring(index);
               List<String> list1 = this.fontRendererObj.listFormattedStringToWidth(s1, rect.width < pageWidth ? rect.width - 3 : rect.width);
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
            int startIndex = Mth.clamp_int(e.getKey()[0] - column, 0, line.length());
            int endIndex = Mth.clamp_int(e.getKey()[1] - column, 0, line.length());
            if (endIndex - startIndex > 0) {
               Clickable clickable = map.get(e.getKey());
               if (clickable == null) {
                  EnumChatFormatting color = colors.get(e.getKey());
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
                        left + this.fontRendererObj.getStringWidth(line.substring(0, startIndex)),
                        yPos,
                        this.fontRendererObj.getStringWidth(line.substring(startIndex, endIndex)),
                        this.fontRendererObj.FONT_HEIGHT
                     )
                  );
               line1 = line.substring(0, startIndex)
                  + clickable.color
                  + line.substring(startIndex, endIndex)
                  + EnumChatFormatting.RESET
                  + line.substring(endIndex);
            }
         }

         String prefix = "";
         if (lines.indexOf(line) < lineColors.size()) {
            prefix = prefix + lineColors.get(lines.indexOf(line));
         }

         this.fontRendererObj.drawString(prefix + line1, left, yPos, 0);
         column += line.length() + 1;
         yPos += this.fontRendererObj.FONT_HEIGHT;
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

   public void drawTexturedModalRect(int x, int y, int u, int v, int width, int height, int texWidth, int texHeight) {
      float f = 1.0F / texWidth;
      float f1 = 1.0F / texHeight;
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(x, y + height, this.zLevel, u * f, (v + height) * f1);
      tessellator.addVertexWithUV(x + width, y + height, this.zLevel, (u + width) * f, (v + height) * f1);
      tessellator.addVertexWithUV(x + width, y, this.zLevel, (u + width) * f, v * f1);
      tessellator.addVertexWithUV(x, y, this.zLevel, u * f, v * f1);
      tessellator.draw();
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
