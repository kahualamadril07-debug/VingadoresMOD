// NOTA (1.21.1): substituto local do cpw.mods.fml.common.gameevent.TickEvent.Phase
// do 1.7.10 — o NeoForge nao expoe START/END genericos; o lote de handlers
// de tick do cliente liga os eventos reais (Pre/Post) a este enum.
package com.fiskmods.heroes.client.pack.js.hero;

public enum Phase {
   START,
   END
}
