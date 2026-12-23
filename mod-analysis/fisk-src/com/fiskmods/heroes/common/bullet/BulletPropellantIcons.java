package com.fiskmods.heroes.common.bullet;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;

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
      Minecraft.func_71410_x().func_110434_K().func_110577_a(TextureMap.field_110576_c);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerIcons(IIconRegister iconRegister) {
      super.registerIcons(iconRegister);
      this.flashIcons = new IIcon[2];
      this.flashIcons[0] = iconRegister.func_94245_a("fiskheroes:muzzle/" + this.textureName + "_layer_0");
      this.flashIcons[1] = iconRegister.func_94245_a("fiskheroes:muzzle/" + this.textureName + "_layer_1");
   }
}
