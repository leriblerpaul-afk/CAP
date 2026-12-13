package cap.finance;
import android.app.job.*;
import android.content.*;

public final class Daily extends JobService {
 static void schedule(Context c){
  JobScheduler scheduler=c.getSystemService(JobScheduler.class);
  if(scheduler.getPendingJob(72)==null)scheduler.schedule(new JobInfo.Builder(72,new ComponentName(c,Daily.class)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(86400000L).build());
 }
 public boolean onStartJob(JobParameters p){
  new Thread(()->{
   try{
    Vault v=new Vault(getNoBackupFilesDir());
    Bank bank=new Bank(getNoBackupFilesDir(),v);
    if(bank.ready()&&System.currentTimeMillis()-bank.config.optLong("last")>21600000L)bank.sync(v.load());
   }catch(Exception ignored){}finally{jobFinished(p,false);}
  }).start();return true;
 }
 public boolean onStopJob(JobParameters p){return false;}
}
