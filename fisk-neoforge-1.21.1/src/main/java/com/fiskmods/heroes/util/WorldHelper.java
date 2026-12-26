package com.fiskmods.heroes.util;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.INonBreathing;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.potion.SHPotions;
import com.fiskmods.heroes.common.world.ModDimensions;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Port fiel de WorldHelper (1.7.10): atmosfera/gravidade das dimensões do mod. */
public class WorldHelper {
   public WorldHelper() {
   }

   // fiel: dimensoes sem atmosfera (Quantum Realm e Lua)
   public static boolean hasAtmosphere(Level level) {
      return !level.dimension().equals(ModDimensions.QUANTUM_REALM) && !level.dimension().equals(ModDimensions.MOON);
   }

   // fiel: dimensoes sem atmosfera (Quantum Realm e Lua)
   public static boolean hasAtmosphere(Entity entity) {
      return !entity.level().dimension().equals(ModDimensions.QUANTUM_REALM) && !entity.level().dimension().equals(ModDimensions.MOON);
   }

   // fiel: fator de gravidade por dimensao (QR 0.25, Lua 0.2, demais 1.0)
   public static float getGravityFactor(Level level) {
      return level.dimension().equals(ModDimensions.QUANTUM_REALM) ? 0.25F : (level.dimension().equals(ModDimensions.MOON) ? 0.2F : 1.0F);
   }

   // fiel: fator de gravidade da entidade (criativo = 1.0)
   public static float getGravityFactor(Entity entity) {
      return entity instanceof Player player && player.getAbilities().instabuild ? 1.0F : getGravityFactor(entity.level());
   }

   // fiel: gravidade extra por dimensao (0.08 compensando o fator)
   public static float getExtraGravity(Level level) {
      float factor = getGravityFactor(level);
      return 0.08F - 0.08F * factor;
   }

   // fiel: gravidade extra da entidade (criativo = 0.0)
   public static float getExtraGravity(Entity entity) {
      return entity instanceof Player player && player.getAbilities().instabuild ? 0.0F : getExtraGravity(entity.level());
   }

   // fiel: respira no vacuo? (undead/golem/INonBreathing/pocao spaceBreathing/propriedade BREATHE_SPACE)
   // NOTA (1.21.1): func_70662_br (MobType.UNDEAD) removido do vanilla -> tag EntityTypeTags.UNDEAD
   public static boolean canBreatheInSpace(LivingEntity entity, HeroIteration iter) {
      return entity.getType().is(EntityTypeTags.UNDEAD)
         || entity instanceof AbstractGolem
         || entity instanceof INonBreathing
         || entity.hasEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(SHPotions.spaceBreathing))
         || Hero.Property.BREATHE_SPACE.test(entity, iter);
   }

   // fiel: caixas colidindo com a entidade na AABB (intangivel usa o hook ASM; demais: blocos)
   public static List<AABB> getCollidingBoundingBoxes(Entity entity, AABB aabb) {
      if (Vars.INTANGIBLE.get(entity)) {
         return ASMHooks.getCollidingBoundingBoxes(entity, aabb);
      }

      List<AABB> list = new ArrayList<>();
      for (net.minecraft.world.phys.shapes.VoxelShape shape : entity.level().getEntityCollisions(entity, aabb)) {
         list.add(shape.bounds());
      }

      return list;
   }

   // fiel: block entities carregados (1.7.10: world.field_147482_g loadedTileEntityList — sem equivalente 1:1 no 1.21.1;
   // acesso real via ChunkEvent/capability na fase 7)
   public static java.util.List<net.minecraft.world.level.block.entity.BlockEntity> getLoadedBlockEntities(net.minecraft.world.level.Level level) {
      return java.util.Collections.emptyList();
   }
}
