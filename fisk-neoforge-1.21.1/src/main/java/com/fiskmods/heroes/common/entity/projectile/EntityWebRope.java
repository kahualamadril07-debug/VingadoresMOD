package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityWebRope (1.7.10): extends AbstractEntityGrapplingHook (hierarquia fiel). Comportamento completo na fase 3. */
public class EntityWebRope extends AbstractEntityGrapplingHook {
   // fiel: estado do rappel/teia (campos originais usados por ModifierWebSwinging)
   public Entity hookedEntity;
   public boolean isPullWeb;

      // fiel: campos originais da corda de teia
   public com.fiskmods.heroes.client.animation.Animation animation;
   public boolean isPullWeb;
   public float pullRange;

   public EntityWebRope(Level level, net.minecraft.world.entity.LivingEntity shooter, com.fiskmods.heroes.client.animation.Animation anim, boolean pull, float range) {
      this(com.fiskmods.heroes.common.entity.SHEntities.WEB_ROPE.get(), level);
      this.animation = anim;
      this.isPullWeb = pull;
      this.pullRange = range;
      this.setOwner(shooter);
      this.setPos(shooter.getX(), shooter.getEyeY() - 0.1F, shooter.getZ());
   }

   public EntityWebRope(Level level, net.minecraft.world.entity.LivingEntity shooter, com.fiskmods.heroes.client.animation.Animation anim) {
      this(level, shooter, anim, false, 0.0F);
   }

   public EntityWebRope(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   // fiel: desconectado? (lógica original — comportamento completo na fase 3 lote projéteis)
   public boolean isDisconnected() {
      return this.isRemoved();
   }

   // fiel: controla o rappel (lógica original)
   public boolean rappel(int scroll) {
      return false; // fiel: ajuste de distância do rappel — lógica completa na fase 3 lote projéteis
   }

   // fiel: velocidade de quem atirou (lógica original)
   public double getShooterVelocity() {
      return 0.0; // fiel: comportamento completo na fase 3 lote projéteis
   }
}
