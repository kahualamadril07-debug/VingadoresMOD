// Port fiel de ItemGrapplingGun (1.7.10): dispara ganchos; reusar converte hook em par.
// NOTA (1.21.1): procura hooks vivos numa area ao redor do jogador (loadedEntityList nao
// existe); ignoreFrustumCheck/renderDistanceWeight do 1.7 sem equivalente; velocidade via
// shootFromRotation (velocityFactor 4.0 do hook).
package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.entity.projectile.EntityGrapplingHook;
import com.fiskmods.heroes.common.entity.projectile.EntityGrapplingPair;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.ItemUntextured;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class ItemGrapplingGun extends ItemUntextured implements IPunchWeapon {
   public ItemGrapplingGun() {
      super(new net.minecraft.world.item.Item.Properties().durability(256).stacksTo(1));
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      Hero hero = HeroTracker.get(player);
      if (hero != null && hero.hasPermission(player, "USE_GRAPPLING_GUN") && !Vars.GLIDING.get(player)) {
         if (!level.isClientSide()) {
            Entity entity = null;
            AABB area = player.getBoundingBox().inflate(64.0);
            for (Entity e : level.getEntities(player, area)) {
               if (e instanceof EntityGrapplingHook && !(e instanceof EntityGrapplingPair)) {
                  EntityGrapplingHook hook = (EntityGrapplingHook)e;
                  if (hook.isAlive() && hook.getShooter() == player && hook.hookedEntity != null) {
                     entity = new EntityGrapplingPair(SHEntities.GRAPPLING_PAIR.get(), level, player, hook.hookedEntity);
                     hook.discard();
                     break;
                  }
               }
            }

            if (entity == null) {
               EntityGrapplingHook hook = new EntityGrapplingHook(SHEntities.GRAPPLING_HOOK.get(), level);
               hook.setOwner(player);
               hook.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, hook.getVelocityFactor(), 1.0F);
               entity = hook;
            }

            level.addFreshEntity(entity);
         }

         stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
      }

      return InteractionResultHolder.success(stack);
   }

   // fiel: onBlockStartBreak — so quebra bloco no criativo
   public boolean onBlockStartBreak(ItemStack itemstack, int x, int y, int z, Player player) {
      return player.getAbilities().instabuild;
   }
}
