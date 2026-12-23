package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.pack.json.model.AbstractTblModelRenderer;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.mapper.Accessor;

@Accessor("JS Renderer Resources")
public class CubeOffset {
   final ModelHolder modelHolder;
   private final String name;
   private final String nameMirror;
   private AbstractTblModelRenderer cube;
   private AbstractTblModelRenderer cubeMirror;

   public CubeOffset(ModelHolder modelHolder, String name, String nameMirror) {
      this.modelHolder = modelHolder;
      this.name = name;
      this.nameMirror = nameMirror;
   }

   void postRender(boolean isMirrored, boolean isFlipped, float scale, GLProxy gl) {
      AbstractTblModelRenderer r = isMirrored && this.cubeMirror != null ? this.cubeMirror : this.cube;
      if (r != null) {
         if (!isMirrored || !isFlipped) {
            this.postRender(r, 1, scale, gl);
         } else if (this.modelHolder.generateMirror) {
            this.postRender(r, -1, scale, gl);
         } else {
            gl.rotate(180.0, 0.0, 1.0, 0.0);
            this.postRender(r, 1, scale, gl);
            gl.rotate(-180.0, 0.0, 1.0, 0.0);
         }
      }
   }

   private void postRender(AbstractTblModelRenderer r, int m, float scale, GLProxy gl) {
      if (!r.field_78807_k && r.field_78806_j) {
         if (r.parent != null) {
            this.postRender(r.parent, m, scale, gl);
         }

         if (r.field_78795_f != 0.0F || r.field_78796_g != 0.0F || r.field_78808_h != 0.0F) {
            gl.translate(m * r.field_78800_c * scale, r.field_78797_d * scale, r.field_78798_e * scale);
            if (r.field_78808_h != 0.0F) {
               gl.rotate(m * r.field_78808_h * (180.0F / (float)Math.PI), 0.0, 0.0, 1.0);
            }

            if (r.field_78796_g != 0.0F) {
               gl.rotate(m * r.field_78796_g * (180.0F / (float)Math.PI), 0.0, 1.0, 0.0);
            }

            if (r.field_78795_f != 0.0F) {
               gl.rotate(r.field_78795_f * (180.0F / (float)Math.PI), 1.0, 0.0, 0.0);
            }
         } else if (r.field_78800_c != 0.0F || r.field_78797_d != 0.0F || r.field_78798_e != 0.0F) {
            gl.translate(m * r.field_78800_c * scale, r.field_78797_d * scale, r.field_78798_e * scale);
         }
      }
   }

   void setup(TblModelBase model) {
      this.cube = model.get(this.name);
      if (this.nameMirror != null) {
         this.cubeMirror = model.get(this.nameMirror);
      }
   }
}
