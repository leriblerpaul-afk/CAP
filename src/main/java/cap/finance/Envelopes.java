package cap.finance;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
import java.time.*;
import java.util.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.concurrent.*;

public final class Envelopes extends AppWidgetProvider {
 private static final ExecutorService queue=Executors.newSingleThreadExecutor();
 static String money(long n){
  return NumberFormat.getCurrencyInstance(Locale.FRANCE).format(BigDecimal.valueOf(n,2));
 }
 static void refresh(Context context){
  Context c=context.getApplicationContext();
  queue.execute(()->render(c));
 }
 public void onUpdate(Context c,AppWidgetManager manager,int[] ids){
  PendingResult result=goAsync();
  queue.execute(()->{try{render(c);}finally{result.finish();}});
 }
 static void render(Context c){
  AppWidgetManager manager=AppWidgetManager.getInstance(c);
  if(manager==null)return;
  ComponentName component=new ComponentName(c,Envelopes.class);
  if(manager.getAppWidgetIds(component).length==0)return;
  RemoteViews tile=new RemoteViews(c.getPackageName(),R.layout.envelopes);
  tile.setOnClickPendingIntent(R.id.tile,PendingIntent.getActivity(c,82,new Intent(c,Main.class).setAction("cap.envelopes"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
  YearMonth m=YearMonth.now();
  tile.setTextViewText(R.id.heading,"CAP   •   Enveloppes de "+m.getMonth().getDisplayName(java.time.format.TextStyle.FULL,Locale.FRANCE));
  String value="Ouvrir CAP",detail="Budget indisponible";
  try{
   if(c.getSharedPreferences("private",0).getBoolean("mask",false)){
    value="••••";detail="Montants masqués";
   }else{
    Book b=new Vault(c.getNoBackupFilesDir()).load();
    Template t=new Template(b);Book.Totals actual=b.totals(m);
    boolean review=!Book.suspects(b,m).isEmpty()||b.rows.stream().anyMatch(x->x.kind==13&&YearMonth.from(x.date).equals(m));
    long left=t.left(actual);
    if(t.caps.isEmpty()){value="Créer un budget";detail="Choisis tes enveloppes dans CAP";}
    else{
     value=(left<0?"Dépassé de ":"Reste ")+money(Math.abs(left));
     detail=review?"Provisoire · opérations à vérifier":money(t.used(actual))+" utilisés sur "+money(t.variable);
    }
   }
  }catch(Exception unavailable){value="Ouvrir CAP";}
  tile.setTextViewText(R.id.remaining,value);tile.setTextViewText(R.id.detail,detail);
  manager.updateAppWidget(component,tile);
 }
}
