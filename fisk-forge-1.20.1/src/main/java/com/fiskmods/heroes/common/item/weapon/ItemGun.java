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
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.GL11;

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
      this.setMaxStackSize(1);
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
      LivingEntity entity,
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
         ModelRenderer r = model.bipedRightArm;
         ModelRenderer l = model.bipedLeftArm;
         float f = FiskMath.curve(FiskMath.animate(reload, 1.0F, 0.0F, 0.3F, 0.4F));
         float f1 = Mth.sin((float) Math.PI * reload);
         float f2 = 1.0F - f1;
         r.rotateAngleX *= f2;
         r.rotateAngleY *= f2;
         r.rotateAngleZ *= f2;
         l.rotateAngleX *= f2;
         l.rotateAngleY *= f2;
         l.rotateAngleZ *= f2;
         r.rotateAngleX -= 0.6F * f1;
         r.rotateAngleY += 0.1F * f1;
         r.rotateAngleZ -= 0.8F * f;
         l.rotationPointX -= 1.0F * f1;
         l.rotationPointY += 0.5F * f1;
         l.rotationPointZ -= 2.0F * f1;
         l.rotateAngleX -= 0.5F * f;
         l.rotateAngleY -= 0.6F * f1;
         l.rotateAngleZ += 0.9F * f;
      }
   }

   @SideOnly(Side.CLIENT)
   public void applyItemAnimations(LivingEntity entity, ItemStack stack, float reload, float recoil, float m, boolean mirrored, boolean isFirstPerson) {
      if (!isFirstPerson) {
         GL11.glRotatef(-10.0F * recoil, 1.0F, 0.0F, 0.0F);
      } else if (reload > 0.0F) {
         float f = Math.min(Mth.sin((float) Math.PI * reload) * 1.5F, 1.0F);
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
   public void addTooltip(ItemStack stack, Player player, List list, boolean flag) {
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, Player player, List list, boolean flag) {
      float dmg = this.damage.get();
      list.add(
         I18n.format(
            "tooltip.gun.damage",
            new Object[]{
               (dmg < 1.0F ? EnumChatFormatting.RED : EnumChatFormatting.BLUE) + ItemStack.field_111284_a.format(dmg * 100.0F) + "%" + EnumChatFormatting.GRAY
            }
         )
      );
      list.add(
         I18n.format(
            "tooltip.gun.rate", new Object[]{EnumChatFormatting.GOLD + ItemStack.field_111284_a.format(this.getFirerate(stack)) + EnumChatFormatting.GRAY}
         )
      );
      list.add(
         I18n.format(
            "tooltip.gun.accuracy",
            new Object[]{EnumChatFormatting.GOLD + "\u00b1" + ItemStack.field_111284_a.format(this.getSpread(stack, null)) + EnumChatFormatting.GRAY}
         )
      );
      list.add(
         I18n.format(
            "tooltip.gun.recoil", new Object[]{EnumChatFormatting.GOLD + ItemStack.field_111284_a.format(this.recoil.get()) + EnumChatFormatting.GRAY}
         )
      );
      list.add(
         I18n.format(
            "tooltip.gun.range", new Object[]{EnumChatFormatting.GOLD + ItemStack.field_111284_a.format(this.getRange(stack, null)) + EnumChatFormatting.GRAY}
         )
      );
      list.add("");
      this.addTooltip(stack, player, list, flag);
      list.add(
         I18n.format(
            "tooltip.gun.reload",
            new Object[]{EnumChatFormatting.YELLOW + ItemStack.field_111284_a.format(this.getReloadTime(stack, null, null) / 20.0F) + EnumChatFormatting.GRAY}
         )
      );
      int ammo = IReloadableWeapon.getAmmo(stack);
      Bullet type = IGun.getBulletType(stack);
      String s = (ammo > 0 ? EnumChatFormatting.YELLOW : EnumChatFormatting.RED).toString() + ammo + EnumChatFormatting.GRAY;
      if (ammo > 0 && type != null) {
         ItemStack stack1 = type.create();
         String s1 = stack1.getDisplayName() + EnumChatFormatting.GRAY;
         boolean flag1 = GuiScreen.isShiftKeyDown();
         list.add(I18n.format("tooltip.gun.ammo.full", new Object[]{s, this.getMaxAmmo(stack), EnumChatFormatting.RESET + s1}));
         if (flag1) {
            stack1.getItem().addInformation(stack1, player, list, flag);
         } else {
            list.add(EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC.toString() + Language.translateToLocal("tooltip.gun.info"));
         }
      } else {
         list.add(I18n.format("tooltip.gun.ammo", new Object[]{s, this.getMaxAmmo(stack)}));
      }
   }

   public boolean canUseGun(LivingEntity entity, HeroIteration iter) {
      return iter != null && Vars.AIMING.get(entity) && Vars.RELOAD_TIMER.get(entity) == 0.0F && iter.hero.hasPermission(entity, "USE_GUN");
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      HeroIteration iter = HeroTracker.iter(player);
      if (this.canUseGun(player, iter)) {
         this.trigger(stack, player, iter, this.getCooldownTime(stack, player, iter.hero), false);
      }

      return stack;
   }

   protected void trigger(ItemStack stack, LivingEntity entity, HeroIteration iter, int cooldown, boolean dual) {
      int ammo = IReloadableWeapon.getAmmo(stack);
      if (ammo <= 0) {
         entity.playSound(SHSounds.ITEM_GUN_CLICK.toString(), 1.0F, 1.0F / (itemRand.nextFloat() * 0.1F + 0.9F));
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

   protected byte[] createBulletData(LivingEntity entity, ItemStack stack, SplitShort side) {
      return new byte[]{(byte)side.ordinal()};
   }

   protected void shoot(LivingEntity entity, HeroIteration iter, ItemStack stack, SplitShort side) {
      Bullet type = IGun.getBulletType(stack);
      if (type == null) {
         type = new Bullet();
      }

      float f = type.getPropellant().getRecoil();
      if (!entity.worldObj.isRemote) {
         type.shoot(entity.worldObj, this.createRay(stack, entity), this.damage, this.createBulletData(entity, stack, side));
         this.consumeAmmo(stack);
      } else if (FiskHeroes.proxy.isClientPlayer(entity)) {
         GunEffectManager.shake(side.ordinal(), f);
      }

      float r = this.recoil.get(entity, iter);
      entity.rotationPitch -= f * r;
      SFXGunShoot.execute(entity.worldObj, entity, side, r * (1.0F + 0.5F * (f - 1.0F)));
      ICooldownWeapon.setRecoil(entity, stack, iter.hero);
   }

   @Override
   public void reload(ItemStack stack, Player player, Hero hero) {
      Bullet type = IGun.getBulletType(stack);
      int max = this.getMaxAmmo(stack);
      int ammo = IReloadableWeapon.getAmmo(stack);
      int diff = max - ammo;
      if (ammo <= 0) {
         type = null;
      }

      InventoryAmmoBag inventory = InventoryAmmoBag.getInventory(player);
      int size = player.inventory.mainInventory.length;
      int padding = 0;
      if (inventory != null) {
         padding = inventory.getSizeInventory();
         size = Math.max(padding, size);
      }

      for (int i = 0; i < size; i++) {
         ItemStack stack1 = padding > 0 ? inventory.getStackInSlot(i) : player.inventory.mainInventory[i];
         if (stack1 != null && stack1.getItem() == ModItems.bullet && (type == null || type.equals(Bullet.get(stack1)))) {
            type = Bullet.get(stack1);
            int toAdd = Math.min(stack1.stackSize, diff);
            if (!player.capabilities.isCreativeMode) {
               if ((stack1.stackSize -= toAdd) <= 0) {
                  if (padding > 0) {
                     inventory.setInventorySlotContents(i, null);
                  } else {
                     player.inventory.mainInventory[i] = null;
                  }
               }

               if (padding > 0) {
                  inventory.markDirty();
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
               size = player.inventory.mainInventory.length;
               i = 0;
            }
         }
      }

      if (player.capabilities.isCreativeMode) {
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

   protected boolean hasBullet(Player player, Bullet preferred) {
      InventoryAmmoBag inventory = InventoryAmmoBag.getInventory(player);
      if (inventory != null && inventory.getNextBullet(preferred) > -1) {
         return true;
      }

      for (int i = 0; i < player.inventory.mainInventory.length; i++) {
         ItemStack stack = player.inventory.mainInventory[i];
         if (stack != null && stack.getItem() == ModItems.bullet && (preferred == null || preferred.equals(Bullet.get(stack)))) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean canReload(ItemStack stack, Player player, Hero hero) {
      return IGun.super.canReload(stack, player, hero) && (player.capabilities.isCreativeMode || this.hasBullet(player, IGun.getPreferredBulletType(stack)));
   }

   @Override
   public float getRange(ItemStack stack, LivingEntity entity) {
      return this.range.getHero(entity);
   }

   protected float getSpreadFactor(ItemStack stack, LivingEntity entity) {
      return this.spread.getHero(entity);
   }

   @Override
   public float getSpread(ItemStack stack, LivingEntity entity) {
      float f = this.getSpreadFactor(stack, entity);
      if (entity != null) {
         if (entity.isSprinting()) {
            f *= 1.6F;
         }

         if (!entity.onGround && !Vars.HOVERING.get(entity) && !Vars.FLYING.get(entity) && !SHPredicates.IS_FLYING.test(entity)) {
            f *= 1.4F;
         }
      }

      return this.negateScope(entity, f);
   }

   @Override
   public int getCooldownTime(ItemStack stack, LivingEntity entity, Hero hero) {
      return Math.round(this.cooldown.get(entity, hero).intValue());
   }

   @Override
   public int getReloadTime(ItemStack stack, LivingEntity entity, Hero hero) {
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

   public boolean onEntitySwing(LivingEntity entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }
}
