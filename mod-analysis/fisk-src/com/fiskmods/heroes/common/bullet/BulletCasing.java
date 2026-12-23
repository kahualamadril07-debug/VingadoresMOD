package com.fiskmods.heroes.common.bullet;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

public class BulletCasing extends BulletComponentRegistry.BulletComponent<BulletCasing> implements ProjectileBehavior {
   public static final BulletComponentRegistry<BulletCasing> REGISTRY = new BulletComponentRegistry<>("iron");
   public static final BulletCasing WOOD = new BulletCasing(1, -0.3F, -0.2F, 0.0F);
   public static final BulletCasing GOLD = new BulletCasing(2, 0.2F, -0.2F, 0.1F);
   public static final BulletCasing IRON = new BulletCasing(2, 0.0F, 0.0F, 0.0F);
   public static final BulletCasing TITANIUM = new BulletCasing(3, -0.15F, 0.1F, 0.0F);
   public static final BulletCasing GOLD_TITANIUM = new BulletCasing(4, 0.15F, 0.05F, 0.0F);
   public static final BulletCasing VIBRANIUM = new BulletCasing(5, 0.2F, 0.1F, -0.2F);
   public static final BulletCasing DWARF_STAR = new BulletCasing(5, -0.05F, 0.15F, 0.1F);
   public final int tolerance;
   public final float accuracy;
   public final float damage;
   public final float range;
   private Item item;
   @SideOnly(Side.CLIENT)
   private IIcon icon;

   public static BulletCasing get(String key) {
      return REGISTRY.getObject(key);
   }

   public static BulletCasing get(int id) {
      return REGISTRY.getObjectById(id);
   }

   public static String getName(BulletCasing value) {
      return REGISTRY.getNameForObject(value);
   }

   public static int getId(BulletCasing value) {
      return value == null ? 0 : REGISTRY.getIDForObject(value);
   }

   public static void register() {
      REGISTRY.register(0, "iron", IRON, Items.field_151042_j);
      REGISTRY.register(1, "gold", GOLD, Items.field_151043_k);
      REGISTRY.register(2, "wood", WOOD, Item.func_150898_a(Blocks.field_150344_f));
      REGISTRY.register(3, "titanium", TITANIUM, ModItems.titaniumIngot);
      REGISTRY.register(4, "gold_titanium", GOLD_TITANIUM, ModItems.goldTitaniumIngot);
      REGISTRY.register(5, "vibranium", VIBRANIUM, ModItems.vibraniumIngot);
      REGISTRY.register(6, "dwarf_star", DWARF_STAR, ModItems.dwarfStarAlloy);
   }

   public BulletCasing(int tolerance, float accuracy, float damage, float range) {
      this.tolerance = tolerance;
      this.accuracy = accuracy + 1.0F;
      this.damage = damage + 1.0F;
      this.range = range + 1.0F;
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.func_74838_a("tooltip.bullet.casing." + this.getName());
   }

   public String getTextureName() {
      return this.getDomain() + ":bullets/bullet_casing_" + this.getName();
   }

   public ResourceLocation getTextureLocation() {
      return new ResourceLocation(this.getDomain(), "textures/models/bullets/bullet_casing_" + this.getName() + ".png");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon() {
      return this.icon;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.icon = iconRegister.func_94245_a(this.getTextureName());
   }
}
