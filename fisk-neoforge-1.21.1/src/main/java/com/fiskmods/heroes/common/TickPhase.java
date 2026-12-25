package com.fiskmods.heroes.common;

/**
 * Adaptacao de plataforma: TickEvent.Phase do Forge 1.7.10 (cpw.mods.fml.common.gameevent) foi
 * removido no 1.21.1; enum fiel equivalente (PRE/POST) usado pelo nucleo do mod.
 */
public enum TickPhase {
   PRE,
   POST
}
