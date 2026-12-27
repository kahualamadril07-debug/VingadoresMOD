// Port fiel de ItemGun (1.7.10): base das armas de fogo (ammo/cooldown/reload/range/spread/damage/recoil).
// NOTA (1.21.1): hooks use/onEntitySwing modernos; ModelBiped vira HumanoidModel (ModelPart rightArm/leftArm);
// o campo de recuo de pitch (field_70125_A) vira setXRot; som via SoundEvent; a diagonal de
// tooltip usa appendHoverText recursivo do item da bala.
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
import java.text.DecimalFormat;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public abstract class ItemGun extends ItemUntextured implements ICooldownWeapon, IProjectileWeapon, IGun, IAnimatedItem {
   private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.##");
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
      super(new net.minecraft.world.item.Item.Properties().durability(1).stacksTo(1));
      this.ammo = ammo;
      this.range = range;
      this.spread = spread;
      this.cooldown = cooldown;
      this.reload = reload;
      this.damage = damage;
      this.recoil = recoil;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void applyItemAnimations(
      HumanoidModel<?> model,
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
         net.minecraft.client.model.geom.ModelPart r = model.rightArm;
         net.minecraft.client.model.geom.ModelPart l = model.leftArm;
         float f = FiskMath.curve(FiskMath.animate(reload, 1.0F, 0.0F, 0.3F, 0.4F));
         float f1 = Mth.sin((float)Math.PI * reload);
         float f2 = 1.0F - f1;
         r.xRot *= f2;
         r.yRot *= f2;
         r.zRot *= f2;
         l.xRot *= f2;
         l.yRot *= f2;
         l.zRot *= f2;
         r.xRot -= 0.6F * f1;
         r.yRot += 0.1F * f1;
         r.zRot -= 0.8F * f;
         l.x -= 1.0F * f1;
         l.y += 0.5F * f1;
         l.z -= 2.0F * f1;
         l.xRot -= 0.5F * f;
         l.yRot -= 0.6F * f1;
         l.zRot += 0.9F * f;
      }
   }

   // NOTA: o overload GL applyItemAnimations(entity, stack, reload, recoil, m, mirrored,
   // isFirstPerson) do original e recriado por GunAnim (client/render/item) no port.

   public double getDurabilityForDisplay(ItemStack stack) {
      return 1.0 - (double)IReloadableWeapon.getAmmo(stack) / this.getMaxAmmo(stack);
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return true;
   }

   // fiel: hasContainerItem original (sem equivalente na API 1.21.1)
   public boolean hasContainerItem(ItemStack stack) {
      return IReloadableWeapon.getAmmo(stack) > 0;
   }

   public ItemStack getContainerItem(ItemStack stack) {
      return Bullet.create(IGun.getBulletType(stack), IReloadableWeapon.getAmmo(stack));
   }

   public float getFirerate(ItemStack stack) {
      return 1200.0F / this.getCooldownTime(stack, null, null);
   }

   @OnlyIn(Dist.CLIENT)
   public void addTooltip(ItemStack stack, Player player, List<Component> list, boolean flag) {
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
      float dmg = this.damage.get();
      list.add(
         Component.translatable(
            "tooltip.gun.damage",
            (dmg < 1.0F ? ChatFormatting.RED : ChatFormatting.BLUE) + DECIMAL_FORMAT.format(dmg * 100.0F) + "%" + ChatFormatting.GRAY
         )
      );
      list.add(
         Component.translatable(
            "tooltip.gun.rate", ChatFormatting.GOLD + DECIMAL_FORMAT.format(this.getFirerate(stack)) + ChatFormatting.GRAY
         )
      );
      list.add(
         Component.translatable(
            "tooltip.gun.accuracy",
            ChatFormatting.GOLD + "±" + DECIMAL_FORMAT.format(this.getSpread(stack, null)) + ChatFormatting.GRAY
         )
      );
      list.add(
         Component.translatable(
            "tooltip.gun.recoil", ChatFormatting.GOLD + DECIMAL_FORMAT.format(this.recoil.get()) + ChatFormatting.GRAY
         )
      );
      list.add(
         Component.translatable(
            "tooltip.gun.range", ChatFormatting.GOLD + DECIMAL_FORMAT.format(this.getRange(stack, null)) + ChatFormatting.GRAY
         )
      );
      list.add(Component.empty());
      this.addTooltip(stack, context.player(), list, flag.isAdvanced());
      list.add(
         Component.translatable(
            "tooltip.gun.reload",
            ChatFormatting.YELLOW + DECIMAL_FORMAT.format(this.getReloadTime(stack, null, null) / 20.0F) + ChatFormatting.GRAY
         )
      );
      int ammo = IReloadableWeapon.getAmmo(stack);
      Bullet type = IGun.getBulletType(stack);
      String s = (ammo > 0 ? ChatFormatting.YELLOW : ChatFormatting.RED).toString() + ammo + ChatFormatting.GRAY;
      if (ammo > 0 && type != null) {
         ItemStack stack1 = type.create();
         String s1 = stack1.getHoverName().getString() + ChatFormatting.GRAY;
         boolean flag1 = net.minecraft.client.gui.screens.Screen.hasShiftDown();
         list.add(Component.translatable("tooltip.gun.ammo.full", s, this.getMaxAmmo(stack), ChatFormatting.RESET + s1));
         if (flag1) {
            stack1.getItem().appendHoverText(stack1, context, list, flag);
         } else {
            list.add(Component.translatable("tooltip.gun.info").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
         }
      } else {
         list.add(Component.translatable("tooltip.gun.ammo", s, this.getMaxAmmo(stack)));
      }
   }

   public boolean canUseGun(LivingEntity entity, HeroIteration iter) {
      return iter != null && Vars.AIMING.get(entity) && Vars.RELOAD_TIMER.get(entity) == 0.0F && iter.hero.hasPermission(entity, "USE_GUN");
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      HeroIteration iter = HeroTracker.iter(player);
      if (this.canUseGun(player, iter)) {
         this.trigger(stack, player, iter, this.getCooldownTime(stack, player, iter.hero), false);
      }

      return InteractionResultHolder.success(stack);
   }

   protected void trigger(ItemStack stack, LivingEntity entity, HeroIteration iter, int cooldown, boolean dual) {
      int ammo = IReloadableWeapon.getAmmo(stack);
      if (ammo <= 0) {
         entity.playSound(SHSounds.ITEM_GUN_CLICK.getEvent(), 1.0F, 1.0F / (entity.getRandom().nextFloat() * 0.1F + 0.9F));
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
      if (!entity.level().isClientSide()) {
         type.shoot(entity.level(), this.createRay(stack, entity), this.damage, this.createBulletData(entity, stack, side));
         this.consumeAmmo(stack);
      } else if (FiskHeroes.proxy.isClientPlayer(entity)) {
         GunEffectManager.shake(side.ordinal(), f);
      }

      float r = this.recoil.get(entity, iter);
      entity.setXRot(entity.getXRot() - f * r);
      SFXGunShoot.execute(entity.level(), entity, side, r * (1.0F + 0.5F * (f - 1.0F)));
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
      int size = player.getInventory().items.size();
      int padding = 0;
      if (inventory != null) {
         padding = inventory.getSizeInventory();
         size = Math.max(padding, size);
      }

      for (int i = 0; i < size; i++) {
         ItemStack stack1 = padding > 0 ? inventory.getItem(i) : player.getInventory().items.get(i);
         if (!stack1.isEmpty() && stack1.getItem() == ModItems.bullet && (type == null || type.equals(Bullet.get(stack1)))) {
            type = Bullet.get(stack1);
            int toAdd = Math.min(stack1.getCount(), diff);
            if (!player.getAbilities().instabuild) {
               stack1.shrink(toAdd);
               if (stack1.isEmpty()) {
                  if (padding > 0) {
                     inventory.setItem(i, ItemStack.EMPTY);
                  } else {
                     player.getInventory().items.set(i, ItemStack.EMPTY);
                  }
               }

               if (padding > 0) {
                  inventory.setChanged();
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
               size = player.getInventory().items.size();
               i = 0;
            }
         }
      }

      if (player.getAbilities().instabuild) {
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

      for (int i = 0; i < player.getInventory().items.size(); i++) {
         ItemStack stack = player.getInventory().items.get(i);
         if (!stack.isEmpty() && stack.getItem() == ModItems.bullet && (preferred == null || preferred.equals(Bullet.get(stack)))) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean canReload(ItemStack stack, Player player, Hero hero) {
      return IGun.super.canReload(stack, player, hero) && (player.getAbilities().instabuild || this.hasBullet(player, IGun.getPreferredBulletType(stack)));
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

         if (!entity.onGround() && !Vars.HOVERING.get(entity) && !Vars.FLYING.get(entity) && !SHPredicates.IS_FLYING.test(entity)) {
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

   // fiel: onEntitySwing original (sem hook na API de itens 1.21.1 — API preservada)
   public boolean onEntitySwing(LivingEntity entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }

   // NOTA: getContainerItem/getDurabilityForDisplay/showDurabilityBar originais dependem do
   // container-item da API de itens 1.7 (sem equivalente 1.21.1); mantidos como API.
}
