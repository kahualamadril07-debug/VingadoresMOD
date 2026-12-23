package com.fiskmods.heroes.common.data.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class DefaultArrowData implements IArrowData {
   protected final ArrowType arrowType;
   protected EntityTrickArrow arrowEntity;

   public DefaultArrowData(ArrowType type, EntityTrickArrow arrow) {
      this.arrowType = type;
      if (arrow != null) {
         this.arrowEntity = type.newInstance(arrow.field_70170_p, arrow.field_70165_t, arrow.field_70163_u, arrow.field_70161_v);
         if (this.arrowEntity != null) {
            this.arrowEntity.func_145769_d(arrow.func_145782_y());
            this.arrowEntity.setArrowItem(arrow.getArrowItem());
            this.arrowEntity.setArrowId(arrow.getArrowId());
            this.arrowEntity.setHero(arrow.getHero());
            this.arrowEntity.field_70250_c = arrow.field_70250_c;
            this.arrowEntity.field_70251_a = arrow.field_70251_a;
            if (arrow.getNoEntity()) {
               this.arrowEntity.setNoEntity();
            }
         }
      }
   }

   @Override
   public void fromBytes(ByteBuf buf) {
   }

   @Override
   public void toBytes(ByteBuf buf) {
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
   }

   @Override
   public EntityTrickArrow getEntity(World world) {
      if (this.arrowEntity == null) {
         this.arrowEntity = this.arrowType.newInstance(world);
      }

      return this.arrowEntity;
   }

   @Override
   public ArrowType getType() {
      return this.arrowType;
   }
}
