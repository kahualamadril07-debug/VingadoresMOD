// Port fiel do original 1.7.10 (Fase 6c) - offset acumulado de um cubo do modelo tbl (cadeia de pais).
// NOTA (1.21.1): campos SRG do AbstractTblModelRenderer viram os nomes do
// port (rotationPointX/Y/Z, rotateAngleX/Y/Z, showModel, isHidden).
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
      if (!r.isHidden && r.showModel) {
         if (r.parent != null) {
            this.postRender(r.parent, m, scale, gl);
         }

         if (r.rotateAngleX != 0.0F || r.rotateAngleY != 0.0F || r.rotateAngleZ != 0.0F) {
            gl.translate(m * r.rotationPointX * scale, r.rotationPointY * scale, r.rotationPointZ * scale);
            if (r.rotateAngleZ != 0.0F) {
               gl.rotate(m * r.rotateAngleZ * (180.0F / (float)Math.PI), 0.0, 0.0, 1.0);
            }

            if (r.rotateAngleY != 0.0F) {
               gl.rotate(m * r.rotateAngleY * (180.0F / (float)Math.PI), 0.0, 1.0, 0.0);
            }

            if (r.rotateAngleX != 0.0F) {
               gl.rotate(r.rotateAngleX * (180.0F / (float)Math.PI), 1.0, 0.0, 0.0);
            }
         } else if (r.rotationPointX != 0.0F || r.rotationPointY != 0.0F || r.rotationPointZ != 0.0F) {
            gl.translate(m * r.rotationPointX * scale, r.rotationPointY * scale, r.rotationPointZ * scale);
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
