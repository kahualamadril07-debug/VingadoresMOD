package com.fiskmods.heroes.client.sound;

import com.fiskmods.gameboii.sound.ISoundInstance;
import com.fiskmods.gameboii.sound.Sound;
import com.fiskmods.heroes.client.gui.GuiGameboii;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.item.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public class MovingSoundGameboii extends MovingSound implements ISoundInstance {
   public final EntityLivingBase entity;
   public final Sound.Category category;
   private final float defVolume;
   private final float defPitch;

   public MovingSoundGameboii(ResourceLocation location, EntityLivingBase entity, Sound.Category category, float volume, float pitch) {
      super(location);
      this.entity = entity;
      this.category = category;
      this.defPitch = this.field_147663_c = pitch;
      this.defVolume = this.field_147662_b = volume;
   }

   @Override
   public void stop() {
      this.field_147668_j = true;
   }

   @Override
   public void setVolume(float volume) {
   }

   public void func_73660_a() {
      Minecraft mc = Minecraft.func_71410_x();
      if (!this.entity.field_70128_L
         && this.entity.func_70694_bm() != null
         && this.entity.func_70694_bm().func_77973_b() == ModItems.gameboii
         && (this.entity != mc.field_71439_g || mc.field_71462_r instanceof GuiGameboii)) {
         this.field_147660_d = (float)this.entity.field_70165_t;
         this.field_147661_e = (float)this.entity.field_70163_u;
         this.field_147658_f = (float)this.entity.field_70161_v;
         this.field_147662_b = this.defVolume * this.category.getVolume();
         this.field_147663_c = this.defPitch * TickrateHandler.clientTickrate / 20.0F;
      } else {
         this.field_147668_j = true;
      }
   }
}
