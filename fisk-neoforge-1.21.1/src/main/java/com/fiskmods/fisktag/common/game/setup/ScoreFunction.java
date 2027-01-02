package com.fiskmods.fisktag.common.game.setup;

import com.fiskmods.fisktag.common.game.FTScoreboard;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.heroes.util.function.TriFunction;
import java.util.Comparator;
import java.util.function.ToIntBiFunction;
import java.util.function.ToIntFunction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Port fiel de ScoreFunction (fisktag 1.7.10): função de avaliação de condição de vitória. */
public interface ScoreFunction {
   int get(Player var1, ServerFiskTagMatch var2);

   int get(ScoreTeam var1, Level var2, ServerFiskTagMatch var3);

   Comparator<FTScoreboard.Entry> comparator();

   static ScoreFunction create(final ToIntBiFunction<Player, ServerFiskTagMatch> func, final Comparator<FTScoreboard.Entry> comparator) {
      return new ScoreFunction() {
         @Override
         public int get(Player player, ServerFiskTagMatch match) {
            return func.applyAsInt(player, match);
         }

         @Override
         public int get(ScoreTeam team, Level world, ServerFiskTagMatch match) {
            return team.sum(world, t -> func.applyAsInt(t, match));
         }

         @Override
         public Comparator<FTScoreboard.Entry> comparator() {
            return comparator;
         }
      };
   }

   static ScoreFunction create(ToIntFunction<Player> func, Comparator<FTScoreboard.Entry> comparator) {
      return create((t, u) -> func.applyAsInt(t), comparator);
   }

   static ScoreFunction teamOnly(final TriFunction<ScoreTeam, Level, ServerFiskTagMatch, Integer> func) {
      return new ScoreFunction() {
         @Override
         public int get(Player player, ServerFiskTagMatch match) {
            return 0;
         }

         @Override
         public int get(ScoreTeam team, Level world, ServerFiskTagMatch match) {
            return func.apply(team, world, match);
         }

         @Override
         public Comparator<FTScoreboard.Entry> comparator() {
            return (o1, o2) -> 0;
         }
      };
   }
}
