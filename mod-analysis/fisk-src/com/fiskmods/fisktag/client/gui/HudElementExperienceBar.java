package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.game.experience.Experience;
import com.fiskmods.fisktag.common.game.experience.ExperienceImpl;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;

public class HudElementExperienceBar extends HudElement {
   public static final ResourceLocation ICONS = new ResourceLocation("fisktag", "textures/gui/tutorial.png");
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
      if (type == ElementType.CHAT && this.experience != null && FTMapData.get(this.mc.field_71441_e).isActive()) {
         float f = SHRenderHelper.interpolate(this.displayTimer, this.prevDisplayTimer);
         if (f > 0.0F) {
            this.setupAlpha();
            ExperienceBarRenderer.renderBar(width / 2, height - 90, 0.0F, this.experience, this.xpDifference, f, f);
            this.finishAlpha();
         }
      }
   }

   @Override
   public void updateTick() {
      this.prevDisplayTimer = this.displayTimer;
      if (!this.mc.func_147113_T()) {
         Experience currXp = FTPlayerData.getData(this.mc.field_71439_g).getExperience();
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
            this.displayTimer = MathHelper.func_76131_a(this.displayTimer, 0.0F, 1.0F);
         }

         if (this.experience.matches(currXp)) {
            if (this.displayTicks == 0) {
               this.displayTimer = this.displayTimer - this.displayTimer / 3.0F;
               this.displayTimer = MathHelper.func_76131_a(this.displayTimer, 0.0F, 1.0F);
               this.lastXp = null;
            }

            return;
         }

         if (this.displayTicks == 0) {
            return;
         }

         this.displayTicks = 60;
         int remaining = MathHelper.func_76125_a(this.experience.computeDifference(currXp) / 6, 1, 4000);
         if (currXp.hasMoreThan(this.experience)) {
            this.mc
               .func_147118_V()
               .func_147682_a(
                  PositionedSoundRecord.func_147674_a(
                     new ResourceLocation(SHSounds.BLOCK_SUITAUGMENTOR_INVEST.toString()), 1.15F + 0.01F * (1.0F - Math.min(remaining / 200.0F, 1.0F))
                  )
               );
            this.experience.add(remaining);
         } else {
            this.mc
               .func_147118_V()
               .func_147682_a(
                  PositionedSoundRecord.func_147674_a(
                     new ResourceLocation(SHSounds.BLOCK_SUITAUGMENTOR_INVEST.toString()), 0.6F - 0.01F * (1.0F - Math.min(remaining / 200.0F, 1.0F))
                  )
               );
            this.experience.remove(remaining);
         }
      }
   }
}
