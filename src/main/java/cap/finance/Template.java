package cap.finance;
import java.time.*;
import java.util.*;
import static cap.finance.Book.*;

/** Date-free monthly model. Dates on legacy rows are only used to resolve old versions. */
public final class Template {
 static final LocalDate UNDATED=LocalDate.of(2000,1,1);
 long income,fixed,variable,target;
 final Map<String,Row> caps=new LinkedHashMap<>();
 static long monthly(Row r){
  return ceil(r.amount,r.key.equals("annual")?12:r.key.equals("quarter")?3:1);
 }
 Template(Book book){
  for(Row r:book.rows){
   if(r.kind==5)income+=r.amount;
   if(r.kind==6)fixed+=monthly(r);
   if(r.kind==12)target+=r.amount;
   if(r.kind==7){
    Row old=caps.get(r.cat);
    if(old==null||!r.date.isBefore(old.date))caps.put(r.cat,r);
   }
  }
  for(Row r:caps.values())variable+=r.amount;
 }
 long saving(){return income-fixed-variable;}
 long free(){return saving()-target;}
 long used(Totals t){
  long result=0;
  for(String cat:caps.keySet())result+=t.by.getOrDefault(cat,0L);
  return result;
 }
 long left(Totals t){return variable-used(t);}
 static Row line(int kind,String name,long amount){
  if(name.trim().isEmpty()||amount<=0||name.contains("|")||name.length()>128)throw new IllegalArgumentException();
  return new Row(kind,UNDATED,name,amount,kind==7?name:"");
 }
 static void change(Book b,Row old,Row next){
  if(next!=null)for(Row x:b.rows){
   if(x==old||x.kind!=next.kind)continue;
   if(x.kind==7&&old!=null&&x.cat.equals(old.cat))continue;
   if(x.kind==12||norm(x.name).equals(norm(next.name)))throw new IllegalArgumentException();
  }
  if(old!=null){
   if(old.kind==7)b.rows.removeIf(x->x.kind==7&&x.cat.equals(old.cat));
   else b.rows.remove(old);
  }
  if(next!=null)b.rows.add(next);
 }
}
