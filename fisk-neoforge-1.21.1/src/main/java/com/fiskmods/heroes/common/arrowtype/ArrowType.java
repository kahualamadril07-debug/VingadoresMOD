package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.data.arrow.DefaultArrowData;
import com.fiskmods.heroes.common.data.arrow.IArrowData;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskRegistryNumerical;
import java.lang.reflect.Constructor;
import java.util.function.BiFunction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Port fiel de ArrowType (1.7.10) para NeoForge 1.21.1: tipos de flecha do mod.
 * API original preservada (register/getArrowFromName/getNameForArrow/getIdFromArrow/getArrowById/
 * getDataFactory/setDataFactory/setDamage/setVelocity/setGravity/newInstance/shoot/makeItem);
 * registro dos tipos concretos na fase 3 lote arrow.
 */
public class ArrowType<T extends EntityTrickArrow> extends FiskRegistryEntry<ArrowType<T>> {
   public static final FiskRegistryNumerical<ArrowType<EntityTrickArrow>> REGISTRY = new FiskRegistryNumerical<>("fiskheroes", "normal");
   public final Class<T> entity;
   private BiFunction<ArrowType<T>, T, IArrowData> dataFactory;
   private float damageMultiplier = 1.0F;
   private float velocityFactor = 1.5F; // fiel: default original 1.5F (port estava 1.0F)
   private float gravityFactor = 0.05F; // fiel: default original 0.05F (port estava 1.0F)
   private T dummyEntity;

   public static void register(int id, String key, ArrowType value) {
      REGISTRY.putObject(key, value);
   }

   public static ArrowType getArrowFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getNameForArrow(ArrowType value) {
      return REGISTRY.getNameForObject(value);
   }

   public static int getIdFromArrow(ArrowType value) {
      return value != null ? value.getId() : -1;
   }

   public static ArrowType getArrowById(int id) {
      for (ArrowType t : REGISTRY) {
         if (t.getId() == id) {
            return t;
         }
      }

      return null;
   }

   public ArrowType(Class<T> clazz) {
      this.entity = clazz;
   }

   public int getId() {
      return REGISTRY.getIDForObject((ArrowType<EntityTrickArrow>)this);
   }

   public BiFunction<ArrowType<T>, T, IArrowData> getDataFactory() {
      return this.dataFactory != null ? this.dataFactory : (t, e) -> null;
   }

   public ArrowType setDataFactory(BiFunction<ArrowType<T>, T, IArrowData> func) {
      this.dataFactory = func;
      return this;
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

   // fiel-adaptado: reflexao no ctor (EntityType, Level) via SHEntities.ARROW_TYPES
   // (o original refletia o ctor (World)/(World,double,double,double))
   public T newInstance(Level world) {
      try {
         var holder = SHEntities.ARROW_TYPES.get(this);
         EntityType<?> entityType = holder != null ? holder.get() : null;
         Constructor<T> ctor = this.entity.getDeclaredConstructor(EntityType.class, Level.class);
         ctor.setAccessible(true);
         return ctor.newInstance(entityType, world);
      } catch (ReflectiveOperationException e) {
         e.printStackTrace();
         return null;
      }
   }

   public T newInstance(Level world, double x, double y, double z) {
      T instance = this.newInstance(world);
      if (instance != null) {
         instance.setPos(x, y, z);
      }

      return instance;
   }

   public ItemStack makeItem(int stackSize) {
      ItemStack stack = new ItemStack(ModItems.trickArrow, stackSize);
      stack.setDamageValue(getIdFromArrow(this));
      return stack;
   }

   public ItemStack makeItem() {
      return this.makeItem(1);
   }

   // fiel: getDummyEntity (1.7.10): entidade fantasma reusavel para renderizar a
   // flecha (ex.: loop de flechas da aljava); NOTA 1.21.1: o worldObj do original
   // nao e religado a cada chamada (a dummy nasce no level do primeiro atirador)
   public T getDummyEntity(LivingEntity shooter) {
      if (this.dummyEntity == null) {
         this.dummyEntity = this.newInstance(shooter.level(), 0.0, 0.0, 0.0);
         if (this.dummyEntity != null) {
            this.dummyEntity.setArrowId(getIdFromArrow(this));
            this.dummyEntity.setArrowItem(this.makeItem());
         }
      }

      if (this.dummyEntity == null) {
         return null;
      }

      HeroIteration iter = HeroTracker.iter(shooter);
      this.dummyEntity.setHero(iter != null ? iter.getName() : null);
      this.dummyEntity.tickCount = shooter.tickCount;
      return this.dummyEntity;
   }

   // fiel: setDefaultDataFactory (fábrica de dados padrão de outro tipo)
   public ArrowType setDefaultDataFactory(ArrowType type) {
      return this.setDataFactory((t, e) -> new DefaultArrowData(type, e));
   }

   // fiel-adaptado: newInstance com atirador — ctor (World, shooter, speed, horizontal) do
   // original vira newInstance + initTrickArrow no port (registro por EntityType)
   public T newInstance(Level world, LivingEntity shooter, float speed, boolean horizontal) {
      T instance = this.newInstance(world);
      if (instance != null) {
         instance.initTrickArrow(shooter, speed, horizontal);
      }

      return instance;
   }

   // fiel: shoot do original (velocidade x Rule.VELMULT_ARROW; dispenser via DispenserBlock)
   public T shoot(Level world, LivingEntity shooter, net.minecraft.core.dispenser.BlockSource source, ItemStack bow, ItemStack arrow, float f) {
      if (!world.isClientSide()) {
         T entity = null;
         if (shooter != null) {
            entity = this.newInstance(
               world,
               shooter,
               f * com.fiskmods.heroes.common.config.Rule.VELMULT_ARROW.getHero(shooter),
               com.fiskmods.heroes.common.data.var.Vars.HORIZONTAL_BOW.get(shooter)
            );
         } else if (source != null) {
            net.minecraft.core.dispenser.IPosition pos = net.minecraft.world.level.block.DispenserBlock.getDispensePosition(source);
            entity = this.newInstance(world, pos.x(), pos.y(), pos.z());
         }

         if (entity != null) {
            arrow = arrow.copy();
            arrow.setCount(1);
            this.onShoot(shooter, source, entity, bow, arrow, f);
            if (source != null) {
               net.minecraft.core.Direction facing = source.state().hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING)
                  ? source.state().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING)
                  : net.minecraft.core.Direction.NORTH;
               entity.shootArrow(facing.getStepX(), facing.getStepY(), facing.getStepZ(), 4.0F * entity.getVelocityFactor(), 2.0F);
            }

            return entity;
         }
      }

