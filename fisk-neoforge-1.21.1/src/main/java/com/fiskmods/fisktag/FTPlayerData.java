package com.fiskmods.fisktag;

import com.fiskmods.fisktag.common.configuration.FTClass;
import com.fiskmods.fisktag.common.configuration.FTClassData;
import com.fiskmods.fisktag.common.game.experience.ScoreboardExperience;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.ScoreEvent;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageBounty;
import com.fiskmods.fisktag.common.network.MessageDeathMessage;
import com.fiskmods.fisktag.common.network.MessageFTScoreboard;
import com.fiskmods.fisktag.common.network.MessageSelectWeapon;
import com.fiskmods.fisktag.common.network.MessageSyncExperience;
import com.fiskmods.fisktag.common.network.MessageSyncHealth;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.game.experience.Experience;
import com.fiskmods.fisktag.common.game.experience.ExperienceImpl;
import com.fiskmods.fisktag.common.hero.modifier.FTModifiers;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.attribute.AttributeWrapper;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.shield.Shield;
import com.fiskmods.heroes.common.shield.ShieldHelper;
import com.fiskmods.heroes.common.shield.ShieldInfo;
import com.fiskmods.heroes.util.SHHelper;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraft.world.level.Level;

/** Port fiel de FTPlayerData (fisktag 1.7.10): dados fisktag do jogador (arma/classe/escudo/vida FT).
 *  NOTA (1.21.1): dados por jogador em mapa estatico (molde SHPlayerData) em vez do
 *  IExtendedEntityProperties 1.7; o tipo da arma e o FiskTagWeapon real do lote F9a.
 *  F9h: updateMatch/createWeapon/getSuitClass/getSuit, bloco de morte em damage(),
 *  reset de scoreboard/stat em updateHealthAndArmor, envios de rede (SyncHealth/Bounty/View/
 *  SelectWeapon) e ScoreboardExperience/lastTeam religados fiéis com o engine de partida.
 *  NOTA (1.21.1): o func_70084_c(atacante, vitima) do bloco de morte e a penalidade de
 *  criteria/stat de friendly-fire do 1.7 ficam adiados (sem equivalente confirmado nas fontes). */
public class FTPlayerData implements FiskTagHealthProvider {
   public static final String IDENTIFIER = "FiskTagPlayer";
   public final RegistryReference<com.fiskmods.fisktag.common.weapon.FiskTagWeapon> weapon =
      RegistryReference.of(com.fiskmods.fisktag.common.weapon.FiskTagWeaponRegistry::get);
   public final FTClassData classData = new FTClassData();
   private FTPlayerData.PlayerState state = FTPlayerData.PlayerState.INACTIVE;
   private FTPlayerData.PlayerState nextState;
   public ScoreTeam lastTeam;
   public int ammoUsed;
   public int shieldCooldown;
   public int maxShieldCooldown;
   public int spawnProtection = 80;
   public long randomSeed;
   public String bountyTarget;
   private boolean viewingScoreboard;
   private int viewScoreboardTimer;
   private Experience experience;
   private int health = -1;
   private int prevHealth;
   private int maxHealth;
   private int armor = -1;
   private int prevArmor;
   private int maxArmor;
   private Player player;

   // NOTA (1.21.1): armazenamento por jogador (molde SHPlayerData.CAPABILITY)
   private static final Map<Player, FTPlayerData> CAPABILITY = new HashMap<>();

   public FTPlayerData() {
   }

   public static FTPlayerData getData(Player player) {
      return CAPABILITY.computeIfAbsent(player, p -> {
         FTPlayerData data = new FTPlayerData();
         data.init(p, p.level());
         return data;
      });
   }

