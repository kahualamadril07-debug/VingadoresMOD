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
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;
import net.minecraftforge.event.level.BlockEvent.BreakEvent;
import net.minecraftforge.event.level.BlockEvent.PlaceEvent;
import net.minecraftforge.event.level.WorldEvent.Load;
import net.minecraftforge.event.level.WorldEvent.Unload;

public enum CommonEventHandlerFT {
   INSTANCE;

   public static final Queue<ThrottledSchematicExecutor.Worker> SCHEMATIC_WORKERS = new ArrayDeque<>();
   private final List<WeakReference<Player>> respawns = new ArrayList<>();

   CommonEventHandlerFT() {
   }

   @SubscribeEvent
   public void onWorldLoad(Load event) {
      if (!event.world.isRemote && FTHelper.isFiskTagActive(event.world)) {
         updateScoreboard(event.world);
      }
   }

   @SubscribeEvent
   public void onWorldUnload(Unload event) {
      FTMapData.get(event.world).onUnload();
   }

   @SubscribeEvent
   public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      if (!event.player.worldObj.isRemote) {
         FiskTagSession session = FTMapData.get(event.player.worldObj).getActiveSession();
         FiskTagMatch match;
         if (session != null && (match = session.getMatch()) != null) {
            match.getGamemode().onPlayerLoggedIn(session, match, event.player);
         }
      }
   }

   @SubscribeEvent
   public void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
      if (!event.player.worldObj.isRemote) {
         FiskTagSession session = FTMapData.get(event.player.worldObj).getActiveSession();
         FiskTagMatch match;
         if (session != null && (match = session.getMatch()) != null) {
            match.getGamemode().onPlayerLoggedOut(session, match, event.player);
         }
      }

      FTPlayerData.getData(event.player).scrub();
   }

   @SubscribeEvent
   public void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
      if (!event.player.worldObj.isRemote) {
         FiskTagSession session = FTMapData.get(event.player.worldObj).getSession();
         FiskTagMatch match;
         if (session != null && (match = session.getMatch()) != null) {
            if (event.fromDim == 0) {
               match.getGamemode().onPlayerLoggedOut(session, match, event.player);
               FTNetworkManager.wrapper.sendTo(new MessageFTSession.StopGame(), (ServerPlayer)event.player);
            }

            if (event.toDim == 0) {
               match.getGamemode().onPlayerLoggedIn(session, match, event.player);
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
   public void onEntityJoinWorld(EntityJoinWorldEvent event) {
      if (event.entity instanceof Player && FTHelper.isFiskTagActive(event.world)) {
         Player player = (Player)event.entity;
         if (!player.worldObj.isRemote) {
            this.respawns.add(new WeakReference<>(player));
         }
      }
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent event) {
      if (event.phase != Phase.END) {
         Player player = event.player;
         ItemStack stack = player.getHeldItem();
         if (player.worldObj.isRemote && stack != null && stack.getItem() instanceof ItemFTWeapon) {
            FiskTagWeapon.get(stack).ifPresent(t -> t.onUpdate(player, stack, true));
         }

         if (FTHelper.isFiskTagActive(player.worldObj)) {
            if (FTHelper.hasNewWeaponControls(player, stack)) {
               Optional<FiskTagWeapon> weapon = FiskTagWeapon.get(stack);
               byte b = Vars.AIM_SPRINT_COOLDOWN.get(player);
               if (b > 0) {
                  Vars.AIM_SPRINT_COOLDOWN.set(player, (byte)(b - 1));
               } else if (b < 0) {
                  if (b + 1 == 0) {
                     Vars.AIM_SPRINT_COOLDOWN.set(player, (byte)1);
                     if (!player.isUsingItem() && player.worldObj.isRemote && FiskHeroes.proxy.isClientPlayer(player)) {
                        boolean result = !ForgeEventFactory.onPlayerInteract(player, Action.RIGHT_CLICK_AIR, 0, 0, 0, -1, player.worldObj).isCanceled();
                        if (result && stack != null && Minecraft.getMinecraft().playerController.sendUseItem(player, player.worldObj, stack)) {
                           Minecraft.getMinecraft().entityRenderer.itemRenderer.resetEquippedProgress2();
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
                  player.motionX *= f;
                  player.motionZ *= f;
               }
            }

            if (player.getFoodStats().needFood()) {
               player.getFoodStats().addStats(20, 5.0F);
            }

            FTPlayerData.getData(player).onUpdate();
            FTMap map;
            if (FTHelper.isGameInProgress(player.worldObj)
               && (map = FTHelper.getMap(player.worldObj)) != null
               && map.isWaterDeadly()
               && player.isInWater()) {
               player.setHealth(0.0F);
            }
         }
      }
   }

   @SubscribeEvent
   public void onWorldTick(WorldTickEvent event) {
      if (event.phase != Phase.START) {
         Level world = event.world;
         FTMapData data = FTMapData.get(world);
         if (world.provider.dimensionId == 0) {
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
               } else if (p.ticksExisted > 1) {
                  if (!world.isRemote) {
                     if (session != null) {
                        session.respawn(p, FiskTagMatch.MatchState.UNKNOWN);
                     } else {
                        FTHelper.setPlayerInLobby(p);
                     }
                  }

                  iter.remove();
               }
            }

            if (world.getWorldInfo().isRaining()) {
               world.getWorldInfo().setRaining(false);
            }

            FTMapData.get(world).update();
         }
      }
   }

   @SubscribeEvent
   public void onBlockBreak(BreakEvent event) {
      if (FTHelper.isFiskTagActive(event.world)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onBlockPlace(PlaceEvent event) {
      if (FTHelper.isFiskTagActive(event.world)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onPlayerInteract(PlayerInteractEvent event) {
      if ((event.action == Action.RIGHT_CLICK_BLOCK || event.action == Action.LEFT_CLICK_BLOCK) && FTHelper.isFiskTagActive(event.world)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onItemTossed(ItemTossEvent event) {
      if (FTHelper.isGameInProgress(event.entity.worldObj)) {
         ItemStack stack = event.entityItem.getEntityItem();
         if (stack.getItem() instanceof ItemArmor) {
            event.player.setCurrentItemOrArmor(4 - ((ItemArmor)stack.getItem()).armorType, stack);
         } else if (event.player instanceof Player) {
            event.player.inventory.setInventorySlotContents(0, stack);
         } else {
            event.player.setCurrentItemOrArmor(0, stack);
         }

         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onLivingHurt(LivingHurtEvent event) {
      if (FTHelper.isFiskTagActive(event.entity.worldObj)) {
         if (event.entity instanceof Player) {
            Player player = (Player)event.entity;
            if (player.isEntityInvulnerable() || event.source.canHarmInCreative() || FTHelper.hasDamageCooldown(player)) {
               return;
            }

            Entity attacker = event.source.getEntity();
            FTPlayerData.FTDamageType damageType = FTPlayerData.FTDamageType.GENERIC;
            int amount = 1;
            if (FiskServerUtils.isMeleeDamage(event.source)) {
               damageType = FTPlayerData.FTDamageType.MELEE;
               amount = (int)event.ammount;
            }

            if (!player.capabilities.disableDamage) {
               FTPlayerData.getData(player).damage(attacker, damageType, null, amount);
            }

            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public void onLivingAttack(LivingAttackEvent event) {
      if (event.ammount > 0.0F && !event.source.canHarmInCreative() && FTHelper.isFiskTagActive(event.entity.worldObj)) {
         event.entity.extinguish();
         if (event.entity instanceof Player && !FTPlayerData.PlayerState.get((Player)event.entity).isPlaying()) {
            event.setCanceled(true);
            return;
         }

         if (FTHelper.isGameInProgress(event.entity.worldObj)) {
            if (event.source.getEntity() instanceof Player) {
               Player player = (Player)event.source.getEntity();
               if (FTHelper.hasDamageCooldown(event.entity) && event.entity instanceof Player) {
                  event.setCanceled(true);
               } else if (FiskServerUtils.isMeleeDamage(event.source)
                  && Vars.BLADE_TIMER.get(player) < 1.0F
                  && !FiskTagWeapon.get(player.getHeldItem()).map(FiskTagWeapon::getMelee).isPresent()) {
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
      if (event.entity instanceof Player) {
         FiskTagSession session = FTMapData.get(event.entity.worldObj).getActiveSession();
         FiskTagMatch match;
         if (session == null || (match = session.getMatch()) == null) {
            return;
         }

         match.getGamemode()
            .onPlayerDeath(session, match, (Player)event.entity, FiskServerUtils.getAttacker(event.source), FTPlayerData.FTDamageType.GENERIC, null);
         ((Player)event.entity).closeScreen();
      }
   }

   @SubscribeEvent
   public void onGrenadeExplode(GrenadeExplodeEvent event) {
      if (FTHelper.isGameInProgress(event.world)) {
         FTPlayerData.FTDamageType damageType = FTPlayerData.FTDamageType.GRENADE;
         int damage = 0;
         if (event.info.weapon != null) {
            damageType = FTPlayerData.FTDamageType.EXPLOSIVE_WEAPON;
            damage = event.info.weapon.damage;
         } else if (event.profile != null) {
            damage = (int)event.profile.damage();
         }

         FiskTagExplosion.execute(
            event.world, event.exploder, damageType, event.info.weapon, event.x, event.y, event.z, event.radius, event.profile, event.affectsUser, damage
         );
         event.setCanceled(true);
      }
   }
}
