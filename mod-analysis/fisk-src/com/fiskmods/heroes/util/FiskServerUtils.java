package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import java.util.List;
import java.util.Random;
import javax.vecmath.Point3f;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.stats.Achievement;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StringUtils;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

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
      if (StringUtils.func_151246_b(s)) {
         return null;
      }

      NBTTagCompound tag = null;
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

      Item item = (Item)Item.field_150901_e.func_82594_a(s);
      if (item != null) {
         ItemStack stack = new ItemStack(item, 1, meta);
         stack.func_77982_d(tag);
         return stack;
      } else {
         return null;
      }
   }

   public static ItemStack getStackInSlot(EntityPlayer player, int slot) {
      return slot >= 0 && slot < player.field_71071_by.func_70302_i_() ? player.field_71071_by.func_70301_a(slot) : null;
   }

   public static float getInventoryFullness(IInventory inventory) {
      int num = 0;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            num += stack.field_77994_a;
         }
      }

      return (float)num / (inventory.func_70297_j_() * inventory.func_70302_i_());
   }

   public static boolean cure(EntityLivingBase entity, Potion potion) {
      if (entity.func_70644_a(potion)) {
         entity.func_82170_o(potion.field_76415_H);
         return true;
      } else {
         return false;
      }
   }

   public static boolean canEntityEdit(Entity entity, int x, int y, int z, int side, ItemStack heldItem) {
      if (entity instanceof EntityPlayer) {
         return ((EntityPlayer)entity).func_82247_a(x, y, z, side, heldItem);
      } else {
         return entity instanceof EntityLivingBase ? entity.field_70170_p.func_82736_K().func_82766_b("mobGriefing") : false;
      }
   }

   public static boolean canEntityEdit(Entity entity, MovingObjectPosition mop, ItemStack heldItem) {
      return canEntityEdit(entity, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d, mop.field_72310_e, heldItem);
   }

   public static EntityLivingBase getAttacker(DamageSource source) {
      return source.func_76346_g() instanceof EntityLivingBase ? (EntityLivingBase)source.func_76346_g() : null;
   }

   public static boolean isMeleeDamage(DamageSource source) {
      return ExtendedDamage.isMelee(source)
         || source.func_76346_g() != null
            && !source.func_82725_o()
            && !source.func_94541_c()
            && !source.func_76352_a()
            && !source.func_76347_k()
            && !ExtendedDamage.isIndirect(source);
   }

   public static boolean isProjectileDamage(DamageSource source) {
      return source.func_76352_a() && !ExtendedDamage.isIndirect(source);
   }

   public static boolean isEntityLookingAt(EntityLivingBase observer, Entity entity, double accuracy) {
      Vec3 look = observer.func_70040_Z().func_72432_b();
      Vec3 diff = Vec3.func_72443_a(
         entity.field_70165_t - observer.field_70165_t,
         entity.field_70121_D.field_72338_b + entity.field_70131_O / 2.0F - (observer.field_70163_u + observer.func_70047_e()),
         entity.field_70161_v - observer.field_70161_v
      );
      double d0 = diff.func_72433_c();
      double d1 = look.func_72430_b(diff.func_72432_b());
      return d1 > 1.0 - accuracy / d0;
   }

   public static boolean isEntityLookingAt(EntityLivingBase observer, Entity entity) {
      return isEntityLookingAt(observer, entity, 0.5) && observer.func_70685_l(entity);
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

   public static void dropItems(World world, int x, int y, int z) {
      TileEntity tile = world.func_147438_o(x, y, z);
      if (tile instanceof IInventory) {
         IInventory inventory = (IInventory)tile;

         for (int i = 0; i < inventory.func_70302_i_(); i++) {
            ItemStack stack = inventory.func_70301_a(i);
            if (stack != null) {
               float f = RANDOM.nextFloat() * 0.8F + 0.1F;
               float f1 = RANDOM.nextFloat() * 0.8F + 0.1F;
               float f2 = RANDOM.nextFloat() * 0.8F + 0.1F;

               while (stack.field_77994_a > 0) {
                  int j = RANDOM.nextInt(21) + 10;
                  if (j > stack.field_77994_a) {
                     j = stack.field_77994_a;
                  }

                  stack.field_77994_a -= j;
                  EntityItem entityitem = new EntityItem(world, x + f, y + f1, z + f2, new ItemStack(stack.func_77973_b(), j, stack.func_77960_j()));
                  if (stack.func_77942_o()) {
                     entityitem.func_92059_d().func_77982_d((NBTTagCompound)stack.func_77978_p().func_74737_b());
                  }

                  float f3 = 0.05F;
                  entityitem.field_70159_w = RANDOM.nextGaussian() * f3;
                  entityitem.field_70181_x = RANDOM.nextGaussian() * f3 + 0.2;
                  entityitem.field_70179_y = RANDOM.nextGaussian() * f3;
                  world.func_72838_d(entityitem);
               }
            }
         }
      }
   }

   public static boolean hasAchievement(Entity entity, Achievement achievement) {
      return entity instanceof EntityPlayerMP && ((EntityPlayerMP)entity).func_147099_x().func_77443_a(achievement);
   }

   public static boolean isWeapon(ItemStack stack) {
      return stack != null
         && stack.func_111283_C()
            .get(SharedMonsterAttributes.field_111264_e.func_111108_a())
            .stream()
            .anyMatch(t -> ((AttributeModifier)t).func_111164_d() > 0.0);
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
