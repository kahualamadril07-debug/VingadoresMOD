// Port do original 1.7.10 (Fase 6g) - registro de renderers de equipamento.
// NOTA (lote equipment): apenas o REGISTRY portado aqui (consumido pelo
// RenderPropEquippedItem); os 7 renderers concretos (ConquestBadge,
// Quiver, RewardGem, TachyonDevice/Prototype, EquippedItem, AmmoBag) e o
// render(...) entram no lote de equipment render.
package com.fiskmods.heroes.client.render.equipment;

import java.util.HashMap;
import java.util.Map;

public interface EquipmentRenderer {
   Map<String, EquipmentRenderer> REGISTRY = new HashMap<>();
}
