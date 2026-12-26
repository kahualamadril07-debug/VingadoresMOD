// Port fiel do original 1.7.10 (Fase 6c) - ponte de acesso (pacote) aos membros package-private dos holders.
// NOTA (1.21.1): JSHeroRenderer entra no lote JS — unbind recebe o
// Consumer<InitializableResource> direto; bindIcons devolve
// TextureAtlasSprite[] (IIcon nao existe mais).
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.WingPair;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.pack.js.mesh.MeshResolution;
import com.fiskmods.heroes.client.pack.js.mesh.MeshVertex;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import com.fiskmods.heroes.util.VecMath.Point3f;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class HolderAccess {
   public HolderAccess() {
   }

   public static void init(InitializableResource resource) {
      resource.init = true;
   }

   public static void load(LoadableResource resource, ResourceManager manager) throws IOException {
      resource.load(manager);
   }

   public static void tick(TickableResource resource, LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      resource.tick(entity, iter, slot, phase);
   }

   public static <T> T get(ResourceHolder<T> resource) {
      return resource.value;
   }

   public static TblModelBase getModel(ModelHolder model, boolean mirrored) {
      return model.get(mirrored);
   }

   public static TblModelBase getModel(ModelHolder model) {
      return getModel(model, false);
   }

   // NOTA (1.21.1): o render(tbl) do 1.7 era GL imediato (scale); o port
   // emite via VertexConsumer — pose/buffers entram na assinatura
   public static void render(
      ModelHolder model, boolean mirrored, PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color, float scale
   ) {
      model.render(mirrored, pose, consumer, packedLight, packedOverlay, color, scale);
   }

   public static void prime(ModelHolder model, Entity entity, boolean mirrored) {
      model.prime(entity, mirrored);
   }

   public static void prime(ModelHolder model, Entity entity) {
      prime(model, entity, false);
   }

   public static void apply(ModelHolder model, boolean mirrored) {
      model.apply(mirrored);
   }

   public static void apply(ModelHolder model) {
      apply(model, false);
   }

   public static void primeAndApply(ModelHolder model, Entity entity) {
      model.primeAndApply(entity);
   }

   public static boolean shouldMirror(ModelHolder model) {
      return model.generateMirror;
   }

   public static boolean isActive(AnimationHolder anim, Entity entity) {
      return anim.predicate == null || anim.predicate.test(entity);
   }

   public static float[] getData(AnimationHolder anim, Entity entity) {
      return anim.getData(entity);
   }

   public static void setData(ModelAnimationHolder anim, BiConsumer<Entity, DataLoader> func) {
      anim.data = func;
   }

   public static BodyPart getAnchor(BeamConstlnHolder.Beam beam) {
      return beam.anchor;
   }

   public static Point3f getOffset(BeamConstlnHolder.Beam beam, boolean fp) {
      return beam.getOffset(fp);
   }

   public static List<BeamConstlnHolder.Beam> getBeams(BeamConstlnHolder constln) {
      return constln.beams;
   }

   public static void setAnchor(BeamConstlnHolder.Beam beam, BodyPart part) {
      beam.anchor = part;
   }

   public static List<ShapeHolder.Line> getLines(ShapeHolder shape) {
      return shape.lines;
   }

   public static TextureAtlasSprite[] bindIcons(IconHolder icon) {
      return icon.bind();
   }

   public static BodyPart getPart(AnchorHolder anchor) {
      return anchor.bodyPart;
   }

   public static void postRender(AnchorHolder anchor, boolean mirrored, float scale) {
      anchor.postRender(mirrored, scale, GLProxy.RENDER);
   }

   public static void postRender(AnchorHolder anchor, boolean mirrored, float scale, Matrix m) {
      anchor.postRender(mirrored, scale, m);
   }

   public static void primeAndApply(AnchorHolder anchor, Entity entity) {
      if (!anchor.shouldIgnoreAnchor() && anchor.offset != null) {
         anchor.offset.modelHolder.primeAndApply(entity);
      }
   }

   public static AnimationHolder getRandom(AnimationEventHolder event, Entity entity) {
      return event.getRandom(entity);
   }

   public static Set<AnimationHolder> getAnimations(AnimationEventHolder event) {
      return event.animations.keySet();
   }

   // NOTA: assinatura original unbind(AnimationEventHolder, JSHeroRenderer) —
   // JSHeroRenderer entra no lote JS; aqui o Consumer de desvinculo direto
   public static void unbind(AnimationEventHolder event, Consumer<InitializableResource> unbind) {
      if (event != null) {
         event.unbind(unbind);
      }
   }

   public static void addDependant(AnimationHolder value) {
      value.dependants++;
   }

   public static MeshVertex apply(MeshHolder mesh, float x, float y, float width, float length) {
      return mesh.apply(new MeshVertex(), x, y, width, length);
   }

   public static void loadData(MeshHolder mesh, Entity entity, float width, float length, MeshResolution res) {
      mesh.loadData(JSEntity.wrap(entity), width, length, res);
   }

   public static void primeAndApply(WingAnimationHolder animation, Entity entity, WingPair pair) {
      animation.prime(entity).apply(pair);
   }

   public static void load(WingAnimationHolder animation, ResourceManager manager) throws IOException {
      animation.load(manager);
   }

   public static void primeAndPostRender(CubeOffset offset, Entity entity, boolean mirrored, float scale, GLProxy gl) {
      if (offset.modelHolder != null) {
         primeAndApply(offset.modelHolder, entity);
      }

      offset.postRender(mirrored, false, scale, gl);
   }
}
