package cap.finance;
import android.app.job.*;
import android.content.*;

public final class Daily extends JobService {
 static boolean schedule(Context c){
  return ScheduleGuard.ensure(
   () -> c.getSystemService(JobScheduler.class).getPendingJob(72)!=null,
   () -> {
    JobScheduler scheduler=c.getSystemService(JobScheduler.class);
    if(scheduler==null || c.checkSelfPermission(android.Manifest.permission.ACCESS_NETWORK_STATE)
       !=android.content.pm.PackageManager.PERMISSION_GRANTED)return false;
    JobInfo job=new JobInfo.Builder(72,new ComponentName(c,Daily.class))
      .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
      .setPeriodic(86400000L).build();
    return scheduler.schedule(job)==JobScheduler.RESULT_SUCCESS;
   });
 }
 public boolean onStartJob(JobParameters p){
  new Thread(()->{
   try{
    Vault v=new Vault(getNoBackupFilesDir());
    Bank bank=new Bank(getNoBackupFilesDir(),v);
    if(bank.ready()&&System.currentTimeMillis()-bank.config.optLong("last")>21600000L)bank.sync(v.load());
   }catch(Exception ignored){}finally{try{Envelopes.render(this);}finally{jobFinished(p,false);}}
  }).start();return true;
 }
 public boolean onStopJob(JobParameters p){return false;}
}