   public void onUpdate() {
      if (this.shieldCooldown > 0) {
         this.shieldCooldown--;
      }

      if (this.spawnProtection > 0) {
         this.spawnProtection--;
      }

      if (!this.player.level().isClientSide()) {
         FTClass clazz = this.getSuitClass();
         if (this.weapon.get() != null && !clazz.isWeaponAllowed(this.weapon.get())) {
            String key = clazz.getFirstAllowedWeapon(this.player.level()).map(FiskTagWeapon::getName).orElse(null);
            this.weapon.set(key);
            FTNetworkManager.wrapper.sendTo(new MessageSelectWeapon(key), (ServerPlayer)this.player);
         }

         this.updateHealthAndArmor();
         FTMapData data = FTMapData.get(this.player.level());
         FiskTagSession session;
         if ((session = data.getActiveSession()) == null) {
            this.setState(FTPlayerData.PlayerState.INACTIVE);
         } else {
            this.updateMatch(data, session);
            if (!this.viewingScoreboard) {
               this.viewScoreboardTimer = 0;
            } else if (session.getScoreboard() != null && --this.viewScoreboardTimer < 0) {
               FTNetworkManager.wrapper.sendTo(new MessageFTScoreboard.Sync(session.getScoreboard()), (ServerPlayer)this.player);
               this.viewScoreboardTimer = 20;
            }

            ((ScoreboardExperience)this.experience).update();
            if (this.experience.isDirty()) {
               FTNetworkManager.wrapper.sendToDimension(new MessageSyncExperience(this.player, this.experience), this.player.level().dimension());
               this.experience.markDirty(false);
            }
         }
      }
   }

   private void updateHealthAndArmor() {
      if (this.player.isAlive()) {
         Hero hero = HeroTracker.get(this.player);
         AttributeWrapper healthWrapper = SHAttributes.getAttribute(this.player, hero, ArmorAttribute.FISKTAG_HEALTH);
         AttributeWrapper armorWrapper = SHAttributes.getAttribute(this.player, hero, ArmorAttribute.FISKTAG_ARMOR);
         int prevMaxHealth = this.maxHealth;
         int prevMaxArmor = this.maxArmor;
         if (healthWrapper != null) {
            this.maxHealth = Math.max(Mth.floor(healthWrapper.getValue(0.0F)), 1);
         } else {
            this.maxHealth = 3;
         }

         if (armorWrapper != null) {
            this.maxArmor = Mth.floor(armorWrapper.getValue(0.0F));
         } else {
            this.maxArmor = 0;
         }

         if (this.health == -1 || this.health > this.maxHealth || prevMaxHealth < this.maxHealth && this.health >= prevMaxHealth) {
            this.health = this.maxHealth;
         }

         if (this.armor == -1 || this.armor > this.maxArmor || prevMaxArmor < this.maxArmor && this.armor >= prevMaxArmor) {
            this.armor = this.maxArmor;
         }

         if (this.health > 0) {
            if (this.maxHealth != prevMaxHealth || this.health != this.prevHealth || this.maxArmor != prevMaxArmor || this.armor != this.prevArmor) {
               FTNetworkManager.wrapper.sendTo(new MessageSyncHealth(this.maxHealth, this.health, this.maxArmor, this.armor), (ServerPlayer)this.player);
            }
         } else {
            this.health = this.maxHealth = 0;
            this.player.setHealth(0.0F);

            // fiel: zera os scores do jogador nos objetivos dummy (sessao) e incrementa o stat de morte
            // NOTA (1.21.1): StatList.field_75960_y mapeado como Stats.DEATHS (presumido)
            for (Objective objective : this.player.level().getScoreboard().getObjectives()) {
               if (objective.getCriteria() == ObjectiveCriteria.DUMMY) {
                  this.player.level().getScoreboard().getOrCreatePlayerScore(ScoreHolder.forNameOnly(this.player.getName().getString()), objective).set(0);
               }
            }

            this.player.awardStat(Stats.DEATHS, 1);
         }

         this.prevHealth = this.health;
         this.prevArmor = this.armor;
      } else {
         this.health = -1;
         this.armor = -1;
      }
   }

