package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.BlockPizzaBox;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

// fiel: TileEntityPizzaBox original (1.7.10) integral — tampa animada (lidOpenTimer 0..1) com sons de
// abrir/fechar, rotação de colocação e estado aberto persistidos; evento de bloco (1) sincroniza o aberto
// NOTA (1.21.1): invalidate (func_145843_s) sem gancho moderno equivalente — omitido.
public class TileEntityPizzaBox extends TileEntityPizza {
   public int rotation;
   private boolean isOpen;
   public float lidOpenTimer;
   public float prevLidOpenTimer;

   public TileEntityPizzaBox(BlockPos pos, BlockState state) {
      super(RegistryBuilder.getTileType("TileEntityPizzaBox"), pos, state);
   }

   // fiel: func_145845_h (updateEntity) — anima a tampa em direção ao estado e toca os sons de transição
   public void tick() {
      this.prevLidOpenTimer = this.lidOpenTimer;
      if (this.isOpen && this.lidOpenTimer == 0.0F) {
         this.level.playSound(null, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5, SHSounds.BLOCK_PIZZABOX_OPEN.getEvent(), SoundSource.BLOCKS, 0.5F, this.level.random.nextFloat() * 0.1F + 0.9F);
      }

      if (this.isOpen ? this.lidOpenTimer < 1.0F : this.lidOpenTimer > 0.0F) {
         if (this.isOpen && this.lidOpenTimer < 1.0F) {
            this.lidOpenTimer = Math.min(this.lidOpenTimer + 0.1F, 1.0F);
         } else if (!this.isOpen && this.lidOpenTimer > 0.0F) {
            this.lidOpenTimer = Math.max(this.lidOpenTimer - 0.1F, 0.0F);
         }

         if (this.prevLidOpenTimer >= 1.0F && this.lidOpenTimer < 1.0F) {
            this.level.playSound(null, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5, SHSounds.BLOCK_PIZZABOX_CLOSE.getEvent(), SoundSource.BLOCKS, 0.5F, this.level.random.nextFloat() * 0.1F + 0.9F);
         }
      }
   }

   // fiel: getRenderBoundingBox original — caixa 1×1.5×1 expandida 0.5 p/ o renderer da tampa
   @Override
   public AABB getRenderBoundingBox() {
      float r = 0.5F;
      return new AABB(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.worldPosition.getX() + 1, this.worldPosition.getY() + 1.5, this.worldPosition.getZ() + 1).inflate(r);
   }

   @Override
   protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
      super.loadAdditional(nbt, registries);
      this.rotation = nbt.getByte("Rotation");
      this.isOpen = nbt.getBoolean("IsOpen");
      this.lidOpenTimer = this.isOpen ? 1.0F : 0.0F;
   }

   @Override
   protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
      super.saveAdditional(nbt, registries);
      nbt.putByte("Rotation", (byte)this.rotation);
      nbt.putBoolean("IsOpen", this.isOpen);
   }

   // fiel: func_145842_c (receiveClientEvent) — chave 1 liga/desliga a tampa no cliente
   @Override
   public boolean triggerEvent(int key, int value) {
      if (key == 1) {
         this.isOpen = value > 0;
         return true;
      }

      return super.triggerEvent(key, value);
   }

   public boolean isOpen() {
      return this.isOpen;
   }

   // fiel: setOpen original — evento de bloco (1) + atualização p/ clientes
   public void setOpen(boolean open) {
      this.isOpen = open;
      if (this.getBlockState().getBlock() instanceof BlockPizzaBox) {
         this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), 1, open ? 1 : 0);
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      }
   }
}
