package com.fiskmods.heroes.common.quiver;

import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.container.InventoryQuiver;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de Quiver (1.7.10): aljava de flechas do heroi (5 slots, codigo binario de 64 bits). */
public class Quiver implements SaveHelper.ISerializableObject<Quiver> {
   private final Map<Integer, Pair<ArrowType, Integer>> map = new HashMap<>();
   private int metadata;
   private boolean enchanted;

   public Quiver(long code) {
      this.setBinaryCode(code);
   }

   public Quiver(Player player, ItemStack quiver) {
      InventoryQuiver inventory = InventoryQuiver.FACTORY.create(player, quiver);

      for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
         ItemStack arrow = inventory.getItem(slot);
         if (!arrow.isEmpty()) {
            this.map.put(slot, Pair.of(ItemTrickArrow.getType(arrow), (arrow.getCount() - 1) / 21 + 1));
         }
      }

      this.setMetadata(quiver.getDamageValue());
      this.setEnchanted(quiver.isEnchanted());
   }

   public long getBinaryCode() {
      long code = this.metadata & 127;
      if (this.enchanted) {
         code |= 128L;
      }

      for (int slot = 4; slot >= 0; slot--) {
         Pair<ArrowType, Integer> p = this.get(slot);
         code <<= 9;
         code |= ArrowType.getIdFromArrow(p.getKey()) & 63;
         code |= (p.getValue() & 7) << 6;
      }

      return code;
   }

   public void setBinaryCode(long code) {
      this.map.clear();
      if (code != 0L) {
         for (int slot = 0; slot < 5; slot++) {
            int i = (int) (code & 511L);
            this.map.put(slot, Pair.of(ArrowType.getArrowById(i & 63), i >> 6 & 7));
            code >>= 9;
         }

         this.metadata = (int) (code & 127L);
         this.enchanted = (code & 128L) == 128L;
      } else {
         this.metadata = 0;
         this.enchanted = false;
      }
   }

   public ArrowType getType(int slot) {
      return this.get(slot).getKey();
   }

   public void setType(int slot, ArrowType type) {
      this.map.put(slot, Pair.of(type == null ? ArrowType.getArrowById(0) : type, this.getAmount(slot)));
   }

   public int getAmount(int slot) {
      return this.get(slot).getValue();
   }

   public void setAmount(int slot, int amount) {
      this.map.put(slot, Pair.of(this.getType(slot), amount));
   }

   public int getMetadata() {
      return this.metadata;
   }

   public boolean isEnchanted() {
      return this.enchanted;
   }

   public void setMetadata(int meta) {
      this.metadata = meta & 127;
   }

   public void setEnchanted(boolean isEnchanted) {
      this.enchanted = isEnchanted;
   }

   public int getFirstSlot() {
      for (int slot = 0; slot < 5; slot++) {
         if (!this.isEmpty(slot)) {
            return slot;
         }
      }

      return 0;
   }

   public int getActiveSlot(Entity entity) {
      int slot = Vars.SELECTED_ARROW.get(entity);
      return !this.isEmpty(slot) ? slot : this.getFirstSlot();
   }

   public boolean isEmpty(int slot) {
      return this.getAmount(slot) <= 0;
   }

   public boolean isEmpty() {
      for (int slot = 0; slot < 5; slot++) {
         if (!this.isEmpty(slot)) {
            return false;
         }
      }

      return true;
   }

   public Pair<ArrowType, Integer> get(int slot) {
      Pair<ArrowType, Integer> p = this.map.get(slot);
      if (p == null) {
         this.map.put(slot, p = Pair.of(ArrowType.getArrowById(0), 0));
      }

      return p;
   }

   @Override
   public int hashCode() {
      return this.map.hashCode();
   }

   @Override
   public String toString() {
      return String.format("Quiver[meta=%s, inv=%s]", this.metadata, this.map);
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof Quiver ? this.getBinaryCode() == ((Quiver) obj).getBinaryCode() : false;
   }

   @Override
   public Tag writeToNBT() {
      return LongTag.valueOf(this.getBinaryCode());
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeLong(this.getBinaryCode());
   }
}
