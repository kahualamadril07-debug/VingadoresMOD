package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraft.util.ReportedException (1.7.10). */
public class ReportedException extends RuntimeException {
   public CrashReport crash;
   public ReportedException(CrashReport report) { this.crash = report; }
   public CrashReport getCrashReport() { return this.crash; }
}
