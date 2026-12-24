package com.fiskmods.heroes.marketplace.curse.schemas;

public class CFAuthor {
   public int id;
   public String name;
   public String url;

   public CFAuthor() {
   }

   @Override
   public String toString() {
      return "CFAuthor [id=" + this.id + ", name=" + this.name + ", url=" + this.url + "]";
   }
}
