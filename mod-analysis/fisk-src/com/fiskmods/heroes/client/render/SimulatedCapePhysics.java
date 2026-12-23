package com.fiskmods.heroes.client.render;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class SimulatedCapePhysics {
   public static SimulatedCapePhysics.CapeGrid grid = new SimulatedCapePhysics.CapeGrid();

   public SimulatedCapePhysics() {
   }

   public static void tick(Entity entity) {
      if (GuiScreen.func_146271_m()) {
         grid.init(10, 10, 1.0F);
      }

      float DAMPING = -0.5F;
      float m = 1000.0F / grid.verts.size();
      float g = 0.1F;
      double stiffness = 2.99;

      for (SimulatedCapePhysics.Vert v : grid.verts.values()) {
         v.vel = v.prevPos.func_72444_a(v.pos);
         Vectors.copyFrom(v.pos, v.prevPos);
         Vec3 F = Vec3.func_72443_a(0.0, 0.0, 0.0);
         F.field_72448_b = g * m;
         F = Vectors.add(F, Vectors.multiply(v.vel, DAMPING));
         float t = (Minecraft.func_71410_x().field_71439_g.field_70173_aa + ClientRenderHandler.renderTick) / 200.0F;
         float f = 0.3F;
         Vec3 m1 = SHClientUtils.getMotion(Minecraft.func_71410_x().field_71439_g);
         m1.func_72442_b(
            (float)Math.toRadians(
               SHRenderHelper.interpolate(Minecraft.func_71410_x().field_71439_g.field_70761_aq, Minecraft.func_71410_x().field_71439_g.field_70760_ar)
            )
         );
         F.field_72450_a = F.field_72450_a - m1.field_72450_a * 3.0;
         F.field_72448_b = F.field_72448_b + m1.field_72448_b * 3.0;
         F.field_72449_c = F.field_72449_c + m1.field_72449_c * 3.0;
         v.acc = F;
      }

      for (SimulatedCapePhysics.Spring s : grid.springs) {
         double K = stiffness;
         double F = K * (s.length - s.getDist());
         if (s.a.pinned || s.b.pinned) {
            F *= 2.0;
         }

         Vec3 Fvec = Vectors.multiply(s.delta(), F / s.getDist());
         s.a.acc = Vectors.add(s.a.acc, Fvec);
         s.b.acc = Fvec.func_72444_a(s.b.acc);
      }

      for (SimulatedCapePhysics.Vert v : grid.verts.values()) {
         v.acc = Vectors.multiply(v.acc, 1.0F / m);
         v.vel = Vectors.add(v.vel, v.acc);
         if (!v.pinned) {
            v.pos = Vectors.add(v.pos, v.vel);
         }
      }
   }

   public static Vec3 restrictMotion(double posX, double posY, double posZ, double x, double y, double z, double stiffness, double dist) {
      double dx = posX - x;
      double dy = posY - y;
      double dz = posZ - z;
      double d = dx * dx + dy * dy + dz * dz;
      Vec3 v = Vec3.func_72443_a(dx, dy, dz).func_72432_b();
      return Vectors.multiply(v, (Math.sqrt(d) - dist) * stiffness);
   }

   public static void renderCape(
      HeroRendererJS renderer,
      ModelBipedMultiLayer model,
      ModelRenderer r,
      Entity entity,
      int pass,
      MultiTexture texture,
      BodyPart anchor,
      float unfold,
      float length,
      boolean wide
   ) {
      Tessellator tessellator = Tessellator.field_78398_a;
      int texWidth = wide ? 16 : 14;
      float quality = 1.0F;
      float segments = 200.0F * quality;
      float width = texWidth * 0.0625F;
      float l = length * 0.0625F / segments;
      float f13 = length / 32.0F;
      float f14 = texWidth / 64.0F;
      float scale = Vars.SCALE.interpolate(entity);
      GL11.glPushMatrix();
      r.func_78794_c(0.0625F);
      GL11.glTranslatef(0.0F, -0.02F, 0.1575F);
      GL11.glRotatef(10.0F, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(0.1F, 0.1F, 0.1F);
      GL11.glDisable(3553);
      tessellator.func_78382_b();

      for (SimulatedCapePhysics.Face face : grid.faces) {
         tessellator.func_78378_d(face.hashCode());

         for (SimulatedCapePhysics.Vert v : face.verts) {
            tessellator.func_78377_a(v.pos.field_72450_a, v.pos.field_72448_b, v.pos.field_72449_c);
         }
      }

      tessellator.func_78381_a();

      for (SimulatedCapePhysics.Spring s : grid.springs) {
         tessellator.func_78371_b(3);
         tessellator.func_78378_d(s.hashCode());
         tessellator.func_78377_a(s.a.pos.field_72450_a, s.a.pos.field_72448_b, s.a.pos.field_72449_c + 0.02F);
         tessellator.func_78377_a(s.b.pos.field_72450_a, s.b.pos.field_72448_b, s.b.pos.field_72449_c + 0.02F);
         tessellator.func_78381_a();
      }

      GL11.glEnable(3553);
      GL11.glPopMatrix();
   }

   public static class CapeGrid {
      private Set<SimulatedCapePhysics.Face> faces = new HashSet<>();
      private Map<Long, SimulatedCapePhysics.Vert> verts = new HashMap<>();
      private Set<SimulatedCapePhysics.Spring> springs = new HashSet<>();

      public CapeGrid() {
         this.init(8, 8, 0.1F);
      }

      public void init(int w, int h, float d) {
         this.faces.clear();
         this.verts.clear();
         this.springs.clear();

         for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
               SimulatedCapePhysics.Vert v = this.vert(x, y, w, d);
               if (x > 0 && y > 0) {
                  this.faces.add(new SimulatedCapePhysics.Face(this.vert(x - 1, y, w, d), v, this.vert(x, y - 1, w, d), this.vert(x - 1, y - 1, w, d)));
               }

               if (x + 1 < w) {
                  this.springs.add(new SimulatedCapePhysics.Spring(v, this.vert(x + 1, y, w, d)));
                  if (y + 1 < h) {
                     this.springs.add(new SimulatedCapePhysics.Spring(v, this.vert(x + 1, y + 1, w, d)));
                     this.springs.add(new SimulatedCapePhysics.Spring(this.vert(x + 1, y, w, d), this.vert(x, y + 1, w, d)));
                  }

                  if (x + 2 < w) {
                     this.springs.add(new SimulatedCapePhysics.Spring(v, this.vert(x + 2, y, w, d)));
                  }
               }

               if (y + 1 < h) {
                  this.springs.add(new SimulatedCapePhysics.Spring(v, this.vert(x, y + 1, w, d)));
                  if (y + 2 < h) {
                     this.springs.add(new SimulatedCapePhysics.Spring(v, this.vert(x, y + 2, w, d)));
                  }
               }
            }
         }
      }

      public SimulatedCapePhysics.Vert vert(long x, long y, int w, float d) {
         return this.verts.computeIfAbsent(x | y << 32, k -> {
            SimulatedCapePhysics.Vert v = new SimulatedCapePhysics.Vert((int)x, (int)y, d);
            v.pinned = y == 0L && (x == 0L || x == w - 1);
            v.pos.field_72450_a -= (w - 1) / 2.0F;
            v.prevPos.field_72450_a = v.pos.field_72450_a;
            return v;
         });
      }
   }

   public static class Face {
      public final SimulatedCapePhysics.Vert[] verts;

      public Face(SimulatedCapePhysics.Vert... verts) {
         this.verts = verts;
      }
   }

   public static class Spring {
      public final SimulatedCapePhysics.Vert a;
      public final SimulatedCapePhysics.Vert b;
      public final float length;

      public Spring(SimulatedCapePhysics.Vert a, SimulatedCapePhysics.Vert b) {
         this.a = a;
         this.b = b;
         this.length = this.getDist();
         a.siblings.put(b, this);
         b.siblings.put(a, this);
      }

      public Vec3 delta() {
         return this.b.pos.func_72444_a(this.a.pos);
      }

      public float getDist() {
         return (float)this.delta().func_72433_c();
      }
   }

   public static class Vert {
      public final int posX;
      public final int posY;
      public Vec3 pos;
      public Vec3 prevPos;
      public Vec3 vel;
      public Vec3 acc;
      public boolean pinned;
      public Map<SimulatedCapePhysics.Vert, SimulatedCapePhysics.Spring> siblings = new HashMap<>();

      public Vert(int x, int y, float d) {
         this.pos = Vec3.func_72443_a(x * d, y * d, 0.0);
         this.prevPos = Vectors.copy(this.pos);
         this.vel = Vec3.func_72443_a(0.0, 0.0, 0.0);
         this.acc = Vec3.func_72443_a(0.0, 0.0, 0.0);
         this.posX = x;
         this.posY = y;
      }

      public void tick() {
      }
   }
}
