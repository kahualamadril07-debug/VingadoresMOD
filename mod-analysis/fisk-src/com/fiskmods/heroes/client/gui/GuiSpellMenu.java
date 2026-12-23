package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.client.hud.HudElementSpellSequence;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.RenderPropSpellcasting;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.spell.Spell;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiSpellMenu extends GuiRadialMenu<Spell> {
   private int ticks;

   public GuiSpellMenu(Iterable<Spell> iter) {
      super(iter.iterator());
   }

   @Override
   public KeyBinding getKeyBinding() {
      Hero hero = HeroTracker.get(this.field_146297_k.field_71439_g);
      return hero != null ? hero.getKey(this.field_146297_k.field_71439_g, "SPELL_MENU") : null;
   }

   @Override
   public void func_73876_c() {
      super.func_73876_c();
      this.ticks++;
   }

   public void render(int index, Spell value, float xPos, float yPos, float angle, boolean selected, int mouseX, int mouseY, float partialTicks) {
      float f = value.getRenderCooldown();
      if (f > 0.0F) {
         int x = this.field_146294_l / 2;
         int y = this.field_146295_m / 2;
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
            GL11.glVertex2f(x + MathHelper.func_76134_b(rad1) * r[0], y + MathHelper.func_76126_a(rad1) * r[0]);
            GL11.glVertex2f(x + MathHelper.func_76134_b(rad1) * r[1], y + MathHelper.func_76126_a(rad1) * r[1]);
            GL11.glVertex2f(x + MathHelper.func_76134_b(rad0) * r[1], y + MathHelper.func_76126_a(rad0) * r[1]);
            GL11.glVertex2f(x + MathHelper.func_76134_b(rad0) * r[0], y + MathHelper.func_76126_a(rad0) * r[0]);
         }

         GL11.glEnd();
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.8F);
         GL11.glBegin(3);

         for (int i = 0; i < slice; i++) {
            float rad0 = (float)Math.toRadians(offset + f * i);
            float rad1 = (float)Math.toRadians(offset + f * (i + 1));
            GL11.glVertex2f(x + MathHelper.func_76134_b(rad0) * r[0], y + MathHelper.func_76126_a(rad0) * r[0]);
            GL11.glVertex2f(x + MathHelper.func_76134_b(rad1) * r[0], y + MathHelper.func_76126_a(rad1) * r[0]);
         }

         GL11.glEnd();
         GL11.glEnable(3553);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void postRender(int index, Spell value, float xPos, float yPos, float angle, boolean selected, int mouseX, int mouseY, float partialTicks) {
      boolean flag = value.cooldown > 0;
      int x = this.field_146294_l / 2;
      int y = this.field_146295_m / 2;
      int x1 = (int)xPos - 4;
      int y1 = (int)yPos;
      if (selected) {
         String s = value.spellType.getLocalizedName();
         if (flag) {
            s = EnumChatFormatting.GRAY.toString() + EnumChatFormatting.STRIKETHROUGH + s;
         }

         if (x1 < x) {
            x1 -= this.field_146289_q.func_78256_a(s) - 8;
         }

         if (y1 < y) {
            y1 -= 9;
         }

         this.func_73731_b(this.field_146289_q, s, x1, y1, -1);
      }

      x1 = (int)((xPos - x) * 0.6F + x);
      y1 = (int)((yPos - y) * 0.6F + y);
      if (flag) {
         String s = EnumChatFormatting.GRAY + StringUtils.func_76337_a(value.cooldown);
         this.func_73732_a(this.field_146289_q, s, x1, y1 - this.field_146289_q.field_78288_b / 2, -1);
      } else {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.field_146297_k.func_110434_K().func_110577_a(HudElement.ICONS);
         this.func_73729_b(x1 - 9, y1 - 9, value.spellType.ordinal * 18, 83, 18, 18);
      }
   }

   public void onSelected(int index, Spell value, boolean mouseClicked) {
      if (mouseClicked && value.cooldown == 0) {
         this.field_146297_k.func_147108_a(null);
         this.field_146297_k.func_147118_V().func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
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
         HeroTracker.iter(this.field_146297_k.field_71439_g), this.field_146297_k.field_71439_g, RenderPropSpellcasting.class, t -> t.colorGeneric, 16744448
      );
   }
}
