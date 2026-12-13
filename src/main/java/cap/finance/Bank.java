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

final class Bank {
 final Vault vault;
 final AtomicFile file;
 JSONObject config;
 static final String ORIGIN="https://cap-ais-personnel.vercel.app";
 Bank(File dir,Vault vault)throws Exception{
  this.vault=vault;file=new AtomicFile(new File(dir,"access"));
  config=file.getBaseFile().exists()?new JSONObject(new String(Crypto.open(vault.key,file.readFully()),StandardCharsets.UTF_8)):new JSONObject();
 }
 void save()throws Exception{
  byte[] bytes=Crypto.seal(vault.key,config.toString().getBytes(StandardCharsets.UTF_8));
  FileOutputStream out=file.startWrite();
  try{out.write(bytes);file.finishWrite(out);}catch(Exception e){file.failWrite(out);throw e;}
  if(!Arrays.equals(bytes,file.readFully()))throw new IOException();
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
   if(code!=200)throw new IOException();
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
  if(!ready())return;
  Book next=Book.decode(b.encode());
  String cursor="",uid=config.getString("uid"),identity=config.getString("identity");
  int count=0,pages=0,waiting=0,global=0,dates=0;
  boolean balance=false;
  do{
   if(++pages>24)throw new IOException();
   JSONObject page=call("sync",new JSONObject().put("session",config.getString("session")).put("uid",uid).put("index",config.getInt("index")).put("cursor",cursor));
   if(!uid.equals(page.getString("uid")))throw new IOException();
   JSONArray balances=page.getJSONArray("balances");
   for(int i=0;i<balances.length();i++){
    JSONObject v=balances.getJSONObject(i),a=v.getJSONObject("balance_amount");
    if(!"EUR".equals(a.getString("currency"))||!v.getString("balance_type").matches("CLBD|ITBD"))continue;
    next.rows.removeIf(x->x.key.equals("bank-balance"));
    Row row=new Row(10,LocalDate.now(),"Solde comptable",cents(a.getString("amount")),"");
    row.key="bank-balance";next.rows.add(row);balance=true;break;
   }
   JSONArray tx=page.getJSONArray("transactions");
   for(int i=0;i<tx.length();i++){
    JSONObject v=tx.getJSONObject(i),a=v.getJSONObject("transaction_amount");
    String status=v.getString("status");
    if(status.equals("RJCT"))continue;
    if(!a.getString("currency").equals("EUR")||++count>5000)throw new IOException();
    String direction=v.getString("credit_debit_indicator");
    if(!direction.matches("DBIT|CRDT"))throw new IOException();
    long value=Math.abs(cents(a.getString("amount")))*(direction.equals("DBIT")?-1:1);
    JSONArray info=v.optJSONArray("remittance_information");
    String name=info==null?"":info.join(" ").replace("\"","").trim();
    JSONObject party=v.optJSONObject(value<0?"creditor":"debtor");
    if(name.isEmpty()&&party!=null)name=party.optString("name","");
    if(name.isEmpty())name="Opération sans libellé";
    String bookDate=v.isNull("booking_date")?"":v.getString("booking_date");
    String date=v.isNull("transaction_date")?bookDate:v.getString("transaction_date");
    if(!date.equals(bookDate)&&!bookDate.isEmpty())dates++;
    boolean aggregate=norm(name).matches(".*(debit differe|releve (de )?(carte|cb)|total (carte|cb)|debit (mensuel )?(carte|cb)|facture carte).*");
    int kind=aggregate?3:status.equals("PDNG")?1:status.equals("BOOK")?0:13;
    if(aggregate)global++;if(kind==1)waiting++;
    if(date.isEmpty())kind=13;
    Row row=new Row(kind,date.isEmpty()?LocalDate.now():LocalDate.parse(date),name,value,next.category(name));
    String ref=v.isNull("entry_reference")?"":v.getString("entry_reference");
    if(ref.isEmpty()){row.kind=13;ref="unknown:"+row.fingerprint();}
    row.key="eb:"+identity+":"+ref;
    row.batch=bookDate.isEmpty()?"":"date:"+bookDate;
    Plan.merge(next,row);
   }
   cursor=page.getString("cursor");
  }while(!cursor.isEmpty());
  vault.save(next);b.rows=next.rows;
  config.put("last",System.currentTimeMillis()).put("report",count+" opérations sur la fenêtre demandée de 90 jours • "+waiting+" en attente • "+global+" débits globaux possibles • "+dates+" dates distinctes. "+(balance?"Solde comptable reçu.":"Solde comptable indisponible.")+" Vérifier les achats carte sur le relevé.");save();
 }
}
