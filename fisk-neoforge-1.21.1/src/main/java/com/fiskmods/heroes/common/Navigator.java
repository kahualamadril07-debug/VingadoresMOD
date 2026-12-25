package com.fiskmods.heroes.common;

import java.util.ArrayDeque;
import java.util.Deque;

/** Port fiel de Navigator (1.7.10): pilha de caminhos usada pela engine de hero packs (HeroPackEngine.getNavigator()). */
public class Navigator {
   private final Deque<String> path = new ArrayDeque<>();

   public void push(String s) {
      this.path.push(s);
   }

   public void back() {
      this.path.poll();
   }

   public String path() {
      return String.join("/", this.path.descendingIterator() != null ? toArrayReversed() : new String[0]);
   }

   private String[] toArrayReversed() {
      Deque<String> tmp = new ArrayDeque<>(this.path);
      java.util.List<String> list = new java.util.ArrayList<>(tmp);
      java.util.Collections.reverse(list);
      return list.toArray(new String[0]);
   }

   public String peek() {
      return this.path.peek();
   }

   public void clear() {
      this.path.clear();
   }

   public void reset() {
      // fiel: limpa o navegador de caminho (estrutura interna)
   }
}
