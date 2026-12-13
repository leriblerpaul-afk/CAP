package cap.finance;

import java.io.*;
import java.math.*;
import java.text.Normalizer;
import java.time.*;
import java.util.*;

final class Book {
 static final String[] types={"Compte","Encours carte","Achat carte réglé","Débit global carte","Virement interne","Revenu prévu","Charge prévue","Enveloppe","Projet","Règle","Solde constaté","Épargne versée","Épargne prévue","À contrôler","Déjà épargné","Échéance"};
 static long cents(String s){
  s=s.replaceAll("[ €\\u00a0\\u202f]","").replace(',','.');
  if(!s.matches("[+-]?[0-9]{1,10}(\\.[0-9]{1,2})?"))throw new IllegalArgumentException("Montant invalide");
  return new BigDecimal(s).movePointRight(2).longValueExact();
 }
 static String money(long n){return BigDecimal.valueOf(n,2).toPlainString().replace('.',',')+" €";}
 static String norm(String s){return Normalizer.normalize(s.toLowerCase(Locale.ROOT),Normalizer.Form.NFD)
  .replaceAll("\\p{M}","").replaceAll("[^a-z0-9]+"," ").trim();}
 static class Row {
  int kind;
  LocalDate date;
  String name,cat,batch="",key="";
  long amount;
  Row(int k,LocalDate d,String n,long a,String c){
   if(k<0||k>=types.length||n.trim().isEmpty()||n.length()>512||c.length()>128||a>999999999999L||a< -999999999999L||k>=5&&k!=10&&k!=13&&a<0||d.getYear()<1900||d.getYear()>2200)throw new IllegalArgumentException();
   kind=k;date=d;name=n.trim();amount=a;cat=c.trim();
  }
  String fingerprint(){return date+"|"+amount+"|"+norm(name);}
  boolean budget(){return kind<=2;}
 }
 ArrayList<Row> rows=new ArrayList<>();
 String category(String name){
  String n=" "+norm(name)+" ";
  if(n.contains(" wero ")&&n.contains(" loyer "))return "Loyer";
  if(n.contains(" wero ")&&n.contains(" concert "))return "Loisirs";
  for(int i=rows.size()-1;i>=0;i--){
   Row r=rows.get(i);
   if(r.kind==9&&!norm(r.name).isEmpty()&&n.contains(" "+norm(r.name)+" "))return r.cat;
  }
  String[] patterns={"dac|station|essence|carburant","leclerc|grand frais|super u|intermarche|carrefour|lidl|aldi","loyer|electricite|edf","myprotein","mc donald s|mcdonald s|mcdo","salaire|paie","sncf|ter","netflix|spotify","concert|cinema","pharmacie","restaurant|burger king|kfc"};
  String[] cats={"Carburant","Courses","Loyer","Compléments","Restaurants","Revenus","Train","Abonnements","Loisirs","Santé","Restaurants"};
  for(int i=0;i<patterns.length;i++)if(n.matches(".* ("+patterns[i]+") .*"))return cats[i];
  return "À vérifier";
 }
 boolean possible(Row r){
  for(Row x:rows)if(x.kind<5&&x.fingerprint().equals(r.fingerprint()))return true;
  return false;
 }
 static long ceil(long a,long b){return a<=0?0:1+(a-1)/b;}
 static long monthly(Row r,LocalDate now,long saved){
  return ceil(r.amount-saved,Math.max(1,java.time.temporal.ChronoUnit.MONTHS.between(YearMonth.from(now),YearMonth.from(r.date))+1));
 }
 static String split(Row r,String one,long amount,String two){
  if(!r.budget()||r.amount>=0||one.isEmpty()||two.isEmpty()||one.contains("|")||two.contains("|")||one.equals(two)||amount<=0||amount>=-r.amount)throw new IllegalArgumentException();
  String result=one+"|"+amount+"|"+two;
  if(result.length()>128)throw new IllegalArgumentException();
  return result;
 }
 static Map<String,Long> allocation(Row r){
  Map<String,Long> m=new LinkedHashMap<>();
  String[] fields=r.cat.split("[|]",-1);
  if(fields.length==3&&fields[1].matches("[0-9]{1,12}")&&r.amount<0){
   long n=Long.parseLong(fields[1]);
   if(n>0&&n< -r.amount){m.put(fields[0],n);m.merge(fields[2],-r.amount-n,Long::sum);return m;}
  }
  m.put(r.cat.replaceFirst("^Remboursement *",""),-r.amount);return m;
 }
 static class Totals{
  long income,out,pending,cash,fixed,saved;
  Map<String,Long> by=new TreeMap<>();
  long net(){return income-out-saved;}
 }
 Totals totals(YearMonth month){
  Totals t=new Totals();
  for(Row r:rows){
   if(r.kind==1)t.pending-=r.amount;
   if(!YearMonth.from(r.date).equals(month))continue;
   if(r.kind==0||r.kind==3||r.kind==4||r.kind==11)t.cash+=r.kind==11?-r.amount:r.amount;
   if(r.kind==11)t.saved+=r.amount;
   if(r.budget()){
    if(r.amount>0&&!r.cat.startsWith("Remboursement"))t.income+=r.amount;
    else {
     t.out-=r.amount;
     allocation(r).forEach((cat,value)->t.by.merge(cat,value,Long::sum));
    }
   }
  }
  return t;
 }
 byte[] encode()throws IOException{
  if(rows.size()>20000)throw new IOException();
  ByteArrayOutputStream buf=new ByteArrayOutputStream();
  DataOutputStream out=new DataOutputStream(buf);
  out.writeUTF("CAP1");out.writeInt(rows.size());
  for(Row r:rows){
   out.writeInt(r.kind);out.writeUTF(r.date.toString());out.writeUTF(r.name);
   out.writeLong(r.amount);out.writeUTF(r.cat);out.writeUTF(r.batch);out.writeUTF(r.key);
  }
  if(buf.size()>8000000)throw new IOException();
  return buf.toByteArray();
 }
 static Book decode(byte[] data)throws IOException{
  DataInputStream in=new DataInputStream(new ByteArrayInputStream(data));
  if(!"CAP1".equals(in.readUTF()))throw new IOException();
  int count=in.readInt();
  if(count<0||count>20000)throw new IOException();
  Book b=new Book();
  while(count-->0){
   Row r=new Row(in.readInt(),LocalDate.parse(in.readUTF()),in.readUTF(),in.readLong(),in.readUTF());
   r.batch=in.readUTF();r.key=in.readUTF();b.rows.add(r);
  }
  if(in.read()!=-1)throw new IOException();
  return b;
 }
}
