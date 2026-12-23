package com.fiskmods.heroes.client.sound;

import com.fiskmods.gameboii.sound.ISoundInstance;
import com.fiskmods.gameboii.sound.Sound;
import com.fiskmods.heroes.client.gui.GuiGameboii;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.MovingSound;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;

@SideOnly(Side.CLIENT)
public class MovingSoundGameboii extends MovingSound implements ISoundInstance {
   public final LivingEntity entity;
   public final Sound.Category category;
   private final float defVolume;
   private final float defPitch;

   public MovingSoundGameboii(ResourceLocation location, LivingEntity entity, Sound.Category category, float volume, float pitch) {
      super(location);
      this.entity = entity;
      this.category = category;
      this.defPitch = this.pitch = pitch;
      this.defVolume = this.volume = volume;
   }

   @Override
   public void stop() {
      this.donePlaying = true;
   }

   @Override
   public void setVolume(float volume) {
   }

   public void update() {
      Minecraft mc = Minecraft.getInstance();
      if (!this.entity.isDead
         && this.entity.getMainHandItem() != null
         && this.entity.getMainHandItem().getItem() == ModItems.gameboii
         && (this.entity != mc.player || mc.currentScreen instanceof GuiGameboii)) {
         this.xPosF = (float)this.entity.getX();
         this.yPosF = (float)this.entity.getY();
         this.zPosF = (float)this.entity.getZ();
         this.volume = this.defVolume * this.category.getVolume();
         this.pitch = this.defPitch * TickrateHandler.clientTickrate / 20.0F;
      } else {
         this.donePlaying = true;
      }
   }
}
