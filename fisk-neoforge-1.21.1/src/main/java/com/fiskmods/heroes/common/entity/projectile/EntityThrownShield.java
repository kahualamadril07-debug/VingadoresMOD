// Port fiel de EntityThrownShield (1.7.10): escudo arremessável que retorna ao dono.
// NOTA (1.21.1): EntityThrowable -> ThrowableItemProjectile; spawn data (thrower/shield/
// suit) via SynchedEntityData (throwerId/suitName) + shieldItem local (servidor; spawn
// completo = rede F7); Material.rock/griefing aproximado por hardness>=0 + solido;
// DoublePlant/TallGrass modernos; drop do escudo em remove().
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.weapon.ItemCapsShield;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntityThrownShield extends ThrowableItemProjectile {
   private static final EntityDataAccessor<Integer> THROWER_ID = SynchedEntityData.defineId(EntityThrownShield.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Byte> SHOULD_RETURN = SynchedEntityData.defineId(EntityThrownShield.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<String> SUIT_NAME = SynchedEntityData.defineId(EntityThrownShield.class, EntityDataSerializers.STRING);

   private LivingEntity thrower;
   private String throwerName;
   private ItemStack shieldItem;
   private boolean electroMagnetic;
   private boolean canDoGriefing;
   public float spinTime;
   public float prevSpinTime;
   private HeroIteration shooterSuit;

   public EntityThrownShield(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
   }

   public void initThrow(LivingEntity entity, HeroIteration iter, ItemStack stack, boolean griefing) {
      this.thrower = entity;
      this.setOwner(entity);
      this.entityData.set(THROWER_ID, entity.getId());
      this.shooterSuit = iter;
      this.entityData.set(SUIT_NAME, iter != null ? iter.getName() : "");
      this.canDoGriefing = griefing;
      this.setShieldItem(stack);
      Vec3 motion = this.getDeltaMovement();
      Vec3 throwerMotion = entity.getDeltaMovement();
      this.setDeltaMovement(motion.x + throwerMotion.x / 2.0, motion.y + throwerMotion.y / 2.0, motion.z + throwerMotion.z / 2.0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(THROWER_ID, -1);
      builder.define(SHOULD_RETURN, (byte)0);
      builder.define(SUIT_NAME, "");
   }

   public boolean getShouldReturn() {
      return this.entityData.get(SHOULD_RETURN) > 0;
   }

   public void setShouldReturn(boolean flag) {
      this.entityData.set(SHOULD_RETURN, (byte)(flag ? 1 : 0));
   }

   public ItemStack getShieldItem() {
      return this.shieldItem;
   }

   public void setShieldItem(ItemStack stack) {
      this.shieldItem = stack;
      this.electroMagnetic = stack != null && ItemCapsShield.isElectromagnetic(stack);
   }

   @Override
   protected Item getDefaultItem() {
      return Items.AIR;
   }

   // NOTA (1.21.1): Entity.getGravity() e final — gravidade manual no tick (padrao F6y)
   protected float getGravityVelocity() {
      return 0.03F;
   }

   protected float getVelocityFactor() {
      return 2.5F;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("ShouldReturn", this.getShouldReturn());
      compound.putBoolean("CanDoGriefing", this.canDoGriefing);
      if (this.shieldItem != null && !this.shieldItem.isEmpty()) {
         compound.put("ShieldItem", this.shieldItem.save(this.level().registryAccess()));
      }

      if ((this.throwerName == null || this.throwerName.isEmpty()) && this.thrower instanceof Player p) {
         this.throwerName = p.getName().getString();
      }

      compound.putString("ThrowerName", this.throwerName == null ? "" : this.throwerName);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.setShouldReturn(compound.getBoolean("ShouldReturn"));
      this.electroMagnetic = compound.getBoolean("ElectroMagnetic");
      this.canDoGriefing = compound.getBoolean("CanDoGriefing");
      if (compound.contains("ShieldItem", 10)) {
         this.setShieldItem(ItemStack.parseOptional(this.level().registryAccess(), compound.getCompound("ShieldItem")));
      }

      this.throwerName = compound.getString("ThrowerName");
      if (this.throwerName != null && this.throwerName.isEmpty()) {
         this.throwerName = null;
      }
   }

   public LivingEntity getThrower() {
      if (this.thrower == null && this.throwerName != null && !this.throwerName.isEmpty()) {
         Entity found = findPlayerByName(this.level(), this.throwerName);
         this.thrower = found instanceof LivingEntity living ? living : null;
      }

      if (this.thrower == null && this.entityData.get(THROWER_ID) >= 0) {
         Entity found = this.level().getEntity(this.entityData.get(THROWER_ID));
         this.thrower = found instanceof LivingEntity living ? living : null;
      }

      return this.thrower;
   }

   public HeroIteration getShooterSuit() {
      if (this.shooterSuit == null && !this.entityData.get(SUIT_NAME).isEmpty()) {
         this.shooterSuit = HeroIteration.get(this.entityData.get(SUIT_NAME));
      }

      return this.shooterSuit;
   }

   @Override
   public void tick() {
      if (!this.level().isClientSide() && (this.getThrower() == null || !this.getThrower().isAlive())) {
         this.discard();
      }

      float velocity;
      LivingEntity thrower = this.getThrower();
      if (this.isAlive() && this.getShouldReturn() && thrower instanceof Player player) {
         double dist = this.distanceTo(player);
         if (this.electroMagnetic && this.tickCount > 50) {
            Vec3 vec3 = new Vec3(player.getX() - this.getX(), player.getY() - this.getY() + player.getBbHeight() * 0.6, player.getZ() - this.getZ()).normalize();
            double d = 0.2 + this.tickCount / 15.0F;
            this.setDeltaMovement(vec3.x * d, vec3.y * d, vec3.z * d);
            this.hasImpulse = true;
         }

         Vec3 motion = this.getDeltaMovement();
         velocity = (float)motion.length();
         if (!this.level().isClientSide() && dist <= Mth.clamp(velocity * 3.0F, 1.0F, 5.0F)) {
            if (player.getInventory().getSelected() == null || player.getInventory().getSelected().isEmpty()) {
               this.giveShieldTo(player);
            } else if (player.getInventory().add(this.shieldItem != null ? this.shieldItem : ItemStack.EMPTY)) {
               this.shieldItem = null;
            }

            this.discard();
         }
      } else {
         velocity = (float)this.getDeltaMovement().length();
      }

      this.prevSpinTime = this.spinTime;
      if (this.spinTime == 0.0F) {
         this.spinTime = this.getRandom().nextFloat() * 100.0F;
         this.prevSpinTime = this.spinTime;
      }

      this.spinTime += velocity;
      if (!this.getShouldReturn()) {
         super.tick();
      } else {
         this.returnTick();
      }
   }

   // fiel: ramo de retorno do tick original (movimento manual com raytrace)
   private void returnTick() {
      Vec3 pos = this.position();
      Vec3 motion = this.getDeltaMovement();
      Vec3 nextPos = pos.add(motion);
      HitResult mop = this.level()
         .clip(new net.minecraft.world.level.ClipContext(pos, nextPos, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));

      if (!this.level().isClientSide()) {
         EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(this.level(), this, pos, nextPos, this.getBoundingBox().expandTowards(motion).inflate(1.0), e -> e.canBeCollidedWith() && (e != this.getThrower() || this.tickCount >= 5));
         if (entityHit != null) {
            mop = entityHit;
         }
      }

      if (mop != null) {
         this.onHit(mop);
      }

      Vec3 currentMotion = this.getDeltaMovement();
      float horizontalMotion = Mth.sqrt((float)(currentMotion.x * currentMotion.x + currentMotion.z * currentMotion.z));
      this.setYRot((float)(Math.atan2(currentMotion.x, currentMotion.z) * 180.0 / Math.PI));
      this.setXRot((float)(Math.atan2(currentMotion.y, horizontalMotion) * 180.0 / Math.PI));

      this.setXRot(this.xRotO + (this.getXRot() - this.xRotO) * 0.2F);
      this.setYRot(this.yRotO + (this.getYRot() - this.yRotO) * 0.2F);
      this.setPos(this.getX() + currentMotion.x, this.getY() + currentMotion.y, this.getZ() + currentMotion.z);

      float f = 0.99F;
      if (this.isInWaterOrBubble()) {
         for (int i = 0; i < 4; i++) {
            float f2 = 0.25F;
            Vec3 cm = this.getDeltaMovement();
            this.level()
               .addParticle(
                  net.minecraft.core.particles.ParticleTypes.BUBBLE,
                  this.getX() - cm.x * f2,
                  this.getY() - cm.y * f2,
                  this.getZ() - cm.z * f2,
                  cm.x,
                  cm.y,
                  cm.z
               );
         }

         f = 0.8F;
      }

      Vec3 m = this.getDeltaMovement();
      this.setDeltaMovement(m.x * f, m.y * f - this.getGravityVelocity(), m.z * f);
   }

   @Override
   protected void onHitBlock(BlockHitResult result) {
      BlockPos pos = result.getBlockPos();
      Direction dir = result.getDirection();
      BlockState state = this.level().getBlockState(pos);
      if (this.canDoGriefing && GriefRules.THROWNSHIELD.get() && this.isRockLike(pos)) {
         this.griefRock(pos, dir);
      } else if (state.isAir()) {
         if (this.canDoGriefing && (state.getBlock() instanceof TallGrassBlock || state.getBlock() instanceof DoublePlantBlock) && GriefRules.THROWNSHIELD.get()) {
            if (state.getBlock() instanceof DoublePlantBlock) {
               BlockPos below = pos.below();
               BlockState belowState = this.level().getBlockState(below);
               if (belowState.getBlock() instanceof TallGrassBlock) {
                  this.level().destroyBlock(below, true, this);
               }
            }

            this.level().destroyBlock(pos, true, this);
         }

         return;
      }

      this.impactCommon(null, result);
   }

   @Override
   protected void onHitEntity(EntityHitResult result) {
      this.impactCommon(result.getEntity(), null);
   }

   private void impactCommon(Entity entityHit, BlockHitResult blockResult) {
      LivingEntity thrower = this.getThrower();
      if (thrower != null && entityHit != thrower) {
         float velocity = (float)this.getDeltaMovement().length();
         float f = 0.75F;
         if (entityHit != null) {
            Hero hero = HeroTracker.get(thrower);
            float damage = 7.0F;
            damage = SHHelper.calculateItemDamage(thrower, hero, entityHit, this.shieldItem, damage, true) * 1.5F;
            if (entityHit.hurt(ModDamageSources.causeShieldDamage(this, thrower), Mth.clamp(damage * velocity, 0.0F, damage))) {
               SHHelper.ignite(entityHit, fireAspectLevel(this.shieldItem) * 2);
               if (!this.level().isClientSide() && this.shieldItem != null && !this.shieldItem.isEmpty() && thrower instanceof LivingEntity living) {
                  this.shieldItem.hurtAndBreak(1, living, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
               }
            }

            Vec3 motion = Vectors.multiply(Vectors.centerOf(this).subtract(Vectors.centerOf(thrower)), velocity * f / 10.0F);
            this.setDeltaMovement(motion.x, motion.y + 0.175, motion.z);
         } else if (blockResult != null) {
            BlockPos pos = blockResult.getBlockPos();
            BlockPos at = new BlockPos(Mth.floor(this.getX()), Mth.floor(this.getY() + this.getBbHeight()), Mth.floor(this.getZ()));
            BlockState atState = this.level().getBlockState(at);
            if (velocity < 0.75F && this.electroMagnetic && this.tickCount < 50) {
               this.tickCount = 50;
            } else if (!this.level().isEmptyBlock(at) && atState.getCollisionShape(this.level(), at).isEmpty() == false && atState.isSolid()) {
               if (this.electroMagnetic) {
                  if (this.tickCount < 50) {
                     this.tickCount = 50;
                  }
               } else {
                  this.discard();
               }
            } else if (velocity > 0.5F) {
               Direction dir = blockResult.getDirection();
               BlockState state = this.level().getBlockState(pos);
               if (!state.isCollisionShapeFullBlock(this.level(), pos)) {
                  state.onProjectileHit(this.level(), state, blockResult, this);
               }

               BlockPos next = pos.relative(dir);
               if (!state.getCollisionShape(this.level(), pos).isEmpty() && this.level().isEmptyBlock(next)) {
                  Vec3 motion = this.getDeltaMovement();
                  this.setDeltaMovement(
                     motion.x * ((1 - Math.abs(dir.getStepX()) * 2) * f),
                     motion.y * ((1 - Math.abs(dir.getStepY()) * 2) * f),
                     motion.z * ((1 - Math.abs(dir.getStepZ()) * 2) * f)
                  );
               }
            } else if (this.electroMagnetic) {
               if (this.tickCount < 50) {
                  this.tickCount = 50;
               }
            } else {
               this.discard();
               return;
            }
         }

         this.level()
            .playSound(null, this.blockPosition(), SHSounds.ITEM_SHIELD_HIT.getEvent(), SoundSource.PLAYERS, 1.0F, 1.0F + (this.getRandom().nextFloat() - 0.5F) * 0.2F);
         this.setShouldReturn(true);
      }
   }

   private void giveShieldTo(Player player) {
      if (this.shieldItem != null && !this.shieldItem.isEmpty()) {
         player.getInventory().setItem(0, this.shieldItem);
         this.shieldItem = null;
      }
   }

   private boolean isRockLike(BlockPos pos) {
      // fiel: Material.rock + hardness >= 0 (aproximado: solido destrutivel diferente de bedrock)
      BlockState state = this.level().getBlockState(pos);
      return state.isSolidRender(this.level(), pos) && state.getDestroySpeed(this.level(), pos) >= 0.0F;
   }

   private void griefRock(BlockPos pos, Direction dir) {
      Direction rot = dir.getClockWise();
      int r = 1;

      for (int i = -r; i <= r; i++) {
         for (int j = -r; j <= r; j++) {
            int x1 = pos.getX() + (dir.getAxis().isHorizontal() && rot.getStepX() == 0 ? 0 : i);
            int y1 = pos.getY() + (dir.getAxis() == Direction.Axis.Y && rot.getStepY() == 0 ? j : 0);
            int z1 = pos.getZ() + (dir.getAxis().isHorizontal() ? (rot.getStepZ() != 0 ? i : 0) : j);
            BlockPos target = new BlockPos(x1, y1, z1);
            if (this.isRockLike(target)) {
               this.level().destroyBlock(target, true, this);
            }
         }
      }
   }

   private static Player findPlayerByName(Level level, String name) {
      for (Player player : level.players()) {
         if (player.getName().getString().equals(name)) {
            return player;
         }
      }

      return null;
   }

   private int fireAspectLevel(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return 0;
      }

      var enchantments = this.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
      return enchantments.get(net.minecraft.world.item.enchantment.Enchantments.FIRE_ASPECT)
         .map(h -> net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(h, stack))
         .orElse(0);
   }

   @Override
   public void remove(RemovalReason reason) {
      // fiel: func_70106_y devolve o escudo ao jogador próximo ou o dropa no mundo
      if (!this.level().isClientSide() && this.shieldItem != null && !this.shieldItem.isEmpty() && !this.isRemoved()) {
         LivingEntity thrower = this.getThrower();
         if (thrower instanceof Player player && this.distanceTo(player) <= 5.0F) {
            if (player.getInventory().getSelected() == null || player.getInventory().getSelected().isEmpty()) {
               this.giveShieldTo(player);
            } else if (player.getInventory().add(this.shieldItem)) {
               this.shieldItem = null;
            }
         }

         if (this.shieldItem != null && !this.shieldItem.isEmpty()) {
            ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), this.shieldItem);
            item.setDeltaMovement(0.0, 0.0, 0.0);
            this.level().addFreshEntity(item);
         }
      }

      super.remove(reason);
   }
}
