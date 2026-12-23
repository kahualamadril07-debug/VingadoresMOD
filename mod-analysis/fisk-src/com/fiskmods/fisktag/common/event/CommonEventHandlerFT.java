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
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import net.minecraftforge.event.world.BlockEvent.PlaceEvent;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Unload;

public enum CommonEventHandlerFT {
   INSTANCE;

   public static final Queue<ThrottledSchematicExecutor.Worker> SCHEMATIC_WORKERS = new ArrayDeque<>();
   private final List<WeakReference<EntityPlayer>> respawns = new ArrayList<>();

   CommonEventHandlerFT() {
   }

   @SubscribeEvent
   public void onWorldLoad(Load event) {
      if (!event.world.field_72995_K && FTHelper.isFiskTagActive(event.world)) {
         updateScoreboard(event.world);
      }
   }

   @SubscribeEvent
   public void onWorldUnload(Unload event) {
      FTMapData.get(event.world).onUnload();
   }

   @SubscribeEvent
   public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      if (!event.player.field_70170_p.field_72995_K) {
         FiskTagSession session = FTMapData.get(event.player.field_70170_p).getActiveSession();
         FiskTagMatch match;
         if (session != null && (match = session.getMatch()) != null) {
            match.getGamemode().onPlayerLoggedIn(session, match, event.player);
         }
      }
   }

   @SubscribeEvent
   public void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
      if (!event.player.field_70170_p.field_72995_K) {
         FiskTagSession session = FTMapData.get(event.player.field_70170_p).getActiveSession();
         FiskTagMatch match;
         if (session != null && (match = session.getMatch()) != null) {
            match.getGamemode().onPlayerLoggedOut(session, match, event.player);
         }
      }

      FTPlayerData.getData(event.player).scrub();
   }

   @SubscribeEvent
   public void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
      if (!event.player.field_70170_p.field_72995_K) {
         FiskTagSession session = FTMapData.get(event.player.field_70170_p).getSession();
         FiskTagMatch match;
         if (session != null && (match = session.getMatch()) != null) {
            if (event.fromDim == 0) {
               match.getGamemode().onPlayerLoggedOut(session, match, event.player);
               FTNetworkManager.wrapper.sendTo(new MessageFTSession.StopGame(), (EntityPlayerMP)event.player);
            }

            if (event.toDim == 0) {
               match.getGamemode().onPlayerLoggedIn(session, match, event.player);
            }
         }
      }
   }

   public static void updateScoreboard(World world) {
      for (ScoreTeam team : ScoreTeam.values()) {
         team.create(world);
      }

      for (FTScoreObjective objective : FTScoreObjective.values()) {
         objective.create(world);
      }
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent event) {
      if (event.entity instanceof EntityPlayer && FTHelper.isFiskTagActive(event.world)) {
         EntityPlayer player = (EntityPlayer)event.entity;
         if (!player.field_70170_p.field_72995_K) {
            this.respawns.add(new WeakReference<>(player));
         }
      }
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent event) {
      if (event.phase != Phase.END) {
         EntityPlayer player = event.player;
         ItemStack stack = player.func_70694_bm();
         if (player.field_70170_p.field_72995_K && stack != null && stack.func_77973_b() instanceof ItemFTWeapon) {
            FiskTagWeapon.get(stack).ifPresent(t -> t.onUpdate(player, stack, true));
         }

         if (FTHelper.isFiskTagActive(player.field_70170_p)) {
            if (FTHelper.hasNewWeaponControls(player, stack)) {
               Optional<FiskTagWeapon> weapon = FiskTagWeapon.get(stack);
               byte b = Vars.AIM_SPRINT_COOLDOWN.get(player);
               if (b > 0) {
                  Vars.AIM_SPRINT_COOLDOWN.set(player, (byte)(b - 1));
               } else if (b < 0) {
                  if (b + 1 == 0) {
                     Vars.AIM_SPRINT_COOLDOWN.set(player, (byte)1);
                     if (!player.func_71039_bw() && player.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(player)) {
                        boolean result = !ForgeEventFactory.onPlayerInteract(player, Action.RIGHT_CLICK_AIR, 0, 0, 0, -1, player.field_70170_p).isCanceled();
                        if (result && stack != null && Minecraft.func_71410_x().field_71442_b.func_78769_a(player, player.field_70170_p, stack)) {
                           Minecraft.func_71410_x().field_71460_t.field_78516_c.func_78445_c();
                        }
                     }
                  } else {
                     Vars.AIM_SPRINT_COOLDOWN.set(player, (byte)(b + 1));
                  }
               }

               if (FTHelper.shouldDisableSprinting(player)) {
                  player.func_70031_b(false);
               }

               if (Vars.SCOPING.get(player)) {
                  float f = 0.6F;
                  player.field_70159_w *= f;
                  player.field_70179_y *= f;
               }
            }

            if (player.func_71024_bL().func_75121_c()) {
               player.func_71024_bL().func_75122_a(20, 5.0F);
            }

            FTPlayerData.getData(player).onUpdate();
            FTMap map;
            if (FTHelper.isGameInProgress(player.field_70170_p)
               && (map = FTHelper.getMap(player.field_70170_p)) != null
               && map.isWaterDeadly()
               && player.func_70090_H()) {
               player.func_70606_j(0.0F);
            }
         }
      }
   }

   @SubscribeEvent
   public void onWorldTick(WorldTickEvent event) {
      if (event.phase != Phase.START) {
         World world = event.world;
         FTMapData data = FTMapData.get(world);
         if (world.field_73011_w.field_76574_g == 0) {
            ThrottledSchematicExecutor.Worker worker = SCHEMATIC_WORKERS.peek();
            if (worker != null && worker.run()) {
               SCHEMATIC_WORKERS.poll();
            }
         }

         if (data.isActive()) {
            FiskTagSession session = data.getActiveSession();
            Iterator<WeakReference<EntityPlayer>> iter = this.respawns.iterator();

            while (iter.hasNext()) {
               EntityPlayer p = iter.next().get();
               if (p == null) {
                  iter.remove();
               } else if (p.field_70173_aa > 1) {
                  if (!world.field_72995_K) {
                     if (session != null) {
                        session.respawn(p, FiskTagMatch.MatchState.UNKNOWN);
                     } else {
                        FTHelper.setPlayerInLobby(p);
                     }
                  }

                  iter.remove();
               }
            }

            if (world.func_72912_H().func_76059_o()) {
               world.func_72912_H().func_76084_b(false);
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
      if (FTHelper.isGameInProgress(event.entity.field_70170_p)) {
         ItemStack stack = event.entityItem.func_92059_d();
         if (stack.func_77973_b() instanceof ItemArmor) {
            event.player.func_70062_b(4 - ((ItemArmor)stack.func_77973_b()).field_77881_a, stack);
         } else if (event.player instanceof EntityPlayer) {
            event.player.field_71071_by.func_70299_a(0, stack);
         } else {
            event.player.func_70062_b(0, stack);
         }

         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onLivingHurt(LivingHurtEvent event) {
      if (FTHelper.isFiskTagActive(event.entity.field_70170_p)) {
         if (event.entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)event.entity;
            if (player.func_85032_ar() || event.source.func_76357_e() || FTHelper.hasDamageCooldown(player)) {
               return;
            }

            Entity attacker = event.source.func_76346_g();
            FTPlayerData.FTDamageType damageType = FTPlayerData.FTDamageType.GENERIC;
            int amount = 1;
            if (FiskServerUtils.isMeleeDamage(event.source)) {
               damageType = FTPlayerData.FTDamageType.MELEE;
               amount = (int)event.ammount;
            }

            if (!player.field_71075_bZ.field_75102_a) {
               FTPlayerData.getData(player).damage(attacker, damageType, null, amount);
            }

            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public void onLivingAttack(LivingAttackEvent event) {
      if (event.ammount > 0.0F && !event.source.func_76357_e() && FTHelper.isFiskTagActive(event.entity.field_70170_p)) {
         event.entity.func_70066_B();
         if (event.entity instanceof EntityPlayer && !FTPlayerData.PlayerState.get((EntityPlayer)event.entity).isPlaying()) {
            event.setCanceled(true);
            return;
         }

         if (FTHelper.isGameInProgress(event.entity.field_70170_p)) {
            if (event.source.func_76346_g() instanceof EntityPlayer) {
               EntityPlayer player = (EntityPlayer)event.source.func_76346_g();
               if (FTHelper.hasDamageCooldown(event.entity) && event.entity instanceof EntityPlayer) {
                  event.setCanceled(true);
               } else if (FiskServerUtils.isMeleeDamage(event.source)
                  && Vars.BLADE_TIMER.get(player) < 1.0F
                  && !FiskTagWeapon.get(player.func_70694_bm()).map(FiskTagWeapon::getMelee).isPresent()) {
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
      if (event.entity instanceof EntityPlayer) {
         FiskTagSession session = FTMapData.get(event.entity.field_70170_p).getActiveSession();
         FiskTagMatch match;
         if (session == null || (match = session.getMatch()) == null) {
            return;
         }

         match.getGamemode()
            .onPlayerDeath(session, match, (EntityPlayer)event.entity, FiskServerUtils.getAttacker(event.source), FTPlayerData.FTDamageType.GENERIC, null);
         ((EntityPlayer)event.entity).func_71053_j();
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
