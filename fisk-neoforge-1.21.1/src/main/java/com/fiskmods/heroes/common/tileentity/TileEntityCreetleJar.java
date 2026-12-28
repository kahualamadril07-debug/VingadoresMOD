package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// fiel: TileEntityCreetleJar original (1.7.10) integral — mantem um EntityCreetle fantasma (fora do mundo) animado a mao para o renderer: swing de caminhada, olhar/bravo para o jogador mais proximo (ou o dono nomeado), power de redstone por distancia, som ambiente/ passos; feed() a 8 de comida liberta um creetle real tamanho 2
// NOTA (1.21.1): nextStepDistance/distanceWalked/livingSoundTime do original (via SHReflection/campos 1.7) viram espelhos locais da tile (o fantasma nunca ticka pelo vanilla); getTalkInterval → constante 80 (default vanilla).
public class TileEntityCreetleJar extends BlockEntity {
   public static final int MAX_FOOD = 8;
   private static final int TALK_INTERVAL = 80;
   private EntityCreetle creetle;
   private String customName;
   private int foodLevel;
   private int power;
   private double distanceWalked;
   private int nextStepDistance;
   private int livingSoundTime;

   public TileEntityCreetleJar(BlockPos pos, BlockState state) {
      super(RegistryBuilder.getTileType("TileEntityCreetleJar"), pos, state);
   }

   // NOTA 1.21.1: WalkAnimationState sem setters expostos — reflection localizada nos campos do original (1.7 eram publicos)
   private static void setWalkField(Object walkAnim, String field, float value) {
      try {
         java.lang.reflect.Field f = walkAnim.getClass().getDeclaredField(field);
         f.setAccessible(true);
         f.setFloat(walkAnim, value);
      } catch (Exception ignored) {
         // sem setter: a animacao simplesmente nao avanca neste tick
      }
   }

   // fiel: func_145845_h (updateEntity) original — animacao manual do creetle fantasma
   public void tick() {
      if (this.creetle != null && this.level != null) {
         Object walkAnim = this.creetle.walkAnimation;
         float prevSpeed = this.creetle.walkAnimation.speed();
         setWalkField(walkAnim, "speedOld", prevSpeed);
         double d0 = Math.min(Math.abs((this.creetle.yBodyRot - this.creetle.yBodyRotO) * 0.15), 0.7);
         float newSpeed = (float)(prevSpeed + (d0 - prevSpeed) * 0.4F);
         setWalkField(walkAnim, "speed", newSpeed);
         setWalkField(walkAnim, "position", this.creetle.walkAnimation.position() + newSpeed);
         this.distanceWalked = this.distanceWalked + d0 * 0.1;
         if (this.distanceWalked > this.nextStepDistance) {
            this.nextStepDistance = (int)this.distanceWalked + 1;
            // fiel: func_145780_a (playStepSound do creetle no bloco) — som do bloco (playStepSound e protected no 1.21.1)
            this.level.playSound(null, this.worldPosition, this.getBlockState().getSoundType(this.level, this.worldPosition, this.creetle).getStepSound(), net.minecraft.sounds.SoundSource.BLOCKS, 0.15F, 1.0F);
         }

         this.creetle.yRotO = this.creetle.getYRot();
         this.creetle.yHeadRotO = this.creetle.yHeadRot;
         this.creetle.yBodyRotO = this.creetle.yBodyRot;
         this.creetle.xRotO = this.creetle.getXRot();
         Player player = null;
         float range = 8.0F * (1.0F + this.getFoodLevel() / 8.0F);
         double maxDist = -1.0;

         for (Player player1 : this.level.players()) {
            if (this.customName == null || this.customName.equals(player1.getName().getString())) {
               double dist = player1.distanceToSqr(this.worldPosition.getX() + 0.5F, this.worldPosition.getY() + 0.5F, this.worldPosition.getZ() + 0.5F);
               if (dist < range * range && (maxDist == -1.0 || dist < maxDist)) {
                  maxDist = dist;
                  player = player1;
               }
            }
         }

         if (player != null) {
            this.creetle.getLookControl().setLookAt(player, 20.0F, 20.0F);
            this.creetle.setAngry(true);
            double dist = Math.sqrt(player.distanceToSqr(this.worldPosition.getX() + 0.5F, this.worldPosition.getY() + 0.5F, this.worldPosition.getZ() + 0.5F)) - 0.5;
            int i = 16 - Mth.floor(dist / range * 15.0);
            if (this.power != i) {
               this.power = i;
               this.setChanged();
            }
         } else {
            this.creetle.setAngry(false);
            if (this.power != 0) {
               this.power = 0;
               this.setChanged();
            }
         }

         if (this.level.random.nextInt(1000) < ++this.livingSoundTime) {
            this.livingSoundTime = -TALK_INTERVAL;
            // fiel: func_70642_aH (playLivingSound do creetle) — som ambiente protegido; leitura por reflexao localizada
            net.minecraft.sounds.SoundEvent ambient = null;
            try {
               java.lang.reflect.Method m = this.creetle.getClass().getMethod("getAmbientSound");
               m.setAccessible(true);
               ambient = (net.minecraft.sounds.SoundEvent)m.invoke(this.creetle);
            } catch (Exception ignored) {
               ambient = null;
            }

            if (ambient != null) {
               this.level.playSound(null, this.creetle.blockPosition(), ambient, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.0F);
            }
         }

         this.creetle.getLookControl().tick();
         this.creetle.yBodyRot = this.creetle.yHeadRot;
         this.creetle.setOnGround(true);

         while (this.creetle.getYRot() - this.creetle.yRotO < -180.0F) {
            this.creetle.yRotO -= 360.0F;
         }

         while (this.creetle.getYRot() - this.creetle.yRotO >= 180.0F) {
            this.creetle.yRotO += 360.0F;
         }

         while (this.creetle.yBodyRot - this.creetle.yBodyRotO < -180.0F) {
            this.creetle.yBodyRotO -= 360.0F;
         }

         while (this.creetle.yBodyRot - this.creetle.yBodyRotO >= 180.0F) {
            this.creetle.yBodyRotO += 360.0F;
         }

         while (this.creetle.getXRot() - this.creetle.xRotO < -180.0F) {
            this.creetle.xRotO -= 360.0F;
         }

         while (this.creetle.getXRot() - this.creetle.xRotO >= 180.0F) {
            this.creetle.xRotO += 360.0F;
         }

         while (this.creetle.yHeadRot - this.creetle.yHeadRotO < -180.0F) {
            this.creetle.yHeadRotO -= 360.0F;
         }

         while (this.creetle.yHeadRot - this.creetle.yHeadRotO >= 180.0F) {
            this.creetle.yHeadRotO += 360.0F;
         }
      }
   }

