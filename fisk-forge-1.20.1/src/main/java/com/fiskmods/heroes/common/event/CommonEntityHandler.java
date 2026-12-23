package com.fiskmods.heroes.common.event;

import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.type.PlayerSize;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.common.entity.arrow.EntityGrappleArrow;
import com.fiskmods.heroes.common.entity.projectile.AbstractEntityGrapplingHook;
import com.fiskmods.heroes.common.fabricator.FabricatorCriteria;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.Heroes;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.ICooldownWeapon;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.common.item.weapon.IScopeWeapon;
import com.fiskmods.heroes.common.network.MessagePlayerJoin;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.quiver.Quiver;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import com.fiskmods.heroes.common.shield.Shield;
import com.fiskmods.heroes.common.shield.ShieldHelper;
import com.fiskmods.heroes.common.shield.ShieldInfo;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.accessor.JSDamageSource;
import com.fiskmods.heroes.pack.accessor.entity.JSEntityLiving;
import com.fiskmods.heroes.pack.accessor.entity.JSPlayer;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.WorldHelper;
import com.google.common.collect.Lists;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.EntityHanging;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.monster.EntityPigZombie;
import net.minecraft.world.level.entity.monster.EntityZombie;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.LoadFromFile;

public enum CommonEntityHandler {
   INSTANCE;

   private List<Player> playersToSync = new ArrayList<>();

   CommonEntityHandler() {
   }

   @SubscribeEvent
   public void onPlayerLoadFromFile(LoadFromFile event) {
      if (event.entity.dimension == 31 && !DimensionManager.isDimensionRegistered(31)) {
         event.entity.dimension = 0;
      }
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent event) {
      Entity entity = event.entity;
      if (entity instanceof Player) {
         Player player = (Player)entity;
         if (!entity.worldObj.isRemote) {
            this.playersToSync.add(player);
         }
      }
   }

