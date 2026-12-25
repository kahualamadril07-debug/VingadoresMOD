package com.fiskmods.heroes.util;

import java.io.FilterInputStream;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicInteger;

/** Port fiel de ProgressTracker (1.7.10): progresso de download — lógica original integral. */
public final class ProgressTracker implements AutoCloseable {
   private final AtomicInteger steps = new AtomicInteger();
   private final int totalSteps;
   boolean closed;
   boolean errored;

   public ProgressTracker(int totalSteps) {
      this.totalSteps = totalSteps;
   }

   public InputStream track(InputStream input) {
      return new TrackedInputStream(input, this);
   }

   public float getProgress() {
      return (float)this.steps.get() / this.totalSteps;
   }

   public boolean isComplete() {
      return this.steps.get() >= this.totalSteps;
   }

   public boolean isErrored() {
      return this.errored;
   }

   public void step(int steps) {
      if (this.steps.addAndGet(steps) >= this.totalSteps) {
         this.markComplete();
      }
   }

   public void markComplete() {
      this.steps.set(this.totalSteps);
   }

   @Override
   public void close() {
      if (!this.closed) {
         this.closed = true;
         this.markComplete();
      }
   }

   // fiel: TrackedInputStream — stream que conta bytes
   public static class TrackedInputStream extends FilterInputStream {
      private final ProgressTracker tracker;

      protected TrackedInputStream(InputStream in, ProgressTracker tracker) {
         super(in);
         this.tracker = tracker;
      }

      @Override
      public int read() throws java.io.IOException {
         int b = super.read();
         if (b >= 0) {
            this.tracker.step(1);
         }

         return b;
      }

      @Override
      public int read(byte[] b, int off, int len) throws java.io.IOException {
         int n = super.read(b, off, len);
         if (n > 0) {
            this.tracker.step(n);
         }

         return n;
      }
   }
}
