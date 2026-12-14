package cap.finance;

import android.util.AtomicFile;
import java.io.*;
import java.time.*;
import java.util.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;
import java.nio.charset.StandardCharsets;
import org.json.*;
import static cap.finance.Book.*;

public final class Bank {
 final Vault vault;
 final AtomicFile file;
 JSONObject config;
 byte[] previous;
 static class Failure extends IOException{
  final String explanation;
  Failure(String message){explanation=message;}
 }
 static String explain(Exception e){
  return e instanceof Failure?((Failure)e).explanation:"Actualisation impossible. Vérifiez le réseau ou réessayez plus tard.";
 }
 static final String ORIGIN="https://cap-finances-prive-72f6.vercel.app";
 Bank(File dir,Vault vault)throws Exception{
  this.vault=vault;file=new AtomicFile(new File(dir,"access"));
  synchronized(Bank.class){
   previous=file.getBaseFile().exists()?file.readFully():null;
   config=previous==null?new JSONObject():new JSONObject(new String(Crypto.open(vault.key,previous),StandardCharsets.UTF_8));
  }
 }
 void clear(){synchronized(Bank.class){file.delete();previous=null;config=new JSONObject();}}
 void verify()throws Exception{
  if(!Arrays.equals(previous,file.getBaseFile().exists()?file.readFully():null))throw new Failure("Connexion modifiée. Rouvrez CAP.");
 }
 void save()throws Exception{synchronized(Bank.class){
  verify();
  byte[] bytes=Crypto.seal(vault.key,config.toString().getBytes(StandardCharsets.UTF_8));
  FileOutputStream out=file.startWrite();
  try{out.write(bytes);file.finishWrite(out);}catch(Exception e){file.failWrite(out);throw e;}
  if(!Arrays.equals(bytes,file.readFully()))throw new IOException();previous=bytes;}
 }
 JSONObject call(String op,JSONObject input)throws Exception{
  HttpsURLConnection con=(HttpsURLConnection)new URL(ORIGIN+"/api/bank").openConnection();
  try{
   con.setConnectTimeout(12000);con.setReadTimeout(45000);con.setInstanceFollowRedirects(false);
   con.setDoOutput(true);con.setRequestMethod("POST");con.setUseCaches(false);
   con.setRequestProperty("Authorization","Bearer "+config.getString("token"));
   con.setRequestProperty("Content-Type","application/json");
   try(OutputStream out=con.getOutputStream()){out.write(input.put("op",op).toString().getBytes(StandardCharsets.UTF_8));}
   int code=con.getResponseCode();
   if(code==410){config.put("expired",true);save();}
   if(code==401)throw new Failure("Code CAP refusé. Utilisez le jeton de production.");
   if(code==429)throw new Failure("Limite bancaire atteinte. Réessayez plus tard.");
   if(code==410)throw new Failure("Autorisation à renouveler.");
   if(code!=200)throw new Failure("Service bancaire indisponible ("+code+"). Réessayez plus tard.");
   try(InputStream in=con.getInputStream()){return new JSONObject(new String(Statement.limit(in,4000000),StandardCharsets.UTF_8));}
  }finally{con.disconnect();}
 }
 boolean ready(){return config.has("index")&&!config.optBoolean("expired");}
 String status(){
  if(config.optBoolean("expired"))return "Autorisation à renouveler";
  if(!ready())return "Connecter ma banque";
  if(!config.has("last"))return "Actualiser mon compte";
  return "Actualisé le "+new java.text.SimpleDateFormat("dd/MM à HH:mm",Locale.FRANCE).format(new Date(config.optLong("last")));
 }
 void sync(Book b)throws Exception{
  synchronized(SYNC){verify();runSync(b);}
 }
 static final Object SYNC=new Object();
 void runSync(Book b)throws Exception{
  if(!ready())return;
  Book next=Book.decode(b.encode());
  String account=config.getString("identity"),cardId=config.optString("cardIdentity","");
  if(!Plan.accepts(next,account,cardId))throw new Failure("Sélectionnez aussi le compte déjà rattaché à ce carnet.");
  if(!cardId.isEmpty()&&!config.optBoolean("paired"))Plan.pairHistory(next,account,cardId);
  Source main=read(next,false,account);
  Source card=cardId.isEmpty()?null:read(next,true,cardId);
  int count=main.count+(card==null?0:card.count);
  int waiting=main.waiting+(card==null?0:card.waiting);
  next.rows.removeIf(x->x.key.equals("bank-balance"));
  if(main.best!=null)next.rows.add(main.best);
  String report="Compte courant • "+main.report+(card==null?"":"\nCarte • "+card.report);
  synchronized(Bank.class){
   Classifier.fill(next);verify();vault.save(next);b.rows=next.rows;
   config.put("paired",!cardId.isEmpty());config.remove("cardBalance");
   if(card!=null&&card.best!=null)config.put("cardBalance",card.best.amount);
   config.put("cardCount",card==null?0:card.count).put("last",System.currentTimeMillis()).put("waiting",waiting)
    .put("count",count).put("balance",main.best!=null).put("report",report);save();
  }
 }
 static class Source {int count,waiting;Row best;String report;}
 Source read(Book next,boolean card,String identity)throws Exception{
  String cursor="",uid=config.getString(card?"cardUid":"uid");
  int index=config.getInt(card?"cardIndex":"index");
  int count=0,pages=0,waiting=0,global=0,dates=0;
  Set<String> seenPending=new HashSet<>();
  boolean balance=false;
  int rank=0;
  Row best=null;
  Map<String,Integer> occurrences=new HashMap<>();
  LocalDate first=null,last=null;
  do{
   if(++pages>24)throw new IOException();
   JSONObject page=call("sync",new JSONObject().put("session",config.getString("session")).put("uid",uid).put("index",index).put("cursor",cursor));
   if(!uid.equals(page.getString("uid")))throw new IOException();
   JSONArray balances=page.getJSONArray("balances");
   for(int i=0;i<balances.length();i++){
    JSONObject v=balances.getJSONObject(i),a=v.getJSONObject("balance_amount");
    String type=v.getString("balance_type");
    int priority=Arrays.asList("CLAV","ITAV","CLBD","ITBD").indexOf(type)+1;
    if(card&&priority<3)continue;
    if(!"EUR".equals(a.getString("currency"))||priority<=rank)continue;
    rank=priority;
    LocalDate when=v.isNull("reference_date")?LocalDate.now():LocalDate.parse(v.getString("reference_date"));
    best=new Row(10,when,rank>=3?"Solde comptable":"Solde disponible bancaire",cents(a.getString("amount")),"");
    best.key="bank-balance";balance=true;
   }
   JSONArray tx=page.getJSONArray("transactions");
   for(int i=0;i<tx.length();i++){
    JSONObject v=tx.getJSONObject(i),a=v.getJSONObject("transaction_amount");
    String status=v.getString("status");
    if(status.equals("RJCT")||status.equals("CNCL")){
     String cancelled=v.optString("entry_reference","");
     if(!cancelled.isEmpty())Plan.cancel(next,"eb:"+identity+":"+cancelled);
     continue;
    }
    if(!a.getString("currency").equals("EUR"))throw new Failure("Devise étrangère non convertie. Aucun ajout.");
    if(++count>5000)throw new Failure("Trop d’opérations. Synchronisation annulée.");
    String direction=v.getString("credit_debit_indicator");
    if(!direction.matches("DBIT|CRDT"))throw new IOException();
    long value=Math.abs(cents(a.getString("amount")))*(direction.equals("DBIT")?-1:1);
    JSONArray info=v.optJSONArray("remittance_information");
    StringBuilder label=new StringBuilder();
    if(info!=null)for(int j=0;j<info.length();j++)if(!info.isNull(j))label.append(info.getString(j)).append(' ');
    String name=label.toString().trim();
    JSONObject party=v.optJSONObject(value<0?"creditor":"debtor");
    String hint="";
    if(party!=null){
     String merchant=party.optString("name","").trim();
     if(name.isEmpty())name=merchant;
     else if(!merchant.isEmpty()&&Classifier.UNKNOWN.equals(next.category(name,value))&&!Classifier.UNKNOWN.equals(next.category(merchant,value)))
      hint=merchant;
    }
    if(name.isEmpty())name="Opération sans libellé";
    if(name.length()>512)name=name.substring(0,512);
    String bookDate=v.isNull("booking_date")?"":v.getString("booking_date");
    String date=v.isNull("transaction_date")?bookDate:v.getString("transaction_date");
    if(!date.equals(bookDate)&&!bookDate.isEmpty())dates++;
    boolean aggregate=Plan.aggregate(name);
    int kind=Plan.bankKind(card,status,value,name);
    if(aggregate)global++;if(kind==1&&value<0)waiting++;
    if(date.isEmpty())kind=13;
    else{
     LocalDate day=LocalDate.parse(date);
     if(first==null||day.isBefore(first))first=day;
     if(last==null||day.isAfter(last))last=day;
    }
    Row row=new Row(kind,date.isEmpty()?LocalDate.now():LocalDate.parse(date),name,value,next.category(name,value));
    if(!hint.isEmpty())row.cat=next.category(hint,value);
    String ref=v.isNull("entry_reference")?"":v.getString("entry_reference");
    if(ref.isEmpty()){row.kind=13;ref="unknown:"+row.fingerprint()+":"+occurrences.merge(row.fingerprint(),1,Integer::sum);}
    row.key="eb:"+identity+":"+ref;
    row.batch=bookDate.isEmpty()?"":"date:"+bookDate;
    if(kind==1)seenPending.add(row.key);
    Plan.merge(next,row);
   }
   cursor=page.getString("cursor");
  }while(!cursor.isEmpty());
  // Merely disappearing from a full response does not prove settlement.
  for(Row x:next.rows)if(x.kind==1&&x.key.startsWith("eb:"+identity+":")&&!seenPending.contains(x.key))x.kind=13;
  String report=count+" opération(s) reçue(s)"+(first==null?"":" du "+first+" au "+last)+" sur 90 jours demandés.\n"+
    waiting+" en attente • "+global+" débits globaux possibles • "+dates+" dates d’achat et de débit distinctes.\n"+
    (balance?best.name+" reçu.":"Aucun solde EUR reconnu.")+"\nLe détail de la carte différée peut manquer. Comparez avec Ma Banque.";
  Source result=new Source();result.count=count;result.waiting=waiting;result.best=best;result.report=report;
  return result;
 }
}
