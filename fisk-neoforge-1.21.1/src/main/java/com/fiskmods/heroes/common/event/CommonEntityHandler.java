package com.fiskmods.heroes.common.event;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.network.MessagePlayerJoin;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.js.hero.Phase;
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
import com.fiskmods.heroes.util.SHReflection;
import com.fiskmods.heroes.util.WorldHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Port fiel de CommonEntityHandler (1.7.10): handlers de entidade/jogador do mod.
 * NOTA (fase 3): loop de grapple arrows/hooks omitido — EntityGrappleArrow.update e
 * AbstractEntityGrapplingHook.updateAll nao existem nos stubs da fase 3.
 * NOTA (Fase 7): envio de MessagePlayerJoin adiado (rede nao portada).
 * NOTA (1.21.1): LivingUpdateEvent/LivingAttackEvent/LivingHurtEvent removidos —
 * onLivingUpdate usa EntityTickEvent.Post; ataque/hurt usam LivingIncomingDamageEvent
 * (hurt em HIGHEST roda antes do ataque, como no original).
 */
public enum CommonEntityHandler {
   INSTANCE;

   private List<Player> playersToSync = new ArrayList<>();

   CommonEntityHandler() {
   }

   @SubscribeEvent
   public void onPlayerLoadFromFile(PlayerEvent.LoadFromFile event) {
      // NOTA (1.21.1): o original resetava a dimensao 31 nao registrada para 0 —
      // dimensoes numericas nao existem na 1.21.1 (datapack na fase 7)
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinLevelEvent event) {
      Entity entity = event.getEntity();
      if (entity instanceof Player player && !entity.level().isClientSide()) {
         this.playersToSync.add(player);
      }
   }

   @SubscribeEvent
   public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
      Player player = event.getEntity();
      // fiel: 1.7.10 disparava uma vez (item corrente); 1.21.1 dispara por mao
      if (event.getHand() != InteractionHand.MAIN_HAND) {
         return;
      }