   @SubscribeEvent
   public void onEntityInteract(EntityInteractEvent event) {
      Player player = event.entityPlayer;
      ItemStack stack = player.getHeldItem();
      if (!Vars.SHIELD.get(player)
         && !Vars.SHADOWFORM.get(player)
         && (!Vars.INTANGIBLE.get(player) || !SHPredicates.ABSOLUTE_INTANGIBILITY.test(player) || !Modifier.INTANGIBILITY.isActive(player))) {
         if (IDualItem.test(stack) && !(event.target instanceof EntityHanging)) {
            event.setCanceled(true);
         }

         if (stack != null && stack.getItem() == Items.glass_bottle && event.target instanceof EntityCreetle) {
            EntityCreetle creetle = (EntityCreetle)event.target;
            if (creetle.getSize() == 1) {
               creetle.setDead();
               stack.animationsToGo = 5;
               ItemStack jar = new ItemStack(ModBlocks.creetleJar);
               if (creetle.hasCustomNameTag()) {
                  jar.setStackDisplayName(((EntityCreetle)event.target).getCustomNameTag());
               }

               if (!player.capabilities.isCreativeMode && --stack.stackSize == 0) {
                  player.inventory.setInventorySlotContents(player.inventory.currentItem, jar);
               } else if (!player.inventory.addItemStackToInventory(jar)) {
                  player.dropPlayerItemWithRandomChoice(jar, false);
               }
            }
         }
      } else {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent event) {
      Player player = event.player;
      HeroIteration iter = HeroTracker.iter(player);
      if (event.phase == Phase.END) {
         Hero hero = iter != null ? iter.hero : null;
         ItemStack heldItem = player.getHeldItem();

         for (Entity entity : Lists.newArrayList(player.worldObj.loadedEntityList)) {
            if (entity instanceof EntityGrappleArrow) {
               EntityGrappleArrow arrow = (EntityGrappleArrow)entity;
               if (arrow.getShooter() == player) {
                  arrow.update(player, hero, heldItem);
               }
            } else if (entity instanceof AbstractEntityGrapplingHook) {
               ((AbstractEntityGrapplingHook)entity).updateAll(player, iter, heldItem);
            }
         }

         this.updateArmSwingProgress(player);
         if (!player.worldObj.isRemote) {
            ItemStack quiver = QuiverHelper.getEquippedQuiver(player);
            Vars.EQUIPPED_QUIVER.set(player, quiver != null ? new Quiver(player, quiver) : null).sync();
            Vars.EQUIPPED_AMMO_BAG.set(player, InventoryAmmoBag.pack(player)).sync();
            if (quiver != null) {
               Vars.CURRENT_ARROW.set(player, QuiverHelper.getArrowToFire(player));
            }

            if (Vars.SUPERHERO_LANDING.get(player)) {
               if (player.getHealth() > 0.0F && player.getHealth() < 1.0F) {
                  player.triggerAchievement(SHAchievements.LAND_DEADPOOL);
               }

               Vars.SUPERHERO_LANDING.set(player, false);
            }
         }

         PlayerSize size = PlayerSize.get(player);
         size.updateTick(player, Vars.SCALE.get(player));
         if (size.shouldOverrideScale()) {
            size.apply(player);
         }

         FiskHeroes.proxy.tickSuitEntity(player, iter, event.phase);
         SHPlayerData.getData(player).onUpdate();
         float recoil = Vars.RECOIL.get(player);
         if (recoil > 0.0F) {
            int time = Vars.PREV_WEAPON_COOLDOWN.get(player);
            if (time <= 0) {
               if (heldItem != null && heldItem.getItem() instanceof ICooldownWeapon) {
                  time = ((ICooldownWeapon)heldItem.getItem()).getCooldownTime(heldItem, player, hero);
               } else {
                  time = 10;
               }
            }

            float var17;
            Vars.RECOIL.set(player, var17 = recoil - 1.0F / time);
            if (var17 <= 0.0F) {
               Vars.PREV_WEAPON_COOLDOWN.set(player, 0);
            }
         }

         if (Vars.RELOAD_TIMER.get(player) > 0.0F
            && heldItem != null
            && heldItem.getItem() instanceof IReloadableWeapon
            && ((IReloadableWeapon)heldItem.getItem()).canReload(heldItem, player, hero)) {
            float f = Vars.RELOAD_TIMER.get(player);
            if ((f = f + 1.0F / ((IReloadableWeapon)heldItem.getItem()).getReloadTime(heldItem, player, hero)) > 1.0F) {
               f = 1.0F;
               if (!player.worldObj.isRemote) {
                  ((IReloadableWeapon)heldItem.getItem()).reload(heldItem, player, hero);
               }
            }

            float f1 = f;
            Vars.RELOAD_TIMER.set(player, f).syncIf(() -> !player.worldObj.isRemote && f1 >= 1.0F);
         } else {
            Vars.RELOAD_TIMER.set(player, 0.0F);
            Vars.RELOAD_TIMER.getPrevData().set(player, 0.0F);
         }

         short s = Vars.TICKS_SINCE_GUNSHOT.get(player);
         int l = SplitShort.LEFT.get(s);
         int r = SplitShort.RIGHT.get(s);
         if (l < 255) {
            l++;
         }

         if (r < 255) {
            r++;
         }

         Vars.TICKS_SINCE_GUNSHOT.set(player, SplitShort.bake(l, r).shortValue());
         Vars.RECOIL.clamp(player, 0.0F, 1.0F);
         boolean scoping = false;
         if (FTHelper.hasNewWeaponControls(player, heldItem)) {
            scoping = Vars.SCOPING.get(player);
         } else {
            scoping = player.isSneaking() && Vars.AIMING_TIMER.get(player) >= 1.0F && IScopeWeapon.hasScope(heldItem);
            Vars.SCOPING.set(player, scoping);
         }

         SHHelper.incr(Vars.SCOPE_TIMER, player, 6.0F, scoping);
         SHHelper.incr(Vars.GUN_SHOOTING_TIMER, player, 3.0F, heldItem != null && heldItem.getItem() == ModItems.coldGun && player.isUsingItem());
      } else {
         DataVar.onUpdate(player);
         if (player instanceof ServerPlayer) {
            ServerPlayer entityplayermp = (ServerPlayer)player;
            if (SHHelper.shouldOverrideReachDistance(player)) {
               float originalDistance = player.capabilities.isCreativeMode ? 5.0F : 4.5F;
               entityplayermp.theItemInWorldManager.setBlockReachDistance(SHHelper.getReachDistance(player, originalDistance));
            }
         }

         if (!player.worldObj.isRemote) {
            FabricatorCriteria.tick.trigger(player, JSPlayer.wrap(player));
         }

         FiskHeroes.proxy.tickSuitEntity(player, iter, event.phase);
      }
   }

   private void updateArmSwingProgress(Player player) {
      int i = SHReflection.getArmSwingAnimationEnd(player);
      if (Vars.IS_SWING_IN_PROGRESS.get(player)) {
         Vars.SWING_PROGRESS_INT.incr(player, (byte)1);
         if (Vars.SWING_PROGRESS_INT.get(player) >= i) {
            Vars.SWING_PROGRESS_INT.set(player, (byte)0);
            Vars.IS_SWING_IN_PROGRESS.set(player, false);
         }
      } else {
         Vars.SWING_PROGRESS_INT.set(player, (byte)0);
      }

      Vars.SWING_PROGRESS.set(player, (float)Vars.SWING_PROGRESS_INT.get(player).byteValue() / i);
      if (player.swingProgressInt == 1 && player.swingProgressInt == Vars.SWING_PROGRESS_INT.get(player)) {
         double radius = 1.5;
         AABB aabb = player.boundingBox.expand(radius, 0.0, radius);

         for (Entity entity : player.worldObj.getEntitiesWithinAABBExcludingEntity(player, aabb)) {
            if (entity instanceof LivingEntity && player.canEntityBeSeen(entity)) {
               entity.attackEntityFrom(DamageSource.causePlayerDamage(player), 1.0F);
               SHHelper.knockbackWithoutNotify((LivingEntity)entity, player, 0.5F);
            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingUpdate(LivingUpdateEvent event) {
      LivingEntity entity = event.entityLiving;
      SHEntityData.getData(entity).onUpdate();
      if (entity instanceof Player) {
         Player player = (Player)entity;
         if (!player.worldObj.isRemote
            && !HeroPackEngine.INSTANCE.isSyncing(player)
            && this.playersToSync.size() > 0
            && this.playersToSync.contains(player)) {
            SHNetworkManager.wrapper.sendTo(new MessagePlayerJoin(player), (ServerPlayer)player);
            this.playersToSync.remove(player);
         }
      }

      HeroIteration iter = null;
      if (!entity.worldObj.isRemote && !WorldHelper.hasAtmosphere(entity) && !WorldHelper.canBreatheInSpace(entity, iter = HeroTracker.iter(entity))) {
         entity.attackEntityFrom(ModDamageSources.SUFFOCATE, Rule.DMG_QR_SUFFOCATE.get(entity, iter));
      }

      if (SHMapData.get(entity.worldObj).getGravity(entity) < 0.0F && entity.motionY >= 0.0) {
         entity.fallDistance = 0.0F;
      } else if (entity.dimension == ModDimensions.QUANTUM_REALM_ID) {
         entity.fallDistance = 0.0F;
      } else {
         entity.fallDistance = entity.fallDistance - WorldHelper.getExtraGravity(entity);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public void onLivingDeath(LivingDeathEvent event) {
      LivingEntity entity = event.entityLiving;
      LivingEntity attacker = null;
      if (event.source.getEntity() instanceof LivingEntity) {
         attacker = (LivingEntity)event.source.getEntity();
      }

      if (attacker instanceof Player && !entity.worldObj.isRemote) {
         FabricatorCriteria.entity_killed
            .trigger((Player)attacker, JSPlayer.wrap((Player)attacker), JSEntityLiving.wrap(entity), JSDamageSource.wrap(event.source));
         if (HeroTracker.get(attacker) == Heroes.captain_america) {
            HeroIteration iter = HeroTracker.getHeroIter(SHHelper.getEquipment(entity), t -> true);
            if (iter != null && iter.hero == Heroes.deadpool_xmen) {
               ((Player)attacker).triggerAchievement(SHAchievements.KILL_DEADPOOL);
            }
         }

         if (entity instanceof EntityCreetle) {
            ((Player)attacker).triggerAchievement(SHAchievements.KILL_CREETLE);
         }
      }

      if (entity instanceof Player) {
         Player player = (Player)event.entity;
         if (event.source == DamageSource.fall || event.source == ModDamageSources.FLY_INTO_WALL) {
            Hero hero = HeroTracker.get(entity);
            if (Vars.FLIGHT_BOOST_TIMER.get(player) > 0.0F && (hero == Heroes.falcon || hero == Heroes.captain_america_sam)) {
               player.triggerAchievement(SHAchievements.FACEPLANT);
            }
         }

         SHEntityData.getData(player).activeEffects.clear();
         if (!entity.worldObj.isRemote) {
            FabricatorCriteria.player_killed.trigger(player, JSPlayer.wrap(player), JSDamageSource.wrap(event.source));
         }
      }
   }

   @SubscribeEvent
   public void onLivingAttack(LivingAttackEvent event) {
      LivingEntity entity = event.entityLiving;
      LivingEntity attacker = FiskServerUtils.getAttacker(event.source);
      Hero hero = HeroTracker.get(entity);
      if (attacker != null && StatusEffect.has(attacker, StatEffect.STEALTH)) {
         StatusEffect.clear(attacker, StatEffect.STEALTH);
      }

      ShieldInfo shieldInfo = ShieldHelper.getShieldInfo(entity);
      if (ShieldHelper.canShieldBlock(entity, event.source, shieldInfo)) {
         if (entity.hurtResistantTime == 0) {
            ItemStack heldItem = entity.getHeldItem();
            if (heldItem != null && heldItem.getItem() == ModItems.captainAmericasShield) {
               heldItem.damageItem(1, entity);
            }

            Shield shield = shieldInfo.getShield();
            boolean wasDestroyed = shield.hit(entity, event.ammount);
            if (attacker != null && (event.source == DamageSource.fall || event.source.isExplosion() || FiskServerUtils.isMeleeDamage(event.source))) {
               float knockback = shieldInfo.getKnockback();
               if (wasDestroyed) {
                  knockback = Math.max(knockback * 1.5F, 0.3F);
               }

               if (knockback != 0.0F) {
                  SHHelper.knockback(entity, attacker, Math.min(event.ammount, 20.0F) * knockback);
               }
            }

            if (wasDestroyed) {
               shieldInfo.onShieldHit(entity, heldItem, event.ammount, true);
               return;
            }

            entity.hurtResistantTime = 7;
            if (!event.source.isExplosion()) {
               shieldInfo.onShieldHit(entity, heldItem, event.ammount, false);
            }
         }

         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onLivingHurt(LivingHurtEvent event) {
      LivingEntity target = event.entityLiving;
      if (!target.worldObj.isRemote) {
         LivingEntity attacker = FiskServerUtils.getAttacker(event.source);
         if (attacker instanceof Player) {
            FabricatorCriteria.entity_hurt
               .trigger((Player)attacker, JSPlayer.wrap((Player)attacker), JSEntityLiving.wrap(target), JSDamageSource.wrap(event.source));
         }

         if (target instanceof Player) {
            FabricatorCriteria.player_hurt.trigger((Player)target, JSPlayer.wrap((Player)target), JSDamageSource.wrap(event.source));
         }
      }
   }

   @SubscribeEvent
   public void onLivingDrops(LivingDropsEvent event) {
      LivingEntity entity = event.entityLiving;
      if (entity instanceof Zombie
         && !(entity instanceof EntityPigZombie)
         && event.recentlyHit
         && !entity.isChild()
         && entity.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
         int i = 0;
         if (event.source.getEntity() instanceof Player) {
            i = EnchantmentHelper.getLootingModifier((LivingEntity)event.source.getEntity());
         }

         if (entity.getRNG().nextInt(200) - i < 5) {
            entity.captureDrops = true;
            entity.dropItem(ModItems.tomato, 1);
            entity.captureDrops = false;
         }
      }
   }
}