   private void updateMatch(FTMapData data, FiskTagSession session) {
      FiskTagMatch match = session.getMatch();
      if (match == null) {
         this.setState(FTPlayerData.PlayerState.INACTIVE);
      } else if (this.state == FTPlayerData.PlayerState.SPECTATING) {
         // fiel: bounds do mapa deslocados ao mapCoords com o topo estendido a 256
         net.minecraft.world.phys.AABB bounds = match.getMap().getBounds().move(data.mapCoords.getX(), data.mapCoords.getY(), data.mapCoords.getZ());
         net.minecraft.world.phys.AABB aabb = new net.minecraft.world.phys.AABB(bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, 256.0, bounds.maxZ);
         if (!aabb.intersects(this.player.getBoundingBox())) {
            session.respawn(this.player, FiskTagMatch.MatchState.UNKNOWN);
         }
      } else if (this.state == FTPlayerData.PlayerState.PLAYING) {
         if (match.getGamemode().isTeamBased() && ScoreTeam.get(this.player) == null) {
            session.respawn(this.player, FiskTagMatch.MatchState.UNKNOWN);
         } else {
            match.getGamemode().onUpdatePlayer((ServerFiskTagMatch)match, this.player, this);
         }
      }

      if (this.nextState != null) {
         this.setState(this.nextState);
         this.nextState = null;
      }
   }

   public void saveNBTData(CompoundTag nbt) {
      CompoundTag compound = new CompoundTag();
      if (!this.weapon.isEmpty()) {
         compound.putString("Weapon", this.weapon.getKey());
      }

      this.classData.writeToNBT(compound);
      nbt.put("FiskTagPlayer", compound);
   }

   public void loadNBTData(CompoundTag nbt) {
      if (nbt.contains("FiskTagPlayer", Tag.TAG_COMPOUND)) {
         CompoundTag compound = nbt.getCompound("FiskTagPlayer");
         if (compound.contains("Weapon", Tag.TAG_STRING)) {
            this.weapon.set(compound.getString("Weapon"));
         }

         this.classData.readFromNBT(compound);
      }
   }

   public void init(Entity entity, Level world) {
      if (entity instanceof Player) {
         this.player = (Player) entity;
      }

      this.experience = world.isClientSide() ? new ExperienceImpl() : new ScoreboardExperience(entity);
   }

   public void scrub() {
      this.weapon.markTransient();
   }

   public void copy(FTPlayerData other) {
      this.weapon.copy(other.weapon);
      this.classData.copyFrom(other.classData);
      this.lastTeam = other.lastTeam;
      this.randomSeed = other.randomSeed;
      this.nextState = other.state;
      this.shieldCooldown = other.shieldCooldown;
      this.maxShieldCooldown = other.maxShieldCooldown;
      this.bountyTarget = other.bountyTarget;
      this.experience.copyFrom(other.experience);
      this.experience.markDirty(false);
      other.scrub();
   }

   @Override
   public int getHealth() {
      return this.health;
   }

   @Override
   public int getMaxHealth() {
      return this.maxHealth;
   }

   @Override
   public int getArmor() {
      return this.armor;
   }

   @Override
   public int getMaxArmor() {
      return this.maxArmor;
   }

   public void updateHealth(int maxHealth, int health, int maxArmor, int armor) {
      if (this.player.level().isClientSide()) {
         this.maxHealth = maxHealth;
         this.health = health;
         this.maxArmor = maxArmor;
         this.armor = armor;
      }
   }

