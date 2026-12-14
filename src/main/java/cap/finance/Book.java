package cap.finance;

import java.io.*;
import java.math.*;
import java.text.Normalizer;
import java.time.*;
import java.util.*;

public final class Book {
 static final String[] types={"Compte","Encours carte","Achat carte réglé","Débit global carte","Virement interne","Revenu prévu","Charge prévue","Enveloppe","Projet","Règle","Solde constaté","Épargne versée","Épargne prévue","À contrôler","Déjà épargné","Échéance"};
 static long cents(String s){
  s=s.replaceAll("[ €\\u00a0\\u202f]","").replace(',','.');
  if(!s.matches("[+-]?[0-9]{1,10}(\\.[0-9]{1,2})?"))throw new IllegalArgumentException("Montant invalide");
  return new BigDecimal(s).movePointRight(2).longValueExact();
 }
 static String money(long n){return BigDecimal.valueOf(n,2).toPlainString().replace('.',',')+" €";}
 static String norm(String s){return Normalizer.normalize(s.toLowerCase(Locale.ROOT),Normalizer.Form.NFD)
  .replaceAll("\\p{M}","").replaceAll("[^a-z0-9]+"," ").trim();}
 public static class Row {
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
 String category(String name){return Classifier.classify(this,name,0);}
 String category(String name,long amount){return Classifier.classify(this,name,amount);}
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
 static final String[] SOURCES={"Carte · comptabilisé","Carte · en attente","Compte · comptabilisé","Compte · en attente","Imports et saisies","Remboursements"};
 static final String[] OMITTED={"Débit global carte","Virement interne","À contrôler","Épargne versée","Crédit en attente"};
 static boolean income(Row r){
  return r.budget()&&r.kind!=1&&r.amount>0&&!r.cat.startsWith("Remboursement");
 }
 static boolean expense(Row r){
  return r.budget()&&(r.amount<0||r.amount>0&&r.kind!=1&&r.cat.startsWith("Remboursement"));
 }
 static boolean cardRow(Row r,String card){
  return r.kind==2||!card.isEmpty()&&r.key.startsWith("eb:"+card+":");
 }
 static int source(Row r,String card){
  if(!expense(r))return -1;
  if(r.amount>0)return 5;
  if(cardRow(r,card))return r.kind==1?1:0;
  if(!r.key.startsWith("eb:"))return 4;
  return r.kind==1?3:2;
 }
 static int omitted(Row r){
  switch(r.kind){
   case 3:return 0;
   case 4:return 1;
   case 13:return 2;
   case 11:return 3;
   case 1:return r.amount>0?4:-1;
   default:return -1;
  }
 }
 // Highlight possible overlaps in existing history. Never delete or reclassify on a guess.
 static Set<Row> suspects(Book b,YearMonth month){
  Set<Row> rows=new HashSet<>();
  Map<String,Row> seen=new HashMap<>();
  for(Row x:b.rows){
   if(!month.equals(YearMonth.from(x.date))||!expense(x)||x.amount>=0)continue;
   if(Plan.aggregate(x.name))rows.add(x);
   String key=x.amount+"|"+x.date+"|"+Classifier.merchant(x.name);
   Row prior=seen.put(key,x);
   if(prior!=null){rows.add(prior);rows.add(x);}
  }
  return rows;
 }
 public static class Breakdown {
  final long[] sums=new long[SOURCES.length];
  final int[] count=new int[SOURCES.length],excluded=new int[OMITTED.length];
  long total;
  Breakdown(Book b,YearMonth m,String card){
   for(Row r:b.rows)if(YearMonth.from(r.date).equals(m)){
    int bucket=source(r,card),skip=omitted(r);
    if(bucket>=0){count[bucket]++;sums[bucket]-=r.amount;total-=r.amount;}
    if(skip>=0)excluded[skip]++;
   }
  }
 }
 static String incomeLabel(Row r){
  if((r.cat.equals("Revenus")||r.cat.equals(Classifier.UNKNOWN))&&Plan.salaryLabel(r.name))return "Salaire";
  return r.cat.isEmpty()?Classifier.UNKNOWN:r.cat;
 }
 static String creditReason(Row r){
  if(r.amount<=0||income(r))return "";
  if(r.kind==13){
   if(r.key.contains(":unknown:"))return "Référence bancaire absente";
   return "Crédit à confirmer";
  }
  if(r.kind==1)return "Crédit en attente";
  if(r.kind==4)return "Virement interne";
  if(r.kind==3)return "Règlement carte";
  if(expense(r))return "Remboursement déduit des dépenses";
  return "";
 }
 public static final class Credits {
  int excluded,review;
  YearMonth latest;
  final Map<String,Long> by=new TreeMap<>();
  Credits(Book b,YearMonth m){
   for(Row r:b.rows){
    YearMonth at=YearMonth.from(r.date);
    if(income(r)&&at.isBefore(m)&&(latest==null||at.isAfter(latest)))latest=at;
    if(!at.equals(m))continue;
    if(income(r))by.merge(incomeLabel(r),r.amount,Long::sum);
    if(!creditReason(r).isEmpty()){excluded++;if(r.kind==13)review++;}
   }
  }
 }
 static List<String> categories(Map<String,Long> by){
  List<String> items=new ArrayList<>(by.keySet());
  items.sort((a,b)->Long.compare(by.get(b),by.get(a)));
  return items;
 }
 public static class Totals{
  long income,out,pending,cash,fixed,saved;
  Map<String,Long> by=new TreeMap<>();
  long net(){return income-out-saved;}
 }
 Totals totals(YearMonth month){
  Totals t=new Totals();
  for(Row r:rows){
   if(r.kind==1&&r.amount<0)t.pending-=r.amount;
   if(!YearMonth.from(r.date).equals(month))continue;
   if(r.kind==0||r.kind==3||r.kind==4||r.kind==11)t.cash+=r.kind==11?-r.amount:r.amount;
   if(r.kind==11)t.saved+=r.amount;
   if(income(r))t.income+=r.amount;
   if(expense(r)){
    t.out-=r.amount;
    allocation(r).forEach((cat,value)->t.by.merge(cat,value,Long::sum));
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
