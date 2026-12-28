package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import io.netty.buffer.ByteBuf;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

// fiel: EntityContext original (1.7.10) integral — contexto de som atrelado a uma entidade (wrapper JS)
public class EntityContext implements IDispatchContext {
   public final Entity entity;

   public EntityContext(Entity entity) {
      this.entity = entity;
   }

   @Override
   public DispatchContextType getContextType() {
      return DispatchContextType.ENTITY;
   }

   @Override
   public Object createContext() {
      return JSEntity.wrap(this.entity);
   }

   @Override
   public void serializeContext(ByteBuf buf) {
      buf.writeInt(this.entity.getId());
   }

   // fiel: fromBytes original — world.getEntity(id) do 1.7 vira Level.getEntity(id) no 1.21.1
   public static Function<Level, ?> fromBytes(ByteBuf buf) {
      int id = buf.readInt();
      return world -> JSEntity.wrap(world.getEntity(id));
   }
}
