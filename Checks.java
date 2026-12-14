package cap.finance;

import java.time.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import static cap.finance.Book.*;
import static java.nio.charset.StandardCharsets.UTF_8;

class Checks {
 static int count;
 static void ok(boolean b){if(!b)throw new AssertionError("Échec "+(count+1));count++;}
 interface Attempt{void run()throws Exception;}
 static void reject(Attempt t){try{t.run();}catch(Exception e){ok(true);return;}throw new AssertionError("Rejet attendu");}
 static byte[] zip(String path,String xml)throws Exception{
  ByteArrayOutputStream buf=new ByteArrayOutputStream();
  try(ZipOutputStream z=new ZipOutputStream(buf)){z.putNextEntry(new ZipEntry(path));z.write(xml.getBytes(UTF_8));}
  return buf.toByteArray();
 }
 public static void main(String[] args)throws Exception{
  Book b=new Book();
  ok(cents("-1 234,56 €")==-123456);
  reject(()->cents("1.234"));reject(()->Statement.day("31/02/2026"));
  for(int m=1;m<=12;m++){
   LocalDate d=LocalDate.of(2026,m,1);
   b.rows.add(new Row(0,d,"Salaire",210000,"Revenus"));
   b.rows.add(new Row(0,d,"Loyer",-64000,"Loyer"));
   b.rows.add(new Row(2,d,"Grand Frais",-8000,"Courses"));
   b.rows.add(new Row(3,d.plusDays(24),"Relevé carte",-8000,"Carte"));
   b.rows.add(new Row(0,d,"Retour",2000,"Remboursement Courses"));
   b.rows.add(new Row(11,d,"Versement",30000,"Voyage"));
   Totals t=b.totals(YearMonth.from(d));
   ok(t.net()==110000&&t.out==70000&&t.cash==110000&&t.by.get("Courses")==6000);
  }
  ok(b.category("Intermarché DAC").equals("Carburant"));
  ok(b.category("Super U").equals("Courses"));
  ok(b.category("Wero").equals("À vérifier"));
  LocalDate d=LocalDate.of(2027,1,1);
  b.rows.add(new Row(9,d,"Wero Test",0,"Courses"));ok(b.category("Wero Test 42").equals("Courses"));
  ok(monthly(new Row(8,d.plusMonths(2),"Voyage",10000,""),d,0)==3334);
  String csv="Banque fictive\nDate;Libellé;Débit;Crédit\n01/01/2027;\"Super U; Test\";12,34;\n01/01/2027;Salaire;;100\n";
  List<Row> rows=new Statement().read(csv.getBytes(UTF_8),b,0);
  ok(rows.size()==2&&rows.get(0).amount==-1234&&rows.get(1).amount==10000);
  b.rows.addAll(rows);
  ok(b.possible(new Statement().read(csv.getBytes(UTF_8),b,0).get(0)));
  ok(!b.possible(new Row(0,d,"Autre",-1234,"")));
  String ods="<table xmlns:t='urn:table' xmlns:o='urn:office'><t:table-row><t:table-cell><p>Date</p></t:table-cell><t:table-cell><p>Libellé</p></t:table-cell><t:table-cell><p>Débit (€)</p></t:table-cell></t:table-row><t:table-row><t:table-cell o:date-value='2027-01-01'/><t:table-cell><p>Loyer</p></t:table-cell><t:table-cell o:value='600.01'/></t:table-row></table>";
  ok(new Statement().read(zip("content.xml",ods),b,0).get(0).amount==-60001);
  String x="<worksheet><row><c><v>Date</v></c><c><v>Libellé</v></c><c><v>Montant</v></c></row><row><c><v>2027-01-02</v></c><c><v>Grand Frais</v></c><c><v>-80</v></c></row></worksheet>";
  Row card=new Statement().read(zip("xl/worksheets/sheet1.xml",x),b,1).get(0);
  b.rows.add(card);ok(b.totals(YearMonth.from(d)).pending==8000);
  card.kind=2;ok(b.totals(YearMonth.from(d)).pending==0);
  reject(()->new Statement().read(zip("content.xml","<!DOCTYPE table>"+ods),b,0));
  reject(()->new Statement().read(new byte[0],b,0));
  String pwd="test uniquement";
  byte[] saved=Crypto.backup(b,pwd);
  ok(Arrays.equals(Crypto.restore(saved,pwd).encode(),b.encode()));
  reject(()->Crypto.restore(saved,"autre mot de passe"));
  saved[40]^=1;reject(()->Crypto.restore(saved,pwd));reject(()->Crypto.backup(new Book(),pwd));
  reject(()->Book.decode(new byte[]{1,2,3}));
  if(args.length>0){
   Book ledger=new Book();
   for(String path:args)ledger.rows.addAll(new Statement().read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(path)),ledger,path.endsWith("xlsx")?2:0));
   ok(ledger.rows.size()==3);
   Totals check=ledger.totals(YearMonth.of(2026,11));
   ok(check.out==16050);ok(check.cash== -16050);
  }
  Book p=new Book();
  p.rows.add(new Row(0,d,"Salaire",210000,"Revenus"));p.rows.add(new Row(6,d,"Loyer",64000,""));p.rows.add(new Row(12,d,"Réserve",30000,""));
  YearMonth m=YearMonth.from(d);ok(new Plan(p,m).available==116000);
  p.rows.add(new Row(0,d,"Wero Loyer",-64000,"Loyer"));ok(new Plan(p,m).available==116000);
  Row pending=new Row(1,d,"Grand Frais",-8000,"Courses");pending.key="eb:1";Plan.merge(p,pending);Plan.merge(p,pending);ok(new Plan(p,m).available==108000);
  Row posted=new Row(0,d,"Grand Frais",-8000,"Autre");posted.key="eb:1";Plan.merge(p,posted);ok(p.totals(m).pending==0&&posted.cat.equals("Courses"));
  Row twin=new Row(0,d,"Grand Frais",-8000,"Courses");twin.key="eb:2";Plan.merge(p,twin);ok(twin.kind==13);
  ok(p.category("Wero concert").equals("Loisirs"));ok(p.category("Wero loyer").equals("Loyer"));
  Row mixed=new Row(0,d,"Wero",-20000,"");mixed.cat=split(mixed,"Courses",13000,"Cadeaux");ok(allocation(mixed).get("Cadeaux")==7000);reject(()->split(mixed,"Courses",20001,"Cadeaux"));
  ok(ScheduleGuard.ensure(()->true,()->{throw new AssertionError("Double programmation");}));
  ok(ScheduleGuard.ensure(()->false,()->true));
  ok(!ScheduleGuard.ensure(()->false,()->false));
  ok(!ScheduleGuard.ensure(()->false,()->{throw new SecurityException("ACCESS_NETWORK_STATE");}));
  ok(!ScheduleGuard.ensure(()->{throw new IllegalStateException();},()->true));
  Book local=new Book();
  ok(local.category("PAIEMENT CARTE 12/05 E.LECLERC DOLE",-250).equals("Courses"));
  ok(local.category("INTERMARCHE DAC",-1).equals("Carburant"));
  ok(local.category("CB MC DONALD’S",-1).equals("Restaurants"));
  ok(local.category("PRLV SEPA EDF",-1).equals("Énergie"));
  ok(local.category("VIR inconnu",1).equals("À vérifier"));
  ok(local.category("AVOIR SUPER U",1).equals("Remboursement Courses"));
  ok(local.category("SUPER U",1).equals("À vérifier"));
  LocalDate dayTest=LocalDate.of(2026,1,1);
  Row sample=new Row(0,dayTest,"CB 12/05 Lagon Bleu 444",-125,"Sport");
  local.rows.add(sample);
  local.rows.add(new Row(0,dayTest,"PAIEMENT CARTE Lagon Bleu 12/11",-425,"À vérifier"));
  local.rows.add(new Row(13,dayTest,"PRLV NETFLIX",-800,"À vérifier"));
  local.rows.add(new Row(0,dayTest,"LIDL",-200,"Cadeaux"));
  Classifier.learn(local,sample);
  local=Book.decode(local.encode());
  ok(Classifier.fill(local)==2&&Classifier.fill(local)==0);
  ok(local.rows.get(1).cat.equals("Sport")&&local.rows.get(2).kind==13);
  ok(local.rows.get(3).cat.equals("Cadeaux")&&local.category("Lagon Bleu",125).equals("À vérifier"));
  ok(local.totals(YearMonth.from(dayTest)).out==750);
  Row unseen=new Row(0,dayTest,"CB 123",-10,Classifier.UNKNOWN);unseen.key="eb:fiction";Plan.merge(local,unseen);
  Row enriched=new Row(0,dayTest,"CB 123",-10,"Shopping");enriched.key=unseen.key;Plan.merge(local,enriched);
  ok(unseen.cat.equals("Shopping"));unseen.cat="Sport";Plan.merge(local,enriched);ok(unseen.cat.equals("Sport"));
  Book permanent=new Book();
  permanent.rows.add(new Row(5,d,"Salaire net",210000,""));
  permanent.rows.add(new Row(6,d,"Loyer",64000,""));
  permanent.rows.add(new Row(6,d,"Électricité",4500,""));
  permanent.rows.add(new Row(12,d,"Épargne",30000,""));
  YearMonth future=m.plusMonths(15);
  ok(new Plan(permanent,m.minusMonths(1)).available==0);
  ok(new Plan(permanent,future).available==111500);
  LocalDate fd=future.atDay(2);
  permanent.rows.add(new Row(0,fd,"VIR SALAIRE",208000,"Revenus"));
  permanent.rows.add(new Row(0,fd,"Wero Loyer",-64000,"Loyer"));
  permanent.rows.add(new Row(0,fd,"PRLV SEPA EDF",-4500,"Logement"));
  Plan real=new Plan(permanent,future);
  ok(real.available==109500&&real.expected==0&&real.remaining==0);
  ok(new Plan(permanent,future.plusMonths(1)).available==111500);
  ok(Plan.waiting("PDNG")&&Plan.waiting("HOLD")&&!Plan.waiting("BOOK")&&!Plan.waiting("SCHD"));
  Row auth=new Row(1,fd,"CB test",-4200,"Courses");auth.key="eb:hold";Plan.merge(permanent,auth);
  permanent.rows.add(new Row(1,fd,"Crédit en attente",1000,"Revenus"));
  ok(new Plan(permanent,future).available==105300&&new Plan(permanent,future).pendingMonth==4200);
  Plan.cancel(permanent,auth.key);ok(new Plan(permanent,future).available==109500);
  Plan.merge(permanent,auth);
  Row booked=new Row(0,fd.plusDays(2),"CB test",-4200,"Courses");booked.key=auth.key;Plan.merge(permanent,booked);
  ok(new Plan(permanent,future).pendingMonth==0&&booked.date.equals(fd)&&new Plan(permanent,future).available==105300);
  Plan.cancel(permanent,auth.key);ok(permanent.rows.contains(booked));
  ok(new Plan(Book.decode(permanent.encode()),future.plusMonths(9)).available==111500);
  Book dual=new Book();
  Row current=new Row(0,d,"Salaire",210000,"Revenus");current.key="eb:main:ref";Plan.merge(dual,current);
  ok(Plan.accepts(dual,"main","")&&Plan.accepts(dual,"main","card"));
  ok(!Plan.accepts(dual,"card","card")&&!Plan.accepts(dual,"unrelated",""));
  Row buy=new Row(Plan.bankKind(true,"HOLD",-3200,"Super U"),d,"Super U",-3200,"Courses");
  buy.key="eb:card:ref";Plan.merge(dual,buy);
  ok(!Plan.accepts(dual,"main","")&&Plan.accepts(dual,"main","card"));
  ok(dual.totals(m).pending==3200&&dual.totals(m).out==3200);
  Row finalBuy=new Row(Plan.bankKind(true,"BOOK",-3200,"Super U"),d.plusDays(2),"Super U",-3200,"Courses");
  finalBuy.key=buy.key;Plan.merge(dual,finalBuy);Plan.merge(dual,finalBuy);
  ok(finalBuy.kind==2&&finalBuy.date.equals(d)&&dual.totals(m).pending==0&&dual.totals(m).out==3200);
  ok(dual.totals(m).cash==210000);
  Row mirror=new Row(0,d,"PAIEMENT CB SUPER U",-3200,"Courses");mirror.key="eb:main:other";Plan.merge(dual,mirror);
  ok(mirror.kind==13&&dual.totals(m).out==3200);
  ok(Plan.bankKind(true,"BOOK",3200,"Crédit carte")==13);
  ok(Plan.bankKind(false,"BOOK",-3200,"RELEVE DES ACHATS CARTE 12/26")==13);
  ok(Plan.bankKind(false,"BOOK",-3200,"Prélèvement carte")==13);
  ok(Plan.bankKind(false,"BOOK",-3200,"Carte Super U")==0);
  Row settlement=new Row(3,d,"Débit global",-3200,"");settlement.key="eb:main:global";Plan.merge(dual,settlement);
  settlement.kind=3;
  ok(dual.totals(m).out==3200&&dual.totals(m).cash==206800);
  ok(Plan.accepts(Book.decode(dual.encode()),"main","card"));
  Book legacy=new Book();
  Row oldBuy=new Row(0,d,"Super U",-1000,"Courses");oldBuy.key="eb:card:old";legacy.rows.add(oldBuy);
  Row oldPay=new Row(0,d,"Prélèvement carte",-1000,"Autres");oldPay.key="eb:main:old";legacy.rows.add(oldPay);
  Plan.pairHistory(legacy,"main","card");
  ok(oldBuy.kind==2&&oldPay.kind==13&&legacy.totals(m).out==1000);
  ok(legacy.totals(m).cash==0&&oldBuy.cat.equals("Courses"));
  // TEMPLATE_TESTS
  Book scenario=Book.decode(dual.encode());
  Totals before=scenario.totals(m);
  Row pay=Template.line(5,"Salaire",210000),rent=Template.line(6,"Loyer",64000);
  Row fun=Template.line(7,"Loisirs",12500),food=Template.line(7,"Courses",37000);
  Row power=Template.line(6,"Électricité",15001);power.key="quarter";
  for(Row item:new Row[]{pay,rent,fun,food,power,Template.line(12,"Épargne",60000)})Template.change(scenario,null,item);
  Template model=new Template(scenario);
  ok(model.income==210000&&model.fixed==69001&&model.variable==49500);
  ok(model.saving()==91499&&model.free()==31499);
  ok(scenario.totals(m).cash==before.cash&&scenario.totals(m).out==before.out&&scenario.totals(m).income==before.income);
  ok(model.left(scenario.totals(m))==46300&&model.left(scenario.totals(m.plusMonths(12)))==49500);
  scenario.rows.add(new Row(0,d,"Cadeau",-60000,"Cadeaux"));
  ok(model.left(scenario.totals(m))==46300);
  scenario.rows.add(new Row(0,d,"Courses remboursées",1000,"Remboursement Courses"));
  ok(model.left(scenario.totals(m))==47300);
  scenario.rows.add(new Row(0,d,"Festival",-50000,"Loisirs"));
  ok(model.left(scenario.totals(m))==-2700);
  reject(()->Template.change(scenario,null,Template.line(7,"courses",5000)));
  reject(()->Template.line(6,"Loyer",-500));
  Template.change(scenario,food,Template.line(7,"Courses",40000));
  ok(new Template(scenario).left(scenario.totals(m))==300);
  Template.change(scenario,fun,null);
  Template reload=new Template(Book.decode(scenario.encode()));
  ok(reload.variable==40000&&reload.target==60000&&reload.fixed==69001);
  ok(scenario.totals(m.plusMonths(1)).income==0&&scenario.totals(m.plusMonths(1)).out==0);
  // AUDIT_TESTS
  Book audit=new Book();
  Row grocery=new Row(2,d,"Super U",-4600,"Courses");grocery.key="eb:card:purchase";
  Row hold=new Row(1,d,"Cinéma",-1000,"Loisirs");hold.key="eb:card:hold";
  Row fee=new Row(0,d,"Abonnement",-2600,"Abonnements");fee.key="eb:main:subscription";
  Row reserve=new Row(1,d,"Facture",-700,"Logement");reserve.key="eb:main:pending";
  Collections.addAll(audit.rows,grocery,hold,fee,reserve,
   new Row(0,d,"Saisie",-1500,"Courses"),new Row(0,d,"Retour",300,"Remboursement Courses"),
   new Row(0,d,"Salaire",210000,"Revenus"),new Row(3,d,"Relevé de carte",-4600,""),
   new Row(4,d,"Livret",-1100,""),new Row(11,d,"Projet",2200,""),new Row(13,d,"Doublon ?",-1000,""),
   new Row(1,d,"Crédit en attente",3500,""),new Row(10,d,"Solde",300000,""),
   new Row(0,d.minusMonths(1),"Mois passé",-6000,""));
  Breakdown detail=new Breakdown(audit,m,"card");
  ok(Arrays.equals(detail.sums,new long[]{4600,1000,2600,700,1500,-300}));
  ok(Arrays.equals(detail.excluded,new int[]{1,1,1,1,1}));
  ok(detail.total==10100&&detail.total==audit.totals(m).out&&audit.totals(m).income==210000);
  ok(audit.totals(m).by.values().stream().mapToLong(Long::longValue).sum()==detail.total);
  ok(new Breakdown(audit,m.minusMonths(1),"card").total==6000);
  ok(new Breakdown(audit,m.plusMonths(1),"card").total==0);
  ok(Plan.pendingPair(hold,new Row(2,d.plusDays(2),"CB CINEMA",-1000,"")));
  ok(!Plan.pendingPair(hold,new Row(2,d.plusDays(51),"CB CINEMA",-1000,"")));
  ok(!Plan.pendingPair(hold,new Row(2,d.plusDays(2),"CB CINEMA",-1500,"")));
  ok(suspects(audit,m).isEmpty());
  Row echo=new Row(0,d,"CB Super U",-4600,"Courses");audit.rows.add(echo);
  ok(suspects(audit,m).containsAll(Arrays.asList(echo,grocery)));
  echo.kind=13;ok(suspects(audit,m).isEmpty());
  Row statement=new Row(0,d,"RELEVE CARTE",-4600,"Autres");audit.rows.add(statement);
  ok(suspects(audit,m).contains(statement));
  statement.kind=3;ok(new Breakdown(audit,m,"card").total==10100);
  // CREDIT_TESTS
  Book creditsBook=new Book();
  creditsBook.rows.add(Template.line(5,"Salaire",222000));
  creditsBook.rows.add(new Row(0,d.minusMonths(1),"Paie",220000,"Revenus"));
  creditsBook.rows.add(new Row(13,d,"Crédit à vérifier",17000,Classifier.UNKNOWN));
  creditsBook.rows.add(new Row(1,d,"Crédit futur",2500,"Revenus"));
  creditsBook.rows.add(new Row(4,d,"Compte épargne",19000,"Interne"));
  creditsBook.rows.add(new Row(0,d,"Retour",2000,"Remboursement Courses"));
  Credits empty=new Credits(creditsBook,m);
  ok(empty.by.isEmpty()&&empty.latest.equals(m.minusMonths(1)));
  ok(empty.excluded==4&&empty.review==1);
  ok(creditsBook.totals(m).income==0&&creditsBook.totals(m).out==-2000);
  creditsBook.rows.add(new Row(0,d,"VIR SALAIRE",230000,"Revenus"));
  creditsBook.rows.add(new Row(0,d,"Vente",4000,"Vente"));
  Credits paid=new Credits(creditsBook,m);
  ok(paid.by.get("Salaire")==230000&&paid.by.get("Vente")==4000);
  ok(paid.by.values().stream().mapToLong(Long::longValue).sum()==creditsBook.totals(m).income);
  ok(Classifier.options(creditsBook,true).contains("Salaire"));
  ok(!Classifier.options(creditsBook,false).contains("Salaire"));
  for(int z=0;z<15;z++)creditsBook.rows.add(new Row(0,d,"Test",-100-z,"Catégorie "+z));
  List<String> all=categories(creditsBook.totals(m).by);
  ok(all.size()==16&&all.get(0).equals("Catégorie 14")&&all.get(15).equals("Courses"));
  ok(Classifier.options(Book.decode(creditsBook.encode()),false).contains("Catégorie 14"));
  ok(creditsBook.category("RECHARGE IONITY",-1200).equals("Recharge électrique"));
  ok(creditsBook.category("PRLV FREE MOBILE",-1800).equals("Téléphone"));
  ok(creditsBook.category("Parking gare",-100).equals("Stationnement"));
  reject(()->Classifier.custom("@in"));reject(()->Classifier.custom("a|b"));reject(()->Classifier.custom("Remboursement cinéma"));
  System.out.println(count+" contrôles réussis");
 }
}
