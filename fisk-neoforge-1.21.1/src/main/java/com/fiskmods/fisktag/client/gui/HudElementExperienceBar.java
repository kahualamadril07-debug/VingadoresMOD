package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.game.experience.Experience;
import com.fiskmods.fisktag.common.game.experience.ExperienceImpl;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Port fiel de HudElementExperienceBar (fisktag 1.7.10): barra de XP animada da partida.
 * NOTA (1.21.1): o postRender CHAT do 1.7 vira ALL (RenderGuiEvent.Post) no dispatch do
 * port; o som posicionado vira SimpleSoundInstance.forUI com o evento do SHSounds.
 */
public class HudElementExperienceBar extends HudElement {
   public static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath("fisktag", "textures/gui/tutorial.png");
   private float displayTimer;
   private float prevDisplayTimer;
   private int displayTicks;
   private Experience experience;
   private Experience lastXp;
   private int xpDifference;

   public HudElementExperienceBar(Minecraft mc) {
      super(mc);
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.ALL && this.experience != null && FTMapData.get(this.mc.level).isActive()) {
         float f = SHRenderHelper.interpolate(this.displayTimer, this.prevDisplayTimer);
         if (f > 0.0F) {
            this.setupAlpha();
            ExperienceBarRenderer.renderBar(this.graphics, width / 2, height - 90, 0.0F, this.experience, this.xpDifference, f, f);
            this.finishAlpha();
         }
      }
   }

   @Override
   public void updateTick() {
      this.prevDisplayTimer = this.displayTimer;
      if (!this.mc.isPaused()) {
         Experience currXp = FTPlayerData.getData(this.mc.player).getExperience();
         if (this.experience == null) {
            this.experience = new ExperienceImpl();
            this.experience.copyFrom(currXp);
            currXp.markDirty(false);
         } else if (!this.experience.matches(currXp)) {
            if (currXp.isDirty()) {
               if (this.displayTicks == 0) {
                  this.displayTicks = -40;
               }

               if (this.lastXp == null) {
                  this.lastXp = new ExperienceImpl();
                  this.lastXp.copyFrom(this.experience);
               }

               this.xpDifference = this.lastXp.computeDifference(currXp);
               if (this.lastXp.hasMoreThan(currXp)) {
                  this.xpDifference = -this.xpDifference;
               }

               currXp.markDirty(false);
            } else if (this.lastXp == null) {
               this.experience.copyFrom(currXp);
            }
         }

         if (this.displayTicks < 0) {
            if (++this.displayTicks == 0) {
               this.displayTicks = 60;
            }

            return;
         }

         if (this.displayTicks > 0 && --this.displayTicks > 0) {
            this.displayTimer = this.displayTimer + (1.0F - this.displayTimer) / 4.0F;
            this.displayTimer = Mth.clamp(this.displayTimer, 0.0F, 1.0F);
         }

         if (this.experience.matches(currXp)) {
            if (this.displayTicks == 0) {
               this.displayTimer = this.displayTimer - this.displayTimer / 3.0F;
               this.displayTimer = Mth.clamp(this.displayTimer, 0.0F, 1.0F);
               this.lastXp = null;
            }

            return;
         }

         if (this.displayTicks == 0) {
            return;
         }

         this.displayTicks = 60;
         int remaining = Mth.clamp(this.experience.computeDifference(currXp) / 6, 1, 4000);
         SoundManager manager = this.mc.getSoundManager();
         if (currXp.hasMoreThan(this.experience)) {
            manager.play(SimpleSoundInstance.forUI(SHSounds.BLOCK_SUITAUGMENTOR_INVEST.getEvent(), 1.15F + 0.01F * (1.0F - Math.min(remaining / 200.0F, 1.0F))));
            this.experience.add(remaining);
         } else {
            manager.play(SimpleSoundInstance.forUI(SHSounds.BLOCK_SUITAUGMENTOR_INVEST.getEvent(), 0.6F - 0.01F * (1.0F - Math.min(remaining / 200.0F, 1.0F))));
            this.experience.remove(remaining);
         }
      }
   }
}
