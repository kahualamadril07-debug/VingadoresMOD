package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * Port fiel de ArrowRendererManager (1.7.10): registro dos renderizadores
 * por tipo de flecha. NOTA: itens/blocos SRG 1.7.10 mapeados por id estavel
 * (fire_charge/slime_ball/ender_pearl/torch/redstone_torch).
 */
public class ArrowRendererManager {
   public ArrowRendererManager() {
   }

   public static void register() {
      ArrowRenderer.register(ArrowTypeManager.NORMAL, new ArrowRenderer());
      ArrowRenderer.register(ArrowTypeManager.EXPLOSIVE, new ArrowRendererExplosive());
      ArrowRenderer.register(ArrowTypeManager.GRAPPLE, new ArrowRendererGrapplingHook());
      ArrowRenderer.register(ArrowTypeManager.CARROT, new ArrowRendererCarrot());
      ArrowRenderer.register(ArrowTypeManager.FIREWORK, new ArrowRendererFirework());
      ArrowRenderer.register(ArrowTypeManager.CACTUS, new ArrowRendererCactus());
      ArrowRenderer.register(ArrowTypeManager.BOXING_GLOVE, new ArrowRendererBoxingGlove());
      ArrowRenderer.register(ArrowTypeManager.VIAL, new ArrowRendererVial());
      ArrowRenderer.register(ArrowTypeManager.PHANTOM, new ArrowRendererPhantom());
      ArrowRenderer.register(ArrowTypeManager.PUFFERFISH, new ArrowRendererPufferfish(false));
      ArrowRenderer.register(ArrowTypeManager.EXPL_PUFFERF, new ArrowRendererPufferfish(true));
      ArrowRenderer.register(ArrowTypeManager.VINE, new ArrowRendererVine());
      ArrowRenderer.register(ArrowTypeManager.SMOKE_BOMB, new ArrowRendererSmokeBomb());
      ArrowRenderer.register(ArrowTypeManager.EXCESSIVE, new ArrowRendererExcessive());
      ArrowRenderer.register(ArrowTypeManager.GROSS, new ArrowRendererGross());
      ArrowRenderer.register(ArrowTypeManager.GLITCH, new ArrowRendererGlitch());
      ArrowRenderer.register(ArrowTypeManager.DETONATOR, new ArrowRendererDetonator());
      ArrowRenderer.register(ArrowTypeManager.FIREBALL, new ArrowRendererFireball());
      ArrowRenderer.register(ArrowTypeManager.TRIPLE, new ArrowRendererTriple(ArrowTypeManager.NORMAL));
      ArrowRenderer.register(ArrowTypeManager.TRIPLE_EXPL, new ArrowRendererTriple(ArrowTypeManager.EXPLOSIVE));
      ArrowRenderer.register(ArrowTypeManager.FIRE_CHARGE, new ArrowRendererItemBall(new ItemStack(Items.FIRE_CHARGE)));
      ArrowRenderer.register(ArrowTypeManager.SLIME, new ArrowRendererItemBall(new ItemStack(Items.SLIME_BALL)));
      ArrowRenderer.register(ArrowTypeManager.ENDER_PEARL, new ArrowRendererItemBall(new ItemStack(Items.ENDER_PEARL)));
      ArrowRenderer.register(ArrowTypeManager.TORCH, new ArrowRendererTorch(Blocks.TORCH));
      ArrowRenderer.register(ArrowTypeManager.PULSE, new ArrowRendererTorch(Blocks.REDSTONE_TORCH));
      ArrowRenderer.register(ArrowTypeManager.VIBRANIUM, new ArrowRendererTipped("vibranium", false));
      ArrowRenderer.register(ArrowTypeManager.TUTRIDIUM, new ArrowRendererTipped("tutridium", false));
      ArrowRenderer.register(ArrowTypeManager.BLAZE, new ArrowRendererTipped("blaze", true));
   }
}