   public void damage(Entity attacker, FTPlayerData.FTDamageType damageType, com.fiskmods.fisktag.common.weapon.FiskTagWeapon weapon, int damage) {
      if (!this.player.level().isClientSide()) {
         if (this.player.getAbilities().instabuild) {
            return;
         }

         if (damage > 0) {
            if (this.armor > 0) {
               int i = Math.min(this.armor, damage);
               this.armor -= i;
               if ((damage -= i) <= 0) {
                  return;
               }
            } else if (this.armor < 0) {
               damage -= this.armor;
            }
         }

         boolean flag = this.health > 0;
         this.health = Mth.clamp(Math.min(this.health, this.maxHealth) - damage, 0, this.maxHealth);
         if (!flag || this.health > 0) {
            return;
         }

         FiskTagSession session = FTMapData.get(this.player.level()).getActiveSession();
         FiskTagMatch match;
         if (session == null || (match = session.getMatch()) == null) {
            return;
         }

         Gamemode gamemode = match.getGamemode();
         this.player.closeContainer();
         if (attacker instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)attacker;
            if (living != this.player && !living.isOnSameTeam(this.player)) {
               // NOTA (1.21.1): living.func_70084_c(this.player, this.player.func_71037_bA()) do 1.7 sem
               // equivalente confirmado nas fontes do repo — o bonus ao matador fica adiado
               if (!match.controlPoints.isEmpty()) {
                  match.controlPoints.stream().filter(t -> t.contains(this.player)).findFirst().ifPresent(t -> {
                     ScoreEvent scoreEvent = ScoreTeam.get(living) == t.getState().getCaptureTeam() ? ScoreEvent.DEFENSIVE : ScoreEvent.OFFENSIVE;
                     scoreEvent.add(living, 20);
                  });
               }

               if (damageType == FTPlayerData.FTDamageType.MELEE) {
                  ScoreEvent.ScoreReason.MELEE.get(gamemode).add(living, 20);
               }

               gamemode.getKillScoreReason(session, match, this.player, living, damageType, weapon).get(gamemode).add(living, 30);
               if (damageType.isWeapon() && living instanceof Player) {
                  FTPlayerData data = getData((Player)living);
                  if (data.health > 0) {
                     data.heal();
                  }
               }
            } else {
               // NOTA (1.21.1): penalidade de objectives/stat de friendly-fire do 1.7 (criteria
               // field_96640_e/field_96639_d e StatList.field_75932_A) sem equivalente confirmado
               ScoreEvent.ScoreReason.FRIENDLY_FIRE.get(gamemode).add(living, 30);
            }

            gamemode.onPlayerDeath(session, match, this.player, living, damageType, weapon);
            FTNetworkManager.wrapper.sendToDimension(new MessageDeathMessage(living, this.player, damageType, weapon), this.player.level().dimension());
         } else {
            gamemode.onPlayerDeath(session, match, this.player, null, damageType, weapon);
         }
      }
   }

   public void damageWithAnimation(Entity attacker, FTPlayerData.FTDamageType damageType, com.fiskmods.fisktag.common.weapon.FiskTagWeapon weapon, int damage) {
      if (!this.player.getAbilities().instabuild) {
         if (damageType.isExplosive() && attacker == this.player
            || attacker != this.player && (!(attacker instanceof LivingEntity) || !((LivingEntity) attacker).isAlliedTo(this.player))) {
            ShieldInfo shieldInfo = ShieldHelper.getShieldInfo(this.player);
            if (ShieldHelper.canShieldBlock(this.player, ShieldHelper.DamageSourceInfo.from(attacker), shieldInfo)) {
               Shield shield = shieldInfo.getShield();
               ItemStack heldItem = this.player.getMainHandItem();
               boolean wasDestroyed = shield.hit(this.player, damage);
               if (attacker != null && damageType.isExplosive()) {
                  float knockback = shieldInfo.getKnockback();
                  if (wasDestroyed) {
                     knockback = Math.max(knockback * 1.5F, 0.3F);
                  }

                  if (knockback != 0.0F) {
                     SHHelper.knockback(this.player, attacker, Math.min(damage, 3) * knockback);
                  }
               }

               if (!wasDestroyed) {
                  this.player.hurtTime = 7;
                  if (!damageType.isExplosive()) {
                     shieldInfo.onShieldHit(this.player, heldItem, damage, false);
                  }

                  return;
               }

               shieldInfo.onShieldHit(this.player, heldItem, damage, true);
            }

            this.damage(attacker, damageType, weapon, damage);
            if (damage > 0) {
               this.player.hurtTime = this.player.hurtDuration;
               this.player.level().broadcastEntityEvent(this.player, (byte) 2);
               Vars.TIME_SINCE_DAMAGED.set(this.player, (short) 0).sync();
               if (Vars.LIGHTSOUT.get(this.player)) {
                  Vars.LIGHTSOUT_TIMER.set(this.player, 0.0F).sync();
               }
            }
         }
      }
   }

   public void heal(int amount) {
      this.damage(null, FTPlayerData.FTDamageType.GENERIC, null, -amount);
   }

   public void heal() {
      this.heal(this.maxHealth);
   }

   public FTPlayerData.PlayerState getState() {
      return this.state;
   }

   public void setState(FTPlayerData.PlayerState state) {
      if (this.state != state) {
         if (!this.player.level().isClientSide()) {
            FTNetworkManager.wrapper.sendToDimension(new com.fiskmods.fisktag.common.network.MessageSyncPlayerState(this.player, state), this.player.level().dimension());
         }

         this.state = state;
      }
   }

   @Nullable
   public Entity getBountyEntity() {
      // NOTA (1.21.1): busca pelo nome via lista de jogadores do servidor (cliente: sem equivalente direto)
      return this.bountyTarget != null && this.player.level().getServer() != null
         ? this.player.level().getServer().getPlayerList().getPlayerByName(this.bountyTarget)
         : null;
   }

   public boolean isBountyTarget(Entity entity) {
      return Objects.equals(entity.getName().getString(), this.bountyTarget);
   }

   public boolean hasBountyTarget() {
      return this.bountyTarget != null;
   }

   public void setBountyTarget(String bountyTarget) {
      if (this.bountyTarget != bountyTarget) {
         if (!this.player.level().isClientSide()) {
            FTNetworkManager.wrapper.sendTo(new MessageBounty(this.player, bountyTarget), (ServerPlayer)this.player);
         }
         this.bountyTarget = bountyTarget;
      }
   }

   public boolean isViewingScoreboard() {
      return this.viewingScoreboard;
   }

   public void setViewingScoreboard(boolean viewing) {
      if (this.viewingScoreboard != viewing) {
         if (this.player.level().isClientSide()) {
            FTNetworkManager.wrapper.sendToServer(new MessageFTScoreboard.View(viewing));
         }
         this.viewingScoreboard = viewing;
      }
   }

   public boolean triggerShieldCooldown(ModifierEntry e) {
      if (this.shieldCooldown <= 0) {
         this.shieldCooldown = this.maxShieldCooldown = e.get(PowerProperty.COOLDOWN_TIME);
         return true;
      } else {
         return false;
      }
   }

   public boolean triggerShieldCooldown() {
      Hero hero = HeroTracker.get(this.player);
      ModifierEntry e;
      return hero != null && (e = hero.getEnabledModifier(this.player, FTModifiers.SHIELD)) != null ? this.triggerShieldCooldown(e) : false;
   }

   public static float getShieldCooldownProgress(Entity entity) {
      if (entity instanceof Player) {
         FTPlayerData data = getData((Player) entity);
         return data.maxShieldCooldown > 0 ? (float) data.shieldCooldown / data.maxShieldCooldown : 0.0F;
      } else {
         return 0.0F;
      }
   }

   public Experience getExperience() {
      return this.experience;
   }

   public enum FTDamageType {
      GRENADE,
      MELEE,
      GENERIC,
      WEAPON,
      EXPLOSIVE_WEAPON;

      FTDamageType() {
      }

      public boolean isExplosive() {
         return this == GRENADE || this == EXPLOSIVE_WEAPON;
      }

      public boolean isWeapon() {
         return this == WEAPON || this == EXPLOSIVE_WEAPON;
      }
   }

   public enum PlayerState {
      INACTIVE,
      SPECTATING,
      PLAYING;

      PlayerState() {
      }

      public static FTPlayerData.PlayerState get(Player player) {
         return FTPlayerData.getData(player).getState();
      }

      public static FTPlayerData.PlayerState get(Entity entity) {
         return entity instanceof Player ? get((Player) entity) : INACTIVE;
      }

      public boolean isPlaying() {
         return this == PLAYING;
      }
   }

   public ItemStack createWeapon() {
      return this.weapon
         .optional()
         .map(Optional::of)
         .orElseGet(() -> this.getSuitClass().getFirstAllowedWeapon(this.player.level()))
         .map(FiskTagWeapon::create)
         .orElse(null);
   }

   public FTClass getSuitClass() {
      return FTMapData.get(this.player.level()).config().map(t -> t.getClass(this.classData.index())).orElse(FTClass.UNKNOWN);
   }

   public HeroIteration getSuit(ScoreTeam team) {
      return this.getSuitClass().getSuit(team, this.classData.altIndex());
   }
}
