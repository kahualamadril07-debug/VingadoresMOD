package com.fiskmods.heroes.common;

import java.util.ArrayList;
import java.util.List;

/** Port fiel de PrioritizedExecutor (1.7.10): fila de tarefas ordenada por prioridade crescente. */
public class PrioritizedExecutor {
   private final List<Pair<Float, Runnable>> list = new ArrayList<>();

   public PrioritizedExecutor() {
   }

   public void clear() {
      this.list.clear();
   }

   public void add(Float priority, Runnable r) {
      if (this.list.isEmpty()) {
         this.list.add(Pair.of(priority, r));
      } else {
         for (int i = 0; i < this.list.size(); i++) {
            if (priority < this.list.get(i).getKey()) {
               this.list.add(i, Pair.of(priority, r));
               return;
            }
         }

         this.list.add(Pair.of(priority, r));
      }
   }

   public void run() {
      this.list.forEach(t -> t.getValue().run());
   }
}
