package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.arrow.DefaultArrowData;
import com.fiskmods.heroes.common.data.arrow.IArrowData;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskRegistryNumerical;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.block.BlockDispenser;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ArrowType<T extends EntityTrickArrow> extends FiskRegistryEntry<ArrowType<T>> implements IItemListEntry {
   public static final FiskRegistryNumerical<ArrowType<EntityTrickArrow>> REGISTRY = new FiskRegistryNumerical<>("fiskheroes", "normal");
   public final Class<T> entity;
   private BiFunction<ArrowType<T>, T, IArrowData> dataFactory = DefaultArrowData::new;
   private T dummyEntity;
   private float damageMultiplier = 1.0F;
   private float velocityFactor = 1.5F;
   private float gravityFactor = 0.05F;
   @SideOnly(Side.CLIENT)
   public IIcon icon;

   public static void register(int id, String key, ArrowType value) {
      REGISTRY.addObject(id, key, value);
   }

   public static ArrowType getArrowFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getNameForArrow(ArrowType value) {
      return REGISTRY.getNameForObject(value);
   }

   public static int getIdFromArrow(ArrowType value) {
      return value == null ? 0 : REGISTRY.getIDForObject(value);
   }

   public static ArrowType getArrowById(int id) {
      return REGISTRY.getObjectById(id);
   }

   public ArrowType(Class<T> clazz) {
      this.entity = clazz;
   }

   public BiFunction<ArrowType<T>, T, IArrowData> getDataFactory() {
      return this.dataFactory;
   }

   public ArrowType setDataFactory(BiFunction<ArrowType<T>, T, IArrowData> func) {
      this.dataFactory = func != null ? func : (t, e) -> null;
      return this;
   }

   public ArrowType setDefaultDataFactory(ArrowType type) {
      return this.setDataFactory((t, e) -> new DefaultArrowData(type, e));
   }

   public float getDamageMultiplier() {
      return this.damageMultiplier;
   }

   public float getVelocityFactor() {
      return this.velocityFactor;
   }

   public float getGravityFactor() {
      return this.gravityFactor;
   }

   public ArrowType setDamage(float multiplier) {
      this.damageMultiplier = multiplier;
      return this;
   }

   public ArrowType setVelocity(float factor) {
      this.velocityFactor = factor;
      return this;
   }

   public ArrowType setGravity(float factor) {
      this.gravityFactor = factor;
      return this;
   }

   public T newInstance(World world) {
      try {
         return this.entity.getConstructor(World.class).newInstance(world);
      } catch (Exception e) {
         e.printStackTrace();
         return null;
      }
   }

   public T newInstance(World world, double x, double y, double z) {
      try {
         return this.entity.getConstructor(World.class, double.class, double.class, double.class).newInstance(world, x, y, z);
      } catch (Exception e) {
         e.printStackTrace();
         return null;
      }
   }

   public T newInstance(World world, EntityLivingBase shooter, float speed, boolean horizontal) {
      try {
         return this.entity.getConstructor(World.class, EntityLivingBase.class, float.class, boolean.class).newInstance(world, shooter, speed, horizontal);
      } catch (Exception e) {
         e.printStackTrace();
         return null;
      }
   }

   public T shoot(World world, EntityLivingBase shooter, IBlockSource source, ItemStack bow, ItemStack arrow, float f) {
      if (!world.field_72995_K) {
         T entity = null;
         if (shooter != null) {
            entity = this.newInstance(world, shooter, f * Rule.VELMULT_ARROW.getHero(shooter), Vars.HORIZONTAL_BOW.get(shooter));
         } else if (source != null) {
            IPosition pos = BlockDispenser.func_149939_a(source);
            entity = this.newInstance(world, pos.func_82615_a(), pos.func_82617_b(), pos.func_82616_c());
         }

         if (entity != null) {
            arrow = arrow.func_77946_l();
            arrow.field_77994_a = 1;
            this.onShoot(shooter, source, entity, bow, arrow, f);
            if (source != null) {
               EnumFacing facing = BlockDispenser.func_149937_b(source.func_82620_h());
               entity.func_70186_c(facing.func_82601_c(), facing.func_96559_d(), facing.func_82599_e(), 4.0F * entity.getVelocityFactor(), 2.0F);
            }

            return entity;
         }
      }

      return null;
   }

   public void onShoot(EntityLivingBase shooter, IBlockSource source, T entity, ItemStack bow, ItemStack arrow, float f) {
      entity.setArrowItem(arrow);
      entity.setArrowId(getIdFromArrow(this));
      if (shooter != null) {
         HeroIteration iter = HeroTracker.iter(shooter);
         entity.setHero(iter != null ? iter.getName() : null);
         entity.func_70239_b(ArmorAttribute.ARROW_DAMAGE.get(shooter, entity.func_70242_d() * Rule.DMGMULT_ARROW.get(shooter, iter).floatValue()));
         if (shooter instanceof EntityPlayer && ((EntityPlayer)shooter).field_71075_bZ.field_75098_d) {
            entity.field_70251_a = 2;
         }
      } else if (source != null) {
         entity.func_70239_b(entity.func_70242_d() * 2.0);
         entity.field_70251_a = 1;
      }

      if (arrow.func_77942_o() && arrow.func_77978_p().func_74767_n("NoEntity")) {
         entity.setNoEntity();
      }

      if (f == 1.0F) {
         entity.func_70243_d(true);
      }

      int power = EnchantmentHelper.func_77506_a(Enchantment.field_77345_t.field_77352_x, bow);
      int punch = EnchantmentHelper.func_77506_a(Enchantment.field_77344_u.field_77352_x, bow);
      if (power > 0) {
         entity.func_70239_b(entity.func_70242_d() + power * 0.5 + 0.5);
      }

      if (punch > 0) {
         entity.func_70240_a(punch);
      }

      if (EnchantmentHelper.func_77506_a(Enchantment.field_77343_v.field_77352_x, bow) > 0) {
         entity.func_70015_d(100);
      }

      entity.field_70170_p.func_72838_d(entity);
   }

   public T getDummyEntity(EntityLivingBase shooter) {
      if (this.dummyEntity == null) {
         this.dummyEntity = this.newInstance(shooter.field_70170_p, 0.0, 0.0, 0.0);
         this.dummyEntity.setArrowId(getIdFromArrow(this));
         this.dummyEntity.setArrowItem(this.makeItem());
      }

      HeroIteration iter = HeroTracker.iter(shooter);
      this.dummyEntity.setHero(iter != null ? iter.getName() : null);
      this.dummyEntity.field_70173_aa = shooter.field_70173_aa;
      this.dummyEntity.field_70170_p = shooter.field_70170_p;
      return this.dummyEntity;
   }

   public ItemStack makeItem(int stackSize) {
      return new ItemStack(ModItems.trickArrow, stackSize, getIdFromArrow(this));
   }

   public ItemStack makeItem() {
      return this.makeItem(1);
   }

   public boolean matches(ItemStack stack) {
      return stack.func_77973_b() == ModItems.trickArrow && stack.func_77960_j() == getIdFromArrow(this);
   }

   public boolean canDispense(IBlockSource blockSource, ItemStack stack) {
      return true;
   }

   public void getSubItems(Item item, CreativeTabs tab, List list) {
      list.add(this.makeItem());
   }

   public String getTextureName() {
      return this.getDomain() + ":arrows/" + this.getRegistryName().func_110623_a() + "_arrow";
   }

   public ItemStack[] onEaten(ItemStack stack, World world, EntityPlayer player) {
      return new ItemStack[0];
   }

   public boolean isEdible(ItemStack stack, EntityPlayer player) {
      return false;
   }

   public int getHealAmount(ItemStack stack) {
      return 0;
   }

   public float getSaturationModifier(ItemStack stack) {
      return 0.0F;
   }

   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.none;
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 32;
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean flag) {
      ItemStack stack1 = ItemTrickArrow.getItem(stack);
      if (stack1 != null) {
         stack1.func_77973_b().func_77624_a(stack1, player, list, flag);
      }
   }

   @SideOnly(Side.CLIENT)
   public boolean hasEffect(ItemStack stack, int pass) {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getItemIcon(int damage, int pass) {
      return this.icon;
   }

   @SideOnly(Side.CLIENT)
   public int getRenderPasses(int metadata) {
      return 1;
   }

   @SideOnly(Side.CLIENT)
   public int getColor(ItemStack stack, int pass) {
      return -1;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.icon = iconRegister.func_94245_a(this.getTextureName());
   }

   @Override
   public void getListItems(Item item, CreativeTabs tab, List list) {
      list.add(this.makeItem());
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return stack.func_77977_a();
   }
}
