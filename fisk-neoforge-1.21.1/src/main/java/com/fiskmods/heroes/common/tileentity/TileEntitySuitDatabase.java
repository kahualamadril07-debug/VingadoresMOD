package com.fiskmods.heroes.common.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

// fiel: TileEntitySuitDatabase original (1.7.10) integral — contadores de animacao da tela:
// openTimer sobe +0.2/tick com jogadores usando e decai (1-abre*0.9)/2 sem ninguem (clamp 0..1);
// receive do MessageTileTrigger incrementa/decrementa playersUsing.
// NOTA (1.21.1): base TileEntitySH do original mantida via BlockEntity direto (NBT custom vazio
// nos dois lados — read/writeCustomNBT vazios, nada persiste); getRenderBoundingBox removido do
// BlockEntity 1.21.1 (culling pelo shape do bloco, molde TileEntityPizzaBox); o tick roda via
// ticker do BlockSuitDatabase (molde BlockPizzaBox); MessageTileTrigger (rede F7) adiado —
// receive preservado sem interface e sem chamador ate a GUI 9/10 (molde TileEntityTreadmill).
public class TileEntitySuitDatabase extends BlockEntity {
   public int playersUsing;
   public float openTimer;
   public float prevOpenTimer;

   public TileEntitySuitDatabase(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntitySuitDatabase"), pos, state);
   }

   // fiel: func_145845_h (updateEntity)
   public void tick() {
      this.prevOpenTimer = this.openTimer;
      if (this.playersUsing <= 0) {
         if (this.openTimer > 0.0F) {
            this.openTimer = this.openTimer - (1.0F - this.openTimer * 0.9F) / 2.0F;
         }
      } else if (this.openTimer < 1.0F) {
         this.openTimer += 0.2F;
      }

      this.openTimer = Mth.clamp(this.openTimer, 0.0F, 1.0F);
      this.playersUsing = Math.max(this.playersUsing, 0);
   }

   // fiel: receive do ITileDataCallback original — NOTA: MessageTileTrigger (rede F7) adiado
   public void receive(Player sender, FriendlyByteBuf buf) {
      if (buf.readBoolean()) {
         this.playersUsing++;
      } else {
         this.playersUsing--;
      }
   }
}
