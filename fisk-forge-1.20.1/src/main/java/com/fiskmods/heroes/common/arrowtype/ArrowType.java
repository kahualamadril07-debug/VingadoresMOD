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
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.block.BlockDispenser;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.EnumAction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.level.Level;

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

   public T newInstance(Level world) {
      try {
         return this.entity.getConstructor(Level.class).newInstance(world);
      } catch (Exception e) {
         e.printStackTrace();
         return null;
      }
   }

   public T newInstance(Level world, double x, double y, double z) {
      try {
         return this.entity.getConstructor(Level.class, double.class, double.class, double.class).newInstance(world, x, y, z);
      } catch (Exception e) {
         e.printStackTrace();
         return null;
      }
   }

   public T newInstance(Level world, LivingEntity shooter, float speed, boolean horizontal) {
      try {
         return this.entity.getConstructor(Level.class, LivingEntity.class, float.class, boolean.class).newInstance(world, shooter, speed, horizontal);
      } catch (Exception e) {
         e.printStackTrace();
         return null;
      }
   }

   public T shoot(Level world, LivingEntity shooter, IBlockSource source, ItemStack bow, ItemStack arrow, float f) {
      if (!world.isRemote) {
         T entity = null;
         if (shooter != null) {
            entity = this.newInstance(world, shooter, f * Rule.VELMULT_ARROW.getHero(shooter), Vars.HORIZONTAL_BOW.get(shooter));
         } else if (source != null) {
            IPosition pos = BlockDispenser.getIPositionFromBlockSource(source);
            entity = this.newInstance(world, pos.getX(), pos.getY(), pos.getZ());
         }

         if (entity != null) {
            arrow = arrow.copy();
            arrow.stackSize = 1;
            this.onShoot(shooter, source, entity, bow, arrow, f);
            if (source != null) {
               Direction facing = BlockDispenser.getFacingDirection(source.getBlockMetadata());
               entity.setThrowableHeading(facing.getFrontOffsetX(), facing.getFrontOffsetY(), facing.getFrontOffsetZ(), 4.0F * entity.getVelocityFactor(), 2.0F);
            }

            return entity;
         }
      }

      return null;
   }

   public void onShoot(LivingEntity shooter, IBlockSource source, T entity, ItemStack bow, ItemStack arrow, float f) {
      entity.setArrowItem(arrow);
      entity.setArrowId(getIdFromArrow(this));
      if (shooter != null) {
         HeroIteration iter = HeroTracker.iter(shooter);
         entity.setHero(iter != null ? iter.getName() : null);
         entity.setDamage(ArmorAttribute.ARROW_DAMAGE.get(shooter, entity.getDamage() * Rule.DMGMULT_ARROW.get(shooter, iter).floatValue()));
         if (shooter instanceof Player && ((Player)shooter).capabilities.isCreativeMode) {
            entity.canBePickedUp = 2;
         }
      } else if (source != null) {
         entity.setDamage(entity.getDamage() * 2.0);
         entity.canBePickedUp = 1;
      }

      if (arrow.hasTagCompound() && arrow.getTagCompound().getBoolean("NoEntity")) {
         entity.setNoEntity();
      }

      if (f == 1.0F) {
         entity.setIsCritical(true);
      }

      int power = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, bow);
      int punch = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, bow);
      if (power > 0) {
         entity.setDamage(entity.getDamage() + power * 0.5 + 0.5);
      }

      if (punch > 0) {
         entity.setKnockbackStrength(punch);
      }

      if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, bow) > 0) {
         entity.setFire(100);
      }

      entity.worldObj.spawnEntityInWorld(entity);
   }

   public T getDummyEntity(LivingEntity shooter) {
      if (this.dummyEntity == null) {
         this.dummyEntity = this.newInstance(shooter.worldObj, 0.0, 0.0, 0.0);
         this.dummyEntity.setArrowId(getIdFromArrow(this));
         this.dummyEntity.setArrowItem(this.makeItem());
      }

      HeroIteration iter = HeroTracker.iter(shooter);
      this.dummyEntity.setHero(iter != null ? iter.getName() : null);
      this.dummyEntity.ticksExisted = shooter.ticksExisted;
      this.dummyEntity.worldObj = shooter.worldObj;
      return this.dummyEntity;
   }

   public ItemStack makeItem(int stackSize) {
      return new ItemStack(ModItems.trickArrow, stackSize, getIdFromArrow(this));
   }

   public ItemStack makeItem() {
      return this.makeItem(1);
   }

   public boolean matches(ItemStack stack) {
      return stack.getItem() == ModItems.trickArrow && stack.getMetadata() == getIdFromArrow(this);
   }

   public boolean canDispense(IBlockSource blockSource, ItemStack stack) {
      return true;
   }

   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      list.add(this.makeItem());
   }

   public String getTextureName() {
      return this.getDomain() + ":arrows/" + this.getRegistryName().getResourcePath() + "_arrow";
   }

   public ItemStack[] onEaten(ItemStack stack, Level world, Player player) {
      return new ItemStack[0];
   }

   public boolean isEdible(ItemStack stack, Player player) {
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
   public void addInformation(ItemStack stack, Player player, List list, boolean flag) {
      ItemStack stack1 = ItemTrickArrow.getItem(stack);
      if (stack1 != null) {
         stack1.getItem().addInformation(stack1, player, list, flag);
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
      this.icon = iconRegister.registerIcon(this.getTextureName());
   }

   @Override
   public void getListItems(Item item, CreativeModeTab tab, List list) {
      list.add(this.makeItem());
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return stack.getUnlocalizedName();
   }
}
