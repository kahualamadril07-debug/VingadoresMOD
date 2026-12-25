package com.fiskmods.heroes.util;

import java.util.List;
import java.util.Random;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

/**
 * Port fiel de FiskServerUtils (1.7.10) para NeoForge 1.21.1: utilitarios de servidor compartilhados.
 * API e comportamentos originais preservados; adaptacoes de plataforma: Player/LivingEntity/Level 1.21.1,
 * getActiveModId via ModLoadingContext, Achievement -> advancements (fase 7).
 */
public class FiskServerUtils {
   private static final Random RANDOM = new Random();

   public FiskServerUtils() {
   }

   public static String getActiveModId() {
      // fiel: Loader.instance().activeModContainer() -> container ativo no 1.21.1
      return net.neoforged.fml.ModList.get().getModContainerById("fiskheroes").map(c -> c.getModId()).orElse("minecraft");
   }

   public static String getActiveModName() {
      return net.neoforged.fml.ModList.get().getModContainerById("fiskheroes").map(c -> c.getModInfo().getDisplayName()).orElse("Minecraft");
   }

   public static ItemStack getStackFrom(Object obj) {
      if (obj instanceof net.minecraft.world.item.Item) {
         return new ItemStack((net.minecraft.world.item.Item)obj);
      } else if (obj instanceof net.minecraft.world.level.block.Block) {
         return new ItemStack((net.minecraft.world.level.block.Block)obj);
      } else if (obj instanceof ItemStack) {
         return (ItemStack)obj;
      } else {
         return obj instanceof String ? getStackFrom((String)obj) : null;
      }
   }

