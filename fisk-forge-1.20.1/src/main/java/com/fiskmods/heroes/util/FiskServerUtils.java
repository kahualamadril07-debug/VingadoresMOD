package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.ModContainer;
import java.util.List;
import java.util.Random;
import javax.vecmath.Point3f;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.entity.item.EntityItem;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffect;
import com.fiskmods.heroes.common.compat.Achievement;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.util.MovingObjectPosition;
import org.apache.commons.lang3.StringUtils;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class FiskServerUtils {
   private static final Random RANDOM = new Random();

   public FiskServerUtils() {
   }

   public static String getActiveModId() {
      ModContainer container = Loader.instance().activeModContainer();
      return container != null ? container.getModId() : "minecraft";
   }

   public static String getActiveModName() {
      ModContainer container = Loader.instance().activeModContainer();
      return container != null ? container.getName() : "Minecraft";
   }

   public static ItemStack getStackFrom(Object obj) {
      if (obj instanceof Item) {
         return new ItemStack((Item)obj);
      } else if (obj instanceof Block) {
         return new ItemStack((Block)obj);
      } else if (obj instanceof ItemStack) {
         return (ItemStack)obj;
      } else {
         return obj instanceof String ? getStackFrom((String)obj) : null;
      }
   }

   public static ItemStack getStackFrom(String s) {
      if (StringUtils.isNullOrEmpty(s)) {
         return null;
      }

      CompoundTag tag = null;
      int i = s.indexOf(123);
      int meta = 0;
      if (i > -1) {
         String s1 = s.substring(i);
         s = s.substring(0, i);
         tag = SaveHelper.fromJson(s1);
      }

      if ((i = s.indexOf(64)) > -1) {
         String s1 = s.substring(i + 1);
         s = s.substring(0, i);

         try {
            meta = Integer.parseInt(s1);
         } catch (NumberFormatException var6) {
         }
      }

      Item item = (Item)Item.itemRegistry.getObject(s);
      if (item != null) {
         ItemStack stack = new ItemStack(item, 1, meta);
         stack.setTagCompound(tag);
         return stack;
      } else {
         return null;
      }
   }

   public static ItemStack getStackInSlot(Player player, int slot) {
      return slot >= 0 && slot < player.inventory.getSizeInventory() ? player.inventory.getStackInSlot(slot) : null;
   }

   public static float getInventoryFullness(Container inventory) {
      int num = 0;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            num += stack.stackSize;
         }
      }

      return (float)num / (inventory.getInventoryStackLimit() * inventory.getSizeInventory());
   }

   public static boolean cure(LivingEntity entity, MobEffect potion) {
      if (entity.isPotionActive(potion)) {
         entity.removePotionEffect(potion.id);
         return true;
      } else {
         return false;
      }
   }

   public static boolean canEntityEdit(Entity entity, int x, int y, int z, int side, ItemStack heldItem) {
      if (entity instanceof Player) {
         return ((Player)entity).canPlayerEdit(x, y, z, side, heldItem);
      } else {
         return entity instanceof LivingEntity ? entity.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing") : false;
      }
   }

   public static boolean canEntityEdit(Entity entity, MovingObjectPosition mop, ItemStack heldItem) {
      return canEntityEdit(entity, mop.blockX, mop.blockY, mop.blockZ, mop.sideHit, heldItem);
   }

   public static LivingEntity getAttacker(DamageSource source) {
      return source.getEntity() instanceof LivingEntity ? (LivingEntity)source.getEntity() : null;
   }

   public static boolean isMeleeDamage(DamageSource source) {
      return ExtendedDamage.isMelee(source)
         || source.getEntity() != null
            && !source.isMagicDamage()
            && !source.isExplosion()
            && !source.isProjectile()
            && !source.isFireDamage()
            && !ExtendedDamage.isIndirect(source);
   }

   public static boolean isProjectileDamage(DamageSource source) {
      return source.isProjectile() && !ExtendedDamage.isIndirect(source);
   }

   public static boolean isEntityLookingAt(LivingEntity observer, Entity entity, double accuracy) {
      Vec3 look = observer.getLookVec().normalize();
      Vec3 diff = Vec3.createVectorHelper(
         entity.posX - observer.posX,
         entity.boundingBox.minY + entity.height / 2.0F - (observer.posY + observer.getEyeHeight()),
         entity.posZ - observer.posZ
      );
      double d0 = diff.lengthVector();
      double d1 = look.dotProduct(diff.normalize());
      return d1 > 1.0 - accuracy / d0;
   }

   public static boolean isEntityLookingAt(LivingEntity observer, Entity entity) {
      return isEntityLookingAt(observer, entity, 0.5) && observer.canEntityBeSeen(entity);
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
      BlockEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof Container) {
         Container inventory = (Container)tile;

         for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack != null) {
               float f = RANDOM.nextFloat() * 0.8F + 0.1F;
               float f1 = RANDOM.nextFloat() * 0.8F + 0.1F;
               float f2 = RANDOM.nextFloat() * 0.8F + 0.1F;

               while (stack.stackSize > 0) {
                  int j = RANDOM.nextInt(21) + 10;
                  if (j > stack.stackSize) {
                     j = stack.stackSize;
                  }

                  stack.stackSize -= j;
                  ItemEntity entityitem = new ItemEntity(world, x + f, y + f1, z + f2, new ItemStack(stack.getItem(), j, stack.getMetadata()));
                  if (stack.hasTagCompound()) {
                     entityitem.getEntityItem().setTagCompound((CompoundTag)stack.getTagCompound().copy());
                  }

                  float f3 = 0.05F;
                  entityitem.motionX = RANDOM.nextGaussian() * f3;
                  entityitem.motionY = RANDOM.nextGaussian() * f3 + 0.2;
                  entityitem.motionZ = RANDOM.nextGaussian() * f3;
                  world.spawnEntityInWorld(entityitem);
               }
            }
         }
      }
   }

   public static boolean hasAchievement(Entity entity, Achievement achievement) {
      return entity instanceof ServerPlayer && ((ServerPlayer)entity).getStatFile().hasAchievementUnlocked(achievement);
   }

   public static boolean isWeapon(ItemStack stack) {
      return stack != null
         && stack.getAttributeModifiers()
            .get(Attributes.attackDamage.getAttributeUnlocalizedName())
            .stream()
            .anyMatch(t -> ((AttributeModifier)t).getAmount() > 0.0);
   }

   public static boolean getAsBoolean(Object obj, boolean defValue) {
      return obj instanceof Boolean
         ? (Boolean)obj
         : (obj instanceof String ? String.valueOf(obj).equals("true") : (obj instanceof Number ? ((Number)obj).doubleValue() > 0.0 : defValue));
   }

   public static boolean isZero(Point3f p) {
      return p.x == 0.0F && p.y == 0.0F && p.z == 0.0F;
   }
}
