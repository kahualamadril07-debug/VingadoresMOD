package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * Port fiel-adaptado (integração NeoForge 1.21.1): atributos das entidades mob do mod
 * (1.7.10 registrava via EntityLiving.getSharedAttributes no ctor — 1.21.1 exige evento).
 */
@EventBusSubscriber(modid = FiskHeroes.MODID)
public class SHEntityAttributes {
   @SubscribeEvent
   public static void onAttributes(EntityAttributeCreationEvent event) {
      event.put(SHEntities.CACTUS.get(), EntityCactus.createAttributes().build());
      event.put(SHEntities.CREETLE.get(), EntityCreetle.createAttributes().build());
      event.put(SHEntities.ILLUSION_DRONE.get(), EntityIllusionDrone.createAttributes().build());
   }
}