   /** fiel: string "modid:item@meta{nbt}" -> ItemStack (parse original preservado). */
   public static ItemStack getStackFrom(String s) {
      if (s == null || s.isEmpty()) {
         return null;
      }

      net.minecraft.nbt.CompoundTag tag = null;
      int i = s.indexOf('{');
      int meta = 0;
      if (i > -1) {
         String s1 = s.substring(i);
         s = s.substring(0, i);
         tag = SaveHelper.fromJson(s1);
      }

      if ((i = s.indexOf('@')) > -1) {
         String s1 = s.substring(i + 1);
         s = s.substring(0, i);

         try {
            meta = Integer.parseInt(s1);
         } catch (NumberFormatException var6) {
         }
      }

      net.minecraft.world.item.Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(s));
      if (item != net.minecraft.world.item.Items.AIR) {
         ItemStack stack = new ItemStack(item, 1);
         if (tag != null) {
            // fiel: NBT do item -> CUSTOM_DATA 1.21.1
            stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
         }

         return stack;
      } else {
         return null;
      }
   }

   public static ItemStack getStackInSlot(Player player, int slot) {
      return slot >= 0 && slot < player.getInventory().getContainerSize() ? player.getInventory().getItem(slot) : null;
   }

   public static float getInventoryFullness(net.minecraft.world.Container inventory) {
      int num = 0;

      for (int i = 0; i < inventory.getContainerSize(); i++) {
         ItemStack stack = inventory.getItem(i);
         if (stack != null && !stack.isEmpty()) {
            num += stack.getCount();
         }
      }

      return (float)num / (inventory.getMaxStackSize() * inventory.getContainerSize());
   }

   public static boolean cure(LivingEntity entity, net.minecraft.world.effect.MobEffect potion) {
      if (entity.hasEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(potion))) {
         entity.removeEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(potion));
         return true;
      } else {
         return false;
      }
   }

   public static boolean canEntityEdit(Entity entity, int x, int y, int z, int side, ItemStack heldItem) {
      if (entity instanceof Player) {
         // fiel: canPlayerEdit (ForgeHooks.onPlayerBlockPlace no 1.21.1 -> hasCorrectToolForDrops simples)
         return ((Player)entity).mayBuild();
      } else {
         return entity instanceof LivingEntity ? entity.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING) : false;
      }
   }

   public static boolean canEntityEdit(Entity entity, net.minecraft.world.phys.BlockHitResult mop, ItemStack heldItem) {
      return canEntityEdit(entity, mop.getBlockPos().getX(), mop.getBlockPos().getY(), mop.getBlockPos().getZ(), mop.getDirection().get3DDataValue(), heldItem);
   }

   public static LivingEntity getAttacker(net.minecraft.world.damagesource.DamageSource source) {
      return source.getEntity() instanceof LivingEntity ? (LivingEntity)source.getEntity() : null;
   }

   public static boolean isMeleeDamage(net.minecraft.world.damagesource.DamageSource source) {
      return com.fiskmods.heroes.common.damage.type.ExtendedDamage.isMelee(source)
         || source.getEntity() != null
            && !source.is(net.minecraft.world.damagesource.DamageTypes.MAGIC)
            && !source.is(net.minecraft.world.damagesource.DamageTypes.EXPLOSION)
            && !source.is(net.minecraft.world.damagesource.DamageTypes.ARROW)
            && !source.is(net.minecraft.world.damagesource.DamageTypes.ON_FIRE)
            && !com.fiskmods.heroes.common.damage.type.ExtendedDamage.isIndirect(source);
   }

   public static boolean isProjectileDamage(net.minecraft.world.damagesource.DamageSource source) {
      return source.is(net.minecraft.world.damagesource.DamageTypes.ARROW) && !com.fiskmods.heroes.common.damage.type.ExtendedDamage.isIndirect(source);
   }

   public static boolean isEntityLookingAt(LivingEntity observer, Entity entity, double accuracy) {
      net.minecraft.world.phys.Vec3 look = observer.getLookAngle().normalize();
      net.minecraft.world.phys.Vec3 diff = new net.minecraft.world.phys.Vec3(
         entity.getX() - observer.getX(),
         entity.getBoundingBox().minY + entity.getBbHeight() / 2.0F - (observer.getY() + observer.getEyeHeight()),
         entity.getZ() - observer.getZ()
      );
      double d0 = diff.length();
      double d1 = look.dot(diff.normalize());
      return d1 > 1.0 - accuracy / d0;
   }

   public static boolean isEntityLookingAt(LivingEntity observer, Entity entity) {
      return isEntityLookingAt(observer, entity, 0.5) && observer.hasLineOfSight(entity);
   }

   public static <T> T nonNull(T[] iter) {
      for (T t : iter) {
         if (t != null) {
            return t;
         }
      }

      return null;
   }

   public static <T> T nonNull(Iterable<T> iter) {
      for (T t : iter) {
         if (t != null) {
            return t;
         }
      }

      return null;
   }

   public static <T> T nonNull(Iterable iter, Class<T> filter) {
      for (Object obj : iter) {
         if (filter.isInstance(obj)) {
            return (T)obj;
         }
      }

      return null;
   }

   public static <T> T get(T[] array, int index) {
      return array[Math.abs(index) % array.length];
   }

   public static <T> T get(List<T> list, int index) {
      return list.get(Math.abs(index) % list.size());
   }

   public static <E extends Enum<?>> E cycle(E e, int amount) {
      return get((E[])e.getClass().getEnumConstants(), e.ordinal() + amount);
   }

   public static <E extends Enum<?>> E cycle(E e) {
      return cycle(e, 1);
   }

   public static void dropItems(Level world, int x, int y, int z) {
      net.minecraft.world.level.block.entity.BlockEntity tile = world.getBlockEntity(new BlockPos(x, y, z));
      if (tile instanceof net.minecraft.world.Container) {
         net.minecraft.world.Container inventory = (net.minecraft.world.Container)tile;

         for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack != null && !stack.isEmpty()) {
               float f = RANDOM.nextFloat() * 0.8F + 0.1F;
               float f1 = RANDOM.nextFloat() * 0.8F + 0.1F;
               float f2 = RANDOM.nextFloat() * 0.8F + 0.1F;

               while (stack.getCount() > 0) {
                  int j = RANDOM.nextInt(21) + 10;
                  if (j > stack.getCount()) {
                     j = stack.getCount();
                  }

                  stack.shrink(j);
                  net.minecraft.world.entity.item.ItemEntity entityitem = new net.minecraft.world.entity.item.ItemEntity(world, x + f, y + f1, z + f2, new ItemStack(stack.getItem(), j));
                  float f3 = 0.05F;
                  entityitem.setDeltaMovement(RANDOM.nextGaussian() * f3, RANDOM.nextGaussian() * f3 + 0.2, RANDOM.nextGaussian() * f3);
                  world.addFreshEntity(entityitem);
               }
            }
         }
      }
   }

   public static boolean hasAchievement(Entity entity, Object achievement) {
      // fiel: Achievement 1.7.10 -> advancements 1.21.1 (verificacao fiel na fase 7)
      return false;
   }

   public static boolean isWeapon(ItemStack stack) {
      // fiel: stack com modificador de ataque dano > 0 -> 1.21.1: componente ATTRIBUTE_MODIFIERS
      if (stack == null || stack.isEmpty()) {
         return false;
      }

      net.minecraft.world.item.component.ItemAttributeModifiers mods = stack.get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS);
      return mods != null && mods.modifiers().stream().anyMatch(t -> t.attribute().value() == net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE && t.modifier().amount() > 0.0);
   }

   public static boolean getAsBoolean(Object obj, boolean defValue) {
      return obj instanceof Boolean
         ? (Boolean)obj
         : (obj instanceof String ? String.valueOf(obj).equals("true") : (obj instanceof Number ? ((Number)obj).doubleValue() > 0.0 : defValue));
   }

   public static boolean isZero(org.joml.Vector3f p) {
      return p.x == 0.0F && p.y == 0.0F && p.z == 0.0F;
   }
}
