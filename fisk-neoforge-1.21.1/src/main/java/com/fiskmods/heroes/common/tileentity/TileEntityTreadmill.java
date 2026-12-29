package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.BlockTreadmill;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

// fiel: TileEntityTreadmill original (1.7.10) integral — segura o jogador sobre a esteira (posição e
// yaw travados na direção dela) enquanto ele pode usá-la e não está agachado; sair desmonta para
// trás. O playerId mora na tile base (metade de trás, resolvida via IMultiTile/SHTileHelper).
// NOTA (1.21.1): receive (MessageTileTrigger) fica adiado à rede F7 (molde TileEntityDisplayHologram)
// — a montagem dispara pelo sendToServer do clique; o sync do playerId ao cliente é só o re-render
// do bloco (sendBlockUpdated). NBT custom vazio no original: playerId não persiste entre reloads.
// getRenderBoundingBox removido do BlockEntity 1.21.1 — culling pelo shape (precedente dos displays).
public class TileEntityTreadmill extends TileEntitySH implements IMultiTile {
   public int playerId = -1;

   public TileEntityTreadmill(BlockPos pos, BlockState state) {
      super(RegistryBuilder.getTileType("Treadmill"), pos, state);
   }

   // fiel: func_145845_h (updateEntity) — trava o jogador na esteira (ticker do bloco, ambos os lados)
   public void tick() {
      Player player = this.getPlayer();
      if (player != null) {
         BlockState state = this.getBlockState();
         Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
         int dx = facing.getStepX();
         int dz = facing.getStepZ();
         float yaw = facing.toYRot();
         // NOTA (1.21.1): o yOffset 1.7 (field_70129_M) se cancelava com o minY do setPosition —
         // no moderno os pés vão direto ao topo da plataforma (bloco + 0.32)
         double y = this.worldPosition.getY() + 0.32;
         player.setPos(this.worldPosition.getX() + 0.5 + dx * 0.3, y, this.worldPosition.getZ() + 0.5 + dz * 0.3);
         player.fallDistance = 0.0F;
         player.yHeadRot = yaw;
         player.setYRot(Mth.clamp(player.getYRot(), yaw - 30.0F, yaw + 30.0F));
         player.setSprinting(false);
         if (player.isShiftKeyDown() || !SHPredicates.CAN_USE_TREADMILL.test(player)) {
            this.setPlayer(null);
            player.setPos(this.worldPosition.getX() + 0.5 - dx, y, this.worldPosition.getZ() + 0.5 - dz);
         }
      }
   }

   // fiel: setPlayer original — id do jogador (ou -1) com atualização p/ clientes
   public void setPlayer(Player player) {
      if (player == null) {
         this.playerId = -1;
         this.markBlockForUpdate();
      } else if (this.playerId != player.getId()) {
         this.playerId = player.getId();
         this.markBlockForUpdate();
      }
   }

   // fiel: markBlockForUpdate do TileEntitySH 1.7 — atualização do bloco p/ clientes
   private void markBlockForUpdate() {
      if (this.level != null) {
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      }
   }

   // fiel: getPlayer original (getEntityByID + instanceof) — busca por id na lista de jogadores
   public Player getPlayer() {
      if (this.playerId >= 0 && this.level != null) {
         for (Player player : this.level.players()) {
            if (player.getId() == this.playerId) {
               return player;
            }
         }
      }

      return null;
   }

   // fiel: getBaseOffsets (IMultiTile) — a frente aponta p/ a base; o parâmetro metadata legado é
   // ignorado e a direção vem do FACING (molde TileEntitySuitFabricator)
   @Override
   public int[] getBaseOffsets(int metadata) {
      if (BlockTreadmill.isBlockFrontOfTreadmill(this.getBlockState())) {
         Direction facing = this.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
         return new int[]{-facing.getStepX(), 0, -facing.getStepZ()};
      }

      return new int[3];
   }

   // fiel: receive do ITileDataCallback original — NOTA: MessageTileTrigger (rede F7) adiado
   public void receive(Player sender, FriendlyByteBuf buf) {
      this.setPlayer(sender);
   }
}
