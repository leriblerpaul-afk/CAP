package cap.finance;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.net.Uri;
import java.io.*;
import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.*;
import static cap.finance.Book.*;

public class Main extends Activity {
 static int navy=0xff0b2336,mint=0xff52d6ba,gold=0xffe9c686,panel=0xff16374b,white=0xfff5f7fa;
 final String[] tabs={"Accueil","Dépenses","Objectifs"};
 Book book=new Book();
 Vault vault;
 int tab,mode,limit=60;
 boolean hidden,busy;
 YearMonth month=YearMonth.now();
 LinearLayout body;
 String query="";
 final ExecutorService worker=Executors.newSingleThreadExecutor();
 interface Task{Runnable run()throws Exception;}
 void async(Task t){
  if(busy)return;
  busy=true;
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
  worker.execute(()->{
   Runnable end;
   try{end=t.run();}catch(Exception e){end=()->msg(e instanceof Bank.Failure?Bank.explain(e):e instanceof IOException?"Action impossible. Vérifiez la connexion, la configuration ou le fichier.":"Échec • Vérifiez les données saisies.");}
   Runnable done=end;
   runOnUiThread(()->{
    busy=false;getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    if(!isDestroyed()&&!isFinishing())done.run();
   });
  });
 }
 public void onCreate(android.os.Bundle state){
  super.onCreate(state);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  TextView loading=new TextView(this);loading.setText("   CAP   •   Ouverture du coffre…");loading.setGravity(17);setContentView(loading);
  async(()->{
   try{vault=new Vault(getNoBackupFilesDir());book=vault.load();bank=new Bank(getNoBackupFilesDir(),vault);return ()->{draw();if(getIntent().getData()!=null)callback(getIntent());else if(bank.ready()){scheduleDaily();if(System.currentTimeMillis()-bank.config.optLong("last")>21600000L)refresh();}};}
   catch(Exception e){return ()->loading.setText("Coffre inaccessible. Conservez les données de l’application.");}
  });
 }
 private void scheduleDaily(){
  if(!Daily.schedule(this))msg("Synchronisation quotidienne indisponible. Actualisation manuelle possible.");
 }
 protected void onDestroy(){worker.shutdown();super.onDestroy();}
 public void onBackPressed(){if(!busy){if(tab!=0){tab=0;draw();}else super.onBackPressed();}}
 int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 void msg(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 LinearLayout box(boolean horizontal){
  LinearLayout l=new LinearLayout(this);l.setBackgroundColor(panel);l.setOrientation(horizontal?0:1);return l;
 }
 void skin(View v,int color){
  GradientDrawable bg=new GradientDrawable();bg.setColor(color);bg.setCornerRadius(dp(18));v.setBackground(bg);
 }
 TextView label(LinearLayout parent,String s,int size,int color){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setPadding(dp(9),dp(10),dp(9),dp(10));
  if(size>=18)v.setTypeface(Typeface.DEFAULT_BOLD);
  parent.addView(v);return v;
 }
 TextView btn(LinearLayout p,String text,Runnable action){
  TextView v=label(p,text,14,mint);v.setGravity(17);v.setMinHeight(dp(48));v.setTypeface(Typeface.DEFAULT_BOLD);
  v.setOnClickListener(x->{if(!busy){x.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);action.run();}});
  if(p.getOrientation()==0)v.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
  return v;
 }
 LinearLayout card(String title){
  LinearLayout l=box(false);skin(l,panel);l.setPadding(dp(8),dp(5),dp(8),dp(8));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);body.addView(l,lp);
  label(l,title,15,gold);return l;
 }
 String cash(long x){return hidden?"••••":money(x);}
 void info(LinearLayout l,String s){label(l,s,15,white);}
 Bank bank;
 boolean dark;
 String selected="";
 Plan plan;
 void draw(){
  dark=getPreferences(0).getBoolean("nuit",(getResources().getConfiguration().uiMode&48)==32);
  white=dark?0xfff3fbff:0xff102f46;panel=dark?0xff143348:0xffffffff;
  mint=dark?0xff52d6ba:0xff007366;gold=dark?0xffe9c686:0xff526d80;
  int bg=dark?0xff081e2f:0xfff1f5f8;
  getWindow().getDecorView().setSystemUiVisibility(dark?0:8208);
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(panel);
  LinearLayout root=box(false);root.setBackgroundColor(bg);
  root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
  LinearLayout head=box(true);root.addView(head);head.setGravity(16);head.setPadding(dp(12),dp(6),dp(12),dp(3));
  ImageView logo=new ImageView(this);logo.setImageResource(R.mipmap.launcher);head.addView(logo,dp(38),dp(38));
  label(head,"CAP",22,white);head.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
  btn(head,hidden?"Afficher":"Masquer",()->{hidden=!hidden;draw();}).setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
  TextView settings=btn(head,"⚙",this::settings);settings.setTextSize(24);settings.setContentDescription("Réglages");settings.setLayoutParams(new LinearLayout.LayoutParams(dp(52),-2));
  ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  scroll.setOnTouchListener(new View.OnTouchListener(){
   float y;
   public boolean onTouch(View v,MotionEvent e){
    if(e.getAction()==0)y=scroll.getScrollY()==0?e.getRawY():Float.MAX_VALUE;
    if(e.getAction()==1&&e.getRawY()-y>dp(90)&&!busy)refresh();
    return false;
   }
  });
  body=box(false);body.setBackgroundColor(bg);body.setPadding(dp(16),0,dp(16),dp(22));scroll.addView(body);
  LinearLayout nav=box(true);root.addView(nav);nav.setBackgroundColor(panel);nav.setPadding(dp(6),dp(6),dp(6),dp(6));
  for(int i=0;i<3;i++){
   int j=i;TextView v=btn(nav,tabs[i],()->{tab=j;selected="";query="";limit=60;draw();});
   v.setPadding(0,dp(9),0,dp(9));if(i==tab)skin(v,0x2421b69f);else v.setTextColor(gold);
  }
  if(tab!=2){
   LinearLayout dates=box(true);dates.setBackgroundColor(bg);body.addView(dates);dates.setGravity(16);
   btn(dates,"❮",()->{month=month.minusMonths(1);draw();}).setContentDescription("Mois précédent");
   label(dates,month.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy",Locale.FRANCE)),18,white);
   btn(dates,"❯",()->{month=month.plusMonths(1);draw();}).setContentDescription("Mois suivant");
  }
  plan=new Plan(book,month);
  ArrayList<Row> sorted=new ArrayList<>(book.rows);sorted.sort((a,b)->b.date.compareTo(a.date));
  if(tab==0)home(sorted);else if(tab==1)expenses(sorted);else goals(sorted);
  setContentView(root);
  if(android.animation.ValueAnimator.areAnimatorsEnabled()){body.setAlpha(.5f);body.setTranslationY(dp(7));body.animate().translationY(0).alpha(1).setDuration(210);}
 }
 void gauge(LinearLayout l,long amount,long total){
  if(!hidden){Art art=new Art(this,0,(double)amount/Math.max(1,total),null);l.addView(art,-1,dp(8));}
 }
 void openCategory(String cat){tab=1;selected=cat;query="";draw();}
 void home(List<Row> rows){
  Totals t=plan.totals;
  LinearLayout hero=card("DISPONIBLE ESTIMÉ");
  ((TextView)hero.getChildAt(0)).setTextColor(0xff99ecda);
  GradientDrawable gradient=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{navy,0xff10555e});gradient.setCornerRadius(dp(24));hero.setBackground(gradient);
  label(hero,plan.review>0?"À vérifier":t.income==0?"À compléter":cash(plan.available),32,0xffffffff);
  if(bank.config.has("last")){
   if(bank.config.optBoolean("balance")){
    for(Row row:rows)if(row.key.equals("bank-balance")){
     label(hero,row.name+"   "+cash(row.amount)+"  •  "+row.date,14,0xff99ecda);break;
    }
   }else label(hero,"Solde bancaire indisponible",15,0xffffd087);
   if(bank.config.optInt("count")==0)label(hero,"Aucune opération reçue sur 90 jours",15,0xffffd087);
   else label(hero,"Détail carte différée à vérifier",14,0xffffd087);
  }
  label(hero,"Dépenses   "+cash(t.out)+"\nÉpargne versée   "+cash(t.saved)+"   /   "+cash(plan.target),15,0xffe8fafa);
  TextView status=btn(hero,bank.status()+"   ›",()->{if(bank.ready())refresh();else connect();});status.setTextColor(0xff91ebd9);
  hero.setOnClickListener(v->finances());
  if(!book.rows.isEmpty())btn(hero,"Détail du calcul   ›",this::finances).setTextColor(0xffe6f4f4);
  if(book.rows.isEmpty()&&!bank.ready()){
   LinearLayout start=card("Bienvenue à bord");
   info(start,"Chaque euro a une destination.");
   btn(start,"Configurer mon mois   →",this::setup);
  }else{
   if(plan.review>0)btn(body,plan.review+" opération(s) à contrôler",()->openCategory("#"));
   if(t.income==0)btn(body,"Saisir un revenu reçu",()->edit(null,0,"Revenus"));
   if(plan.target==0)btn(body,"Préparer mon mois",this::finances);
  }
  LinearLayout budgets=card("Mes budgets");
  String tip="";
  int n=0;
  for(Row r:plan.budgets.values()){
   if(n++==3)break;
   long used=t.by.getOrDefault(r.cat,0L);
   TextView v=label(budgets,r.cat+"     "+cash(used)+" / "+cash(r.amount)+"   ›",16,white);
   v.setOnClickListener(x->openCategory(r.cat));gauge(budgets,used,r.amount);
   if(tip.isEmpty())tip=r.amount>=used?"Il reste "+cash(r.amount-used)+" pour « "+r.cat+" ».":"« "+r.cat+" » dépasse le budget de "+cash(used-r.amount)+".";
  }
  btn(budgets,"Gérer les budgets",this::finances);
  Row goal=null;for(Row r:rows)if(r.kind==8&&(goal==null||norm(r.name).contains("polynesie")))goal=r;
  if(goal!=null){
   LinearLayout g=card(goal.name+"   ›");g.addView(new Art(this,2,hidden?0:(double)saved(goal)/Math.max(1,goal.amount),null),-1,dp(100));long s=saved(goal);info(g,cash(s)+" sur "+cash(goal.amount));gauge(g,s,goal.amount);g.setOnClickListener(v->{tab=2;draw();});
  }else btn(body,"Préparer la Polynésie   →",()->{tab=2;draw();});
  if(!tip.isEmpty())label(body,tip,15,mint);
 }
 void expenses(List<Row> rows){
  Totals t=plan.totals;
  if(selected.isEmpty()){
   LinearLayout l=card("Dépenses nettes");
   label(l,cash(t.out),29,white);
   long previous=book.totals(month.minusMonths(1)).out;
   info(l,"Mois précédent   "+cash(previous)+"  •  données partielles");
   if(!hidden&&!t.by.isEmpty()){
    l.addView(new Art(this,1,1,new ArrayList<>(t.by.values())),-1,dp(150));
    int i=0;
    for(String name:t.by.keySet()){
     long v=t.by.get(name);if(v<=0)continue;
     LinearLayout line=box(true);l.addView(line);
     label(line,"●",16,Art.colors[i++%Art.colors.length]);label(line,name+"   "+cash(v)+"    ›",16,white);
     line.setOnClickListener(x->openCategory(name));
    }
   }
  }else{
   btn(body,"‹   Toutes les opérations",()->openCategory(""));
   if(!selected.equals("#")){
    LinearLayout l=card(selected);long sum=t.by.getOrDefault(selected,0L);
    label(l,cash(sum),26,white);
    Row r=plan.budgets.get(selected);
    Map<String,Long> merchants=new TreeMap<>();
    for(Row x:rows)if(x.budget()&&YearMonth.from(x.date).equals(month)&&allocation(x).containsKey(selected))
     merchants.merge(x.name,allocation(x).get(selected),Long::sum);
    if(selected.equals("Courses"))merchants.entrySet().stream().sorted(Map.Entry.<String,Long>comparingByValue().reversed()).limit(5).forEach(e->info(l,e.getKey()+"   "+cash(e.getValue())));
    if(r!=null){gauge(l,sum,r.amount);info(l,"Reste   "+cash(r.amount-sum)+"   •   par semaine ≈ "+cash(r.amount*7/month.lengthOfMonth()));}
    long avg=0;int months=0;
    for(int i=1;i<=6;i++){Long v=book.totals(month.minusMonths(i)).by.get(selected);if(v!=null){avg+=v;months++;}}
    if(months>0)info(l,"Moyenne indicative   "+cash(avg/months)+"\n"+months+" mois renseignés, potentiellement incomplets");
    btn(l,r==null?"Créer ce budget":"Modifier ce budget",()->edit(r,7,selected));
   }
  }
  LinearLayout actions=box(true);skin(actions,panel);body.addView(actions);
  btn(actions,"＋ Ajouter",()->edit(null,0));btn(actions,"Importer",this::chooseImport);btn(actions,"Filtrer",this::filter);
  int count=0;
  for(Row r:rows)if((r.kind<5||r.kind==11||r.kind==13)&&month.equals(YearMonth.from(r.date))&&(selected.isEmpty()||selected.equals("#")&&r.kind==13||allocation(r).containsKey(selected))&&norm(r.name+" "+r.cat+" "+types[r.kind]).contains(norm(query))){
   if(++count>limit)continue;
   LinearLayout l=card(r.date+"   •   "+(r.kind==0?(r.cat.contains("|")?"Dépense répartie":r.cat):types[r.kind]));
   label(l,r.name+"    "+cash(r.kind==11?-r.amount:r.amount),16,white);
   if(r.cat.contains("|")&&!hidden)allocation(r).forEach((c,a)->info(l,c+"   "+cash(a)));
   if(r.batch.startsWith("date:")&&!r.batch.substring(5).equals(r.date.toString()))info(l,"Comptabilisé le "+r.batch.substring(5));
   l.setOnClickListener(v->edit(r,r.kind));
  }
  if(count==0){
   label(body,"Aucune opération",19,white);
   info(body,"Choisissez un autre mois ou ajoutez vos premières dépenses.");
   if(!bank.ready())btn(body,"Connecter ma banque   →",this::connect);
  }
  if(count>limit)btn(body,"Voir la suite",()->{limit+=60;draw();});
 }
 long saved(Row goal){
  long s=0;for(Row r:book.rows)if((r.kind==11||r.kind==14)&&r.cat.equals(goal.name))s+=r.amount;return s;
 }
 void goals(List<Row> rows){
  label(body,"Mes destinations",24,white);
  int count=0;
  for(Row r:rows)if(r.kind==8){
   count++;long s=saved(r),left=Math.max(0,r.amount-s);
   LocalDate now=LocalDate.now();long days=ChronoUnit.DAYS.between(now,r.date);
   long months=Math.max(0,ChronoUnit.MONTHS.between(YearMonth.now(),YearMonth.from(r.date))+1);
   LinearLayout g=card(r.name+"    •    "+(days>=0?"J − "+days:"Échéance passée"));
   g.addView(new Art(this,2,hidden?0:(double)s/Math.max(1,r.amount),null),-1,dp(155));
   label(g,cash(s)+" sur "+cash(r.amount),21,white);
   gauge(g,s,r.amount);
   info(g,"Reste   "+cash(left)+"\nEffort mensuel   "+cash(monthly(r,now,s)));
   btn(g,"＋   Verser",()->edit(null,11,r.name));
   btn(g,"Modifier le projet",()->edit(r,8));
   for(Row x:rows)if((x.kind==15||x.kind==14||x.kind==11)&&x.cat.equals(r.name)){
    TextView v=label(g,x.date+"   "+x.name+"  "+cash(x.amount),14,white);v.setOnClickListener(z->edit(x,x.kind));
   }
   btn(g,"＋   Échéance",()->edit(null,15,r.name));
   LinearLayout sim=card("Et si j’économisais plus ?");
   TextView result=label(sim,"",16,white);SeekBar slider=new SeekBar(this);slider.setMax(40);sim.addView(slider);
   Plan current=new Plan(book,YearMonth.now());
   long baseline=current.target;
   long projection=s+baseline*Math.max(0,months-1)+(months>0?Math.max(0,baseline-current.totals.saved):0);
   Runnable update=()->{long extra=slider.getProgress()*500L;result.setText("+"+cash(extra)+" / mois   →   +"+cash(extra*months)+"\nAu départ ≈ "+cash(projection+extra*months)+"\nSi tout le plan mensuel va à ce projet, mois courant inclus, avant échéances.");};
   slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int i,boolean b){update.run();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});update.run();
  }
  if(count==0){
   LinearLayout g=card("Polynésie 2027");g.addView(new Art(this,2,0,null),-1,dp(155));info(g,"Chaque euro a une destination.");
  }
  btn(body,"＋   Créer un objectif",()->edit(null,8));
 }
 void setup(){
  if(hidden)return;
  LinearLayout l=box(false);EditText[] fields=new EditText[4];String[] names={"Salaire net","Loyer","Épargne mensuelle","Courses"};
  for(int i=0;i<4;i++)fields[i]=field(l,names[i]+" (€)","");
  info(l,"Facultatif • le salaire prévu n’est pas encore encaissé.");
  dialog("Mon mois",l,"Valider",()->{
   Book b=copy();int[] kinds={5,6,12,7};
   for(int i=0;i<4;i++)if(!val(fields[i]).isEmpty())b.rows.add(new Row(kinds[i],month.atDay(1),names[i],cents(val(fields[i])),names[i]));
   commit(b);
  });
 }
 void finances(){
  LinearLayout l=box(false);
  info(l,"Revenus prévus   "+cash(plan.salary)+"\nRevenus reçus   "+cash(plan.totals.income)+"\nCharges à couvrir   "+cash(plan.remaining)+"\nMarge prévue avant épargne   "+cash(plan.forecast)+"\nEncours tous mois   "+cash(plan.totals.pending));
  info(l,"Disponible = revenus reçus − dépenses − charges restantes − maximum entre épargne prévue et versée. Les données peuvent être incomplètes.");
  Row last=null;
  for(Row r:book.rows)if(r.kind==10&&(last==null||!r.date.isBefore(last.date)))last=r;
  if(last!=null)info(l,"Solde constaté le "+last.date+"   "+cash(last.amount));
  AlertDialog d=dialog("Mon mois",l,"Fermer",()->{});
  if(hidden)return;
  Set<String> suggested=new HashSet<>();
  for(Row x:book.rows)if(x.kind==0&&x.amount<0&&YearMonth.from(x.date).equals(month)&&
    book.rows.stream().noneMatch(r->r.kind==6&&norm(x.name).contains(norm(r.name)))&&
    book.rows.stream().anyMatch(y->y.kind==0&&y.amount==x.amount&&norm(y.name).equals(norm(x.name))&&YearMonth.from(y.date).equals(month.minusMonths(1)))&&suggested.add(x.name)){
     btn(l,"Charge répétée ? "+x.name+"  "+cash(-x.amount),()->{d.dismiss();edit(null,6,x.name,money(-x.amount).replace(" €",""));});
     if(suggested.size()>=3)break;
  }
  for(int k:new int[]{5,6,7,12,9,10}){
   btn(l,"＋  "+types[k],()->{d.dismiss();edit(null,k);});
   for(Row r:book.rows)if(r.kind==k&&k!=10){
    TextView v=label(l,r.name+"    "+(k==9?r.cat:cash(r.amount))+(plan.due.contains(r)?"   • prévu":""),16,white);
    v.setOnClickListener(x->{d.dismiss();edit(r,k);});
   }
  }
 }
 EditText field(LinearLayout l,String hint,String value){
  EditText e=new EditText(l.getContext());e.setTextColor(white);e.setHintTextColor(gold);e.setHint(hint);e.setText(value);e.setSingleLine();e.setSaveEnabled(false);e.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
  l.addView(e);return e;
 }
 String val(EditText e){return e.getText().toString().trim();}
 AlertDialog dialog(String title,LinearLayout content,String yes,Runnable action){
  ScrollView s=new ScrollView(this);s.addView(content);content.setPadding(dp(15),0,dp(15),0);
  AlertDialog d=new AlertDialog.Builder(this,dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setTitle(title).setView(s).setNegativeButton("Annuler",null).setPositiveButton(yes,null).create();
  d.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);d.show();
  d.getButton(-1).setOnClickListener(v->{try{action.run();d.dismiss();}catch(Exception e){msg("Vérifiez les champs, la date et les montants.");}});return d;
 }
 void confirm(String s,Runnable action){new AlertDialog.Builder(this,dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setMessage(s).setNegativeButton("Annuler",null).setPositiveButton("Confirmer",(d,i)->action.run()).show();}
 void filter(){
  LinearLayout l=box(false);EditText e=field(l,"Libellé, type ou catégorie",query);
  dialog("Recherche",l,"Appliquer",()->{query=val(e);draw();});
 }
 void simulate(long base){
  LinearLayout l=box(false);EditText e=field(l,"Économie (+) ou surcoût (−)", "");
  dialog("Variation mensuelle en €",l,"Calculer",()->{long n=cents(val(e));msg("Marge simulée "+cash(base+n)+" • Variation annuelle "+cash(n*12));});
 }
 Book copy(){Book b=new Book();b.rows.addAll(book.rows);return b;}
 void commit(Book next){
  async(()->{vault.save(next);return ()->{book=next;draw();};});
 }
 void edit(Row old,int k,String... preset){
  if(hidden){msg("Réaffichez les montants pour modifier.");return;}
  LinearLayout l=box(false);
  Spinner sp=new Spinner(new ContextThemeWrapper(this,dark?android.R.style.Theme_Material:android.R.style.Theme_Material_Light));sp.setAdapter(new ArrayAdapter<>(sp.getContext(),android.R.layout.simple_spinner_dropdown_item,k<5?Arrays.copyOf(types,5):types));sp.setSelection(k);l.addView(sp);
  sp.setEnabled(k<5||k==13);if(k>=5&&k!=13)sp.setVisibility(View.GONE);
  info(l,k==13?"Vérifiez dans Ma Banque. Utilisez Débit global carte uniquement si les achats sont détaillés. Sinon choisissez Compte.":k<5?"Dépense négative, revenu positif. Remboursement possible par catégorie.":k==8?"Nom unique, cible et échéance":k==9?"Motif du libellé et catégorie. La dernière règle ajoutée est prioritaire.":k==7?"Reconduit chaque mois jusqu’au prochain budget de même nom.":k==15?"Paiement prévu, à titre indicatif.":k==11?"Montant positif transféré vers le projet indiqué en catégorie.":k==10?"Solde signé et date du constat.":"Montant positif mensuel dès le mois indiqué.");
  EditText name=field(l,"Libellé",old!=null?old.name:k==8?"Polynésie 2027":k==10?"Compte courant":k==11?"Versement":"");
  EditText amount=field(l,"Montant en €",old==null?"":money(old.amount).replace(" €",""));
  if(k==9)amount.setVisibility(View.GONE);
  LocalDate def=k==8?LocalDate.of(2027,9,1):month.equals(YearMonth.now())?LocalDate.now():month.atDay(1);
  EditText date=field(l,"AAAA-MM-JJ",(old==null?def:old.date).toString());
  EditText cat=field(l,"Catégorie",old!=null?old.cat:preset.length>0?preset[0]:"");
  if(k<5||k==13||k==7||k==9){
   String[] choices={"Courses","Restaurants","Loyer","Logement","Transport","Carburant","Abonnements","Santé","Sport","Loisirs","Shopping","Cadeaux","Vacances","Compléments","Autres","Revenus","Remboursement Courses"};
   btn(l,"Choisir une catégorie",()->new AlertDialog.Builder(this).setItems(choices,(a,i)->{if(k==7)name.setText(choices[i]);else cat.setText(choices[i]);}).show());
  }
  if(k==11||k==14||k==15)cat.setEnabled(false);
  if(k==8||k==12||k==6||k==5||k==10)cat.setVisibility(View.GONE);
  if(k==9)date.setVisibility(View.GONE);
  EditText initial=field(l,"Déjà épargné en €","");if(k!=8||old!=null)initial.setVisibility(View.GONE);
  Spinner freq=new Spinner(sp.getContext());freq.setAdapter(new ArrayAdapter<>(sp.getContext(),android.R.layout.simple_spinner_dropdown_item,new String[]{"Mensuel","Trimestriel","Annuel"}));
  if(k==6){if(preset.length>1){name.setText(preset[0]);amount.setText(preset[1]);cat.setText("");}l.addView(freq);if(old!=null)freq.setSelection(old.key.equals("annual")?2:old.key.equals("quarter")?1:0);}
  if(k==7){cat.setVisibility(View.GONE);name.setHint("Catégorie du budget");if(preset.length>0)name.setText(preset[0]);}
  if(k==12&&old==null)name.setText("Épargne mensuelle");
  if(k==14&&old==null)name.setText("Déjà épargné");
  CheckBox learn=new CheckBox(this);learn.setTextColor(white);learn.setText("Mémoriser ce libellé pour les imports futurs");if(k<5)l.addView(learn);
  TextView divide=old!=null&&old.budget()&&old.amount<0?btn(l,"Répartir en deux catégories",()->{}):null;
  TextView del=old==null?null:btn(l,"Supprimer",()->{});
  TextView undo=old!=null&&!old.batch.isEmpty()&&!old.batch.startsWith("date:")?btn(l,"Annuler tout cet import",()->{}):null;
  AlertDialog d=dialog(types[k],l,"Enregistrer",()->{
   int type=sp.getSelectedItemPosition();
   if((k<5||k==13)&&type>=5)throw new IllegalArgumentException();
   String label=val(name),category=k==7?label:val(cat);
   if((k==7||k==9)&&category.isEmpty()||k==9&&norm(label).isEmpty())throw new IllegalArgumentException();
   Row r=new Row(type,Statement.day(val(date)),label,k==9?0:cents(val(amount)),category.isEmpty()&&k<5?book.category(label):category);
   if(k==8)for(Row x:book.rows)if(x!=old&&x.kind==8&&norm(x.name).equals(norm(label)))throw new IllegalArgumentException();
   if(k==8&&old!=null&&!label.equals(old.name)&&linked(old))throw new IllegalArgumentException();
   if(k==12&&old==null&&book.rows.stream().anyMatch(x->x.kind==12)){msg("Modifiez l’objectif existant dans Mon mois.");return;}
   if((k==11||k==0||k==2||k==3)&&r.date.isAfter(LocalDate.now()))throw new IllegalArgumentException();
   Book b=copy();
   if(old!=null){r.batch=old.batch;r.key=old.key;b.rows.remove(old);}
   if(k==6)r.key=new String[]{"","quarter","annual"}[freq.getSelectedItemPosition()];
   if(k==8&&old==null&&!val(initial).isEmpty())b.rows.add(new Row(14,LocalDate.now(),"Déjà épargné",cents(val(initial)),label));
   b.rows.add(r);
   if(learn.isChecked()&&!r.cat.contains("|"))b.rows.add(new Row(9,r.date,r.name,0,r.cat));
   if(k<5&&b.rows.stream().anyMatch(x->x!=r&&x.kind<5&&x.fingerprint().equals(r.fingerprint())))confirm("Opération semblable existante. Ajouter quand même ?",()->commit(b));else commit(b);
  });
  if(divide!=null)divide.setOnClickListener(v->{
   d.dismiss();LinearLayout parts=box(false);
   EditText one=field(parts,"Première catégorie",old.cat.split("[|]")[0]);
   EditText first=field(parts,"Montant positif en €","");
   EditText two=field(parts,"Catégorie du reste","");
   dialog("Répartir "+cash(-old.amount),parts,"Valider",()->{
    Book next=copy();String text=split(old,val(one),cents(val(first)),val(two));
    Row replacement=new Row(old.kind,old.date,old.name,old.amount,text);
    replacement.batch=old.batch;replacement.key=old.key;next.rows.set(next.rows.indexOf(old),replacement);commit(next);
   });
  });
  if(del!=null)del.setOnClickListener(v->{
   if(k==8&&linked(old)){msg("Retirez d’abord les versements associés.");return;}
   confirm("Supprimer cette ligne ?",()->{d.dismiss();Book b=copy();b.rows.remove(old);commit(b);});
  });
  if(undo!=null)undo.setOnClickListener(v->confirm("Supprimer les lignes de ce lot, corrections comprises ?",()->{d.dismiss();Book b=copy();b.rows.removeIf(x->x.batch.equals(old.batch));commit(b);}));
 }
 boolean linked(Row r){return book.rows.stream().anyMatch(x->(x.kind==11||x.kind==14||x.kind==15)&&x.cat.equals(r.name));}
 void chooseImport(){
  if(hidden){msg("Réaffichez les montants pour importer.");return;}
  new AlertDialog.Builder(this,dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setTitle("CSV, ODS ou XLSX • montants signés").setItems(new String[]{"Compte courant","Encours carte","Détail carte réglé"},(d,i)->{mode=i;pick(1);}).show();
 }
 void pick(int code){
  Intent i=new Intent(code==2?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT).setType(code==2?"application/octet-stream":"*/*").addCategory(Intent.CATEGORY_OPENABLE);
  if(code==2)i.putExtra(Intent.EXTRA_TITLE,"CAP-"+LocalDate.now()+".cap");
  startActivityForResult(i,code);
 }
 protected void onActivityResult(int code,int status,Intent data){
  super.onActivityResult(code,status,data);
  if(status!=RESULT_OK||data==null||data.getData()==null)return;
  Uri uri=data.getData();
  if(!"content".equals(uri.getScheme()))return;
  if(code==1)async(()->{
   Statement st=new Statement();List<Row> rows=st.read(read(uri),book,mode);
   if(rows.size()>500) return ()->msg("Découpez le relevé en lots de 500 lignes maximum.");
   return ()->preview(st,rows);
  });else password(code,uri);
 }
 byte[] read(Uri uri)throws Exception{
  try(InputStream in=getContentResolver().openInputStream(uri)){return Statement.limit(in,8100000);}
 }
 void preview(Statement st,List<Row> rows){
  LinearLayout l=box(false);
  Set<String> seen=new HashSet<>();for(Row r:book.rows)if(r.kind<5)seen.add(r.fingerprint());
  int dup=0;long sum=0;
  List<CheckBox> boxes=new ArrayList<>();
  TextView status=label(l,"",15,gold);
  info(l,"Contrôlez les signes et les types. Les similitudes sont décochées. Touchez longuement pour changer le type. Pour solder un encours, modifiez la ligne existante.");
  for(Row r:rows){
   boolean same=!seen.add(r.fingerprint());if(same)dup++;else sum+=r.amount;
   CheckBox check=new CheckBox(this);check.setTextColor(white);check.setChecked(!same);boxes.add(check);l.addView(check);
   Runnable update=()->check.setText((same?"Similaire • ":"")+r.date+"   "+money(r.amount)+"\n"+r.name+"\n"+types[r.kind]+" / "+r.cat);
   update.run();
   check.setOnLongClickListener(v->{new AlertDialog.Builder(this,dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setItems(Arrays.copyOf(types,5),(d,i)->{r.kind=i;update.run();}).show();return true;});
  }
  status.setText(rows.size()+" détectées • "+dup+" similaires • "+st.errors+" erreurs • "+st.skipped+" ignorées\nSélection initiale "+money(sum));
  dialog("Contrôle avant import",l,"Continuer",()->{
   Book b=copy();long total=0;int count=0;
   for(int i=0;i<rows.size();i++)if(boxes.get(i).isChecked()){Row r=rows.get(i);b.rows.add(r);total+=r.amount;count++;}
   if(count==0)throw new IllegalArgumentException();
   confirm("Importer "+count+" lignes pour "+money(total)+" (somme signée) ? "+st.errors+" erreur(s) exclue(s).",()->{month=YearMonth.from(b.rows.get(b.rows.size()-1).date);commit(b);});
  });
 }
 protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);if(!busy&&bank!=null)callback(i);}
 void refresh(){
  if(!bank.ready()){connect();return;}
  msg("Actualisation en cours…");
  async(()->{
   try{
    Vault current=new Vault(getNoBackupFilesDir());
    Bank link=new Bank(getNoBackupFilesDir(),current);
    Book latest=current.load();
    if(!link.ready())throw new Bank.Failure("Reconnectez la banque.");
    try{link.sync(latest);}catch(Exception ex){return ()->{bank=link;vault=current;book=latest;draw();msg(Bank.explain(ex));};}
    return ()->{book=latest;bank=link;vault=current;draw();msg(link.config.optInt("count")==0?"Aucune opération reçue sur 90 jours":link.config.optInt("count")+" opérations reçues. Vérifiez le détail carte.");};
   }
   catch(Exception e){return ()->{draw();msg(bank.config.optBoolean("expired")?"Renouvelez l’autorisation":"Actualisation indisponible. Données locales conservées.");};}
  });
 }
 void connect(){
  if(hidden)return;
  LinearLayout l=box(false);
  info(l,"Crédit Agricole • Accès réel en lecture seule. Saisissez le code CAP de production. Validez ensuite dans le parcours officiel de la banque.");
  EditText token=field(l,"Code CAP_TOKEN de production","");token.setInputType(129);token.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
  dialog("Connexion bancaire",l,"Choisir la banque",()->{
   String key=val(token);token.setText("");if(!key.matches("[a-zA-Z0-9]{40,128}"))throw new IllegalArgumentException();
   async(()->{
    Bank fresh=new Bank(getNoBackupFilesDir(),vault);
    fresh.config=new org.json.JSONObject().put("token",key);
    org.json.JSONArray list=fresh.call("banks",new org.json.JSONObject()).getJSONArray("banks");
    String[] names=new String[list.length()];for(int i=0;i<names.length;i++)names[i]=list.getString(i);
    return ()->{
     if(names.length==0){msg("Aucune banque française disponible.");return;}
     new AlertDialog.Builder(this,dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setTitle("Choisir ma caisse").setItems(names,(d,i)->async(()->{
      String state=UUID.randomUUID().toString();
      String url=fresh.call("auth",new org.json.JSONObject().put("state",state).put("bank",names[i])).getString("url");
      if(!url.startsWith("https://"))throw new IOException();
      fresh.config.put("state",state).put("issued",System.currentTimeMillis());fresh.save();
      return ()->{bank=fresh;startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));};
     })).show();
    };
   });
  });
 }
 void callback(Intent intent){
  Uri data=intent.getData();intent.setData(null);
  if(data==null||!"capfinanceprivee".equals(data.getScheme())||!"retour".equals(data.getHost()))return;
  if(!data.isHierarchical())return;String state=data.getQueryParameter("state"),code=data.getQueryParameter("code");
  if(code==null||code.isEmpty()||code.length()>4096||state==null||state.isEmpty()||!bank.config.has("state")||!state.equals(bank.config.optString("state"))||System.currentTimeMillis()-bank.config.optLong("issued")>900000){msg("Autorisation invalide ou expirée");return;}
  async(()->{
   bank.config.remove("state");bank.save();
   org.json.JSONObject grant=bank.call("exchange",new org.json.JSONObject().put("code",code));
   org.json.JSONArray list=grant.getJSONArray("accounts");
   if(list.length()==0)throw new Bank.Failure("Aucun compte autorisé. Vérifiez le rattachement dans Enable Banking.");
   String[] names=new String[list.length()];
   for(int j=0;j<names.length;j++)names[j]=list.getJSONObject(j).getString("name");
   return ()->new AlertDialog.Builder(this,dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setTitle("Compte courant en euros").setItems(names,(d,i)->async(()->{
    org.json.JSONObject a=list.getJSONObject(i);
    if(!a.optString("currency","EUR").equals("EUR"))throw new Bank.Failure("Sélectionnez un compte en euros.");
    bank.config.put("session",grant.getString("session")).put("uid",a.getString("uid")).put("identity",a.getString("identity")).put("index",i);
    bank.save();return ()->{scheduleDaily();refresh();};
   })).show();
  });
 }
 void settings(){
  new AlertDialog.Builder(this,dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setTitle("CAP Privé   •   0.3.1").setItems(new String[]{"Mon mois",bank.ready()?"État bancaire":"Connecter ma banque",dark?"Mode clair":"Mode sombre","Sauvegarder","Restaurer","Déconnecter la banque","Effacer le carnet"},(d,i)->{
   if(i==0)finances();
   if(i==1){
    if(!bank.ready())connect();
    else if(!hidden)new AlertDialog.Builder(this,dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setMessage(bank.status()+"\n"+bank.config.optString("report")).setPositiveButton("Actualiser",(a,x)->refresh()).setNegativeButton("Fermer",null).show();
   }
   if(i==2){getPreferences(0).edit().putBoolean("nuit",!dark).apply();draw();}
   if(i==3){if(book.rows.isEmpty())msg("Carnet vide");else pick(2);}
   if(i==4)pick(3);
   if(i==5)confirm("Révoquer la session et retirer la connexion ?",()->async(()->{
    if(bank.config.has("session")&&!bank.config.optBoolean("expired"))bank.call("disconnect",new org.json.JSONObject().put("session",bank.config.getString("session")));
    bank.clear();getSystemService(android.app.job.JobScheduler.class).cancel(72);return this::draw;
   }));
   if(i==6){if(bank.config.has("session"))msg("Déconnectez la banque avant effacement.");else confirm("Effacer définitivement les données locales ?",()->{bank.clear();commit(new Book());});}
  }).show();
 }
 void password(int code,Uri uri){
  LinearLayout l=box(false);EditText p=field(l,"12 caractères minimum","");p.setInputType(129);
  EditText again=field(l,"Confirmer","");again.setInputType(129);if(code!=2)again.setVisibility(View.GONE);
  dialog("Mot de passe de sauvegarde",l,"Continuer",()->{
   String pass=p.getText().toString();
   if(pass.length()<12||code==2&&!pass.equals(again.getText().toString()))throw new IllegalArgumentException();
   msg("Vérification en cours…");
   async(()->{
    if(code==2){
     byte[] file=Crypto.backup(book,pass);
     try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){out.write(file);}
     if(!Arrays.equals(book.encode(),Crypto.restore(read(uri),pass).encode()))throw new IOException();
     return ()->msg("Sauvegarde relue et vérifiée");
    }
    Book b=Crypto.restore(read(uri),pass);
    return ()->confirm("Remplacer le carnet actuel par "+b.rows.size()+" lignes ? Annulez pour sauvegarder d’abord.",()->commit(b));
   });
  });
 }
}
