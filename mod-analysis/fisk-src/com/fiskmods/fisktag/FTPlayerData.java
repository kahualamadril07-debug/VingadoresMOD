package com.fiskmods.fisktag;

import com.fiskmods.fisktag.common.configuration.FTClass;
import com.fiskmods.fisktag.common.configuration.FTClassData;
import com.fiskmods.fisktag.common.game.experience.Experience;
import com.fiskmods.fisktag.common.game.experience.ExperienceImpl;
import com.fiskmods.fisktag.common.game.experience.ScoreboardExperience;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.ScoreEvent;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.hero.modifier.FTModifiers;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageBounty;
import com.fiskmods.fisktag.common.network.MessageDeathMessage;
import com.fiskmods.fisktag.common.network.MessageFTScoreboard;
import com.fiskmods.fisktag.common.network.MessageSelectWeapon;
import com.fiskmods.fisktag.common.network.MessageSyncExperience;
import com.fiskmods.fisktag.common.network.MessageSyncHealth;
import com.fiskmods.fisktag.common.network.MessageSyncPlayerState;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeaponRegistry;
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
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

public class FTPlayerData implements IExtendedEntityProperties, FiskTagHealthProvider {
   public static final String IDENTIFIER = "FiskTagPlayer";
   public final RegistryReference<FiskTagWeapon> weapon = RegistryReference.of(FiskTagWeaponRegistry::get);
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
   private EntityPlayer player;

   public FTPlayerData() {
   }

   public static FTPlayerData getData(EntityPlayer player) {
      return (FTPlayerData)player.getExtendedProperties("FiskTagPlayer");
   }

   public void onUpdate() {
      if (this.shieldCooldown > 0) {
         this.shieldCooldown--;
      }

      if (this.spawnProtection > 0) {
         this.spawnProtection--;
      }

      if (!this.player.field_70170_p.field_72995_K) {
         FTClass clazz = this.getSuitClass();
         if (this.weapon.get() != null && !clazz.isWeaponAllowed(this.weapon.get())) {
            String key = clazz.getFirstAllowedWeapon(this.player.field_70170_p).map(FiskTagWeapon::getName).orElse(null);
            this.weapon.set(key);
            FTNetworkManager.wrapper.sendTo(new MessageSelectWeapon(key), (EntityPlayerMP)this.player);
         }

         this.updateHealthAndArmor();
         FTMapData data = FTMapData.get(this.player.field_70170_p);
         FiskTagSession session;
         if ((session = data.getActiveSession()) == null) {
            this.setState(FTPlayerData.PlayerState.INACTIVE);
         } else {
            this.updateMatch(data, session);
            if (!this.viewingScoreboard) {
               this.viewScoreboardTimer = 0;
            } else if (session.getScoreboard() != null && --this.viewScoreboardTimer < 0) {
               FTNetworkManager.wrapper.sendTo(new MessageFTScoreboard.Sync(session.getScoreboard()), (EntityPlayerMP)this.player);
               this.viewScoreboardTimer = 20;
            }

            ((ScoreboardExperience)this.experience).update();
            if (this.experience.isDirty()) {
               FTNetworkManager.wrapper.sendToDimension(new MessageSyncExperience(this.player, this.experience), this.player.field_71093_bK);
               this.experience.markDirty(false);
            }
         }
      }
   }

