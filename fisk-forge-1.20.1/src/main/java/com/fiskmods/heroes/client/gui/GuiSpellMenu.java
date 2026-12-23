package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.client.hud.HudElementSpellSequence;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.RenderPropSpellcasting;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.spell.Spell;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import net.minecraft.client.KeyMapping;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiSpellMenu extends GuiRadialMenu<Spell> {
   private int ticks;

   public GuiSpellMenu(Iterable<Spell> iter) {
      super(iter.iterator());
   }

   @Override
   public KeyMapping getKeyBinding() {
      Hero hero = HeroTracker.get(this.mc.thePlayer);
      return hero != null ? hero.getKey(this.mc.thePlayer, "SPELL_MENU") : null;
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      this.ticks++;
   }

   public void render(int index, Spell value, float xPos, float yPos, float angle, boolean selected, int mouseX, int mouseY, float partialTicks) {
      float f = value.getRenderCooldown();
      if (f > 0.0F) {
         int x = this.width / 2;
         int y = this.height / 2;
         float slice = 360.0F / this.slots.size();
         float offset = slice * (index - (1.0F + f) / 2.0F);
         float[] r = new float[]{0.0F, this.getRadius(index, value, selected, partialTicks)};
         r[0] = r[1] * 0.95F;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.8F);
         GL11.glDisable(3553);
         GL11.glBegin(7);

         for (int i = 0; i < slice; i++) {
            float rad0 = (float)Math.toRadians(offset + f * i);
            float rad1 = (float)Math.toRadians(offset + f * (i + 1));
            GL11.glVertex2f(x + Mth.cos(rad1) * r[0], y + Mth.sin(rad1) * r[0]);
            GL11.glVertex2f(x + Mth.cos(rad1) * r[1], y + Mth.sin(rad1) * r[1]);
            GL11.glVertex2f(x + Mth.cos(rad0) * r[1], y + Mth.sin(rad0) * r[1]);
            GL11.glVertex2f(x + Mth.cos(rad0) * r[0], y + Mth.sin(rad0) * r[0]);
         }

         GL11.glEnd();
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.8F);
         GL11.glBegin(3);

         for (int i = 0; i < slice; i++) {
            float rad0 = (float)Math.toRadians(offset + f * i);
            float rad1 = (float)Math.toRadians(offset + f * (i + 1));
            GL11.glVertex2f(x + Mth.cos(rad0) * r[0], y + Mth.sin(rad0) * r[0]);
            GL11.glVertex2f(x + Mth.cos(rad1) * r[0], y + Mth.sin(rad1) * r[0]);
         }

         GL11.glEnd();
         GL11.glEnable(3553);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void postRender(int index, Spell value, float xPos, float yPos, float angle, boolean selected, int mouseX, int mouseY, float partialTicks) {
      boolean flag = value.cooldown > 0;
      int x = this.width / 2;
      int y = this.height / 2;
      int x1 = (int)xPos - 4;
      int y1 = (int)yPos;
      if (selected) {
         String s = value.spellType.getLocalizedName();
         if (flag) {
            s = EnumChatFormatting.GRAY.toString() + EnumChatFormatting.STRIKETHROUGH + s;
         }

         if (x1 < x) {
            x1 -= this.fontRendererObj.getStringWidth(s) - 8;
         }

         if (y1 < y) {
            y1 -= 9;
         }

         this.drawString(this.fontRendererObj, s, x1, y1, -1);
      }

      x1 = (int)((xPos - x) * 0.6F + x);
      y1 = (int)((yPos - y) * 0.6F + y);
      if (flag) {
         String s = EnumChatFormatting.GRAY + StringUtils.ticksToElapsedTime(value.cooldown);
         this.drawCenteredString(this.fontRendererObj, s, x1, y1 - this.fontRendererObj.FONT_HEIGHT / 2, -1);
      } else {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.mc.getTextureManager().bindTexture(HudElement.ICONS);
         this.drawTexturedModalRect(x1 - 9, y1 - 9, value.spellType.ordinal * 18, 83, 18, 18);
      }
   }

   public void onSelected(int index, Spell value, boolean mouseClicked) {
      if (mouseClicked && value.cooldown == 0) {
         this.mc.displayGuiScreen(null);
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         HudElementSpellSequence.startSequence(value);
      }
   }

   public float getRadius(int index, Spell value, boolean selected, float partialTicks) {
      return Math.max(0.0F, Math.min((this.ticks + partialTicks - index * 4.0F / this.slots.size()) * 40.0F, 80.0F));
   }

   public int getColor(int index, Spell value, boolean selected) {
      return value.cooldown == 0 ? (selected ? this.getSpellColor() : super.getColor(index, value, selected)) : 5329233;
   }

   private int getSpellColor() {
      return HeroRenderProp.getHex(
         HeroTracker.iter(this.mc.thePlayer), this.mc.thePlayer, RenderPropSpellcasting.class, t -> t.colorGeneric, 16744448
      );
   }
}
