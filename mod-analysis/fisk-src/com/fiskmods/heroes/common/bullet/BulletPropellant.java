package com.fiskmods.heroes.common.bullet;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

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
      REGISTRY.register(0, "gunpowder", GUNPOWDER, Items.field_151016_H);
      REGISTRY.register(1, "glowstone", GLOWSTONE, Items.field_151114_aO);
      REGISTRY.register(2, "redstone", REDSTONE, Items.field_151137_ax);
      REGISTRY.register(3, "blaze_powder", BLAZE_POWDER, Items.field_151065_br);
      REGISTRY.register(4, "radiant_olivine", OLIVINE, ModItems.radiantOlivineDust);
      REGISTRY.register(5, "nexus_soil", NEXUS_SOIL, Item.func_150898_a(ModBlocks.nexusSoil));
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
      icons[0] = Blocks.field_150480_ab.func_149840_c(0);
      icons[1] = Blocks.field_150480_ab.func_149840_c(1);
      Minecraft.func_71410_x().func_110434_K().func_110577_a(TextureMap.field_110575_b);
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.func_74838_a("tooltip.bullet.propellant." + this.getName());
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