   private void updateHealthAndArmor() {
      if (this.player.func_70089_S()) {
         Hero hero = HeroTracker.get(this.player);
         AttributeWrapper healthWrapper = SHAttributes.getAttribute(this.player, hero, ArmorAttribute.FISKTAG_HEALTH);
         AttributeWrapper armorWrapper = SHAttributes.getAttribute(this.player, hero, ArmorAttribute.FISKTAG_ARMOR);
         int prevMaxHealth = this.maxHealth;
         int prevMaxArmor = this.maxArmor;
         if (healthWrapper != null) {
            this.maxHealth = Math.max(MathHelper.func_76123_f(healthWrapper.getValue(0.0F)), 1);
         } else {
            this.maxHealth = 3;
         }

         if (armorWrapper != null) {
            this.maxArmor = MathHelper.func_76123_f(armorWrapper.getValue(0.0F));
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
               FTNetworkManager.wrapper.sendTo(new MessageSyncHealth(this.maxHealth, this.health, this.maxArmor, this.armor), (EntityPlayerMP)this.player);
            }
         } else {
            this.health = this.maxHealth = 0;
            this.player.func_70606_j(0.0F);

            for (ScoreObjective obj : this.player.field_70170_p.func_96441_U().func_96520_a(IScoreObjectiveCriteria.field_96642_c)) {
               Score score = this.player.func_96123_co().func_96529_a(this.player.func_70005_c_(), obj);
               score.func_96648_a();
            }

            this.player.func_71064_a(StatList.field_75960_y, 1);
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
         ChunkCoordinates coords = data.mapCoords;
         AxisAlignedBB aabb = match.getMap().getBounds().func_72317_d(coords.field_71574_a, coords.field_71572_b, coords.field_71573_c);
         aabb.field_72337_e = 256.0;
         if (!aabb.func_72326_a(this.player.field_70121_D)) {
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

   public void saveNBTData(NBTTagCompound nbt) {
      NBTTagCompound compound = new NBTTagCompound();
      if (!this.weapon.isEmpty()) {
         compound.func_74778_a("Weapon", this.weapon.getKey());
      }

      this.classData.writeToNBT(compound);
      nbt.func_74782_a("FiskTagPlayer", compound);
   }

   public void loadNBTData(NBTTagCompound nbt) {
      if (nbt.func_150297_b("FiskTagPlayer", 10)) {
         NBTTagCompound compound = nbt.func_74775_l("FiskTagPlayer");
         if (compound.func_150297_b("Weapon", 8)) {
            this.weapon.set(compound.func_74779_i("Weapon"));
         }

         this.classData.readFromNBT(compound);
      }
   }

   public void init(Entity entity, World world) {
      if (entity instanceof EntityPlayer) {
         this.player = (EntityPlayer)entity;
      }

      this.experience = world.field_72995_K ? new ExperienceImpl() : new ScoreboardExperience(entity);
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

   public ItemStack createWeapon() {
      return this.weapon
         .optional()
         .map(Optional::of)
         .orElseGet(() -> this.getSuitClass().getFirstAllowedWeapon(this.player.field_70170_p))
         .map(FiskTagWeapon::create)
         .orElse(null);
   }

   public FTClass getSuitClass() {
      return FTMapData.get(this.player.field_70170_p).config().map(t -> t.getClass(this.classData.index())).orElse(FTClass.UNKNOWN);
   }

   public HeroIteration getSuit(ScoreTeam team) {
      return this.getSuitClass().getSuit(team, this.classData.altIndex());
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
      if (this.player.field_70170_p.field_72995_K) {
         this.maxHealth = maxHealth;
         this.health = health;
         this.maxArmor = maxArmor;
         this.armor = armor;
      }
   }

   public void damage(Entity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon, int damage) {
      if (!this.player.field_70170_p.field_72995_K) {
         if (this.player.field_71075_bZ.field_75102_a) {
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
         this.health = MathHelper.func_76125_a(Math.min(this.health, this.maxHealth) - damage, 0, this.maxHealth);
         if (!flag || this.health > 0) {
            return;
         }

         FiskTagSession session = FTMapData.get(this.player.field_70170_p).getActiveSession();
         FiskTagMatch match;
         if (session == null || (match = session.getMatch()) == null) {
            return;
         }

         Gamemode gamemode = match.getGamemode();
         this.player.func_71053_j();
         if (attacker instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase)attacker;
            if (living != this.player && !living.func_142014_c(this.player)) {
               living.func_70084_c(this.player, this.player.func_71037_bA());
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
               if (damageType.isWeapon() && living instanceof EntityPlayer) {
                  FTPlayerData data = getData((EntityPlayer)living);
                  if (data.health > 0) {
                     data.heal();
                  }
               }
            } else {
               Collection c = living.field_70170_p.func_96441_U().func_96520_a(IScoreObjectiveCriteria.field_96640_e);
               c.addAll(living.field_70170_p.func_96441_U().func_96520_a(IScoreObjectiveCriteria.field_96639_d));
               if (living instanceof EntityPlayer) {
                  ((EntityPlayer)living).func_71064_a(StatList.field_75932_A, -1);
               }

               for (ScoreObjective objective : c) {
                  Score score = living.field_70170_p.func_96441_U().func_96529_a(living.func_70005_c_(), objective);
                  score.func_96646_b(1);
               }

               ScoreEvent.ScoreReason.FRIENDLY_FIRE.get(gamemode).add(living, 30);
            }

            gamemode.onPlayerDeath(session, match, this.player, living, damageType, weapon);
            FTNetworkManager.wrapper.sendToDimension(new MessageDeathMessage(living, this.player, damageType, weapon), this.player.field_71093_bK);
         } else {
            gamemode.onPlayerDeath(session, match, this.player, null, damageType, weapon);
         }
      }
   }

   public void damageWithAnimation(Entity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon, int damage) {
      if (!this.player.field_71075_bZ.field_75102_a) {
         if (damageType.isExplosive() && attacker == this.player
            || attacker != this.player && (!(attacker instanceof EntityLivingBase) || !((EntityLivingBase)attacker).func_142014_c(this.player))) {
            ShieldInfo shieldInfo = ShieldHelper.getShieldInfo(this.player);
            if (ShieldHelper.canShieldBlock(this.player, ShieldHelper.DamageSourceInfo.from(attacker), shieldInfo)) {
               Shield shield = shieldInfo.getShield();
               ItemStack heldItem = this.player.func_70694_bm();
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
                  this.player.field_70172_ad = 7;
                  if (!damageType.isExplosive()) {
                     shieldInfo.onShieldHit(this.player, heldItem, damage, false);
                  }

                  return;
               }

               shieldInfo.onShieldHit(this.player, heldItem, damage, true);
            }

            this.damage(attacker, damageType, weapon, damage);
            if (damage > 0) {
               this.player.field_70172_ad = this.player.field_70771_an;
               this.player.field_70170_p.func_72960_a(this.player, (byte)2);
               Vars.TIME_SINCE_DAMAGED.set(this.player, (short)0).sync();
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
         if (!this.player.field_70170_p.field_72995_K) {
            FTNetworkManager.wrapper.sendToDimension(new MessageSyncPlayerState(this.player, state), this.player.field_71093_bK);
         }

         this.state = state;
      }
   }

   @Nullable
   public Entity getBountyEntity() {
      return this.bountyTarget != null ? this.player.field_70170_p.func_72924_a(this.bountyTarget) : null;
   }

   public boolean isBountyTarget(Entity entity) {
      return Objects.equals(entity.func_70005_c_(), this.bountyTarget);
   }

   public boolean hasBountyTarget() {
      return this.bountyTarget != null;
   }

   public void setBountyTarget(String bountyTarget) {
      if (this.bountyTarget != bountyTarget) {
         if (!this.player.field_70170_p.field_72995_K) {
            FTNetworkManager.wrapper.sendTo(new MessageBounty(this.player, bountyTarget), (EntityPlayerMP)this.player);
         }

         this.bountyTarget = bountyTarget;
      }
   }

   public boolean isViewingScoreboard() {
      return this.viewingScoreboard;
   }

   public void setViewingScoreboard(boolean viewing) {
      if (this.viewingScoreboard != viewing) {
         if (this.player.field_70170_p.field_72995_K) {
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
      if (entity instanceof EntityPlayer) {
         FTPlayerData data = getData((EntityPlayer)entity);
         return data.maxShieldCooldown > 0 ? (float)data.shieldCooldown / data.maxShieldCooldown : 0.0F;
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

      public static FTPlayerData.PlayerState get(EntityPlayer player) {
         return FTPlayerData.getData(player).getState();
      }

      public static FTPlayerData.PlayerState get(Entity entity) {
         return entity instanceof EntityPlayer ? get((EntityPlayer)entity) : INACTIVE;
      }

      public boolean isPlaying() {
         return this == PLAYING;
      }
   }
}
