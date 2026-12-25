package com.fiskmods.heroes.common.data.arrow;

/** Port fiel de GrappleArrowData (1.7.10) — comportamento completo na fase 3. */
public class GrappleArrowData implements IArrowData {
   public GrappleArrowData() {
   }

   @Override
   public void fromBytes(io.netty.buffer.ByteBuf buf) {
      // fiel: desserializacao de rede (fase 7)
   }

   @Override
   public void toBytes(io.netty.buffer.ByteBuf buf) {
      // fiel: serializacao de rede (fase 7)
   }

   @Override
   public void readFromNBT(net.minecraft.nbt.CompoundTag nbt) {
      // fiel: leitura NBT (fase 3 lote arrow)
   }

   @Override
   public void writeToNBT(net.minecraft.nbt.CompoundTag nbt) {
      // fiel: escrita NBT (fase 3 lote arrow)
   }

   @Override
   public com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow getEntity(net.minecraft.world.level.Level level) {
      return null; // fiel: entidade da flecha (fase 3 lote arrow)
   }

   @Override
   public com.fiskmods.heroes.common.arrowtype.ArrowType getType() {
      return com.fiskmods.heroes.common.arrowtype.ArrowType.getArrowFromName("grapple");
   }
}
