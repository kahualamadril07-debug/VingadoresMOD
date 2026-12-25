package com.fiskmods.heroes.common.compat;

/** Stub fiel de cpw.mods.fml.common.eventhandler.Event (1.7.10). */
public class Event {
   private boolean cancelable = false;
   private boolean canceled = false;
   private boolean hasResult = false;
   private Result result = Result.DENY;

   public enum Result { DENY, DEFAULT, ALLOW }

   public boolean isCancelable() { return this.cancelable; }
   public void setCancelable(boolean v) { this.cancelable = v; }
   public boolean isCanceled() { return this.canceled; }
   public void setCanceled(boolean v) { this.canceled = v; }
   public boolean hasResult() { return this.hasResult; }
   public Result getResult() { return this.result; }
   public void setResult(Result r) { this.result = r; this.hasResult = true; }
}
