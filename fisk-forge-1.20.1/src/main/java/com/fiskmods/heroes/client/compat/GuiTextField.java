package com.fiskmods.heroes.client.compat;

/** Stub fiel de net.minecraft.client.gui.GuiTextField (1.7.10) — EditBox no 1.20.1. */
public class GuiTextField {
   public int xPosition;
   public int yPosition;
   public int width;
   public int height;
   public String text = "";
   public boolean isFocused = false;
   public boolean isEnabled = true;
   public int maxStringLength = 32;
   public int lineScrollOffset;
   public int cursorPosition;
   public int selectionEnd;
   public boolean enableBackgroundDrawing = true;
   public boolean canLoseFocus = true;

   public GuiTextField(Object fontRenderer, int x, int y, int width, int height) {
      this.xPosition = x; this.yPosition = y; this.width = width; this.height = height;
   }
   public String getText() { return this.text; }
   public void setText(String text) { this.text = text; }
   public void setFocused(boolean focused) { this.isFocused = focused; }
   public boolean isFocused() { return this.isFocused; }
   public void setEnabled(boolean enabled) { this.isEnabled = enabled; }
   public boolean textboxKeyTyped(char c, int key) { return false; }
   public void mouseClicked(int mouseX, int mouseY, int button) { }
   public void updateCursorCounter() { }
   public void drawTextBox() { }
   public void setMaxStringLength(int len) { this.maxStringLength = len; }
   public int getMaxStringLength() { return this.maxStringLength; }
   public void setEnableBackgroundDrawing(boolean v) { this.enableBackgroundDrawing = v; }
   public void setCanLoseFocus(boolean v) { this.canLoseFocus = v; }
   public int getCursorPosition() { return this.cursorPosition; }
   public void setCursorPosition(int pos) { this.cursorPosition = pos; }
   public void setSelectionPos(int pos) { this.selectionEnd = pos; }
   public void writeText(String s) { this.text = this.text + s; }
   public void deleteFromCursor(int num) { }
   public void setTextColor(int color) { }
   public void setDisabledTextColour(int color) { }
   public void setVisible(boolean v) { this.isEnabled = v; }
}
