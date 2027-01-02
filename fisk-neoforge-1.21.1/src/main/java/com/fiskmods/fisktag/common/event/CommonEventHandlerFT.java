package com.fiskmods.fisktag.common.event;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.setup.FTScoreObjective;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageFTSession;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.world.FiskTagExplosion;
import com.fiskmods.fisktag.schematic.ThrottledSchematicExecutor;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.GrenadeExplodeEvent;
import com.fiskmods.heroes.util.FiskServerUtils;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/** Port fiel de CommonEventHandlerFT (fisktag 1.7.10): eventos comuns do modo fisktag.
 *  NOTA (1.21.1): as fases END/START do TickEvent 1.7 viram PlayerTickEvent.Pre (≠END) e
 *  LevelTickEvent.Post (≠START); LivingAttack/Hurt colapsam no LivingIncomingDamageEvent
 *  (molde do port: hurt em HIGHEST, attack em prioridade normal); o func_85032_ar do hurt
 *  vira isOnFire; dimension id 0 vira Level.OVERWORLD; o bloco de sono
 *  (SleepTimer 1.7) e omitido por nao haver equivalente confirmado no 1.21.1; o func_85032_ar
 *  do LivingHurt é mapeado como isBurning (fogo nao é convertido em dano fisktag). */
public enum CommonEventHandlerFT {
   INSTANCE;

   public static final Queue<ThrottledSchematicExecutor.Worker> SCHEMATIC_WORKERS = new ArrayDeque<>();
   private final List<WeakReference<Player>> respawns = new ArrayList<>();

   CommonEventHandlerFT() {
   }

   @SubscribeEvent
   public void onWorldLoad(LevelEvent.Load event) {
      Level world = (Level)event.getLevel();
      if (!world.isClientSide() && FTHelper.isFiskTagActive(world)) {
         updateScoreboard(world);
      }
   }

   @SubscribeEvent
   public void onWorldUnload(LevelEvent.Unload event) {
      FTMapData.get((Level)event.getLevel()).onUnload();
   }

