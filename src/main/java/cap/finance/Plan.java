package cap.finance;

import java.time.*;
import java.util.*;
import static cap.finance.Book.*;

final class Plan {
 long salary,charges,remaining,target,available,forecast;
 int review;
 long expected,pendingMonth;
 boolean hasIncomePlan;
 final List<Row> covered=new ArrayList<>();
 static boolean salaryLabel(String name){
  return (" "+norm(name)+" ").matches(".* (salaire|salaires|paie|paye|remuneration) .*");
 }
 static boolean matches(Row rule,Row actual){
  String key=norm(rule.name);
  if(key.isEmpty())return false;
  if(key.equals("electricite")&&(" "+norm(actual.name)+" ").matches(".* (edf|engie|enedis) .*"))return true;
  if(key.equals("transport")&&("Train".equals(actual.cat)||"Transport".equals(actual.cat)))return true;
  if((" "+norm(actual.name+" "+actual.cat)+" ").contains(" "+key+" "))return true;
  String merchant=Classifier.merchant(rule.name);
  return Classifier.learnable(merchant)&&merchant.equals(Classifier.merchant(actual.name));
 }
 static boolean waiting(String status){return "PDNG".equals(status)||"HOLD".equals(status);}
 static void cancel(Book b,String key){
  b.rows.removeIf(x->x.kind==1&&x.key.equals(key)&&key.startsWith("eb:"));
 }

 final Totals totals;
 final List<Row> due=new ArrayList<>();
 final Map<String,Row> budgets=new LinkedHashMap<>();
 Plan(Book b,YearMonth month){
  totals=b.totals(month);
  long unmatchedCredits=totals.income;
  Set<Row> used=new HashSet<>();
  for(Row r:b.rows){
   YearMonth start=YearMonth.from(r.date);
   if(start.equals(month)&&r.kind==13)review++;
   if(start.isAfter(month))continue;
   if(start.equals(month)&&r.kind==1&&r.amount<0)pendingMonth-=r.amount;
   if(r.kind==5){
    hasIncomePlan=true;salary+=r.amount;
    Row match=null;
    for(Row x:b.rows){
     if(used.contains(x)||x.kind!=0||x.amount<=0||x.cat.startsWith("Remboursement")||!month.equals(YearMonth.from(x.date)))continue;
     if(matches(r,x)||salaryLabel(r.name)&&salaryLabel(x.name)){match=x;break;}
    }
    if(match!=null){used.add(match);covered.add(r);unmatchedCredits-=match.amount;}
    else expected+=r.amount;
   }
   if(r.kind==12)target+=r.amount;
   if(r.kind==7){
    Row old=budgets.get(r.cat);
    if(old==null||!r.date.isBefore(old.date))budgets.put(r.cat,r);
   }
   if(r.kind!=6)continue;
   int interval=r.key.equals("annual")?12:r.key.equals("quarter")?3:1;
   if(java.time.temporal.ChronoUnit.MONTHS.between(start,month)%interval!=0)continue;
   charges+=r.amount;
   Row found=null;
   for(Row x:b.rows){
    if(used.contains(x)||!x.budget()||x.amount!=-r.amount||!month.equals(YearMonth.from(x.date)))continue;
    if(matches(r,x)){
     found=x;break;
    }
   }
   if(found!=null){used.add(found);covered.add(r);}
   else {due.add(r);remaining+=r.amount;}
  }
  // Unidentified credits may already contain the expected salary.
  expected=Math.max(0,expected-unmatchedCredits);
  forecast=totals.income+expected-totals.out-remaining;
  available=forecast-Math.max(target,totals.saved);
 }
 static boolean accepts(Book b,String account,String card){
  if(account.isEmpty()||account.equals(card))return false;
  for(Row x:b.rows)if(x.key.startsWith("eb:")&&!x.key.startsWith("eb:"+account+":")&&
    (card.isEmpty()||!x.key.startsWith("eb:"+card+":")))return false;
  return true;
 }
 static boolean aggregate(String name){
  return (" "+norm(name)+" ").matches(".* (debit differe|releve (de |des )?(achats |operations |paiements )?(cartes?|cb)|total (carte|cb)|debit (mensuel )?(carte|cb)|facture carte|prelevement (mensuel )?(carte|cb)|encours (carte|cb)|reglement (carte|cb)|solde (carte|cb)) .*");
 }
 static int bankKind(boolean card,String status,long value,String name){
  if(aggregate(name)||card&&value>=0)return 13;
  if(waiting(status))return 1;
  return status.equals("BOOK")?(card?2:0):13;
 }
 static void pairHistory(Book b,String account,String card){
  // A legacy session could import the card alone as a current account.
  for(Row x:b.rows){
   if(x.kind!=0)continue;
   if(x.key.startsWith("eb:"+card+":"))x.kind=bankKind(true,"BOOK",x.amount,x.name);
   else if(x.key.startsWith("eb:"+account+":")&&aggregate(x.name))x.kind=13;
  }
 }
 static boolean crossDuplicate(Row x,Row y){
  if(x.amount!=y.amount||!x.key.startsWith("eb:")||!y.key.startsWith("eb:"))return false;
  String[] a=x.key.split(":",3),b=y.key.split(":",3);
  if(a.length<3||b.length<3||a[1].equals(b[1]))return false;
  if(a[2].equals(b[2])||x.date.equals(y.date))return true;
  return Math.abs(java.time.temporal.ChronoUnit.DAYS.between(x.date,y.date))<=45&&
   (Classifier.merchant(x.name).equals(Classifier.merchant(y.name))||x.batch.equals("date:"+y.date)||y.batch.equals("date:"+x.date));
 }
 static boolean pendingPair(Row x,Row y){
  if(x.amount!=y.amount||x.kind!=1&&y.kind!=1||Math.abs(java.time.temporal.ChronoUnit.DAYS.between(x.date,y.date))>45)return false;
  String key=Classifier.merchant(x.name);
  return norm(x.name).equals(norm(y.name))||Classifier.learnable(key)&&key.equals(Classifier.merchant(y.name));
 }
 static void merge(Book b,Row r){
  if(r.key.isEmpty())throw new IllegalArgumentException();
  for(int i=0;i<b.rows.size();i++){
   Row x=b.rows.get(i);
   if(!x.key.equals(r.key))continue;
   if(x.kind==1&&r.kind!=1&&r.amount==x.amount){
    if(!Classifier.UNKNOWN.equals(x.cat))r.cat=x.cat;
    if(r.batch.isEmpty())r.batch=x.batch;
    if(r.kind==0||r.kind==2)r.date=x.date;
    b.rows.set(i,r);
   }else if(x.amount!=r.amount)throw new IllegalArgumentException("Conflit de montant");
   else if((x.budget()||x.kind==13)&&Classifier.UNKNOWN.equals(x.cat)&&!r.cat.isEmpty())x.cat=r.cat;
   return;
  }
  for(Row x:b.rows)if(x.kind<5&&(crossDuplicate(x,r)||x.fingerprint().equals(r.fingerprint())||
    pendingPair(x,r))){
   r.kind=13;break;
  }
  b.rows.add(r);
 }
}
