package com.fiskmods.heroes.common.bullet;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.compat.IIconRegister;
import com.fiskmods.heroes.client.compat.TextureMap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.client.resources.language.I18n;

public class BulletPropellant extends BulletComponentRegistry.BulletComponent<BulletPropellant> implements ProjectileBehavior {
   public static final BulletComponentRegistry<BulletPropellant> REGISTRY = new BulletComponentRegistry<>("gunpowder");
   public static final BulletPropellant REDSTONE = new BulletPropellantIcons(1, -0.2F, -0.1F, -0.15F).setTexture("red_flash");
   public static final BulletPropellant OLIVINE = new BulletPropellantIcons(1, -0.2F, 0.2F, -0.05F).setTexture("green_flash");
   public static final BulletPropellant GLOWSTONE = new BulletPropellantIcons(1, -0.1F, 0.1F, -0.05F).setTexture("yellow_flash");
   public static final BulletPropellant GUNPOWDER = new BulletPropellant(2, 0.0F, 0.0F, 0.0F);
   public static final BulletPropellant BLAZE_POWDER = new BulletPropellant(3, 0.1F, 0.1F, 0.05F).setRecoil(1.5F);
   public static final BulletPropellant NEXUS_SOIL = new BulletPropellantIcons(4, 0.2F, 0.3F, 0.2F).setTexture("purple_flash").setRecoil(2.0F);
   public static final BulletPropellant DWARF_STAR = new BulletPropellantIcons(5, 0.3F, 0.2F, 0.15F).setTexture("blue_flash").setRecoil(1.5F);
   public final int power;
   public final float range;
   public final float speed;
   public final float damage;
   private Item item;
   private float recoil = 1.0F;
   @SideOnly(Side.CLIENT)
   private IIcon icon;

   public static BulletPropellant get(String key) {
      return REGISTRY.getObject(key);
   }

   public static BulletPropellant get(int id) {
      return REGISTRY.getObjectById(id);
   }

   public static String getName(BulletPropellant value) {
      return REGISTRY.getNameForObject(value);
   }

   public static int getId(BulletPropellant value) {
      return value == null ? 0 : REGISTRY.getIDForObject(value);
   }

   public static void register() {
      REGISTRY.register(0, "gunpowder", GUNPOWDER, Items.gunpowder);
      REGISTRY.register(1, "glowstone", GLOWSTONE, Items.glowstone_dust);
      REGISTRY.register(2, "redstone", REDSTONE, Items.redstone);
      REGISTRY.register(3, "blaze_powder", BLAZE_POWDER, Items.blaze_powder);
      REGISTRY.register(4, "radiant_olivine", OLIVINE, ModItems.radiantOlivineDust);
      REGISTRY.register(5, "nexus_soil", NEXUS_SOIL, Item.getItemFromBlock(ModBlocks.nexusSoil));
      REGISTRY.register(6, "dwarf_star", DWARF_STAR, ModItems.rawDwarfStar);
   }

   public BulletPropellant(int power, float range, float speed, float damage) {
      this.power = power;
      this.range = range + 1.0F;
      this.speed = speed + 1.0F;
      this.damage = damage + 1.0F;
   }

   public BulletPropellant setRecoil(float recoil) {
      this.recoil = recoil;
      return this;
   }

   public float getRecoil() {
      return this.recoil;
   }

   @SideOnly(Side.CLIENT)
   public void setupMuzzleFlash(IIcon[] icons) {
      icons[0] = Blocks.fire.getFireIcon(0);
      icons[1] = Blocks.fire.getFireIcon(1);
      Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
   }

   @Override
   public String getLocalizedName() {
      return Language.translateToLocal("tooltip.bullet.propellant." + this.getName());
   }

   public String getTextureName() {
      return this.getDomain() + ":bullet_propellant_" + this.getName();
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon() {
      return this.icon;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
   }
}