   public EntityCreetle getCreetle() {
      return this.creetle;
   }

   public int getFoodLevel() {
      return this.foodLevel;
   }

   public void setFoodLevel(int foodLevel) {
      this.foodLevel = foodLevel;
   }

   public int getPower() {
      return this.power;
   }

   // fiel: 0.8F + 1.2F * (foodLevel / 8.0F)
   public float getScale() {
      return 0.8F + 1.2F * (this.getFoodLevel() / 8.0F);
   }

   public String getCustomName() {
      return this.customName;
   }

   public void setCustomName(String customName) {
      this.customName = customName;
   }

   // fiel: feed() original — a 8 de comida liberta um creetle real tamanho 2 (e quebra o jar sem drop)
   public void feed() {
      if (++this.foodLevel >= MAX_FOOD) {
         Level level = this.level;
         if (level != null && this.creetle != null) {
            EntityCreetle entity = new EntityCreetle(SHEntities.CREETLE.get(), level);
            entity.setSize(2);
            entity.absMoveTo(this.creetle.getX(), this.creetle.getY(), this.creetle.getZ(), this.creetle.yBodyRot, this.creetle.getXRot());
            entity.yBodyRot = this.creetle.yBodyRot;
            if (this.customName != null) {
               entity.setCustomName(Component.literal(this.customName));
            }

            level.destroyBlock(this.worldPosition, false);
            level.addFreshEntity(entity);
         }
      } else {
         this.setChanged();
      }
   }

   // fiel: func_145829_t (onLoad) original — cria/posiciona o creetle fantasma
   @Override
   public void onLoad() {
      super.onLoad();
      if (this.creetle == null) {
         this.creetle = new EntityCreetle(SHEntities.CREETLE.get(), this.level);
      }

      this.creetle.absMoveTo(this.worldPosition.getX() + 0.5, this.worldPosition.getY(), this.worldPosition.getZ() + 0.5, 0.0F, 0.0F);
   }

   // fiel: func_145843_s (onChunkUnload) original — descarta o fantasma
   @Override
   public void setRemoved() {
      super.setRemoved();
      if (this.creetle != null) {
         this.creetle.discard();
         this.creetle = null;
      }
   }

   @Override
   protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
      super.saveAdditional(nbt, registries);
      nbt.putInt("Food", this.foodLevel);
      nbt.putInt("Power", this.power);
      if (this.customName != null) {
         nbt.putString("CustomName", this.customName);
      }
   }

   @Override
   protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
      super.loadAdditional(nbt, registries);
      this.foodLevel = nbt.getInt("Food");
      this.power = nbt.getInt("Power");
      if (nbt.contains("CustomName", 8)) {
         this.customName = nbt.getString("CustomName");
      }
   }
}
