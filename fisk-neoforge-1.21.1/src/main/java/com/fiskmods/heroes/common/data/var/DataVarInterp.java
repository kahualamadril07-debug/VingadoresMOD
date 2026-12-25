package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.data.ClassType;
import com.fiskmods.heroes.common.predicate.DataPredicate;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.function.TriConsumer;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Port fiel de DataVarInterp (1.7.10): variavel com interpolacao suave (prevData + update gradual).
 * Logica original integral, incluindo os overrides covariantes originais (save/reset/pred/pred2/setListener/revokePerms)
 * e interpolate() com FiskMath.lerp.
 */
public class DataVarInterp<T> extends DataVar<T> {
   protected final DataVar<T> prevData;

   public DataVarInterp(T defaultValue) {
      super(defaultValue);
      this.prevData = this.createPrevData(defaultValue);
   }

   protected DataVar createPrevData(T defaultValue) {
      return new DataVar(defaultValue);
   }

   protected DataVarInterp revokePerms(boolean clientSide) {
      return (DataVarInterp)super.revokePerms(clientSide);
   }

   protected DataVarInterp pred(Predicate<Entity> p) {
      return (DataVarInterp)super.pred(p);
   }

   protected DataVarInterp pred2(DataPredicate p) {
      return (DataVarInterp)super.pred2(p);
   }

   protected DataVarInterp save(int flags) {
      return (DataVarInterp)super.save(flags);
   }

   protected DataVarInterp reset(int flags) {
      return (DataVarInterp)super.reset(flags);
   }

   protected DataVarInterp setListener(TriConsumer<Entity, T, T> listener) {
      return (DataVarInterp)super.setListener(listener);
   }

   @Override
   public void update(Entity entity) {
      this.prevData.set(entity, this.get(entity));
   }

   public DataVar<T> getPrevData() {
      return this.prevData;
   }

   public T getPrev(Player player) {
      return this.prevData.get(player);
   }

   public T getPrev(Entity entity) {
      return this.prevData.get(entity);
   }

   public T interpolate(Entity entity, float progress) {
      if (progress == 1.0F) {
         return this.get(entity);
      } else if (this.ofType(Float.class)) {
         return (T)(Float)FiskMath.lerp((Float)this.getPrev(entity), (Float)this.get(entity), progress);
      } else if (this.ofType(Double.class)) {
         return (T)(Double)FiskMath.lerp((Double)this.getPrev(entity), (Double)this.get(entity), progress);
      } else {
         throw new RuntimeException("Cannot interpolate a non-floating-point data type!");
      }
   }

   public T interpolate(Entity entity) {
      return this.interpolate(entity, 0.0F); // fiel: proxy.getRenderTick() — cliente na fase 4
   }

   @Override
   protected void init(ClassType<T> type, ResourceLocation name) {
      super.init(type, name);
      this.prevData.init(type, ResourceLocation.fromNamespaceAndPath(name.getNamespace(), "prev_" + name.getPath()));
   }
}
