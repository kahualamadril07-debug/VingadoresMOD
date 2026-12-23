package com.fiskmods.heroes.common;

import java.io.InputStream;
import java.util.concurrent.atomic.AtomicInteger;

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
}
