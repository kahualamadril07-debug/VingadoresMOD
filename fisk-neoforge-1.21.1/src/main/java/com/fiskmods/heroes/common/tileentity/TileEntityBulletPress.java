package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.BlockBulletPress;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import com.fiskmods.heroes.util.Vectors;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// fiel: TileEntityBulletPress original (1.7.10) integral — anima a prensa (pressAmount/prevPressAmount), toca o som, causa dano nos ocupantes da faixa superior, partículas blockcrack no cliente; eventos de cliente (receiveClientEvent 1/54) ligam a prensa
// NOTA (1.21.1): getRenderBoundingBox (sem equivalente) omitido; a animação roda via ticker do bloco tanto no servidor quanto no cliente, como o updateEntity cliente 1.7; campos públicos pressAmount/prevPressAmount preservados para RenderBulletPress.
public class TileEntityBulletPress extends TileEntitySH {
   private boolean pressing;
   private float pressTarget;
   public float pressAmount;
   public float prevPressAmount;

   public TileEntityBulletPress(BlockPos pos, BlockState state) {
      super(RegistryBuilder.getTileType("TileEntityBulletPress"), pos, state);
   }

   // fiel: func_145845_h (updateEntity) original
   public void tick() {
      this.prevPressAmount = this.pressAmount;
      if (this.pressing) {
         Level level = this.level;
         if (level != null) {
            level.playSound(null, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5, SHSounds.BLOCK_BULLETPRESS_PRESS.getEvent(), net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
         }

         this.pressAmount = 1.0F;
         this.pressing = false;
         if (level != null && !level.isClientSide) {
            float f = 0.0625F;
            AABB aabb = new AABB(
                  this.worldPosition.getX(),
                  this.worldPosition.getY() + f * 20.0F,
                  this.worldPosition.getZ(),
                  this.worldPosition.getX() + 1,
                  this.worldPosition.getY() + f * 24.0F,
                  this.worldPosition.getZ() + 1
               )
               .inflate(f * 3.0F, 0.0, f * 3.0F);
            List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, aabb);

            for (LivingEntity entity : entities) {
               if (entity.getBoundingBox().minY >= aabb.minY && entity.getBoundingBox().maxY <= aabb.maxY) {
                  entity.hurt(ModDamageSources.BULLET_PRESS, 1.0F + entity.getMaxHealth() + entity.getHealth());
               }
            }
         } else if (level != null) {
            int[] rot = new int[]{0, 3, 2, 1};
            int dir = this.getBlockState().getValue(BlockBulletPress.FACING).get2DDataValue();
            Vec3 v = new Vec3(0.0, 1.26F, -0.125);
            v = Vectors.rotateAroundY(v, (Math.PI / 2) * rot[dir]);

            for (int i = 0; i < 3; i++) {
               level.addParticle(
                  new BlockParticleOption(ParticleTypes.BLOCK, Blocks.TNT.defaultBlockState()),
                  this.worldPosition.getX() + 0.5 + v.x,
                  this.worldPosition.getY() + v.y,
                  this.worldPosition.getZ() + 0.5 + v.z,
                  (level.random.nextFloat() * 2.0F - 1.0F) * 0.4F,
                  0.0,
                  (level.random.nextFloat() * 2.0F - 1.0F) * 0.4F
               );
            }
         }
      } else if (Math.abs(this.pressAmount = this.pressAmount - this.pressAmount / 3.0F) < 0.01F) {
         this.pressAmount = 0.0F;
      }
   }

   // fiel: receiveClientEvent (1.7.10) — pacotes de evento de bloco disparam a prensa no cliente
   @Override
   public boolean triggerEvent(int key, int value) {
      if (key == 1) {
         this.pressing = true;
         return true;
      }

      return super.triggerEvent(key, value);
   }

   // fiel: press() original — liga a prensa e notifica o cliente (54 = update do vizinho)
   public void press() {
      this.pressing = true;
      if (this.getBlockState().getBlock() instanceof BlockBulletPress && this.level != null) {
         this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), 1, 54);
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 54);
      }
   }

   @Override
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}
