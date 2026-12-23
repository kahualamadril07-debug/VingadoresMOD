package com.fiskmods.heroes.client.pack.json.model;

import com.fiskmods.heroes.client.render.Mocap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;

public class TblModelBase extends ModelBase {
   protected final List<AbstractTblModelRenderer> rootShapes = new ArrayList<>();
   private final Map<String, AbstractTblModelRenderer> shapeMap = new HashMap<>();
   private AxisAlignedBB bounds;

   public TblModelBase(List<? extends AbstractTblCube> cubes, int texWidth, int texHeight) {
      this.field_78090_t = texWidth;
      this.field_78089_u = texHeight;
      cubes.stream().map(t -> t.create(this)).filter(Objects::nonNull).forEach(this.rootShapes::add);
   }

   void add(AbstractTblModelRenderer r) {
      this.shapeMap.put(r.field_78802_n, r);
   }

   public AbstractTblModelRenderer get(String name) {
      return this.shapeMap.get(name);
   }

   public void render(float scale) {
      this.rootShapes.forEach(t -> t.func_78785_a(scale));
   }

   public AxisAlignedBB getBounds() {
      if (this.bounds == null) {
         this.bounds = Mocap.getSize(this.rootShapes);
      }

      return this.bounds;
   }

   public TblModelBase.CubePairMap findPairsFromSource(TblModelBase source) {
      List<TblModelBase.CubePair> pairs = new ArrayList<>();
      source.rootShapes.forEach(t -> this.findPairs(pairs, t));
      return new TblModelBase.CubePairMap(pairs.toArray(new TblModelBase.CubePair[0]));
   }

   private void findPairs(List<TblModelBase.CubePair> pairs, AbstractTblModelRenderer src) {
      AbstractTblModelRenderer dst = this.get(src.field_78802_n);
      if (dst != null) {
         pairs.add(new TblModelBase.CubePair(src, dst));
      }

      if (src.field_78805_m != null) {
         src.field_78805_m.forEach(t -> this.findPairs(pairs, t));
      }
   }

   public void resetDefaults() {
      this.rootShapes.forEach(AbstractTblModelRenderer::resetDefaults);
   }

   public void func_78088_a(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
      this.render(f5);
   }

   private static class CubePair {
      public final AbstractTblModelRenderer source;
      public final AbstractTblModelRenderer dest;

      public CubePair(AbstractTblModelRenderer source, AbstractTblModelRenderer dest) {
         this.source = source;
         this.dest = dest;
      }

      public void transferState() {
         this.dest.field_78800_c = this.source.field_78800_c;
         this.dest.field_78797_d = this.source.field_78797_d;
         this.dest.field_78798_e = this.source.field_78798_e;
         this.dest.field_78795_f = this.source.field_78795_f;
         this.dest.field_78796_g = this.source.field_78796_g;
         this.dest.field_78808_h = this.source.field_78808_h;
      }

      public void transferStateMirrored() {
         this.dest.field_78800_c = -this.source.field_78800_c;
         this.dest.field_78797_d = this.source.field_78797_d;
         this.dest.field_78798_e = this.source.field_78798_e;
         this.dest.field_78795_f = this.source.field_78795_f;
         this.dest.field_78796_g = -this.source.field_78796_g;
         this.dest.field_78808_h = -this.source.field_78808_h;
      }
   }

   public static class CubePairMap {
      private final TblModelBase.CubePair[] pairs;

      private CubePairMap(TblModelBase.CubePair[] pairs) {
         this.pairs = pairs;
      }

      public void transferState() {
         for (TblModelBase.CubePair pair : this.pairs) {
            pair.transferState();
         }
      }

      public void transferStateMirrored() {
         for (TblModelBase.CubePair pair : this.pairs) {
            pair.transferStateMirrored();
         }
      }
   }
}
