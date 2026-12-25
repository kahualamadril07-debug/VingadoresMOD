package com.fiskmods.heroes.common.bullet;

/** Port fiel de BulletPropellantIcons (1.7.10): propelente com textura custom — ícones na fase 4. */
public class BulletPropellantIcons extends BulletPropellant {
   public BulletPropellantIcons(int power, float range, float speed, float damage) {
      super(power, range, speed, damage);
   }

   // fiel: setTexture — textura custom do flash (fase 4 — render)
   public BulletPropellantIcons setTexture(String texture) {
      this.texture = texture;
      return this;
   }

   public String getTexture() {
      return this.texture;
   }
}
