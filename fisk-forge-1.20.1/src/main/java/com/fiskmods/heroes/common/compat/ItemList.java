package com.fiskmods.heroes.common.compat;

/** Stub fiel de cpw.mods.fml.common.registry.GameData/ItemList (1.7.10). */
import net.minecraft.world.item.Item;
import java.util.ArrayList;
import java.util.List;

public class ItemList {
   private static final List ITEMS = new ArrayList();

   public static void addItem(Item item, String name) { ITEMS.add(item); }
   public static Item getItem(int id) { return null; }
   public static int getIdFromItem(Item item) { return 0; }
   public static String getName(Item item) { return ""; }
}
