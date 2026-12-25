package com.fiskmods.heroes.common;

import java.util.Objects;

public class Triple<L, M, R> {
   private final L left;
   private final M middle;
   private final R right;

   private Triple(L l, M m, R r) {
      this.left = l;
      this.middle = m;
      this.right = r;
   }

   public L getLeft() {
      return this.left;
   }

   public M getMiddle() {
      return this.middle;
   }

   public R getRight() {
      return this.right;
   }

   public static <L, M, R> Triple<L, M, R> of(L left, M middle, R right) {
      return new Triple<>(left, middle, right);
   }

   @Override
   public String toString() {
      return String.format("Triple[l=%s,m=%s,r=%s]", this.left, this.middle, this.right);
   }

   @Override
   public int hashCode() {
      int result = 1;
      result = 31 * result + (this.left == null ? 0 : this.left.hashCode());
      result = 31 * result + (this.middle == null ? 0 : this.middle.hashCode());
      return 31 * result + (this.right == null ? 0 : this.right.hashCode());
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         Triple t = (Triple)obj;
         return Objects.equals(this.left, t.left) && Objects.equals(this.middle, t.middle) && Objects.equals(this.right, t.right);
      } else {
         return false;
      }
   }
}
