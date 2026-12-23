package com.fiskmods.heroes.common.bullet;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import com.fiskmods.heroes.common.compat.IIcon;

public class BulletPropellantIcons extends BulletPropellant {
   private String textureName;
   @SideOnly(Side.CLIENT)
   private IIcon[] flashIcons;

   public BulletPropellantIcons(int power, float range, float speed, float damage) {
      super(power, range, speed, damage);
   }

   public BulletPropellantIcons setTexture(String texture) {
      this.textureName = texture;
      return this;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void setupMuzzleFlash(IIcon[] icons) {
      icons[0] = this.flashIcons[0];
      icons[1] = this.flashIcons[1];
      Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationItemsTexture);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerIcons(IIconRegister iconRegister) {
      super.registerIcons(iconRegister);
      this.flashIcons = new IIcon[2];
      this.flashIcons[0] = iconRegister.registerIcon("fiskheroes:muzzle/" + this.textureName + "_layer_0");
      this.flashIcons[1] = iconRegister.registerIcon("fiskheroes:muzzle/" + this.textureName + "_layer_1");
   }
}
