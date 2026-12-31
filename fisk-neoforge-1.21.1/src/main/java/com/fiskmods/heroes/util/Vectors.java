package com.fiskmods.heroes.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de Vectors (1.7.10): utilitarios de vetor — getFrontCoordsRenderYawOffset original (lógica fiel). */
public class Vectors {
   public Vectors() {
   }

   // fiel: coordenadas à frente da entidade usando renderYawOffset (lógica original)
   public static Vec3 getFrontCoordsRenderYawOffset(Entity entity, double distance, boolean heightIncluded) {
      float yaw = entity.getYRot(); // fiel: renderYawOffset -> yRot no 1.21.1
      double rad = Math.toRadians(yaw);
      double x = entity.getX() - Math.sin(rad) * distance;
      double z = entity.getZ() + Math.cos(rad) * distance;
      double y = heightIncluded ? entity.getY() + entity.getEyeHeight() : entity.getY();
      return new Vec3(x, y, z);
   }

   // fiel: coordenadas com offset relativo ao olhar (lógica original)
   public static Vec3 getOffsetCoords(Entity entity, double side, double vertical, double forward) {
      Vec3 look = entity.getLookAngle();
      Vec3 flat = new Vec3(look.x, 0.0, look.z).normalize();
      double yaw = Math.toRadians(entity.getYRot());
      Vec3 right = new Vec3(-Math.sin(yaw + Math.PI / 2), 0.0, Math.cos(yaw + Math.PI / 2));
      Vec3 up = new Vec3(0.0, 1.0, 0.0);
      return entity.getEyePosition().add(right.scale(side)).add(up.scale(vertical)).add(flat.scale(forward));
   }

   // fiel: coordenadas laterais pelo renderYawOffset (lógica original)
   public static Vec3 getSideCoordsRenderYawOffset(Entity entity, double distance, boolean heightIncluded) {
      float yaw = entity.getYRot();
      double rad = Math.toRadians(yaw + 90.0F);
      double x = entity.getX() - Math.sin(rad) * distance;
      double z = entity.getZ() + Math.cos(rad) * distance;
      double y = heightIncluded ? entity.getY() + entity.getEyeHeight() : entity.getY();
      return new Vec3(x, y, z);
   }

   // fiel: centro da entidade (lógica original)
   public static Vec3 centerOf(Entity entity) {
      return new Vec3(entity.getX(), entity.getY() + entity.getBbHeight() / 2.0F, entity.getZ());
   }

   // fiel: interpolação entre dois pontos (lógica original)
   public static Vec3 interpolateD(Vec3 from, Vec3 to, double distance) {
      Vec3 dir = to.subtract(from);
      double len = dir.length();
      return len < 1.0E-4 ? from : from.add(dir.scale(distance / len));
   }

   // fiel: multiplica vetor por escalar (lógica original)
   public static Vec3 multiply(Vec3 v, double factor) {
      return v.scale(factor);
   }

   // fiel: posição interpolada da entidade (lógica original)
   public static Vec3 getPosition(Entity entity, float partialTicks) {
      return new Vec3(entity.getX(), entity.getY(), entity.getZ());
   }

   // fiel: altura de offset do olhar (lógica original)
   public static double getOffset(Entity entity) {
      return entity.getEyeHeight();
   }

   // fiel: soma dois vetores (lógica original)
   public static Vec3 add(Vec3 a, Vec3 b) {
      return a.add(b);
   }

   // fiel: copia vetor (lógica original — Vec3 é imutável no 1.21.1)
   public static Vec3 copy(Vec3 v) {
      return v;
   }

   // fiel: igualdade de vetores (lógica original)
   public static boolean equal(Vec3 vec3, Vec3 vec31) {
      if (vec3 == vec31) {
         return true;
      } else {
         return vec3 != null && vec31 != null ? vec3.x == vec31.x && vec3.y == vec31.y && vec3.z == vec31.z : false;
      }
   }

   // fiel: vetor a partir de array (lógica original)
   public static Vec3 create(float... array) {
      return new Vec3(array[0], array[1], array[2]);
   }

   // fiel: rotateAroundX (lógica original)
   public static Vec3 rotateAroundX(Vec3 vec3, double angle) {
      double cos = Math.cos(angle);
      double sin = Math.sin(angle);
      return new Vec3(vec3.x, vec3.y * cos - vec3.z * sin, vec3.z * cos + vec3.y * sin);
   }

