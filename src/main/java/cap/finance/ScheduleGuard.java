package cap.finance;

import java.util.function.BooleanSupplier;

/** A rejected background job must never prevent access to the local ledger. */
final class ScheduleGuard {
 static boolean ensure(BooleanSupplier pending, BooleanSupplier schedule) {
  try {
   return pending.getAsBoolean() || schedule.getAsBoolean();
  } catch (RuntimeException unavailable) {
   // JobScheduler and device policies may refuse network jobs.
   return false;
  }
 }
}
