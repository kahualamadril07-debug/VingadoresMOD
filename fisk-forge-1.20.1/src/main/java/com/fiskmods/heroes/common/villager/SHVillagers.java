package com.fiskmods.heroes.common.villager;

import net.minecraftforge.fml.registry.VillagerRegistry;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.MapGenStructureIO;

public class SHVillagers {
   public static final ResourceLocation PIZZA_CHEF_TEXTURE = new ResourceLocation("fiskheroes", "textures/entity/villager/pizza_chef.png");
   public static final int PIZZA_CHEF_ID = "ItalyLol".hashCode();

   public SHVillagers() {
   }

   public static void registerCommon() {
      VillagerRegistry.instance().registerVillagerId(PIZZA_CHEF_ID);
      VillagerRegistry.instance().registerVillageTradeHandler(PIZZA_CHEF_ID, VillagerPizzaChef.INSTANCE);
      VillagerRegistry.instance().registerVillageCreationHandler(PizzeriaCreationHandler.INSTANCE);
      MapGenStructureIO.registerStructureComponent(StructurePizzeria.class, "fiskheroes.ViPz");
   }

   @SideOnly(Side.CLIENT)
   public static void registerClient() {
      VillagerRegistry.instance().registerVillagerSkin(PIZZA_CHEF_ID, PIZZA_CHEF_TEXTURE);
   }
}