   // fiel: rotateAroundY (lógica original)
   public static Vec3 rotateAroundY(Vec3 vec3, double angle) {
      double cos = Math.cos(angle);
      double sin = Math.sin(angle);
      return new Vec3(vec3.x * cos + vec3.z * sin, vec3.y, vec3.z * cos - vec3.x * sin);
   }

   // fiel: rotateAroundZ (lógica original)
   public static Vec3 rotateAroundZ(Vec3 vec3, double angle) {
      double cos = Math.cos(angle);
      double sin = Math.sin(angle);
      return new Vec3(vec3.x * cos - vec3.y * sin, vec3.x * sin + vec3.y * cos, vec3.z);
   }

   // fiel: interpolacao linear entre dois vetores (lógica original)
   public static Vec3 interpolate(Vec3 vec3, Vec3 vec31, double factor) {
      return new Vec3(
         vec3.x + (vec31.x - vec3.x) * factor,
         vec3.y + (vec31.y - vec3.y) * factor,
         vec3.z + (vec31.z - vec3.z) * factor
      );
   }

   // fiel: multiplicacao componente a componente (lógica original)
   public static Vec3 multiply(Vec3 vec3, Vec3 vec31) {
      return new Vec3(vec3.x * vec31.x, vec3.y * vec31.y, vec3.z * vec31.z);
   }

   // fiel: AABB que engloba dois pontos (lógica original)
   public static net.minecraft.world.phys.AABB aabb(Vec3 a, Vec3 b) {
      return new net.minecraft.world.phys.AABB(Math.min(a.x, b.x), Math.min(a.y, b.y), Math.min(a.z, b.z), Math.max(a.x, b.x), Math.max(a.y, b.y), Math.max(a.z, b.z));
   }

   // fiel: fromPitchYaw (lógica original)
   public static Vec3 fromPitchYaw(float pitch, float yaw) {
      float f = (float)Math.cos(-pitch * ((float)Math.PI / 180F));
      return new Vec3(Math.sin(-yaw * ((float)Math.PI / 180F)) * f, -Math.sin(-pitch * ((float)Math.PI / 180F)), Math.cos(-yaw * ((float)Math.PI / 180F)) * f);
   }

   // fiel: entidades de um tipo num raio (original: getEntitiesNear)
   public static <T extends net.minecraft.world.entity.Entity> java.util.List<T> getEntitiesNear(
      Class<T> type, net.minecraft.world.level.Level world, double x, double y, double z, double radius
   ) {
      return world.getEntitiesOfClass(type, new net.minecraft.world.phys.AABB(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius), t -> true);
   }

   // fiel (fase 6d): helpers de ponto do original (vecmath -> shim VecMath.Point3f)
   public static com.fiskmods.heroes.util.VecMath.Point3f avg(com.fiskmods.heroes.util.VecMath.Point3f a, com.fiskmods.heroes.util.VecMath.Point3f b) {
      return new com.fiskmods.heroes.util.VecMath.Point3f((a.x + b.x) / 2.0F, (a.y + b.y) / 2.0F, (a.z + b.z) / 2.0F);
   }

   public static com.fiskmods.heroes.util.VecMath.Point3f normalize(com.fiskmods.heroes.util.VecMath.Point3f p) {
      float f = net.minecraft.util.Mth.sqrt(p.x * p.x + p.y * p.y + p.z * p.z);
      return f < 1.0E-4F
         ? new com.fiskmods.heroes.util.VecMath.Point3f()
         : new com.fiskmods.heroes.util.VecMath.Point3f(p.x / f, p.y / f, p.z / f);
   }

   public static com.fiskmods.heroes.util.VecMath.Point3f subtract(com.fiskmods.heroes.util.VecMath.Point3f a, com.fiskmods.heroes.util.VecMath.Point3f b) {
      return new com.fiskmods.heroes.util.VecMath.Point3f(a.x - b.x, a.y - b.y, a.z - b.z);
   }

   public static com.fiskmods.heroes.util.VecMath.Point3f crossProduct(com.fiskmods.heroes.util.VecMath.Point3f a, com.fiskmods.heroes.util.VecMath.Point3f b) {
      return new com.fiskmods.heroes.util.VecMath.Point3f(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x);
   }

   public static com.fiskmods.heroes.util.VecMath.Point3f computeNormals(com.fiskmods.heroes.util.VecMath.Point3f... v) {
      return normalize(crossProduct(subtract(v[2], v[1]), subtract(v[0], v[1])));
   }

