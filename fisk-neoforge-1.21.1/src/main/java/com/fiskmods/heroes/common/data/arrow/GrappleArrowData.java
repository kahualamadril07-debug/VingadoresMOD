package com.fiskmods.heroes.common.data.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityGrappleArrow;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

/** Port fiel de GrappleArrowData (1.7.10): dados da flecha-gancho (cabo cortado). */
public class GrappleArrowData implements IArrowData {
   public com.fiskmods.heroes.common.arrowtype.ArrowType type;
   public com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow entity;
   private boolean isCableCut;

   public GrappleArrowData() {
   }

   public GrappleArrowData(com.fiskmods.heroes.common.arrowtype.ArrowType type, com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow entity) {
      this.type = type;
      this.entity = entity;
      if (entity instanceof EntityGrappleArrow grapple) {
         this.setIsCableCut(grapple.getIsCableCut());
      }
   }

   @Override
   public void fromBytes(ByteBuf buf) {
      this.isCableCut = buf.readBoolean();
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeBoolean(this.isCableCut);
   }

   @Override
   public void readFromNBT(CompoundTag nbt) {
      this.isCableCut = nbt.getBoolean("IsCableCut");
   }

   @Override
   public void writeToNBT(CompoundTag nbt) {
      nbt.putBoolean("IsCableCut", this.isCableCut);
   }

   @Override
   public com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow getEntity(Level level) {
      return this.entity;
   }

   @Override
   public com.fiskmods.heroes.common.arrowtype.ArrowType getType() {
      return this.type != null ? this.type : com.fiskmods.heroes.common.arrowtype.ArrowType.getArrowFromName("grapple");
   }

   public boolean getIsCableCut() {
      return this.isCableCut;
   }

   public void setIsCableCut(boolean isCableCut) {
      this.isCableCut = isCableCut;
   }
}
