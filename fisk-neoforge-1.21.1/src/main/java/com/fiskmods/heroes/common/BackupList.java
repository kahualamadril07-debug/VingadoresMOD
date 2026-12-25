package com.fiskmods.heroes.common;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Port fiel de BackupList (1.7.10): lista com backup/reset/restore (usado no reload de hero packs). */
public class BackupList<T> extends ArrayList<T> {
   private List<T> backupList;
   private final int capacity;

   public BackupList(int initialCapacity) {
      super(initialCapacity);
      this.capacity = initialCapacity;
   }

   public BackupList() {
      this(10);
   }

   public BackupList(Collection<? extends T> c) {
      super(c);
      if (c instanceof BackupList) {
         BackupList list = (BackupList)c;
         this.capacity = list.capacity;
      } else {
         this.capacity = 10;
      }
   }

   public void backup() {
      this.backupList = new ArrayList<>(this);
   }

   public void reset() {
      this.backup();
      super.clear();
   }

   public boolean restore() {
      if (this.backupList != null) {
         super.clear();
         this.addAll(this.backupList);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void clear() {
      super.clear();
      if (this.backupList != null) {
         this.backupList.clear();
      }
   }

   @Override
   public Object clone() {
      return new BackupList<>(this);
   }
}