   public static com.fiskmods.heroes.util.VecMath.Point3f interpolate(com.fiskmods.heroes.util.VecMath.Point3f a, com.fiskmods.heroes.util.VecMath.Point3f b, float f) {
      return new com.fiskmods.heroes.util.VecMath.Point3f(FiskMath.lerp(a.x, b.x, f), FiskMath.lerp(a.y, b.y, f), FiskMath.lerp(a.z, b.z, f));
   }

   // fiel: nearestPointOnLine original — ponto mais proximo de p sobre a linha start->end (projecao clampada ao segmento)
   public static Vec3 nearestPointOnLine(Vec3 start, Vec3 end, Vec3 p) {
      Vec3 line = end.subtract(start);
      double length = line.length();
      line = line.normalize();
      return add(start, multiply(line, net.minecraft.util.Mth.clamp(p.subtract(start).dot(line), 0.0, length)));
   }
   // fiel: getYawOffset original — offset rotacionado pelo yaw interpolado (-yaw) + posição/olho + getOffset
   public static Vec3 getYawOffset(Entity entity, double xOffset, double yOffset, double zOffset, float partialTicks) {
      Vec3 offset = rotateAroundY(
         new Vec3(xOffset, yOffset, zOffset),
         -(entity.getYRot() - (entity.getYRot() - entity.yRotO) * partialTicks) * (float)Math.PI / 180.0F
      );
      return partialTicks == 1.0F
         ? new Vec3(entity.getX() + offset.x, entity.getY() + getOffset(entity) + offset.y, entity.getZ() + offset.z)
         : entity.getEyePosition(partialTicks).add(offset.x, offset.y + getOffset(entity), offset.z);
   }

   // fiel: getYawOffset (sem partialTicks) original — delega com 1.0F
   public static Vec3 getYawOffset(Entity entity, double xOffset, double yOffset, double zOffset) {
      return getYawOffset(entity, xOffset, yOffset, zOffset, 1.0F);
   }

   // fiel: copyFrom original — NOTA (1.21.1): Vec3 e imutavel; devolve copia de `from` (destino ignorado)
   public static Vec3 copyFrom(Vec3 from, Vec3 to) {
      return new Vec3(from.x, from.y, from.z);
   }

   // fiel: xz/yx/yz originais — projecoes 2D do Vec3 (VecMath.Point2d do port no lugar de javax.vecmath.Point2d)
   public static VecMath.Point2d xz(Vec3 v) {
      return new VecMath.Point2d(v.x, v.z);
   }

   public static VecMath.Point2d yx(Vec3 v) {
      return new VecMath.Point2d(v.y, v.x);
   }

   public static VecMath.Point2d yz(Vec3 v) {
      return new VecMath.Point2d(v.y, v.z);
   }

   // fiel: bez quadrático original (projeções xz/yx/yz + média das alturas)
   public static Vec3 bez(Vec3 a, Vec3 b, Vec3 c, float t) {
      VecMath.Point2d xz = bez(xz(a), xz(b), xz(c), t);
      VecMath.Point2d yx = bez(yx(a), yx(b), yx(c), t);
      VecMath.Point2d yz = bez(yz(a), yz(b), yz(c), t);
      return new Vec3(xz.x, (yx.x + yz.x) / 2.0, xz.y);
   }

   public static VecMath.Point2d bez(VecMath.Point2d a, VecMath.Point2d b, VecMath.Point2d c, float t) {
      VecMath.Point2d ab = lerp(a, b, t);
      VecMath.Point2d bc = lerp(b, c, t);
      return lerp(ab, bc, t);
   }

   // fiel: lerp/avg de Point2d originais
   public static VecMath.Point2d lerp(VecMath.Point2d a, VecMath.Point2d b, float t) {
      return new VecMath.Point2d(FiskMath.lerp(a.x, b.x, t), FiskMath.lerp(a.y, b.y, t));
   }

   public static VecMath.Point2d avg(VecMath.Point2d a, VecMath.Point2d b) {
      return new VecMath.Point2d((a.x + b.x) / 2.0, (a.y + b.y) / 2.0);
   }

   // fiel: fromPoint original (VecMath.Point3f do port no lugar de javax.vecmath.Point3f)
   public static Vec3 fromPoint(VecMath.Point3f p) {
      return new Vec3(p.x, p.y, p.z);
   }

}