   @SubscribeEvent
   public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
      if (!event.getEntity().level().isClientSide()) {
         FiskTagSession session = FTMapData.get(event.getEntity().level()).getActiveSession();
         FiskTagMatch match;
         if (session != null && (match = session.getMatch()) != null) {
            match.getGamemode().onPlayerLoggedIn(session, match, event.getEntity());
         }
      }
   }

   @SubscribeEvent
   public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
      if (!event.getEntity().level().isClientSide()) {
         FiskTagSession session = FTMapData.get(event.getEntity().level()).getActiveSession();
         FiskTagMatch match;
         if (session != null && (match = session.getMatch()) != null) {
            match.getGamemode().onPlayerLoggedOut(session, match, event.getEntity());
         }
      }

      FTPlayerData.getData(event.getEntity()).scrub();
   }

   @SubscribeEvent
   public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
      if (!event.getEntity().level().isClientSide()) {
         FiskTagSession session = FTMapData.get(event.getEntity().level()).getSession();
         FiskTagMatch match;
         if (session != null && (match = session.getMatch()) != null) {
            if (event.getFrom().equals(Level.OVERWORLD)) {
               match.getGamemode().onPlayerLoggedOut(session, match, event.getEntity());
               FTNetworkManager.wrapper.sendTo(new MessageFTSession.StopGame(), (ServerPlayer)event.getEntity());
            }

            if (event.getTo().equals(Level.OVERWORLD)) {
               match.getGamemode().onPlayerLoggedIn(session, match, event.getEntity());
            }
         }
      }
   }

   public static void updateScoreboard(Level world) {
      for (ScoreTeam team : ScoreTeam.values()) {
         team.create(world);
      }

      for (FTScoreObjective objective : FTScoreObjective.values()) {
         objective.create(world);
      }
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinLevelEvent event) {
      if (event.getEntity() instanceof Player && FTHelper.isFiskTagActive(event.getLevel())) {
         Player player = (Player)event.getEntity();
         if (!player.level().isClientSide()) {
            this.respawns.add(new WeakReference<>(player));
         }
      }
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent.Pre event) {
      Player player = event.getEntity();
      ItemStack stack = player.getMainHandItem();
      if (player.level().isClientSide() && stack.getItem() instanceof ItemFTWeapon) {
         FiskTagWeapon.get(stack).ifPresent(t -> t.onUpdate(player, stack, true));
      }

      if (FTHelper.isFiskTagActive(player.level())) {
         if (FTHelper.hasNewWeaponControls(player, stack)) {
            byte b = Vars.AIM_SPRINT_COOLDOWN.get(player);
            if (b > 0) {
               Vars.AIM_SPRINT_COOLDOWN.set(player, (byte)(b - 1));
            } else if (b < 0) {
               if (b + 1 == 0) {
                  Vars.AIM_SPRINT_COOLDOWN.set(player, (byte)1);
                  if (!player.isCrouching() && player.level().isClientSide() && FiskHeroes.proxy.isClientPlayer(player)) {
                     // fiel: original disparava o right-click via ForgeEventFactory + playerController
                     // NOTA (1.21.1): o RIGHT_CLICK_AIR cancelavel do 1.7 vira RightClickItem (o RightClickEmpty nao é cancelavel)
                     PlayerInteractEvent.RightClickItem interactEvent = new PlayerInteractEvent.RightClickItem(player, net.minecraft.world.InteractionHand.MAIN_HAND);
                     NeoForge.EVENT_BUS.post(interactEvent);
                     boolean result = !interactEvent.isCanceled();
                     if (result && net.minecraft.client.Minecraft.getInstance().gameMode != null) {
                        net.minecraft.client.Minecraft.getInstance().gameMode.useItem(player, net.minecraft.world.InteractionHand.MAIN_HAND);
                     }
                  }
               } else {
                  Vars.AIM_SPRINT_COOLDOWN.set(player, (byte)(b + 1));
               }
            }

            if (FTHelper.shouldDisableSprinting(player)) {
               player.setSprinting(false);
            }

            if (Vars.SCOPING.get(player)) {
               float f = 0.6F;
               var motion = player.getDeltaMovement();
               player.setDeltaMovement(motion.x * f, motion.y, motion.z * f);
            }
         }

         // NOTA (1.21.1): o SleepTimer do 1.7 (func_71024_bL/func_75122_a) nao tem equivalente
         // confirmado no Player 1.21.1 — o reset de sono em partida fica adiado.

         FTPlayerData.getData(player).onUpdate();
         FTMap map;
         if (FTHelper.isGameInProgress(player.level())
            && (map = FTHelper.getMap(player.level())) != null
            && map.isWaterDeadly()
            && player.isInWater()) {
            player.setHealth(0.0F);
         }
      }
   }

   @SubscribeEvent
   public void onWorldTick(LevelTickEvent.Post event) {
      Level world = event.getLevel();
      FTMapData data = FTMapData.get(world);
      if (world.dimension() == Level.OVERWORLD) {
         ThrottledSchematicExecutor.Worker worker = SCHEMATIC_WORKERS.peek();
         if (worker != null && worker.run()) {
            SCHEMATIC_WORKERS.poll();
         }
      }

      if (data.isActive()) {
         FiskTagSession session = data.getActiveSession();
         Iterator<WeakReference<Player>> iter = this.respawns.iterator();

         while (iter.hasNext()) {
            Player p = iter.next().get();
            if (p == null) {
               iter.remove();
            } else if (p.tickCount > 1) {
               if (!world.isClientSide()) {
                  if (session != null) {
                     session.respawn(p, FiskTagMatch.MatchState.UNKNOWN);
                  } else {
                     FTHelper.setPlayerInLobby(p);
                  }
               }

               iter.remove();
            }
         }

         if (world instanceof ServerLevel serverLevel && serverLevel.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
            serverLevel.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, serverLevel.getServer());
         }

         FTMapData.get(world).update();
      }
   }

   @SubscribeEvent
   public void onBlockBreak(BlockEvent.BreakEvent event) {
      if (FTHelper.isFiskTagActive((Level)event.getLevel())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
      if (FTHelper.isFiskTagActive((Level)event.getLevel())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onPlayerInteract(PlayerInteractEvent.LeftClickBlock event) {
      if (FTHelper.isFiskTagActive(event.getLevel())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onPlayerInteract(PlayerInteractEvent.RightClickBlock event) {
      if (FTHelper.isFiskTagActive(event.getLevel())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onItemTossed(ItemTossEvent event) {
      if (FTHelper.isGameInProgress(event.getEntity().level())) {
         ItemStack stack = event.getEntity().getItem();
         if (stack.getItem() instanceof ArmorItem armor) {
            // fiel: original recoloca no slot 4-armorType (1.7); 39-ordinal no inventario 1.21.1
            event.getPlayer().getInventory().setItem(39 - armor.getType().ordinal(), stack);
         } else if (event.getPlayer() instanceof Player) {
            event.getPlayer().getInventory().setItem(0, stack);
         } else {
            event.getPlayer().getInventory().setItem(0, stack);
         }

         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onLivingHurt(LivingIncomingDamageEvent event) {
      if (FTHelper.isFiskTagActive(event.getEntity().level())) {
         if (event.getEntity() instanceof Player) {
            Player player = (Player)event.getEntity();
            if (player.isOnFire() || event.getSource().is(DamageTypes.FALL) || FTHelper.hasDamageCooldown(player)) {
               return;
            }

            Entity attacker = event.getSource().getEntity();
            FTPlayerData.FTDamageType damageType = FTPlayerData.FTDamageType.GENERIC;
            int amount = 1;
            if (FiskServerUtils.isMeleeDamage(event.getSource())) {
               damageType = FTPlayerData.FTDamageType.MELEE;
               amount = (int)event.getAmount();
            }

            if (!player.getAbilities().instabuild) {
               FTPlayerData.getData(player).damage(attacker, damageType, null, amount);
            }

            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public void onLivingAttack(LivingIncomingDamageEvent event) {
      if (event.getAmount() > 0.0F && !event.getSource().is(DamageTypes.FALL) && FTHelper.isFiskTagActive(event.getEntity().level())) {
         event.getEntity().extinguishFire();
         if (event.getEntity() instanceof Player && !FTPlayerData.PlayerState.get((Player)event.getEntity()).isPlaying()) {
            event.setCanceled(true);
            return;
         }

         if (FTHelper.isGameInProgress(event.getEntity().level())) {
            if (event.getSource().getEntity() instanceof Player) {
               Player player = (Player)event.getSource().getEntity();
               if (FTHelper.hasDamageCooldown(event.getEntity()) && event.getEntity() instanceof Player) {
                  event.setCanceled(true);
               } else if (FiskServerUtils.isMeleeDamage(event.getSource())
                  && Vars.BLADE_TIMER.get(player) < 1.0F
                  && !FiskTagWeapon.get(player.getMainHandItem()).map(FiskTagWeapon::getMelee).isPresent()) {
                  event.setCanceled(true);
               }
            }
         } else {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public void onLivingDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof Player) {
         FiskTagSession session = FTMapData.get(event.getEntity().level()).getActiveSession();
         FiskTagMatch match;
         if (session == null || (match = session.getMatch()) == null) {
            return;
         }

         match.getGamemode()
            .onPlayerDeath(session, match, (Player)event.getEntity(), FiskServerUtils.getAttacker(event.getSource()), FTPlayerData.FTDamageType.GENERIC, null);
         ((Player)event.getEntity()).closeContainer();
      }
   }

   @SubscribeEvent
   public void onGrenadeExplode(GrenadeExplodeEvent event) {
      if (FTHelper.isGameInProgress(event.world)) {
         FTPlayerData.FTDamageType damageType = FTPlayerData.FTDamageType.GRENADE;
         int damage = 0;
         // fiel: original lia event.info.weapon; neste port a arma FT vai em grenade.tempServerData
         FiskTagWeapon weapon = event.grenade != null && event.grenade.tempServerData instanceof FiskTagWeapon ? (FiskTagWeapon)event.grenade.tempServerData : null;
         if (weapon != null) {
            damageType = FTPlayerData.FTDamageType.EXPLOSIVE_WEAPON;
            damage = weapon.damage;
         } else if (event.profile != null) {
            damage = (int)event.profile.damage();
         }

         FiskTagExplosion.execute(
            event.world, event.exploder, damageType, weapon, event.x, event.y, event.z, event.radius, event.profile, event.affectsUser, damage
         );
         event.setCanceled(true);
      }
   }
}
