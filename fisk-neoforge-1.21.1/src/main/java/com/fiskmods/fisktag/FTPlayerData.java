package com.fiskmods.fisktag;

import com.fiskmods.fisktag.common.configuration.FTClassData;
import com.fiskmods.fisktag.common.game.experience.Experience;
import com.fiskmods.fisktag.common.game.experience.ExperienceImpl;
import com.fiskmods.fisktag.common.hero.modifier.FTModifiers;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.attribute.AttributeWrapper;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import com.fiskmods.heroes.common.hero.Hero;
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
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Port fiel de FTPlayerData (fisktag 1.7.10): dados fisktag do jogador (arma/classe/escudo/vida FT).
 *  NOTA (1.21.1): dados por jogador em mapa estatico (molde SHPlayerData) em vez do
 *  IExtendedEntityProperties 1.7; o tipo da arma e o placeholder de heroes.common.fisktag
 *  ate o lote do sistema de armas (original: fisktag.common.weapon.FiskTagWeapon).
 *  ADIADOS com NOTA (lote engine de partida — FiskTagSession/FTNetworkManager ausentes):
 *  updateMatch, createWeapon/getSuitClass/getSuit (FTClass/FiskTagConfig), bloco de morte
 *  da sessao em damage() (sem sessao o original retorna antes — semantica preservada),
 *  reset de scoreboard/stat em updateHealthAndArmor, envios de rede em
 *  setState/setBountyTarget/setViewingScoreboard (campos fiéis), ScoreboardExperience
 *  (servidor usa ExperienceImpl) e o campo lastTeam (ScoreTeam). */
public class FTPlayerData implements FiskTagHealthProvider {
   public static final String IDENTIFIER = "FiskTagPlayer";
   public final RegistryReference<com.fiskmods.heroes.common.fisktag.FiskTagWeapon> weapon =
      RegistryReference.of(com.fiskmods.heroes.common.fisktag.FiskTagWeaponRegistry::get);
   public final FTClassData classData = new FTClassData();
   private FTPlayerData.PlayerState state = FTPlayerData.PlayerState.INACTIVE;
   private FTPlayerData.PlayerState nextState;
   // NOTA (1.21.1): campo lastTeam (ScoreTeam) adiado com o engine de partida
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
         // NOTA (1.21.1): bloco de arma permitida (FTClass/FTConfig) e sessao/gameplay adiados com o engine de partida
         this.updateHealthAndArmor();
         this.setState(FTPlayerData.PlayerState.INACTIVE);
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
               // NOTA (1.21.1): envio de MessageSyncHealth (rede FT) adiado com o engine de partida
            }
         } else {
            this.health = this.maxHealth = 0;
            this.player.setHealth(0.0F);
            // NOTA (1.21.1): reset dos scores e stat de morte (scoreboard da sessao) adiado com o engine de partida
         }

         this.prevHealth = this.health;
         this.prevArmor = this.armor;
      } else {
         this.health = -1;
         this.armor = -1;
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

      // NOTA (1.21.1): servidor usava ScoreboardExperience (scoreboard da sessao) — adiado com o engine de partida
      this.experience = new ExperienceImpl();
   }

   public void scrub() {
      this.weapon.markTransient();
   }

   public void copy(FTPlayerData other) {
      this.weapon.copy(other.weapon);
      this.classData.copyFrom(other.classData);
      // NOTA (1.21.1): lastTeam (ScoreTeam) adiado com o engine de partida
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

   public void damage(Entity attacker, FTPlayerData.FTDamageType damageType, com.fiskmods.heroes.common.fisktag.FiskTagWeapon weapon, int damage) {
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

         // NOTA (1.21.1): morte na sessao (gamemode/score/reward) adiado com o engine de partida;
         // sem sessao o original tambem retorna neste ponto
      }
   }

   public void damageWithAnimation(Entity attacker, FTPlayerData.FTDamageType damageType, com.fiskmods.heroes.common.fisktag.FiskTagWeapon weapon, int damage) {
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
         // NOTA (1.21.1): envio de MessageSyncPlayerState (rede FT) adiado com o engine de partida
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
         // NOTA (1.21.1): envio de MessageBounty (rede FT) adiado com o engine de partida
         this.bountyTarget = bountyTarget;
      }
   }

   public boolean isViewingScoreboard() {
      return this.viewingScoreboard;
   }

   public void setViewingScoreboard(boolean viewing) {
      if (this.viewingScoreboard != viewing) {
         // NOTA (1.21.1): envio de MessageFTScoreboard.View (rede FT) adiado com o engine de partida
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

   // NOTA (1.21.1): createWeapon/getSuitClass/getSuit (FTClass/FiskTagConfig) e updateMatch adiados com o lote de configuracao/sessao
}
