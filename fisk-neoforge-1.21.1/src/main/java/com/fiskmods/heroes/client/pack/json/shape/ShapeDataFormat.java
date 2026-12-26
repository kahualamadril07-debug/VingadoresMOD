// Port fiel do original 1.7.10 (Fase 6k) - enum de formatos de shape.
package com.fiskmods.heroes.client.pack.json.shape;

public enum ShapeDataFormat {
   CIRCLES(ShapeFormatCircles.INSTANCE),
   LINES(ShapeFormatLines.INSTANCE),
   WIREFRAME(ShapeFormatWireframe.INSTANCE);

   public final IShapeFormat format;

   ShapeDataFormat(IShapeFormat format) {
      this.format = format;
   }
}
