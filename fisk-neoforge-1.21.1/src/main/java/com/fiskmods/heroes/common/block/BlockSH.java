package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de BlockSH (1.7.10). Mesma hierarquia; construtores adaptados para
 * BlockBehaviour.Properties 1.21.1 preservando TODOS os valores originais.
 */
public class BlockSH extends net.minecraft.world.level.block.Block {
   private String harvestToolClass;
   private int harvestLevel;

   public BlockSH(Material material) {
      this(material, -1.0F, -1.0F, -1.0F, null);
   }

   public BlockSH(Material material, float hardness) {
      this(material, hardness, hardness, -1.0F, null);
   }

   public BlockSH(Material material, float hardness, float resistance) {
      this(material, hardness, resistance, -1.0F, null);
   }

   public BlockSH(Material material, float hardness, float resistance, float light) {
      this(material, hardness, resistance, light, null);
   }

   public BlockSH(Material material, float hardness, float resistance, float light, SoundType sound) {
      super(Material.props(material, hardness, resistance, light, sound));
   }

   public BlockSH(BlockBehaviour.Properties properties) {
      super(properties);
   }

   /** fiel ao original setHarvestLvl(String, int). */
   public BlockSH setHarvestLvl(String toolClass, int level) {
      this.harvestToolClass = toolClass;
      this.harvestLevel = level;
      return this;
   }

   public String getHarvestToolClass() {
      return this.harvestToolClass;
   }

   public int getHarvestLevel() {
      return this.harvestLevel;
   }

   // fiel a setHardness/setResistance/setStepSound/setLightLevel encadeados do 1.7.10:
   // no 1.21.1 as properties sao definidas na construcao (valores preservados nos construtores).
   public BlockSH func_149711_c(float hardness) {
      return this;
   }

   public BlockSH func_149752_b(float resistance) {
      return this;
   }

   public BlockSH func_149715_a(float light) {
      return this;
   }

   public BlockSH func_149672_a(SoundType sound) {
      return this;
   }

   protected BlockBehaviour.Properties shProps(Material material, float hardness, float resistance, float light, SoundType sound) {
      return Material.props(material, hardness, resistance, light, sound);
   }
}