      ItemStack stack = player.getMainHandItem();
      if (!Vars.SHIELD.get(player)
         && !Vars.SHADOWFORM.get(player)
         && (!Vars.INTANGIBLE.get(player) || !SHPredicates.ABSOLUTE_INTANGIBILITY.test(player) || !Modifier.INTANGIBILITY.isActive(player))) {
         if (IDualItem.test(stack) && !(event.getTarget() instanceof HangingEntity)) {
            event.setCanceled(true);
         }

         if (!stack.isEmpty() && stack.getItem() == Items.GLASS_BOTTLE && event.getTarget() instanceof EntityCreetle creetle) {
            if (creetle.getSize() == 1) {
               creetle.discard();
               // fiel: stack.animationsToGo = 5 — campo removido na 1.21.1 (sem equivalente)
               ItemStack jar = new ItemStack(ModBlocks.creetleJar);
               if (creetle.hasCustomName()) {
                  // fiel: setStackDisplayName(getCustomNameTag()) -> CUSTOM_NAME
                  jar.set(DataComponents.CUSTOM_NAME, Component.literal(creetle.getCustomName().getString()));
               }

               boolean consumed = false;
               if (!player.getAbilities().instabuild) {
                  stack.setCount(stack.getCount() - 1);
                  consumed = stack.getCount() <= 0;
               }

               if (consumed) {
                  player.getInventory().setItem(player.getInventory().selected, jar);
               } else if (!player.getInventory().add(jar)) {
                  player.drop(jar, false);
               }
            }
         }
      } else {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onPlayerTickPost(PlayerTickEvent.Post event) {
      Player player = event.getEntity();
      HeroIteration iter = HeroTracker.iter(player);
      Hero hero = iter != null ? iter.hero : null;
      ItemStack heldItem = player.getMainHandItem();

      // fiel: tick END do jogador — update da flecha gancho propria e dos hooks (original:
      // Lists.newArrayList(world.loadedEntityList); 1.21.1: ServerLevel.getEntities().getAll())
      if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
         List<Entity> loaded = new ArrayList<>();
         serverLevel.getEntities().getAll().forEach(loaded::add);
         for (Entity e : loaded) {
            if (e instanceof EntityGrappleArrow arrow && arrow.getShooter() == player) {
               arrow.update(player, hero, heldItem);
            } else if (e instanceof AbstractEntityGrapplingHook hook) {
               hook.updateAll(player, iter, heldItem);
            }
         }
      }

      this.updateArmSwingProgress(player);
      if (!player.level().isClientSide()) {
         ItemStack quiver = QuiverHelper.getEquippedQuiver(player);
         boolean hasQuiver = quiver != null && !quiver.isEmpty();
         Vars.EQUIPPED_QUIVER.set(player, hasQuiver ? new Quiver(player, quiver) : null).sync();
         Vars.EQUIPPED_AMMO_BAG.set(player, InventoryAmmoBag.pack(player)).sync();
         if (hasQuiver) {
            Vars.CURRENT_ARROW.set(player, QuiverHelper.getArrowToFire(player));
         }

         if (Vars.SUPERHERO_LANDING.get(player)) {
            if (player.getHealth() > 0.0F && player.getHealth() < 1.0F) {
               SHAchievements.LAND_DEADPOOL.award(player);
            }

            Vars.SUPERHERO_LANDING.set(player, false);
         }
      }

      PlayerSize size = PlayerSize.get(player);
      size.updateTick(player, Vars.SCALE.get(player));
      if (size.shouldOverrideScale()) {
         size.apply(player);
      }

      FiskHeroes.proxy.tickSuitEntity(player, iter, Phase.END);
      SHPlayerData.getData(player).onUpdate();
      FTPlayerData.getData(player).onUpdate(); // fiel: tick fisktag do jogador (timers/vida FT)
      float recoil = Vars.RECOIL.get(player);
      if (recoil > 0.0F) {
         int time = Vars.PREV_WEAPON_COOLDOWN.get(player);
         if (time <= 0) {
            if (heldItem.getItem() instanceof ICooldownWeapon) {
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
         && heldItem.getItem() instanceof IReloadableWeapon
         && ((IReloadableWeapon)heldItem.getItem()).canReload(heldItem, player, hero)) {
         float f = Vars.RELOAD_TIMER.get(player);
         if ((f = f + 1.0F / ((IReloadableWeapon)heldItem.getItem()).getReloadTime(heldItem, player, hero)) > 1.0F) {
            f = 1.0F;
            if (!player.level().isClientSide()) {
               ((IReloadableWeapon)heldItem.getItem()).reload(heldItem, player, hero);
            }
         }

         float f1 = f;
         Vars.RELOAD_TIMER.set(player, f).syncIf(() -> !player.level().isClientSide() && f1 >= 1.0F);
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
      boolean scoping;
      if (FTHelper.hasNewWeaponControls(player, heldItem)) {
         scoping = Vars.SCOPING.get(player);
      } else {
         scoping = player.isUsingItem() && Vars.AIMING_TIMER.get(player) >= 1.0F && IScopeWeapon.hasScope(heldItem);
         Vars.SCOPING.set(player, scoping);
      }

      SHHelper.incr(Vars.SCOPE_TIMER, player, 6.0F, scoping);
      SHHelper.incr(Vars.GUN_SHOOTING_TIMER, player, 3.0F, !heldItem.isEmpty() && heldItem.getItem() == ModItems.coldGun && player.isUsingItem());
   }

   @SubscribeEvent
   public void onPlayerTickPre(PlayerTickEvent.Pre event) {
      Player player = event.getEntity();
      HeroIteration iter = HeroTracker.iter(player);
      DataVar.onUpdate(player);
      if (player instanceof ServerPlayer serverPlayer && SHHelper.shouldOverrideReachDistance(player)) {
         float originalDistance = player.getAbilities().instabuild ? 5.0F : 4.5F;
         // NOTA (1.21.1): field_71134_c.setBlockReachDistance (metodo injetado por ASM no original)
         // -> atributo BLOCK_INTERACTION_RANGE; modificador criativo vanilla soma sobre a base
         var attribute = serverPlayer.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
         if (attribute != null) {
            attribute.setBaseValue(SHHelper.getReachDistance(player, originalDistance));
         }
      }

      if (!player.level().isClientSide()) {
         FabricatorCriteria.tick.trigger(player, JSPlayer.wrap(player));
      }

      FiskHeroes.proxy.tickSuitEntity(player, iter, Phase.START);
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
      int swingProgressInt = SHReflection.getSwingProgressInt(player);
      if (swingProgressInt == 1 && swingProgressInt == Vars.SWING_PROGRESS_INT.get(player)) {
         double radius = 1.5;
         AABB aabb = player.getBoundingBox().inflate(radius, 0.0, radius);

         for (Entity entity : player.level().getEntities(player, aabb)) {
            if (entity instanceof LivingEntity living && living != player && this.canEntityBeSeen(player, living)) {
               // fiel: DamageSource.func_76365_a (causePlayerDamage) -> mobAttack na 1.21.1
               living.hurt(player.level().damageSources().mobAttack(player), 1.0F);
               SHHelper.knockbackWithoutNotify(living, player, 0.5F);
            }
         }
      }
   }

   // fiel: func_70685_l (canEntityBeSeen — raytrace olho a olho) via ClipContext na 1.21.1
   private boolean canEntityBeSeen(Player player, Entity entity) {
      Vec3 from = player.getEyePosition(1.0F);
      Vec3 to = entity.getEyePosition(1.0F);
      return player.level()
         .clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player))
         .getType() == HitResult.Type.MISS;
   }

   @SubscribeEvent
   public void onLivingUpdate(EntityTickEvent.Post event) {
      if (event.getEntity() instanceof LivingEntity entity) {
         SHEntityData.getData(entity).onUpdate();
         if (entity instanceof Player player
            && !player.level().isClientSide()
            && !HeroPackEngine.INSTANCE.isSyncing(player)
            && this.playersToSync.size() > 0
            && this.playersToSync.contains(player)) {
            SHNetworkManager.wrapper.sendTo(new MessagePlayerJoin(player), (net.minecraft.server.level.ServerPlayer)player);
            this.playersToSync.remove(player);
         }

         HeroIteration iter = null;
         if (!entity.level().isClientSide() && !WorldHelper.hasAtmosphere(entity) && !WorldHelper.canBreatheInSpace(entity, iter = HeroTracker.iter(entity))) {
            entity.hurt(ModDamageSources.SUFFOCATE, Rule.DMG_QR_SUFFOCATE.get(entity, iter));
         }

         if (SHMapData.get(entity.level()).getGravity(entity) < 0.0F && entity.getDeltaMovement().y() >= 0.0) {
            entity.fallDistance = 0.0F;
         } else if (entity.level().dimension().equals(ModDimensions.QUANTUM_REALM)) {
            entity.fallDistance = 0.0F;
         } else {
            entity.fallDistance = entity.fallDistance - WorldHelper.getExtraGravity(entity);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public void onLivingDeath(LivingDeathEvent event) {
      LivingEntity entity = event.getEntity();
      LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity living ? living : null;
      if (attacker instanceof Player player && !entity.level().isClientSide()) {
         FabricatorCriteria.entity_killed
            .trigger(player, JSPlayer.wrap(player), JSEntityLiving.wrap(entity), JSDamageSource.wrap(event.getSource()));
         if (HeroTracker.get(attacker) == Heroes.captain_america) {
            HeroIteration iter = HeroTracker.getHeroIter(SHHelper.getEquipment(entity), t -> true);
            if (iter != null && iter.hero == Heroes.deadpool_xmen) {
               SHAchievements.KILL_DEADPOOL.award(player);
            }
         }

         if (entity instanceof EntityCreetle) {
            SHAchievements.KILL_CREETLE.award(player);
         }
      }

      if (entity instanceof Player player) {
         DamageSource source = event.getSource();
         if (source == entity.level().damageSources().fall() || source == ModDamageSources.FLY_INTO_WALL) {
            Hero hero = HeroTracker.get(entity);
            if (Vars.FLIGHT_BOOST_TIMER.get(player) > 0.0F && (hero == Heroes.falcon || hero == Heroes.captain_america_sam)) {
               SHAchievements.FACEPLANT.award(player);
            }
         }

         SHEntityData.getData(player).activeEffects.clear();
         if (!entity.level().isClientSide()) {
            FabricatorCriteria.player_killed.trigger(player, JSPlayer.wrap(player), JSDamageSource.wrap(source));
         }
      }
   }

   @SubscribeEvent
   public void onLivingAttack(LivingIncomingDamageEvent event) {
      LivingEntity entity = event.getEntity();
      LivingEntity attacker = FiskServerUtils.getAttacker(event.getSource());
      if (attacker != null && StatusEffect.has(attacker, StatEffect.STEALTH)) {
         StatusEffect.clear(attacker, StatEffect.STEALTH);
      }

      ShieldInfo shieldInfo = ShieldHelper.getShieldInfo(entity);
      if (ShieldHelper.canShieldBlock(entity, event.getSource(), shieldInfo)) {
         if (entity.invulnerableTime == 0) {
            ItemStack heldItem = entity.getMainHandItem();
            if (heldItem.getItem() == ModItems.captainAmericasShield) {
               heldItem.hurtAndBreak(1, entity, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            }

            Shield shield = shieldInfo.getShield();
            boolean wasDestroyed = shield.hit(entity, event.getAmount());
            // fiel: func_94541_c (isExplosion) -> tag DamageTypeTags.IS_EXPLOSION na 1.21.1
            if (attacker != null
               && (event.getSource() == entity.level().damageSources().fall()
                  || event.getSource().is(DamageTypeTags.IS_EXPLOSION)
                  || FiskServerUtils.isMeleeDamage(event.getSource()))) {
               float knockback = shieldInfo.getKnockback();
               if (wasDestroyed) {
                  knockback = Math.max(knockback * 1.5F, 0.3F);
               }

               if (knockback != 0.0F) {
                  SHHelper.knockback(entity, attacker, Math.min(event.getAmount(), 20.0F) * knockback);
               }
            }

            if (wasDestroyed) {
               shieldInfo.onShieldHit(entity, heldItem, event.getAmount(), true);
               return;
            }

            entity.invulnerableTime = 7;
            if (!event.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
               shieldInfo.onShieldHit(entity, heldItem, event.getAmount(), false);
            }
         }

         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onLivingHurt(LivingIncomingDamageEvent event) {
      LivingEntity target = event.getEntity();
      if (!target.level().isClientSide()) {
         LivingEntity attacker = FiskServerUtils.getAttacker(event.getSource());
         if (attacker instanceof Player player) {
            FabricatorCriteria.entity_hurt
               .trigger(player, JSPlayer.wrap(player), JSEntityLiving.wrap(target), JSDamageSource.wrap(event.getSource()));
         }

         if (target instanceof Player player) {
            FabricatorCriteria.player_hurt.trigger(player, JSPlayer.wrap(player), JSDamageSource.wrap(event.getSource()));
         }
      }
   }

   @SubscribeEvent
   public void onLivingDrops(LivingDropsEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity instanceof Zombie zombie
         && !(entity instanceof ZombifiedPiglin)
         && event.isRecentlyHit()
         && !zombie.isBaby()
         && entity.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
         int i = 0;
         if (event.getSource().getEntity() instanceof Player attacker) {
            i = attacker.level()
               .registryAccess()
               .lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
               .get(Enchantments.LOOTING)
               .map(looting -> EnchantmentHelper.getTagEnchantmentLevel(looting, attacker.getMainHandItem()))
               .orElse(0);
         }

         // NOTA (1.21.1): captureDrops/func_145779_a do original -> event.getDrops() direto
         if (entity.getRandom().nextInt(200) - i < 5) {
            event.getDrops()
               .add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), new ItemStack(ModItems.tomato)));
         }
      }
   }
}
