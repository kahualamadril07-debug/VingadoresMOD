package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.pack.HeroPackEngine;
import cpw.mods.fml.common.event.FMLMissingMappingsEvent;
import cpw.mods.fml.common.event.FMLMissingMappingsEvent.MissingMapping;
import cpw.mods.fml.common.registry.GameRegistry.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public enum LegacyHeroManager {
   INSTANCE;

   private final Map<String, Pair<String, Integer>> map = new HashMap<>(64);
   private final Map<Integer, Pair<String, Integer>> idMap = new HashMap<>();
   private boolean dirty;

   LegacyHeroManager() {
      this.put(0, "ant_mans_helmet", "ant_man");
      this.put(1, "ant_mans_chestpiece", "ant_man");
      this.put(2, "ant_mans_pants", "ant_man");
      this.put(3, "ant_mans_boots", "ant_man");
      this.put(0, "arrows_hood", "arrow");
      this.put(1, "arrows_chestpiece", "arrow");
      this.put(2, "arrows_pants", "arrow");
      this.put(3, "arrows_boots", "arrow");
      this.put(0, "arsenals_hood", "arsenal");
      this.put(1, "arsenals_chestpiece", "arsenal");
      this.put(2, "arsenals_pants", "arsenal");
      this.put(3, "arsenals_boots", "arsenal");
      this.put(0, "atoms_helmet", "atom");
      this.put(1, "atoms_chestplate", "atom");
      this.put(2, "atoms_leggings", "atom");
      this.put(3, "atoms_boots", "atom");
      this.put(0, "atom_smashers_helmet", "atom_smasher");
      this.put(0, "atom_smashers_mask", "atom_smasher");
      this.put(1, "atom_smashers_chestpiece", "atom_smasher");
      this.put(2, "atom_smashers_pants", "atom_smasher");
      this.put(3, "atom_smashers_boots", "atom_smasher");
      this.put(0, "batman_dceus_cowl", "batman_dceu");
      this.put(0, "batmans_cowl_dceu", "batman_dceu");
      this.put(0, "batmans_mask_dceu", "batman_dceu");
      this.put(1, "batman_dceus_chestpiece", "batman_dceu");
      this.put(1, "batmans_chestpiece_dceu", "batman_dceu");
      this.put(2, "batman_dceus_pants", "batman_dceu");
      this.put(2, "batmans_pants_dceu", "batman_dceu");
      this.put(3, "batman_dceus_boots", "batman_dceu");
      this.put(3, "batmans_boots_dceu", "batman_dceu");
      this.put(0, "black_canarys_mask", "black_canary");
      this.put(1, "black_canarys_chestpiece", "black_canary");
      this.put(2, "black_canarys_pants", "black_canary");
      this.put(3, "black_canarys_boots", "black_canary");
      this.put(0, "black_panthers_helmet", "black_panther");
      this.put(0, "black_panthers_mask", "black_panther");
      this.put(1, "black_panthers_chestpiece", "black_panther");
      this.put(2, "black_panthers_pants", "black_panther");
      this.put(3, "black_panthers_boots", "black_panther");
      this.put(0, "captain_americas_helmet", "captain_america");
      this.put(1, "captain_americas_chestpiece", "captain_america");
      this.put(2, "captain_americas_pants", "captain_america");
      this.put(3, "captain_americas_boots", "captain_america");
      this.put(0, "captain_colds_goggles", "captain_cold");
      this.put(1, "captain_colds_jacket", "captain_cold");
      this.put(2, "captain_colds_pants", "captain_cold");
      this.put(3, "captain_colds_boots", "captain_cold");
      this.put(0, "chronos_helmet", "chronos");
      this.put(1, "chronos_chestplate", "chronos");
      this.put(2, "chronos_leggings", "chronos");
      this.put(3, "chronos_boots", "chronos");
      this.put(0, "colossus_head", "colossus_xmen");
      this.put(0, "colossus_xmens_head", "colossus_xmen");
      this.put(1, "colossus_torso", "colossus_xmen");
      this.put(1, "colossus_xmens_torso", "colossus_xmen");
      this.put(2, "colossus_pants", "colossus_xmen");
      this.put(2, "colossus_xmens_pants", "colossus_xmen");
      this.put(3, "colossus_boots", "colossus_xmen");
      this.put(3, "colossus_xmens_boots", "colossus_xmen");
      this.put(0, "dark_archers_hood", "dark_archer");
      this.put(0, "league_hood", "dark_archer");
      this.put(1, "dark_archers_robes", "dark_archer");
      this.put(1, "league_robes", "dark_archer");
      this.put(2, "dark_archers_pants", "dark_archer");
      this.put(2, "league_pants", "dark_archer");
      this.put(3, "dark_archers_boots", "dark_archer");
      this.put(3, "league_boots", "dark_archer");
      this.put(0, "deadpool_xmens_mask", "deadpool_xmen");
      this.put(0, "deadpools_mask", "deadpool_xmen");
      this.put(1, "deadpool_xmens_chestpiece", "deadpool_xmen");
      this.put(1, "deadpools_chestpiece", "deadpool_xmen");
      this.put(2, "deadpool_xmens_pants", "deadpool_xmen");
      this.put(2, "deadpools_pants", "deadpool_xmen");
      this.put(3, "deadpool_xmens_boots", "deadpool_xmen");
      this.put(3, "deadpools_boots", "deadpool_xmen");
      this.put(0, "falcons_goggles", "falcon");
      this.put(1, "falcons_chestpiece", "falcon");
      this.put(2, "falcons_pants", "falcon");
      this.put(3, "falcons_boots", "falcon");
      this.put(1, "firestorms_jacket", "firestorm");
      this.put(2, "firestorms_pants", "firestorm");
      this.put(3, "firestorms_shoes", "firestorm");
      this.put(1, "firestorm_jaxs_chestpiece", "firestorm_jax");
      this.put(1, "firestorms_chestpiece_jax", "firestorm_jax");
      this.put(2, "firestorm_jaxs_pants", "firestorm_jax");
      this.put(2, "firestorms_pants_jax", "firestorm_jax");
      this.put(3, "firestorm_jaxs_boots", "firestorm_jax");
      this.put(3, "firestorms_boots_jax", "firestorm_jax");
      this.put(0, "geomancers_goggles", "geomancer");
      this.put(1, "geomancers_chestpiece", "geomancer");
      this.put(2, "geomancers_pants", "geomancer");
      this.put(3, "geomancers_boots", "geomancer");
      this.put(0, "green_arrows_hood", "green_arrow");
      this.put(1, "green_arrows_chestpiece", "green_arrow");
      this.put(2, "green_arrows_pants", "green_arrow");
      this.put(3, "green_arrows_boots", "green_arrow");
      this.put(0, "heatwaves_goggles", "heatwave");
      this.put(1, "heatwaves_jacket", "heatwave");
      this.put(2, "heatwaves_pants", "heatwave");
      this.put(3, "heatwaves_boots", "heatwave");
      this.put(0, "iron_man_helmet", "iron_man");
      this.put(0, "iron_mans_helmet", "iron_man");
      this.put(1, "iron_man_chestplate", "iron_man");
      this.put(1, "iron_mans_chestplate", "iron_man");
      this.put(2, "iron_man_leggings", "iron_man");
      this.put(2, "iron_mans_leggings", "iron_man");
      this.put(3, "iron_man_boots", "iron_man");
      this.put(3, "iron_mans_boots", "iron_man");
      this.put(0, "kid_flashs_mask", "kid_flash");
      this.put(1, "kid_flashs_chestpiece", "kid_flash");
      this.put(2, "kid_flashs_pants", "kid_flash");
      this.put(3, "kid_flashs_boots", "kid_flash");
      this.put(0, "killer_frosts_hair", "killer_frost");
      this.put(1, "killer_frosts_jacket", "killer_frost");
      this.put(2, "killer_frosts_pants", "killer_frost");
      this.put(3, "killer_frosts_boots", "killer_frost");
      this.put(0, "martian_manhunters_head", "martian_manhunter");
      this.put(1, "martian_manhunters_torso", "martian_manhunter");
      this.put(2, "martian_manhunters_legs", "martian_manhunter");
      this.put(3, "martian_manhunters_boots", "martian_manhunter");
      this.put(0, "martian_manhunter_comics_head", "martian_manhunter_comics");
      this.put(0, "martian_manhunters_head_comics", "martian_manhunter_comics");
      this.put(1, "martian_manhunter_comics_torso", "martian_manhunter_comics");
      this.put(1, "martian_manhunters_torso_comics", "martian_manhunter_comics");
      this.put(2, "martian_manhunter_comics_legs", "martian_manhunter_comics");
      this.put(2, "martian_manhunters_legs_comics", "martian_manhunter_comics");
      this.put(3, "martian_manhunter_comics_boots", "martian_manhunter_comics");
      this.put(3, "martian_manhunters_boots_comics", "martian_manhunter_comics");
      this.put(0, "prometheus_hood", "prometheus");
      this.put(1, "prometheus_chestpiece", "prometheus");
      this.put(2, "prometheus_pants", "prometheus");
      this.put(3, "prometheus_boots", "prometheus");
      this.put(0, "reverse_flashs_mask", "reverse_flash");
      this.put(1, "reverse_flashs_chestpiece", "reverse_flash");
      this.put(2, "reverse_flashs_pants", "reverse_flash");
      this.put(3, "reverse_flashs_boots", "reverse_flash");
      this.put(1, "rip_hunters_trenchcoat", "rip_hunter");
      this.put(2, "rip_hunters_pants", "rip_hunter");
      this.put(3, "rip_hunters_boots", "rip_hunter");
      this.put(0, "senor_cactus_hat", "senor_cactus");
      this.put(1, "senor_cactus_chestpiece", "senor_cactus");
      this.put(2, "senor_cactus_pants", "senor_cactus");
      this.put(3, "senor_cactus_boots", "senor_cactus");
      this.put(0, "the_flashs_mask", "the_flash");
      this.put(1, "the_flashs_chestpiece", "the_flash");
      this.put(2, "the_flashs_pants", "the_flash");
      this.put(3, "the_flashs_boots", "the_flash");
      this.put(0, "the_flash_hunters_helmet", "the_flash_hunter");
      this.put(0, "the_flashs_helmet_hunter", "the_flash_hunter");
      this.put(1, "the_flash_hunters_chestpiece", "the_flash_hunter");
      this.put(1, "the_flashs_chestpiece_hunter", "the_flash_hunter");
      this.put(2, "the_flash_hunters_pants", "the_flash_hunter");
      this.put(2, "the_flashs_pants_hunter", "the_flash_hunter");
      this.put(3, "the_flash_hunters_boots", "the_flash_hunter");
      this.put(3, "the_flashs_boots_hunter", "the_flash_hunter");
      this.put(0, "the_flash_jays_helmet", "the_flash_jay");
      this.put(0, "the_flashs_helmet_jay", "the_flash_jay");
      this.put(1, "the_flash_jays_chestpiece", "the_flash_jay");
      this.put(1, "the_flashs_chestpiece_jay", "the_flash_jay");
      this.put(2, "the_flash_jays_pants", "the_flash_jay");
      this.put(2, "the_flashs_pants_jay", "the_flash_jay");
      this.put(3, "the_flash_jays_boots", "the_flash_jay");
      this.put(3, "the_flashs_boots_jay", "the_flash_jay");
      this.put(0, "savitars_mask", "the_rival");
      this.put(0, "the_rivals_mask", "the_rival");
      this.put(1, "savitars_chestpiece", "the_rival");
      this.put(1, "the_rivals_chestpiece", "the_rival");
      this.put(2, "savitars_pants", "the_rival");
      this.put(2, "the_rivals_pants", "the_rival");
      this.put(3, "savitars_boots", "the_rival");
      this.put(3, "the_rivals_boots", "the_rival");
      this.put(0, "trajectorys_mask", "trajectory");
      this.put(1, "trajectorys_chestpiece", "trajectory");
      this.put(2, "trajectorys_pants", "trajectory");
      this.put(3, "trajectorys_boots", "trajectory");
      this.put(0, "zooms_mask", "zoom");
      this.put(1, "zooms_chestpiece", "zoom");
      this.put(2, "zooms_pants", "zoom");
      this.put(3, "zooms_boots", "zoom");
      this.put(0, "spodermens_mask", "spodermen");
      this.put(1, "spodermens_chestpiece", "spodermen");
      this.put(2, "spodermens_pants", "spodermen");
      this.put(3, "spodermens_boots", "spodermen");
   }

   private void put(int armorType, String oldName, String id) {
      this.map.put("fiskheroes:" + oldName, Pair.of("fiskheroes:" + id, armorType));
   }

   public void readFromNBT(NBTTagCompound nbt) {
      if (!this.dirty) {
         this.idMap.clear();
      }

      if (nbt.func_150297_b("LegacyMappings", 9)) {
         NBTTagList list = nbt.func_150295_c("LegacyMappings", 10);

         for (int i = 0; i < list.func_74745_c(); i++) {
            NBTTagCompound tag = list.func_150305_b(i);
            this.idMap.put(tag.func_74762_e("K"), Pair.of(tag.func_74779_i("V"), Integer.valueOf(tag.func_74771_c("i"))));
         }
      }

      this.dirty = false;
   }

   public void writeToNBT(NBTTagCompound nbt) {
      if (!this.idMap.isEmpty()) {
         NBTTagList list = new NBTTagList();

         for (Entry<Integer, Pair<String, Integer>> e : this.idMap.entrySet()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.func_74774_a("i", e.getValue().getValue().byteValue());
            tag.func_74778_a("V", e.getValue().getKey());
            tag.func_74768_a("K", e.getKey());
            list.func_74742_a(tag);
         }

         nbt.func_74782_a("LegacyMappings", list);
      }
   }

   public void missingMappings(FMLMissingMappingsEvent event) {
      this.idMap.clear();

      for (MissingMapping mapping : event.get()) {
         if (mapping.type == Type.ITEM && mapping.name.startsWith("fiskheroes:")) {
            Pair<String, Integer> p = this.map.get(mapping.name);
            if (p != null) {
               this.idMap.put(mapping.id, p);
               mapping.ignore();
               this.dirty = true;
               HeroPackEngine.LOGGER.info("Remapping Hero armor {} -> {}@{}", new Object[]{mapping.name, p.getKey(), p.getValue()});
            }
         }
      }
   }

   public static Pair<String, Integer> fromId(int id) {
      return INSTANCE.idMap.get(id);
   }
}