      return null;
   }

   // fiel: onShoot do original (item/id/herói/dano/pickup/NoEntity/crit/encantamentos do arco)
   public void onShoot(LivingEntity shooter, net.minecraft.core.dispenser.BlockSource source, T entity, ItemStack bow, ItemStack arrow, float f) {
      entity.setArrowItem(arrow);
      entity.setArrowId(getIdFromArrow(this));
      if (shooter != null) {
         HeroIteration iter = HeroTracker.iter(shooter);
         entity.setHero(iter != null ? iter.getName() : null);
         entity.setDamage(
            com.fiskmods.heroes.common.entity.attribute.ArmorAttribute.ARROW_DAMAGE.get(
               shooter,
               entity.getDamage() * com.fiskmods.heroes.common.config.Rule.DMGMULT_ARROW.get(shooter, iter).floatValue()
            )
         );
         if (shooter instanceof net.minecraft.world.entity.player.Player player && player.isCreative()) {
            entity.setTrickPickupStatus(2);
         }
      } else if (source != null) {
         entity.setDamage(entity.getDamage() * 2.0);
         entity.setTrickPickupStatus(1);
      }

      var customData = arrow.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY);
      if (customData.contains("NoEntity") && customData.copyTag().getBoolean("NoEntity")) {
         entity.setNoEntity();
      }

      if (f == 1.0F) {
         entity.setCrit(true);
      }

      var enchantments = entity.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
      int power = enchantments.get(net.minecraft.world.item.enchantment.Enchantments.POWER)
         .map(h -> net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(h, bow))
         .orElse(0);
      int punch = enchantments.get(net.minecraft.world.item.enchantment.Enchantments.PUNCH)
         .map(h -> net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(h, bow))
         .orElse(0);
      if (power > 0) {
         entity.setDamage(entity.getDamage() + power * 0.5 + 0.5);
      }

      if (punch > 0) {
         entity.setKnockbackStrength(punch);
      }

      int flame = enchantments.get(net.minecraft.world.item.enchantment.Enchantments.FLAME)
         .map(h -> net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(h, bow))
         .orElse(0);
      if (flame > 0) {
         entity.igniteForSeconds(5.0F); // NOTA: setSecondsOnFire(1.7) -> igniteForSeconds no 1.21.1
      }

      entity.level().addFreshEntity(entity);
   }

   // fiel: canDispense padrão
   public boolean canDispense(net.minecraft.core.dispenser.BlockSource source, ItemStack stack) {
      return true;
   }

   // fiel: defaults de consumo/item (subclasses sobrescrevem)
   public ItemStack[] onEaten(ItemStack stack, Level world, net.minecraft.world.entity.player.Player player) {
      return new ItemStack[0];
   }

   public boolean isEdible(ItemStack stack, net.minecraft.world.entity.player.Player player) {
      return false;
   }

   public int getHealAmount(ItemStack stack) {
      return 0;
   }

   public float getSaturationModifier(ItemStack stack) {
      return 0.0F;
   }

   public net.minecraft.world.item.UseAnim getItemUseAction(ItemStack stack) {
      return net.minecraft.world.item.UseAnim.NONE;
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 32;
   }

   public boolean hasEffect(ItemStack stack, int pass) {
      return false;
   }

   public int getRenderPasses(int metadata) {
      return 1;
   }

   public int getColor(ItemStack stack, int pass) {
      return -1;
   }

   public String getTextureName() {
      return this.getRegistryName().getNamespace() + ":arrows/" + this.getRegistryName().getPath() + "_arrow";
   }

   // fiel: matches (1.7.10): o stack é deste tipo de flecha? (lógica original)
   public boolean matches(net.minecraft.world.item.ItemStack stack) {
      return stack != null && !stack.isEmpty() && stack.getItem() == com.fiskmods.heroes.common.item.ModItems.trickArrow && com.fiskmods.heroes.common.item.ItemTrickArrow.getType(stack) == this;
   }
}
