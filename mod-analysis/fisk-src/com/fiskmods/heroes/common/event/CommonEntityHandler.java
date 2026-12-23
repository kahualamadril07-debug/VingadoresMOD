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
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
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

   private List<EntityPlayer> playersToSync = new ArrayList<>();

   CommonEntityHandler() {
   }

   @SubscribeEvent
   public void onPlayerLoadFromFile(LoadFromFile event) {
      if (event.entity.field_71093_bK == 31 && !DimensionManager.isDimensionRegistered(31)) {
         event.entity.field_71093_bK = 0;
      }
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent event) {
      Entity entity = event.entity;
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         if (!entity.field_70170_p.field_72995_K) {
            this.playersToSync.add(player);
         }
      }
   }

   @SubscribeEvent
   public void onEntityInteract(EntityInteractEvent event) {
      EntityPlayer player = event.entityPlayer;
      ItemStack stack = player.func_70694_bm();
      if (!Vars.SHIELD.get(player)
         && !Vars.SHADOWFORM.get(player)
         && (!Vars.INTANGIBLE.get(player) || !SHPredicates.ABSOLUTE_INTANGIBILITY.test(player) || !Modifier.INTANGIBILITY.isActive(player))) {
         if (IDualItem.test(stack) && !(event.target instanceof EntityHanging)) {
            event.setCanceled(true);
         }

         if (stack != null && stack.func_77973_b() == Items.field_151069_bo && event.target instanceof EntityCreetle) {
            EntityCreetle creetle = (EntityCreetle)event.target;
            if (creetle.getSize() == 1) {
               creetle.func_70106_y();
               stack.field_77992_b = 5;
               ItemStack jar = new ItemStack(ModBlocks.creetleJar);
               if (creetle.func_94056_bM()) {
                  jar.func_151001_c(((EntityCreetle)event.target).func_94057_bL());
               }

               if (!player.field_71075_bZ.field_75098_d && --stack.field_77994_a == 0) {
                  player.field_71071_by.func_70299_a(player.field_71071_by.field_70461_c, jar);
               } else if (!player.field_71071_by.func_70441_a(jar)) {
                  player.func_71019_a(jar, false);
               }
            }
         }
      } else {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent event) {
      EntityPlayer player = event.player;
      HeroIteration iter = HeroTracker.iter(player);
      if (event.phase == Phase.END) {
         Hero hero = iter != null ? iter.hero : null;
         ItemStack heldItem = player.func_70694_bm();

         for (Entity entity : Lists.newArrayList(player.field_70170_p.field_72996_f)) {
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
         if (!player.field_70170_p.field_72995_K) {
            ItemStack quiver = QuiverHelper.getEquippedQuiver(player);
            Vars.EQUIPPED_QUIVER.set(player, quiver != null ? new Quiver(player, quiver) : null).sync();
            Vars.EQUIPPED_AMMO_BAG.set(player, InventoryAmmoBag.pack(player)).sync();
            if (quiver != null) {
               Vars.CURRENT_ARROW.set(player, QuiverHelper.getArrowToFire(player));
            }

            if (Vars.SUPERHERO_LANDING.get(player)) {
               if (player.func_110143_aJ() > 0.0F && player.func_110143_aJ() < 1.0F) {
                  player.func_71029_a(SHAchievements.LAND_DEADPOOL);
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
               if (heldItem != null && heldItem.func_77973_b() instanceof ICooldownWeapon) {
                  time = ((ICooldownWeapon)heldItem.func_77973_b()).getCooldownTime(heldItem, player, hero);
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
            && heldItem.func_77973_b() instanceof IReloadableWeapon
            && ((IReloadableWeapon)heldItem.func_77973_b()).canReload(heldItem, player, hero)) {
            float f = Vars.RELOAD_TIMER.get(player);
            if ((f = f + 1.0F / ((IReloadableWeapon)heldItem.func_77973_b()).getReloadTime(heldItem, player, hero)) > 1.0F) {
               f = 1.0F;
               if (!player.field_70170_p.field_72995_K) {
                  ((IReloadableWeapon)heldItem.func_77973_b()).reload(heldItem, player, hero);
               }
            }

            float f1 = f;
            Vars.RELOAD_TIMER.set(player, f).syncIf(() -> !player.field_70170_p.field_72995_K && f1 >= 1.0F);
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
            scoping = player.func_70093_af() && Vars.AIMING_TIMER.get(player) >= 1.0F && IScopeWeapon.hasScope(heldItem);
            Vars.SCOPING.set(player, scoping);
         }

         SHHelper.incr(Vars.SCOPE_TIMER, player, 6.0F, scoping);
         SHHelper.incr(Vars.GUN_SHOOTING_TIMER, player, 3.0F, heldItem != null && heldItem.func_77973_b() == ModItems.coldGun && player.func_71039_bw());
      } else {
         DataVar.onUpdate(player);
         if (player instanceof EntityPlayerMP) {
            EntityPlayerMP entityplayermp = (EntityPlayerMP)player;
            if (SHHelper.shouldOverrideReachDistance(player)) {
               float originalDistance = player.field_71075_bZ.field_75098_d ? 5.0F : 4.5F;
               entityplayermp.field_71134_c.setBlockReachDistance(SHHelper.getReachDistance(player, originalDistance));
            }
         }

         if (!player.field_70170_p.field_72995_K) {
            FabricatorCriteria.tick.trigger(player, JSPlayer.wrap(player));
         }

         FiskHeroes.proxy.tickSuitEntity(player, iter, event.phase);
      }
   }

   private void updateArmSwingProgress(EntityPlayer player) {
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
      if (player.field_110158_av == 1 && player.field_110158_av == Vars.SWING_PROGRESS_INT.get(player)) {
         double radius = 1.5;
         AxisAlignedBB aabb = player.field_70121_D.func_72314_b(radius, 0.0, radius);

         for (Entity entity : player.field_70170_p.func_72839_b(player, aabb)) {
            if (entity instanceof EntityLivingBase && player.func_70685_l(entity)) {
               entity.func_70097_a(DamageSource.func_76365_a(player), 1.0F);
               SHHelper.knockbackWithoutNotify((EntityLivingBase)entity, player, 0.5F);
            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingUpdate(LivingUpdateEvent event) {
      EntityLivingBase entity = event.entityLiving;
      SHEntityData.getData(entity).onUpdate();
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         if (!player.field_70170_p.field_72995_K
            && !HeroPackEngine.INSTANCE.isSyncing(player)
            && this.playersToSync.size() > 0
            && this.playersToSync.contains(player)) {
            SHNetworkManager.wrapper.sendTo(new MessagePlayerJoin(player), (EntityPlayerMP)player);
            this.playersToSync.remove(player);
         }
      }

      HeroIteration iter = null;
      if (!entity.field_70170_p.field_72995_K && !WorldHelper.hasAtmosphere(entity) && !WorldHelper.canBreatheInSpace(entity, iter = HeroTracker.iter(entity))) {
         entity.func_70097_a(ModDamageSources.SUFFOCATE, Rule.DMG_QR_SUFFOCATE.get(entity, iter));
      }

      if (SHMapData.get(entity.field_70170_p).getGravity(entity) < 0.0F && entity.field_70181_x >= 0.0) {
         entity.field_70143_R = 0.0F;
      } else if (entity.field_71093_bK == ModDimensions.QUANTUM_REALM_ID) {
         entity.field_70143_R = 0.0F;
      } else {
         entity.field_70143_R = entity.field_70143_R - WorldHelper.getExtraGravity(entity);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public void onLivingDeath(LivingDeathEvent event) {
      EntityLivingBase entity = event.entityLiving;
      EntityLivingBase attacker = null;
      if (event.source.func_76346_g() instanceof EntityLivingBase) {
         attacker = (EntityLivingBase)event.source.func_76346_g();
      }

      if (attacker instanceof EntityPlayer && !entity.field_70170_p.field_72995_K) {
         FabricatorCriteria.entity_killed
            .trigger((EntityPlayer)attacker, JSPlayer.wrap((EntityPlayer)attacker), JSEntityLiving.wrap(entity), JSDamageSource.wrap(event.source));
         if (HeroTracker.get(attacker) == Heroes.captain_america) {
            HeroIteration iter = HeroTracker.getHeroIter(SHHelper.getEquipment(entity), t -> true);
            if (iter != null && iter.hero == Heroes.deadpool_xmen) {
               ((EntityPlayer)attacker).func_71029_a(SHAchievements.KILL_DEADPOOL);
            }
         }

         if (entity instanceof EntityCreetle) {
            ((EntityPlayer)attacker).func_71029_a(SHAchievements.KILL_CREETLE);
         }
      }

      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)event.entity;
         if (event.source == DamageSource.field_76379_h || event.source == ModDamageSources.FLY_INTO_WALL) {
            Hero hero = HeroTracker.get(entity);
            if (Vars.FLIGHT_BOOST_TIMER.get(player) > 0.0F && (hero == Heroes.falcon || hero == Heroes.captain_america_sam)) {
               player.func_71029_a(SHAchievements.FACEPLANT);
            }
         }

         SHEntityData.getData(player).activeEffects.clear();
         if (!entity.field_70170_p.field_72995_K) {
            FabricatorCriteria.player_killed.trigger(player, JSPlayer.wrap(player), JSDamageSource.wrap(event.source));
         }
      }
   }

   @SubscribeEvent
   public void onLivingAttack(LivingAttackEvent event) {
      EntityLivingBase entity = event.entityLiving;
      EntityLivingBase attacker = FiskServerUtils.getAttacker(event.source);
      Hero hero = HeroTracker.get(entity);
      if (attacker != null && StatusEffect.has(attacker, StatEffect.STEALTH)) {
         StatusEffect.clear(attacker, StatEffect.STEALTH);
      }

      ShieldInfo shieldInfo = ShieldHelper.getShieldInfo(entity);
      if (ShieldHelper.canShieldBlock(entity, event.source, shieldInfo)) {
         if (entity.field_70172_ad == 0) {
            ItemStack heldItem = entity.func_70694_bm();
            if (heldItem != null && heldItem.func_77973_b() == ModItems.captainAmericasShield) {
               heldItem.func_77972_a(1, entity);
            }

            Shield shield = shieldInfo.getShield();
            boolean wasDestroyed = shield.hit(entity, event.ammount);
            if (attacker != null && (event.source == DamageSource.field_76379_h || event.source.func_94541_c() || FiskServerUtils.isMeleeDamage(event.source))) {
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

            entity.field_70172_ad = 7;
            if (!event.source.func_94541_c()) {
               shieldInfo.onShieldHit(entity, heldItem, event.ammount, false);
            }
         }

         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onLivingHurt(LivingHurtEvent event) {
      EntityLivingBase target = event.entityLiving;
      if (!target.field_70170_p.field_72995_K) {
         EntityLivingBase attacker = FiskServerUtils.getAttacker(event.source);
         if (attacker instanceof EntityPlayer) {
            FabricatorCriteria.entity_hurt
               .trigger((EntityPlayer)attacker, JSPlayer.wrap((EntityPlayer)attacker), JSEntityLiving.wrap(target), JSDamageSource.wrap(event.source));
         }

         if (target instanceof EntityPlayer) {
            FabricatorCriteria.player_hurt.trigger((EntityPlayer)target, JSPlayer.wrap((EntityPlayer)target), JSDamageSource.wrap(event.source));
         }
      }
   }

   @SubscribeEvent
   public void onLivingDrops(LivingDropsEvent event) {
      EntityLivingBase entity = event.entityLiving;
      if (entity instanceof EntityZombie
         && !(entity instanceof EntityPigZombie)
         && event.recentlyHit
         && !entity.func_70631_g_()
         && entity.field_70170_p.func_82736_K().func_82766_b("doMobLoot")) {
         int i = 0;
         if (event.source.func_76346_g() instanceof EntityPlayer) {
            i = EnchantmentHelper.func_77519_f((EntityLivingBase)event.source.func_76346_g());
         }

         if (entity.func_70681_au().nextInt(200) - i < 5) {
            entity.captureDrops = true;
            entity.func_145779_a(ModItems.tomato, 1);
            entity.captureDrops = false;
         }
      }
   }
}
