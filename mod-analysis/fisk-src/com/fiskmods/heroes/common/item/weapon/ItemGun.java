package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.GunEffectManager;
import com.fiskmods.heroes.client.model.IAnimatedItem;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.world.sfx.SFXGunShoot;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public abstract class ItemGun extends ItemUntextured implements ICooldownWeapon, IProjectileWeapon, IGun, IAnimatedItem {
   protected final Rule<Integer> ammo;
   protected final Rule<Integer> cooldown;
   protected final Rule<Integer> reload;
   protected final Rule<Float> range;
   protected final Rule<Float> spread;
   protected final Rule<Float> damage;
   protected final Rule<Float> recoil;

   public ItemGun(
      Rule<Integer> ammo, Rule<Float> range, Rule<Float> spread, Rule<Integer> cooldown, Rule<Integer> reload, Rule<Float> damage, Rule<Float> recoil
   ) {
      this.func_77625_d(1);
      this.ammo = ammo;
      this.range = range;
      this.spread = spread;
      this.cooldown = cooldown;
      this.reload = reload;
      this.damage = damage;
      this.recoil = recoil;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void applyItemAnimations(
      ModelBiped model,
      EntityLivingBase entity,
      ItemStack stack,
      Vec3 motion,
      Vec3 look,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch,
      float aiming
   ) {
      float reload = Vars.RELOAD_TIMER.interpolate(entity);
      if (reload > 0.0F) {
         ModelRenderer r = model.field_78112_f;
         ModelRenderer l = model.field_78113_g;
         float f = FiskMath.curve(FiskMath.animate(reload, 1.0F, 0.0F, 0.3F, 0.4F));
         float f1 = MathHelper.func_76126_a((float) Math.PI * reload);
         float f2 = 1.0F - f1;
         r.field_78795_f *= f2;
         r.field_78796_g *= f2;
         r.field_78808_h *= f2;
         l.field_78795_f *= f2;
         l.field_78796_g *= f2;
         l.field_78808_h *= f2;
         r.field_78795_f -= 0.6F * f1;
         r.field_78796_g += 0.1F * f1;
         r.field_78808_h -= 0.8F * f;
         l.field_78800_c -= 1.0F * f1;
         l.field_78797_d += 0.5F * f1;
         l.field_78798_e -= 2.0F * f1;
         l.field_78795_f -= 0.5F * f;
         l.field_78796_g -= 0.6F * f1;
         l.field_78808_h += 0.9F * f;
      }
   }

   @SideOnly(Side.CLIENT)
   public void applyItemAnimations(EntityLivingBase entity, ItemStack stack, float reload, float recoil, float m, boolean mirrored, boolean isFirstPerson) {
      if (!isFirstPerson) {
         GL11.glRotatef(-10.0F * recoil, 1.0F, 0.0F, 0.0F);
      } else if (reload > 0.0F) {
         float f = Math.min(MathHelper.func_76126_a((float) Math.PI * reload) * 1.5F, 1.0F);
         GL11.glTranslatef(0.0F, f * 0.8F, 0.0F);
      }
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return 1.0 - (double)IReloadableWeapon.getAmmo(stack) / this.getMaxAmmo(stack);
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return true;
   }

   public boolean hasContainerItem(ItemStack stack) {
      return IReloadableWeapon.getAmmo(stack) > 0;
   }

   public ItemStack getContainerItem(ItemStack stack) {
      return Bullet.create(IGun.getBulletType(stack), IReloadableWeapon.getAmmo(stack));
   }

   public float getFirerate(ItemStack stack) {
      return 1200.0F / this.getCooldownTime(stack, null, null);
   }

   @SideOnly(Side.CLIENT)
   public void addTooltip(ItemStack stack, EntityPlayer player, List list, boolean flag) {
   }

   @SideOnly(Side.CLIENT)
   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean flag) {
      float dmg = this.damage.get();
      list.add(
         I18n.func_135052_a(
            "tooltip.gun.damage",
            new Object[]{
               (dmg < 1.0F ? EnumChatFormatting.RED : EnumChatFormatting.BLUE) + ItemStack.field_111284_a.format(dmg * 100.0F) + "%" + EnumChatFormatting.GRAY
            }
         )
      );
      list.add(
         I18n.func_135052_a(
            "tooltip.gun.rate", new Object[]{EnumChatFormatting.GOLD + ItemStack.field_111284_a.format(this.getFirerate(stack)) + EnumChatFormatting.GRAY}
         )
      );
      list.add(
         I18n.func_135052_a(
            "tooltip.gun.accuracy",
            new Object[]{EnumChatFormatting.GOLD + "\u00b1" + ItemStack.field_111284_a.format(this.getSpread(stack, null)) + EnumChatFormatting.GRAY}
         )
      );
      list.add(
         I18n.func_135052_a(
            "tooltip.gun.recoil", new Object[]{EnumChatFormatting.GOLD + ItemStack.field_111284_a.format(this.recoil.get()) + EnumChatFormatting.GRAY}
         )
      );
      list.add(
         I18n.func_135052_a(
            "tooltip.gun.range", new Object[]{EnumChatFormatting.GOLD + ItemStack.field_111284_a.format(this.getRange(stack, null)) + EnumChatFormatting.GRAY}
         )
      );
      list.add("");
      this.addTooltip(stack, player, list, flag);
      list.add(
         I18n.func_135052_a(
            "tooltip.gun.reload",
            new Object[]{EnumChatFormatting.YELLOW + ItemStack.field_111284_a.format(this.getReloadTime(stack, null, null) / 20.0F) + EnumChatFormatting.GRAY}
         )
      );
      int ammo = IReloadableWeapon.getAmmo(stack);
      Bullet type = IGun.getBulletType(stack);
      String s = (ammo > 0 ? EnumChatFormatting.YELLOW : EnumChatFormatting.RED).toString() + ammo + EnumChatFormatting.GRAY;
      if (ammo > 0 && type != null) {
         ItemStack stack1 = type.create();
         String s1 = stack1.func_82833_r() + EnumChatFormatting.GRAY;
         boolean flag1 = GuiScreen.func_146272_n();
         list.add(I18n.func_135052_a("tooltip.gun.ammo.full", new Object[]{s, this.getMaxAmmo(stack), EnumChatFormatting.RESET + s1}));
         if (flag1) {
            stack1.func_77973_b().func_77624_a(stack1, player, list, flag);
         } else {
            list.add(EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC.toString() + StatCollector.func_74838_a("tooltip.gun.info"));
         }
      } else {
         list.add(I18n.func_135052_a("tooltip.gun.ammo", new Object[]{s, this.getMaxAmmo(stack)}));
      }
   }

   public boolean canUseGun(EntityLivingBase entity, HeroIteration iter) {
      return iter != null && Vars.AIMING.get(entity) && Vars.RELOAD_TIMER.get(entity) == 0.0F && iter.hero.hasPermission(entity, "USE_GUN");
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      HeroIteration iter = HeroTracker.iter(player);
      if (this.canUseGun(player, iter)) {
         this.trigger(stack, player, iter, this.getCooldownTime(stack, player, iter.hero), false);
      }

      return stack;
   }

   protected void trigger(ItemStack stack, EntityLivingBase entity, HeroIteration iter, int cooldown, boolean dual) {
      int ammo = IReloadableWeapon.getAmmo(stack);
      if (ammo <= 0) {
         entity.func_85030_a(SHSounds.ITEM_GUN_CLICK.toString(), 1.0F, 1.0F / (field_77697_d.nextFloat() * 0.1F + 0.9F));
      } else {
         short s = Vars.TICKS_SINCE_GUNSHOT.get(entity);
         int l = SplitShort.LEFT.get(s);
         int r = SplitShort.RIGHT.get(s);
         if (dual && l >= cooldown && (ammo & 1) == 1) {
            Vars.TICKS_SINCE_GUNSHOT.set(entity, SplitShort.bake(0, r).shortValue());
            this.shoot(entity, iter, stack, SplitShort.LEFT);
         } else if (r >= cooldown) {
            Vars.TICKS_SINCE_GUNSHOT.set(entity, SplitShort.bake(l, 0).shortValue());
            this.shoot(entity, iter, stack, SplitShort.RIGHT);
         }
      }
   }

   protected byte[] createBulletData(EntityLivingBase entity, ItemStack stack, SplitShort side) {
      return new byte[]{(byte)side.ordinal()};
   }

   protected void shoot(EntityLivingBase entity, HeroIteration iter, ItemStack stack, SplitShort side) {
      Bullet type = IGun.getBulletType(stack);
      if (type == null) {
         type = new Bullet();
      }

      float f = type.getPropellant().getRecoil();
      if (!entity.field_70170_p.field_72995_K) {
         type.shoot(entity.field_70170_p, this.createRay(stack, entity), this.damage, this.createBulletData(entity, stack, side));
         this.consumeAmmo(stack);
      } else if (FiskHeroes.proxy.isClientPlayer(entity)) {
         GunEffectManager.shake(side.ordinal(), f);
      }

      float r = this.recoil.get(entity, iter);
      entity.field_70125_A -= f * r;
      SFXGunShoot.execute(entity.field_70170_p, entity, side, r * (1.0F + 0.5F * (f - 1.0F)));
      ICooldownWeapon.setRecoil(entity, stack, iter.hero);
   }

   @Override
   public void reload(ItemStack stack, EntityPlayer player, Hero hero) {
      Bullet type = IGun.getBulletType(stack);
      int max = this.getMaxAmmo(stack);
      int ammo = IReloadableWeapon.getAmmo(stack);
      int diff = max - ammo;
      if (ammo <= 0) {
         type = null;
      }

      InventoryAmmoBag inventory = InventoryAmmoBag.getInventory(player);
      int size = player.field_71071_by.field_70462_a.length;
      int padding = 0;
      if (inventory != null) {
         padding = inventory.func_70302_i_();
         size = Math.max(padding, size);
      }

      for (int i = 0; i < size; i++) {
         ItemStack stack1 = padding > 0 ? inventory.func_70301_a(i) : player.field_71071_by.field_70462_a[i];
         if (stack1 != null && stack1.func_77973_b() == ModItems.bullet && (type == null || type.equals(Bullet.get(stack1)))) {
            type = Bullet.get(stack1);
            int toAdd = Math.min(stack1.field_77994_a, diff);
            if (!player.field_71075_bZ.field_75098_d) {
               if ((stack1.field_77994_a -= toAdd) <= 0) {
                  if (padding > 0) {
                     inventory.func_70299_a(i, null);
                  } else {
                     player.field_71071_by.field_70462_a[i] = null;
                  }
               }

               if (padding > 0) {
                  inventory.func_70296_d();
               }
            } else {
               toAdd = diff;
            }

            ammo += toAdd;
            if ((diff -= toAdd) <= 0) {
               break;
            }
         }

         if (padding > 0) {
            if (--padding <= 0) {
               size = player.field_71071_by.field_70462_a.length;
               i = 0;
            }
         }
      }

      if (player.field_71075_bZ.field_75098_d) {
         ammo = max;
         if (type == null) {
            type = new Bullet();
         }
      }

      if (type != null) {
         IReloadableWeapon.setAmmo(stack, ammo);
         IGun.setBulletType(stack, type);
      }
   }

   protected boolean hasBullet(EntityPlayer player, Bullet preferred) {
      InventoryAmmoBag inventory = InventoryAmmoBag.getInventory(player);
      if (inventory != null && inventory.getNextBullet(preferred) > -1) {
         return true;
      }

      for (int i = 0; i < player.field_71071_by.field_70462_a.length; i++) {
         ItemStack stack = player.field_71071_by.field_70462_a[i];
         if (stack != null && stack.func_77973_b() == ModItems.bullet && (preferred == null || preferred.equals(Bullet.get(stack)))) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean canReload(ItemStack stack, EntityPlayer player, Hero hero) {
      return IGun.super.canReload(stack, player, hero) && (player.field_71075_bZ.field_75098_d || this.hasBullet(player, IGun.getPreferredBulletType(stack)));
   }

   @Override
   public float getRange(ItemStack stack, EntityLivingBase entity) {
      return this.range.getHero(entity);
   }

   protected float getSpreadFactor(ItemStack stack, EntityLivingBase entity) {
      return this.spread.getHero(entity);
   }

   @Override
   public float getSpread(ItemStack stack, EntityLivingBase entity) {
      float f = this.getSpreadFactor(stack, entity);
      if (entity != null) {
         if (entity.func_70051_ag()) {
            f *= 1.6F;
         }

         if (!entity.field_70122_E && !Vars.HOVERING.get(entity) && !Vars.FLYING.get(entity) && !SHPredicates.IS_FLYING.test(entity)) {
            f *= 1.4F;
         }
      }

      return this.negateScope(entity, f);
   }

   @Override
   public int getCooldownTime(ItemStack stack, EntityLivingBase entity, Hero hero) {
      return Math.round(this.cooldown.get(entity, hero).intValue());
   }

   @Override
   public int getReloadTime(ItemStack stack, EntityLivingBase entity, Hero hero) {
      return this.reload.get(entity, hero);
   }

   @Override
   public int getMaxAmmo(ItemStack stack) {
      return this.ammo.get();
   }

   public boolean canUseScope(ItemStack stack) {
      return true;
   }

   public float getScopeZoom(ItemStack stack) {
      return 0.45F;
   }

   public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }
}
