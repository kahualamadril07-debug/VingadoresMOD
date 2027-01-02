package com.fiskmods.fisktag.client.render.weapon;

import com.fiskmods.heroes.client.pack.js.hero.BeamConstlnHolder;
import com.fiskmods.heroes.client.pack.js.hero.BeamRendererHolder;
import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.common.Triple;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de WeaponBeamRenderProp (fisktag 1.7.10): propriedade de beam do renderer de arma. */
@Accessor("JS Renderer Resources")
public class WeaponBeamRenderProp {
   public CachedColor color = new CachedColor();
   protected BeamConstlnHolder constlnHolder;
   protected BeamRendererHolder rendererHolder;
   Predicate<Entity> predicate;

   public WeaponBeamRenderProp() {
   }

   @Accessor.ParamNames("constln")
   @Accessor.ParamDescs("The beam constellation resource object")
   @Accessor.Desc("Sets the beam constellation to use when rendering this beam.")
   public WeaponBeamRenderProp setConstellation(BeamConstlnHolder obj) {
      this.constlnHolder = obj;
      return this;
   }

   @Accessor.ParamNames("beamRenderer")
   @Accessor.ParamDescs("The beam renderer resource object")
   @Accessor.Desc("Sets the beam renderer to use when rendering this beam.")
   public WeaponBeamRenderProp setRenderer(BeamRendererHolder obj) {
      this.rendererHolder = obj;
      return this;
   }

   @Accessor.ParamType("function(JSEntity): returns Boolean")
   @Accessor.ParamNames("func")
   @Accessor.Desc("Sets the condition under which this property is enabled. By default, the condition is always true.")
   public WeaponBeamRenderProp setCondition(Function<JSEntity, Boolean> func) {
      this.predicate = t -> func.apply(JSEntity.wrap(t));
      return this;
   }

   boolean isActive(Entity entity) {
      return this.predicate == null || this.predicate.test(entity);
   }

   Triple<List<BeamConstlnHolder.Beam>, JsonBeam, Vec3> toRenderData() {
      List<BeamConstlnHolder.Beam> beams = this.constlnHolder != null ? HolderAccess.getBeams(this.constlnHolder) : null;
      JsonBeam type = this.rendererHolder != null ? HolderAccess.get(this.rendererHolder) : null;
      return Triple.of(beams, type, this.color.toVector());
   }
}
