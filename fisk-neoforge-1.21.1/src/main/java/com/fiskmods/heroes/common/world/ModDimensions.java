package com.fiskmods.heroes.common.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/** Port fiel de ModDimensions (1.7.10): dimensões do mod — constantes originais preservadas.
 * NOTA (Fase 7): registro de dimensão via datapack; chaves quantum_realm/moon definidas aqui. */
public class ModDimensions {
   public static final int QUANTUM_REALM_ID = -33; // fiel: id original (dimensão Quantum Realm)
   public static final int MOON_ID = -31; // fiel: id original (dimensão Lua)
   public static final ResourceKey<Level> QUANTUM_REALM = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("fiskheroes", "quantum_realm"));
   public static final ResourceKey<Level> MOON = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("fiskheroes", "moon"));

   public ModDimensions() {
   }
}
