package com.fiskmods.heroes.common.bullet;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.resources.language.I18n;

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
      REGISTRY.register(0, "iron", IRON, Items.iron_ingot);
      REGISTRY.register(1, "gold", GOLD, Items.gold_ingot);
      REGISTRY.register(2, "wood", WOOD, Item.getItemFromBlock(Blocks.planks));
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
      return Language.translateToLocal("tooltip.bullet.casing." + this.getName());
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
      this.icon = iconRegister.registerIcon(this.getTextureName());
   }
}
