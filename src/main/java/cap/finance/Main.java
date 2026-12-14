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
 final String[] tabs={"Accueil","Bilan","Budget"};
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
  super.onCreate(state);hidden=getSharedPreferences("private",0).getBoolean("mask",false);
  if(state!=null){
   tab=state.getInt("tab");hidden=state.getBoolean("hidden");month=YearMonth.parse(state.getString("month",month.toString()));
   offsets.put(tab+"/"+month+"//",state.getInt("pos"));
  }
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  TextView loading=new TextView(this);loading.setText("   CAP   •   Ouverture du coffre…");loading.setGravity(17);setContentView(loading);
  async(()->{
   try{vault=new Vault(getNoBackupFilesDir());book=vault.load();
    if(Classifier.fill(book)>0)try{vault.save(book);}catch(Exception conflict){book=vault.load();}
    bank=new Bank(getNoBackupFilesDir(),vault);return ()->{draw();if(getIntent().getData()!=null)callback(getIntent());else if(bank.ready()){scheduleDaily();if(state==null&&System.currentTimeMillis()-bank.config.optLong("last")>21600000L)refresh();}};}
   catch(Exception e){return ()->loading.setText("Coffre inaccessible. Conservez les données de l’application.");}
  });
 }
 private void scheduleDaily(){
  if(!Daily.schedule(this))msg("Synchronisation quotidienne indisponible. Actualisation manuelle possible.");
 }
 protected void onDestroy(){worker.shutdown();super.onDestroy();}
 public void onBackPressed(){if(!busy){if(projects){projects=false;draw();}else if(tab==1&&!selected.isEmpty()){openCategory("");}else if(tab!=0){go(0);}else super.onBackPressed();}}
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
 android.animation.Animator press(View v,float size,long duration){
  return android.animation.ObjectAnimator.ofPropertyValuesHolder(v,
   android.animation.PropertyValuesHolder.ofFloat(View.SCALE_X,size),
   android.animation.PropertyValuesHolder.ofFloat(View.SCALE_Y,size)).setDuration(duration);
 }
 TextView btn(LinearLayout p,String text,Runnable action){
  TextView v=label(p,text,14,mint);v.setGravity(17);v.setMinHeight(dp(48));v.setTypeface(Typeface.DEFAULT_BOLD);
  skin(v,soft);v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x337964ed),v.getBackground(),null));
  LinearLayout.LayoutParams space=new LinearLayout.LayoutParams(p.getOrientation()==0?0:-1,-2,p.getOrientation()==0?1:0);
  space.setMargins(dp(3),dp(4),dp(3),dp(4));v.setLayoutParams(space);
  if(android.animation.ValueAnimator.areAnimatorsEnabled()){
   android.animation.StateListAnimator motion=new android.animation.StateListAnimator();
   motion.addState(new int[]{android.R.attr.state_pressed},press(v,.955f,85));
   motion.addState(new int[]{},press(v,1f,155));v.setStateListAnimator(motion);
  }
  v.setOnClickListener(x->{if(!busy){x.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);action.run();}});

  return v;
 }
 LinearLayout card(String title){
  LinearLayout l=box(false);skin(l,panel);l.setPadding(dp(11),dp(9),dp(11),dp(12));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);body.addView(l,lp);
  label(l,title,18,white);return l;
 }
 int soft;
 final java.text.NumberFormat euros=java.text.NumberFormat.getCurrencyInstance(Locale.FRANCE);
 String cash(long x){
  if(hidden)return "••••";
  euros.setMinimumFractionDigits(x%100==0?0:2);
  return euros.format(java.math.BigDecimal.valueOf(x,2));
 }
 final Map<String,Integer> offsets=new HashMap<>();
 ScrollView viewport;
 String page;
 int lastTab=-1;
 void weight(View v){v.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));}
 TextView icon(LinearLayout parent,int id,String hint,Runnable action){
  TextView v=btn(parent,"",action);v.setContentDescription(hint);
  Palette glyph=new Palette(id,mint);glyph.setBounds(0,0,dp(22),dp(22));
  v.setPadding(dp(13),0,dp(13),0);v.setCompoundDrawables(glyph,null,null,null);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(48),dp(48));lp.leftMargin=dp(4);v.setLayoutParams(lp);return v;
 }
 void primary(TextView v){accent(v,0xff7660f5,0xff4932c1,Color.WHITE);}
 protected void onSaveInstanceState(android.os.Bundle out){
  super.onSaveInstanceState(out);
  out.putInt("tab",tab);out.putBoolean("hidden",hidden);out.putString("month",month.toString());
  if(viewport!=null&&query.isEmpty()&&selected.isEmpty())out.putInt("pos",viewport.getScrollY());
 }
 void info(LinearLayout l,String s){label(l,s,15,white);}
 Bank bank;
 boolean dark;
 String selected="";
 Book.Totals actual;
 int review;long pendingMonth;Set<Row> flagged;
 void draw(){
  if(tab!=1)month=YearMonth.now();
  Envelopes.refresh(this);
  green=0xff08735f;coral=0xffb03e38;
  dark=getPreferences(0).getBoolean("nuit",(getResources().getConfiguration().uiMode&48)==32);
  if(dark){green=0xff6ae5cc;coral=0xffffa692;}
  white=dark?0xfff6f5ff:0xff201e40;panel=dark?0xff202039:0xffffffff;
  mint=dark?0xffc2b9ff:0xff5341c2;gold=dark?0xffb6b5d1:0xff666582;
  soft=dark?0xff353254:0xffeeebff;
  int bg=dark?0xff121225:0xfff4f4fb;
  if(viewport!=null)offsets.put(page,viewport.getScrollY());
  page=projects?"projects":tab==1?tab+"/"+month+"/"+selected+"/"+query:"tab"+tab;
  int offset=offsets.getOrDefault(page,0);
  getWindow().getDecorView().setSystemUiVisibility(dark?0:8208);
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(panel);
  LinearLayout root=box(false);root.setBackgroundColor(bg);
  root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
  LinearLayout head=box(true);root.addView(head);head.setBackgroundColor(bg);head.setGravity(16);head.setPadding(dp(16),dp(10),dp(16),dp(10));
  ImageView logo=new ImageView(this);logo.setImageDrawable(new Palette(9,Color.WHITE));logo.setPadding(dp(7),dp(7),dp(7),dp(7));skin(logo,0xff6553e2);head.addView(logo,dp(40),dp(40));
  weight(label(head,projects?"Mes projets":tab==0?"CAP Duo":tab==1?"Mon bilan":"Mois type",23,white));
  icon(head,hidden?4:3,hidden?"Afficher les montants":"Masquer les montants",()->{hidden=!hidden;getSharedPreferences("private",0).edit().putBoolean("mask",hidden).apply();draw();});
  icon(head,5,"Réglages",this::settings);
  ScrollView scroll=new ScrollView(this);viewport=scroll;root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  body=box(false);body.setBackgroundColor(bg);body.setPadding(dp(16),0,dp(16),dp(22));scroll.addView(body);
  LinearLayout nav=box(true);root.addView(nav);nav.setBackgroundColor(panel);nav.setPadding(dp(6),dp(6),dp(6),dp(6));
  for(int i=0;i<3;i++){
   int j=i;TextView v=btn(nav,tabs[i],()->{if(tab!=j||projects||!selected.isEmpty())go(j);});
   int ink=i==tab?Color.WHITE:gold;
   v.setTextColor(ink);v.setTextSize(13);v.setPadding(0,dp(7),0,dp(7));
   Palette glyph=new Palette(i==2?14:i,ink);glyph.setBounds(0,0,dp(22),dp(22));v.setCompoundDrawables(null,glyph,null,null);
   v.setCompoundDrawablePadding(dp(4));if(i!=tab)v.setBackgroundColor(panel);else primary(v);v.setSelected(i==tab);
  }
  if(tab==1){
   LinearLayout dates=box(true);dates.setBackgroundColor(bg);body.addView(dates);dates.setGravity(16);
   dates.setPadding(0,0,0,dp(12));
   icon(dates,6,"Mois précédent",()->{month=month.minusMonths(1);draw();});
   String date=month.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy",Locale.FRANCE));
   TextView heading=label(dates,Character.toUpperCase(date.charAt(0))+date.substring(1),18,white);heading.setGravity(17);weight(heading);
   icon(dates,7,"Mois suivant",()->{month=month.plusMonths(1);draw();});
  }
  model=new Template(book);actual=book.totals(month);
  review=0;pendingMonth=0;flagged=suspects(book,month);
  for(Row x:book.rows)if(month.equals(YearMonth.from(x.date))){
   if(x.kind==13)review++;
   if(x.kind==1&&x.amount<0)pendingMonth-=x.amount;
  }
  ArrayList<Row> sorted=new ArrayList<>(book.rows);sorted.sort((a,b)->b.date.compareTo(a.date));
  if(projects){btn(body,"‹  Accueil",()->go(0));goals(sorted);}else if(tab==0)home(sorted);else if(tab==1)expenses(sorted);else simulateBudget();
  setContentView(root);
  if(offset>0)scroll.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){
   public void onLayoutChange(View view,int a,int b,int c,int d,int e,int f,int g,int h){
    scroll.removeOnLayoutChangeListener(this);scroll.scrollTo(0,offset);
   }
  });
  int screen=projects?3:tab;boolean changed=lastTab!=screen;lastTab=screen;
  if(changed&&android.animation.ValueAnimator.areAnimatorsEnabled()){body.setAlpha(.5f);body.setTranslationY(dp(7));body.animate().translationY(0).alpha(1).setDuration(210);}
 }
 void gauge(LinearLayout l,long amount,long total){
  if(!hidden){Art art=new Art(this,0,(double)amount/Math.max(1,total),null);l.addView(art,-1,dp(8));}
 }
 void openCategory(String cat){tab=1;selected=cat;query="";draw();}
 void metric(LinearLayout p,String text,String amount){
  LinearLayout l=box(false);l.setBackgroundColor(0);p.addView(l);weight(l);
  label(l,text,14,0xffd5d3ff).setPadding(dp(9),0,0,0);
  label(l,amount,20,Color.WHITE).setPadding(dp(9),dp(3),0,dp(6));
 }
 void categoryIcon(LinearLayout line,String name){
  int id=name.equals("Courses")?10:name.equals("Restaurants")?11:name.equals("Loyer")||name.equals("Logement")?0:name.equals("Revenus")?9:name.equals("Loisirs")||name.equals("Sport")?12:14;
  int color=id==10||id==9?(dark?0xff68e5c7:0xff087568):id==11||id==12?(dark?0xffffbf83:0xffa65310):mint;
  ImageView icon=new ImageView(this);icon.setImageDrawable(new Palette(id,color));skin(icon,(color&0xffffff)|0x1c000000);
  icon.setPadding(dp(8),dp(8),dp(8),dp(8));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(36),dp(36));lp.leftMargin=dp(4);lp.rightMargin=dp(3);line.addView(icon,lp);
 }
 boolean projects;
 Template model;
 int green,coral;
 void go(int index){
  projects=false;tab=index;selected="";query="";limit=60;month=YearMonth.now();draw();
 }
 void gradient(View v,int from,int to){
  GradientDrawable shape=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{from,to});
  shape.setCornerRadius(dp(20));v.setBackground(shape);
 }
 void accent(TextView v,int start,int end,int text){
  gradient(v,start,end);v.setTextColor(text);v.setElevation(dp(2));
  v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x55ffffff),v.getBackground(),null));
 }
 LinearLayout strip(LinearLayout p){
  LinearLayout line=box(true);line.setBackgroundColor(0);line.setGravity(16);p.addView(line);return line;
 }
 void pair(LinearLayout p,String title,String amount,int color){
  LinearLayout line=strip(p);weight(label(line,title,15,white));label(line,amount,16,color).setTypeface(Typeface.DEFAULT_BOLD);
 }
 String emoji(String name){
  switch(norm(name)){
   case "loyer":case "logement":return "🏠";
   case "courses":return "🛒";
   case "restaurants":return "🍜";
   case "loisirs":return "🎡";
   case "sport":return "🏋️";
   case "transport":case "carburant":return "🚗";
   case "vacances":return "🌴";
   case "sante":return "💊";
   case "shopping":return "🛍️";
   case "abonnements":return "📱";
   case "electricite":return "⚡";
   case "cadeaux":return "🎁";
   case "salaire":return "💶";case "prime":return "⭐";case "aides":return "🤝";
   case "vente":return "🏷️";case "interets":return "📈";case "cadeau recu":return "🎁";
   case "energie":return "⚡";case "eau":return "💧";case "telephone":return "📱";
   case "internet":return "🌐";case "entretien auto":return "🔧";case "recharge electrique":return "🔋";
   case "peages":return "🛣️";case "stationnement":return "🅿️";case "animaux":return "🐾";
   case "enfants":return "🧸";case "beaute":return "💇";case "vetements":return "👕";
   case "maison":return "🛋️";case "travaux":return "🔨";case "formation":return "📚";
   case "culture":return "🎭";case "jeux video":return "🎮";case "sorties":return "🎉";
   case "dons":return "❤️";case "especes":return "💵";case "credit":return "🏦";
   case "train":return "🚆";case "complements":return "🥤";case "assurances":return "🛡️";
   case "impots":return "📄";case "frais bancaires":return "🏦";default:return "💳";
  }
 }
 String cardId(){return bank.config.optString("cardIdentity","");}
 void detailsLine(LinearLayout l,String title,String value,int ink,String filter,AlertDialog d){
  pair(l,title,value+"  ›",ink);
  View line=l.getChildAt(l.getChildCount()-1);line.setMinimumHeight(dp(48));
  line.setOnClickListener(v->{d.dismiss();openCategory(filter);});
 }
 void explainMonth(){
  LinearLayout l=box(false);
  Breakdown b=new Breakdown(book,month,cardId());
  AlertDialog d=dialog("Dépenses de "+month.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy",Locale.FRANCE)),l,"Fermer",()->{});
  label(l,"Du 1 au "+month.lengthOfMonth()+" · date d’achat si fournie",14,gold);
  for(int i=0;i<SOURCES.length;i++)if(b.count[i]>0)detailsLine(l,SOURCES[i]+" ("+b.count[i]+")",cash(b.sums[i]),i==5?green:mint,"@src"+i,d);
  detailsLine(l,"Total net",cash(b.total),white,"@out",d);
  if(!flagged.isEmpty())detailsLine(l,"Inclus · doublons ou débits globaux possibles",String.valueOf(flagged.size()),coral,"@risk",d);
  info(l,"L’encours de carte suit le cycle du prochain débit. Ce total suit le mois civil et inclut aussi le compte courant. Les deux montants ne s’additionnent pas.");
  boolean title=false;
  for(int i=0;i<OMITTED.length;i++)if(b.excluded[i]>0){
   if(!title){label(l,"Hors dépenses",18,white);title=true;}
   detailsLine(l,OMITTED[i],Integer.toString(b.excluded[i]),gold,"@skip"+i,d);
  }
  if(!title)label(l,"Les virements entre tes comptes et les débits globaux identifiés sont exclus.",14,gold);
  label(l,"Une ligne en double ? Touche son nom pour vérifier sa nature.",14,gold);
 }
 void afterCard(Row balance){
  if(hidden)return;
  LinearLayout l=box(false);
  pair(l,"Solde du "+balance.date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM")),cash(balance.amount),white);
  info(l,"Indique le prochain débit carte affiché dans Ma Banque, uniquement s’il n’est pas encore déduit du solde ci-dessus.");
  EditText e=field(l,"Encours à débiter (€)","");e.setInputType(8194);
  TextView result=label(l,"",19,mint);
  e.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){}
   public void afterTextChanged(android.text.Editable s){
    try{long n=cents(val(e));if(n<0)throw new IllegalArgumentException();result.setText("Après la carte ≈ "+cash(balance.amount-n));}
    catch(Exception invalid){result.setText("");}
   }
  });
  label(l,"Simulation temporaire, hors autres mouvements. Aucune dépense ajoutée.",14,gold);
  dialog("💳 Après le débit carte",l,"Fermer",()->{});
 }
 void retype(Row old,int k,String reason){
  confirm(reason,()->{
   Book b=copy();Row x=new Row(k,old.date,old.name,old.amount,old.cat);
   x.key=old.key;x.batch=old.batch;b.rows.set(b.rows.indexOf(old),x);commit(b);
  });
 }
 void chooseType(Row r){
  if(hidden)return;
  ArrayList<String> actions=new ArrayList<>(Arrays.asList("✏️  Modifier les détails","↔️  Virement entre mes comptes"));
  if(r.amount<0)actions.add("💳  Débit global déjà détaillé");
  actions.add("🔎  Écarter du total pour vérification");
  if(r.kind==13||r.kind==3||r.kind==4)actions.add("✅  Compter comme opération réelle");
  menu("Nature de l’opération",actions.toArray(new String[0]),i->{
   String a=actions.get(i);
   if(i==0){edit(r,r.kind);return;}
   if(i==1){retype(r,4,"Exclure ce transfert des recettes et dépenses ?");return;}
   if(a.startsWith("💳")){retype(r,3,"Les achats sont-ils déjà détaillés ? Le débit global sera exclu du total.");return;}
   if(a.startsWith("🔎")){retype(r,13,"Mettre cette ligne de côté sans la supprimer ?");return;}
   retype(r,cardRow(r,cardId())?2:0,"Confirmer que cette opération est réelle et n’est pas déjà comptée ?");
  });
 }
 void home(List<Row> rows){
  Totals t=actual;Row balance=null;
  for(Row x:rows)if(x.key.equals("bank-balance")&&bank.config.optBoolean("balance")){balance=x;break;}
  if(book.rows.isEmpty()&&!bank.ready()){
   LinearLayout welcome=card("👋  Bienvenue sur CAP Duo");
   info(welcome,"Tu utilises déjà CAP ? Restaure ta sauvegarde avant de connecter la banque.");
   primary(btn(welcome,"🔐  Restaurer mon carnet CAP",()->pick(3)));
  }
  if(balance==null&&!bank.ready()&&!bank.config.has("last"))for(Row x:rows)if(x.kind==10&&!x.key.equals("bank-balance")){balance=x;break;}
  Row shown=balance;
  LinearLayout hero=card(balance==null?"Compte courant":(balance.key.equals("bank-balance")?"Compte courant":"Solde manuel")+" · "+balance.date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM")));
  hero.setMinimumHeight(dp(206));hero.setBackground(new Palette(-1,0));
  TextView title=(TextView)hero.getChildAt(0);title.setTextColor(0xffdfd9ff);title.setTextSize(15);
  TextView amount=label(hero,balance==null?"Indisponible":cash(balance.amount),34,Color.WHITE);
  amount.setPadding(dp(9),0,dp(72),0);amount.setLetterSpacing(-.04f);
  hero.addView(new View(this),new LinearLayout.LayoutParams(-1,dp(43),1));
  LinearLayout metrics=strip(hero);metric(metrics,"Recettes du mois",cash(t.income));metric(metrics,"Dépenses du mois",cash(t.out));
  metrics.getChildAt(0).setOnClickListener(v->openCategory("@in"));
  metrics.getChildAt(1).setOnClickListener(v->openCategory("@out"));
  hero.setOnClickListener(v->go(1));
  LinearLayout shortcuts=strip(body);
  primary(btn(shortcuts,bank.ready()?"🔄  Actualiser":"🏦  Connecter",()->{if(bank.ready())refresh();else connect();}));
  accent(btn(shortcuts,"🌴  Mes projets",()->{projects=true;draw();}),0xffffdb9d,0xffffae80,0xff482445);
  if(bank.ready())label(body,bank.status(),13,gold).setGravity(17);
  else body.addView(new View(this),-1,dp(10));
  LinearLayout upcoming=card("⏳  À venir");
  if(bank.config.has("cardIdentity"))label(upcoming,"La carte suit son propre cycle de débit.",14,gold);
  if(bank.config.has("cardIdentity"))pair(upcoming,"Solde carte",bank.config.has("cardBalance")?cash(bank.config.optLong("cardBalance")):"Non transmis",mint);
  long holds=0;int waiting=0;
  for(Row x:rows)if(x.kind==1&&x.amount<0){
   waiting++;if(x.key.startsWith("eb:"+bank.config.optString("identity")+":"))holds-=x.amount;
  }
  int future=0;
  for(Row x:rows)if(x.kind==13&&x.key.startsWith("eb:")&&x.date.isAfter(LocalDate.now())&&future++<2){
   pair(upcoming,x.date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM"))+" · à confirmer",cash(x.amount),gold);
   upcoming.getChildAt(upcoming.getChildCount()-1).setOnClickListener(v->edit(x,13));
  }
  if(waiting>0){
   pair(upcoming,"Débits en attente",cash(t.pending),coral);
   if(balance!=null&&balance.key.equals("bank-balance")&&balance.name.equals("Solde comptable")&&holds>0)
    pair(upcoming,"Après les débits en attente du compte seul ≈",cash(balance.amount-holds),white);
  }else label(upcoming,"Aucun débit en attente connu",15,gold);
  if(shown!=null)primary(btn(upcoming,"🧮  Simuler le solde après carte",()->afterCard(shown)));
  if(bank.ready()||waiting>0)btn(upcoming,"💳  Voir les opérations à venir   ›",this::pendingDetails);
  if(review>0)accent(btn(upcoming,"🔎  "+review+" à vérifier ce mois",()->openCategory("#")),0xffffe2bb,0xffffc79f,0xff522646);
  if(model.caps.isEmpty()){
   LinearLayout intro=card("✨  Ton mois idéal");
   info(intro,"Choisis tes enveloppes et découvre combien tu pourrais épargner.");
   primary(btn(intro,"🎯  Simuler mon budget",()->go(2)));
  }else{
   LinearLayout caps=card("🎯  Mes enveloppes");
   long left=model.left(t);
   label(caps,(left<0?"Hors budget de ":"Budget restant  ")+cash(Math.abs(left)),22,left<0?coral:mint);
   label(caps,"Sur "+cash(model.variable)+" prévus · catégories choisies",14,gold);
   if(review>0||!flagged.isEmpty())label(caps,"Provisoire · opérations à vérifier",14,coral);
   for(Row x:model.caps.values()){
    long used=t.by.getOrDefault(x.cat,0L);
    LinearLayout line=strip(caps);weight(label(line,emoji(x.cat)+"  "+x.cat,15,white));
    label(line,cash(x.amount-used)+"  ›",15,used>x.amount?coral:mint).setTypeface(Typeface.DEFAULT_BOLD);
    line.setOnClickListener(v->openCategory(x.cat));gauge(caps,used,x.amount);
   }
   caps.addView(new View(this),-1,dp(10));primary(btn(caps,"✏️  Ajuster mon budget",()->go(2)));
  }
  LinearLayout recent=card("🧾  Derniers mouvements");int count=0;
  for(Row x:rows)if(x.kind<5&&month.equals(YearMonth.from(x.date))){
   pair(recent,x.name,cash(x.amount),x.amount>0?green:coral);if(++count==3)break;
  }
  if(count==0)label(recent,"Aucun mouvement ce mois",15,gold);
  btn(recent,"📊  Tout voir",()->go(1));
 }
 void simulateBudget(){
  LinearLayout banner=card("Épargne possible par mois");
  banner.setBackground(new Palette(-2,0));
  TextView heading=(TextView)banner.getChildAt(0);heading.setTextColor(0xffe6deff);heading.setTextSize(16);heading.setPadding(dp(9),dp(10),dp(105),dp(7));
  long saving=model.saving();
  label(banner,cash(saving),34,saving<0?0xffffb599:0xff9affdf).setPadding(dp(9),0,dp(114),dp(7));
  LinearLayout metrics=strip(banner);
  metric(metrics,"Revenus",cash(model.income));metric(metrics,"Dépenses",cash(model.fixed+model.variable));
  label(banner,saving<0?"⚠️  Budget en déficit":"🌱  Sur un an   "+cash(12*saving),15,0xffffdc9c);
  if(model.income==0&&model.fixed==0&&model.variable==0&&model.target==0)primary(btn(body,"🚀  Démarrer en une fois",this::setup));
  label(body,"Un mois type, sans date. Aucune opération bancaire ne sera créée.",14,gold);
  section(5,"💰  Revenus",model.income,"＋  Ajouter un revenu");
  section(6,"🏠  Charges fixes",model.fixed,"＋  Ajouter une charge");
  section(7,"🎨  Enveloppes",model.variable,"＋  Choisir une catégorie");
  LinearLayout goal=card("🐷  Épargne visée");
  Row target=null;for(Row x:book.rows)if(x.kind==12){target=x;break;}
  Row existing=target;
  pair(goal,"Objectif mensuel",cash(model.target),mint);
  primary(btn(goal,"🎯  Fixer ma cible",()->templateLine(existing,12,"Épargne")));
  long free=model.free();
  pair(goal,free<0?"Il manque":"Encore à répartir",cash(Math.abs(free)),free<0?coral:green);
  if(!hidden){
   label(goal,"Et si je dépensais plus en loisirs ?",15,white);
   SeekBar slider=new SeekBar(this);slider.setMax(60);goal.addView(slider);
   slider.setProgressTintList(android.content.res.ColorStateList.valueOf(mint));
   slider.setThumbTintList(android.content.res.ColorStateList.valueOf(mint));
   TextView result=label(goal,"Glisse pour tester de 0 à 300 € de plus.",14,gold);
   slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
    public void onProgressChanged(SeekBar s,int i,boolean user){result.setText("Loisirs +"+cash(i*500L)+"  ·  Épargne "+cash(saving-i*500L));}
    public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}
   });
  }
 }
 void section(int k,String title,long total,String add){
  LinearLayout l=card(title);
  TextView h=(TextView)l.getChildAt(0);l.removeView(h);
  LinearLayout header=strip(l);header.addView(h);weight(h);label(header,cash(total),16,mint).setTypeface(Typeface.DEFAULT_BOLD);
  for(Row x:book.rows)if(x.kind==k&&(k!=7||model.caps.get(x.cat)==x)){
   LinearLayout line=strip(l);line.setMinimumHeight(dp(50));
   weight(label(line,(k==5?"💶":emoji(x.name))+"  "+x.name,15,white));
   label(line,cash(k==6?Template.monthly(x):x.amount)+"   ✎",15,mint);
   line.setOnClickListener(v->templateLine(x,k,x.name));
  }
  TextView action=btn(l,add,()->{
   if(k!=7){templateLine(null,k,"");return;}
   picker("🎯  Enveloppe",false,false,true,null,(name,unused)->templateLine(null,7,name));
  });
  if(k==5)accent(action,0xff9ef4d4,0xff6edac6,0xff15353f);
  else if(k==6)accent(action,0xffffdfb4,0xffffbc96,0xff502447);
  else primary(action);
 }
 void templateLine(Row old,int k,String preset){
  if(hidden){msg("Réaffiche les montants pour modifier.");return;}
  LinearLayout l=box(false);
  EditText name=field(l,k==5?"Ex. Salaire":k==6?"Ex. Loyer":"Catégorie",preset);
  if(k==12)name.setVisibility(View.GONE);
  EditText amount=field(l,"Montant en €",old==null?"":money(old.amount).replace(" €",""));
  amount.setInputType(8194);
  Spinner freq=new Spinner(new ContextThemeWrapper(this,dark?android.R.style.Theme_Material:android.R.style.Theme_Material_Light));
  if(k==6){
   freq.setAdapter(new ArrayAdapter<>(freq.getContext(),android.R.layout.simple_spinner_dropdown_item,new String[]{"Chaque mois","Chaque trimestre","Chaque année"}));
   if(old!=null)freq.setSelection(old.key.equals("annual")?2:old.key.equals("quarter")?1:0);
   l.addView(freq);label(l,"Les charges sont ramenées à un mois.",14,gold);
  }
  TextView del=old==null?null:btn(l,"🗑️  Retirer du budget",()->{});
  AlertDialog d=dialog(k==5?"💰 Revenu":k==6?"🏠 Charge fixe":k==7?"🎯 Enveloppe":"🐷 Épargne",l,"Enregistrer",()->{
   Row x=Template.line(k,val(name),cents(val(amount)));
   if(k==6)x.key=new String[]{"","quarter","annual"}[freq.getSelectedItemPosition()];
   Book b=copy();Template.change(b,old,x);saveTemplate(b);
  });
  if(del!=null)del.setOnClickListener(v->confirm("Retirer cette ligne du mois type ?",()->{Book b=copy();Template.change(b,old,null);d.dismiss();saveTemplate(b);}));
  if(!preset.isEmpty()){amount.requestFocus();amount.selectAll();}
 }
 void flowBar(LinearLayout p,String caption,long amount,long scale,int ink,int color){
  pair(p,caption,cash(amount),ink);
  p.getChildAt(p.getChildCount()-1).setOnClickListener(v->openCategory(caption.contains("Recettes")?"@in":"@out"));
  if(!hidden){
   Art bar=new Art(this,0,Math.abs((double)amount)/Math.max(1,scale),null);
   bar.tint=color;bar.setOnClickListener(v->openCategory(caption.contains("Recettes")?"@in":"@out"));p.addView(bar,-1,dp(13));
  }
 }
 boolean acceptsFilter(Row r){
  if(selected.isEmpty())return true;
  if(selected.equals("#"))return r.kind==13;
  if(selected.equals("@risk"))return flagged.contains(r);
  if(selected.equals("@credits"))return !creditReason(r).isEmpty();
  if(selected.startsWith("@inc/"))return income(r)&&selected.substring(5).equals(incomeLabel(r));
  if(selected.startsWith("@src"))return selected.equals("@src"+source(r,cardId()));
  if(selected.startsWith("@skip"))return selected.equals("@skip"+omitted(r));
  if(!expense(r)&&!income(r))return false;
  boolean income=income(r);
  if(selected.equals("@in"))return income;
  if(selected.equals("@out"))return !income;
  return (selected.equals(Classifier.UNKNOWN)||!income)&&allocation(r).containsKey(selected);
 }
 void graph(LinearLayout l,Map<String,Long> by,boolean receipts){
  if(by.isEmpty()){label(l,receipts?"Aucune recette comptabilisée.":"Aucune dépense enregistrée ce mois.",14,gold);return;}
  List<String> names=categories(by);
  long total=0;ArrayList<Long> parts=new ArrayList<>();
  for(String name:names)if(by.get(name)>0){parts.add(by.get(name));total+=by.get(name);}
  if(!hidden&&total>0){
   FrameLayout ring=new FrameLayout(this);l.addView(ring,-1,dp(170));
   ring.addView(new Art(this,1,1,parts));
   TextView count=new TextView(this);count.setText(Integer.toString(parts.size())+"\n"+(parts.size()==1?"catégorie":"catégories"));count.setGravity(17);count.setTextSize(15);count.setTextColor(white);count.setTypeface(Typeface.DEFAULT_BOLD);ring.addView(count);
  }
  int i=0;
  for(String name:names){
   long value=by.get(name);LinearLayout line=strip(l);line.setMinimumHeight(dp(52));
   label(line,"●",15,value>0?Art.shade(i++):gold).setPadding(dp(4),0,dp(4),0);
   weight(label(line,emoji(name)+"  "+name,15,white));
   if(!hidden&&value>0){
    double part=100d*value/total;
    label(line,part<.1?"< 0,1 %":String.format(Locale.FRANCE,"%.1f %%",part),13,gold).setPadding(0,0,0,0);
   }
   label(line,cash(value)+"  ›",15,mint).setTypeface(Typeface.DEFAULT_BOLD);
   line.setOnClickListener(v->openCategory(receipts?"@inc/"+name:name));
  }
  if(parts.size()<names.size())label(l,"Les montants nuls ou remboursés restent dans la liste. Les parts portent sur les montants positifs.",13,gold);
 }
 void creditPanel(LinearLayout l,boolean expanded){
  Credits c=new Credits(book,month);
  if(expanded)graph(l,c.by,true);
  if(c.excluded>0)accent(btn(l,"🔎  "+c.excluded+" crédit(s) hors recettes"+(c.review>0?" · "+c.review+" à vérifier":""),()->openCategory("@credits")),0xffffe0b0,0xffffbd91,0xff482445);
  if(c.by.isEmpty()){
   label(l,c.excluded==0?"Aucun crédit trouvé pour ce mois.":"Aucun de ces crédits ne compte dans les recettes.",14,gold);
   if(c.latest!=null)btn(l,"📆  Dernières recettes · "+c.latest.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy",Locale.FRANCE)),()->{month=c.latest;openCategory("@in");});
   if(expanded){
    info(l,"Le salaire du budget type est fictif. Vérifie le mois de réception et la synchronisation du compte courant.");
    if(bank.ready())primary(btn(l,"🔄  Actualiser la banque",this::refresh));
   }
  }
 }
 void expenses(List<Row> rows){
  Totals t=actual;
  if(selected.isEmpty()){
   LinearLayout flow=card("📊  Entrées et sorties");
   long scale=Math.max(Math.abs(t.out),Math.abs(t.income));
   flowBar(flow,"↙  Recettes   ›",t.income,scale,green,0xff23b39f);
   flowBar(flow,"↗  Dépenses nettes   ›",t.out,scale,coral,0xffff986c);
   pair(flow,t.income>=t.out?"Excédent du mois":"Déficit du mois",cash(Math.abs(t.income-t.out)),t.income>=t.out?green:coral);
   label(flow,"Ce bilan ne comprend pas le solde de départ.",13,gold);
   primary(btn(flow,"🔍  D’où vient ce total ?",this::explainMonth));
   if(review>0||!flagged.isEmpty())label(flow,"Provisoire · opérations à vérifier",14,coral);
   if(!flagged.isEmpty())btn(flow,"⚠️  Voir les chevauchements possibles",()->openCategory("@risk"));
   creditPanel(flow,false);
   LinearLayout l=card("🍩  Toutes mes dépenses");
   if(t.by.size()>4)btn(l,"↓  Aller aux opérations",()->{
    int y=l.getBottom();if(android.animation.ValueAnimator.areAnimatorsEnabled())viewport.smoothScrollTo(0,y);else viewport.scrollTo(0,y);
   });
   graph(l,t.by,false);
   long unknown=rows.stream().filter(r->(income(r)||expense(r))&&Classifier.UNKNOWN.equals(r.cat)&&month.equals(YearMonth.from(r.date))).count();
   if(unknown>0)accent(btn(flow,"🏷️  Classer "+unknown+" opération(s)",()->openCategory(Classifier.UNKNOWN)),0xffffdcac,0xffffb489,0xff402149);
   if(review>0)btn(body,"À contrôler   ·   "+review,()->openCategory("#"));
  }else{
   btn(body,"‹   Toutes les opérations",()->openCategory(""));
   if(selected.equals("@credits")){
    label(body,"Crédits hors recettes",21,white);
    info(body,"Un remboursement réduit les dépenses. Les virements internes et crédits en attente ne sont pas des revenus encaissés.");
    btn(body,"💰  Revenir aux recettes",()->openCategory("@in"));
   }else if(selected.startsWith("@inc/")){
    String key=selected.substring(5);
    label(body,key+"   "+cash(new Credits(book,month).by.getOrDefault(key,0L)),21,white);
    btn(body,"💰  Toutes les recettes",()->openCategory("@in"));
   }else if(selected.equals("@risk")){
    label(body,"Déjà inclus dans le total",18,white);
    info(body,"Ces lignes méritent une vérification. Touche leur nom pour écarter un doublon ou signaler un débit global.");
   }else if(selected.matches("@src[0-5]")||selected.matches("@skip[0-4]")){
    int i=selected.charAt(selected.length()-1)-'0';
    boolean included=selected.startsWith("@src");
    label(body,included?SOURCES[i]+"   "+cash(new Breakdown(book,month,cardId()).sums[i]):OMITTED[i]+" · hors total",18,white);
    btn(body,"🔍  Détail du calcul",this::explainMonth);
   }else if(selected.equals("@in")||selected.equals("@out")){
    boolean income=selected.equals("@in");
    if(income)creditPanel(card("💰  Origine des recettes"),true);
    if(!income)btn(body,"🔍  Détail du calcul",this::explainMonth);
    label(body,(income?"💰  Recettes    ":"🧾  Dépenses nettes    ")+cash(income?t.income:t.out),21,white);
   }else if(!selected.equals("#")&&!selected.equals(Classifier.UNKNOWN)){
    LinearLayout l=card(selected);long sum=t.by.getOrDefault(selected,0L);
    label(l,cash(sum),26,white);
    Row r=model.caps.get(selected);
    Map<String,Long> merchants=new TreeMap<>();
    for(Row x:rows)if(expense(x)&&YearMonth.from(x.date).equals(month)&&allocation(x).containsKey(selected))
     merchants.merge(x.name,allocation(x).get(selected),Long::sum);
    if(selected.equals("Courses"))merchants.entrySet().stream().sorted(Map.Entry.<String,Long>comparingByValue().reversed()).limit(5).forEach(e->info(l,e.getKey()+"   "+cash(e.getValue())));
    if(r!=null){gauge(l,sum,r.amount);info(l,"Reste   "+cash(r.amount-sum)+"   •   par semaine ≈ "+cash(r.amount*7/month.lengthOfMonth()));}
    long avg=0;int months=0;
    for(int i=1;i<=6;i++){Long v=book.totals(month.minusMonths(i)).by.get(selected);if(v!=null){avg+=v;months++;}}
    if(months>0)info(l,"Moyenne indicative   "+cash(avg/months)+"\n"+months+" mois renseignés, potentiellement incomplets");
    btn(l,r==null?"Créer ce budget":"Modifier ce budget",()->templateLine(r,7,selected));
   }
  }
  LinearLayout actions=box(true);actions.setBackgroundColor(0);body.addView(actions);actions.setPadding(0,0,0,dp(8));
  primary(btn(actions,"＋ Ajouter",()->edit(null,0)));btn(actions,"📥 Import",this::chooseImport);btn(actions,"🔎 Filtre",this::filter);
  if(!query.isEmpty())btn(body,"✕  Retirer le filtre de recherche",()->{query="";draw();});
  int count=0;LocalDate previousDate=null;LinearLayout group=null;
  for(Row r:rows)if((r.kind<5||r.kind==11||r.kind==13)&&month.equals(YearMonth.from(r.date))&&acceptsFilter(r)&&norm(r.name+" "+r.cat+" "+types[r.kind]).contains(norm(query))){
   if(++count>limit)continue;
   if(!r.date.equals(previousDate)){
    previousDate=r.date;group=card(r.date.format(java.time.format.DateTimeFormatter.ofPattern("EEEE d MMMM",Locale.FRANCE)));
    TextView title=(TextView)group.getChildAt(0);title.setTextColor(gold);title.setTextSize(14);
   }
   LinearLayout l=box(false);group.addView(l);
   LinearLayout line=box(true);l.addView(line);line.setGravity(16);
   categoryIcon(line,r.cat);LinearLayout text=box(false);line.addView(text);weight(text);
   TextView name=label(text,r.name,15,white);name.setTypeface(Typeface.DEFAULT_BOLD);
   name.setPadding(dp(8),dp(12),0,dp(4));name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);
   String category=r.cat.contains("|")?"Répartie":r.cat;
   int bucket=source(r,cardId()),skip=omitted(r);
   String origin=skip>=0?OMITTED[skip]+" · exclu":bucket>=0?SOURCES[bucket]:"Recette";
   if(selected.equals("@credits"))origin=creditReason(r);
   label(text,origin,13,gold).setPadding(dp(8),0,0,dp(5));
   if((r.budget()||r.kind==13)&&!r.cat.contains("|")){
    boolean unknownTag=Classifier.UNKNOWN.equals(r.cat)||r.cat.isEmpty();
    TextView tile=btn(text,unknownTag?"🏷️  Choisir la catégorie":emoji(category)+"  "+category+"   ✎",()->assign(r));
    if(unknownTag)accent(tile,0xffffdcac,0xffffb489,0xff402149);
    tile.setMinHeight(dp(44));tile.setGravity(19);
   }
   long amount=r.kind==11?-r.amount:r.amount;
   label(line,cash(amount),15,amount>0?(dark?0xff6ae5cc:0xff007465):white).setTypeface(Typeface.DEFAULT_BOLD);
   if(r.kind==13&&r.amount>0&&!hidden){
    if(!cardRow(r,cardId())&&!r.cat.startsWith("Remboursement")&&!r.date.isAfter(LocalDate.now()))primary(btn(l,"✓  Confirmer ce revenu",()->retype(r,0,"Virement reçu sur le compte courant, non compté ailleurs ? Vérifie le montant et la date avant de confirmer.")));
    btn(l,"↔  Vérifier la nature",()->chooseType(r));
   }
   if(r.cat.contains("|")&&!hidden)allocation(r).forEach((c,a)->info(l,c+"   "+cash(a)));
   if(r.batch.startsWith("date:")&&!r.batch.substring(5).equals(r.date.toString()))info(l,"Comptabilisé le "+r.batch.substring(5));
   l.setOnClickListener(v->{if(r.kind<5||r.kind==13)chooseType(r);else edit(r,r.kind);});
  }
  if(count==0&&(!selected.equals("@in")||!query.isEmpty())){
   label(body,"Aucune opération",19,white);
   info(body,"Choisissez un autre mois ou ajoutez vos premières dépenses.");
   if(!bank.ready())btn(body,"Connecter ma banque   →",this::connect);
  }
  if(count>limit)btn(body,"Voir la suite",()->{limit+=60;draw();});
 }
 interface Choice{void pick(String name,boolean remember);}
 void picker(String title,boolean credit,boolean refundMode,boolean envelope,Row old,Choice done){
  Dialog sheet=new Dialog(this);
  sheet.requestWindowFeature(Window.FEATURE_NO_TITLE);
  Window window=sheet.getWindow();
  window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
  window.setGravity(Gravity.BOTTOM);
  window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
  LinearLayout root=box(false);skin(root,panel);root.setPadding(dp(13),dp(10),dp(13),dp(20));
  LinearLayout head=strip(root);weight(label(head,title,20,white));
  TextView close=btn(head,"✕",sheet::dismiss);close.setLayoutParams(new LinearLayout.LayoutParams(dp(48),dp(48)));close.setContentDescription("Fermer");
  if(old!=null){
   TextView h=label(root,old.name+"   ·   "+cash(old.amount),15,gold);h.setMaxLines(2);
   if(old.kind==13)label(root,"Hors total jusqu’à validation de la nature.",14,coral);
  }
  CheckBox learn=new CheckBox(this);
  if(old!=null&&Classifier.learnable(Classifier.merchant(old.name))){
   learn.setTextColor(white);learn.setButtonTintList(android.content.res.ColorStateList.valueOf(mint));
   long matching=book.rows.stream().filter(r->r!=old&&(r.budget()||r.kind==13)&&r.cat.equals(Classifier.UNKNOWN)&&Long.signum(old.amount)==Long.signum(r.amount)&&Classifier.merchant(r.name).equals(Classifier.merchant(old.name))).count();
   learn.setText("Mémoriser ce libellé"+(matching>0?" et classer "+matching+" autre(s) ligne(s)":""));learn.setMinHeight(dp(44));root.addView(learn);
  }
  if(credit&&refundMode){
   LinearLayout switches=strip(root);
   TextView in=btn(switches,"💰  Recette",()->{sheet.dismiss();picker(title,true,false,false,old,done);});
   TextView refund=btn(switches,"↩  Remboursé",()->{});primary(refund);
  }else if(credit){
   LinearLayout switches=strip(root);
   primary(btn(switches,"💰  Recette",()->{}));
   btn(switches,"↩  Remboursé",()->{sheet.dismiss();picker(title,true,true,false,old,done);});
  }
  if(refundMode)label(root,"Choisis la dépense à réduire.",14,gold);
  EditText search=field(root,"🔍  Rechercher ou créer","");
  ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout grid=box(false);scroll.addView(grid);
  List<String> options=Classifier.options(book,credit&&!refundMode);
  if(envelope)options.removeIf(model.caps::containsKey);
  String prefix=refundMode?"Remboursement ":"";
  Runnable render=()->{
   grid.removeAllViews();scroll.scrollTo(0,0);
   String key=norm(val(search));int n=0;LinearLayout line=null;
   for(String item:options){
    if(!norm(item).contains(key))continue;
    if(n++%2==0)line=strip(grid);
    boolean current=old!=null&&old.cat.equals(prefix+item);
    TextView tile=btn(line,(current?"✓  ":emoji(item)+"  ")+item,()->{sheet.dismiss();done.pick(prefix+item,learn.isChecked());});
    tile.setMinHeight(dp(56));tile.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
    if(current)primary(tile);
    else if(model.caps.containsKey(item))accent(tile,dark?0xff184644:0xffe6faf5,dark?0xff204e53:0xffb6efde,green);
   }
   if(options.stream().noneMatch(x->norm(x).equals(key))){
    String value=val(search);
    primary(btn(grid,key.isEmpty()?"＋  Créer une catégorie":"＋  Créer « "+value+" »",()->{
     if(key.isEmpty()){search.requestFocus();getSystemService(android.view.inputmethod.InputMethodManager.class).showSoftInput(search,0);return;}
     try{
      String name=Classifier.custom(value);
      if(envelope&&model.caps.keySet().stream().anyMatch(x->norm(x).equals(norm(name)))){msg("Cette enveloppe existe déjà.");return;}
      sheet.dismiss();done.pick(prefix+name,learn.isChecked());
     }catch(IllegalArgumentException ex){msg("Choisis un nom simple de 100 caractères maximum.");}
    }));
   }
   if(old!=null)btn(grid,old.amount<0?"✂  Répartir ou modifier":"✏️  Modifier les détails",()->{sheet.dismiss();edit(old,old.kind);});
  };
  search.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){}
   public void afterTextChanged(android.text.Editable s){render.run();}
  });
  render.run();sheet.setContentView(root);sheet.show();
  window.setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.85f));
 }
 void assign(Row old){
  if(hidden||busy)return;
  picker("🏷️  Catégorie",old.amount>0,old.amount>0&&old.cat.startsWith("Remboursement"),false,old,(category,remember)->{
   if(category.length()>128){msg("Nom de catégorie trop long.");return;}
   Book next=copy();Row r=new Row(old.kind,old.date,old.name,old.amount,category);
   r.batch=old.batch;r.key=old.key;next.rows.set(next.rows.indexOf(old),r);
   if(remember)Classifier.learn(next,r);commit(next);
  });
 }
 long saved(Row goal){
  long s=0;for(Row r:book.rows)if((r.kind==11||r.kind==14)&&r.cat.equals(goal.name))s+=r.amount;return s;
 }
 void goals(List<Row> rows){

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
   primary(btn(g,"＋   Ajouter un versement",()->edit(null,11,r.name)));
   btn(g,"Modifier le projet",()->edit(r,8));
   for(Row x:rows)if((x.kind==15||x.kind==14||x.kind==11)&&x.cat.equals(r.name)){
    TextView v=label(g,x.date.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM",Locale.FRANCE))+"   "+x.name+"  "+cash(x.amount),14,white);v.setOnClickListener(z->edit(x,x.kind));
   }
   btn(g,"＋   Échéance",()->edit(null,15,r.name));
   LinearLayout sim=card("Et si j’économisais plus ?");
   TextView result=label(sim,"",16,white);SeekBar slider=new SeekBar(this);slider.setMax(40);sim.addView(slider);

   long baseline=model.target;
   long projection=s+baseline*Math.max(0,months-1)+(months>0?Math.max(0,baseline-actual.saved):0);
   Runnable update=()->{long extra=slider.getProgress()*500L;result.setText("+"+cash(extra)+" / mois   →   +"+cash(extra*months)+"\nAu départ ≈ "+cash(projection+extra*months)+"\nSi tout le plan mensuel va à ce projet, mois courant inclus, avant échéances.");};
   slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int i,boolean b){update.run();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});update.run();
  }
  if(count==0){
   LinearLayout g=card("Polynésie 2027");g.addView(new Art(this,2,0,null),-1,dp(155));info(g,"Chaque euro a une destination.");
  }
  primary(btn(body,"＋   Créer un objectif",()->edit(null,8)));
 }
 void pendingDetails(){
  LinearLayout l=box(false);
  info(l,bank.config.has("cardIdentity")?"Le compte courant et la carte sont synchronisés ensemble. Le solde carte est affiché séparément. Les achats détaillés comptent à leur date d’achat. Les débits globaux repérés restent à contrôler.":"Compte courant seul. Pour ajouter la carte, ouvrez Réglages puis État bancaire et Comptes.");
  info(l,"Les débits en attente peuvent inclure des opérations hors carte. L’absence de détail ne signifie pas un encours nul.");
  info(l,"Débits en attente inclus ce mois   "+cash(pendingMonth));
  info(l,"Si un achat manque, ajoutez uniquement cet achat en négatif. Lors du débit, vérifiez les rapprochements avant de valider un éventuel doublon.");
  AlertDialog d=dialog("Débit différé",l,"Fermer",()->{});
  if(!hidden)btn(l,"Ajouter un achat manquant",()->{d.dismiss();edit(null,1);});
  for(Row x:book.rows)if(x.kind==1&&month.equals(YearMonth.from(x.date))&&x.amount<0)
   btn(l,x.name+"   "+cash(-x.amount),()->{d.dismiss();edit(x,1);});
  for(Row x:book.rows)if(x.kind==1&&!month.equals(YearMonth.from(x.date))&&x.amount<0)
   btn(l,x.date+"  "+x.name+"  "+cash(-x.amount),()->{d.dismiss();edit(x,1);});
  if(review>0)btn(l,"Opérations à contrôler",()->{d.dismiss();openCategory("#");});
 }
 void setup(){
  if(hidden){msg("Réaffiche les montants pour modifier.");return;}
  LinearLayout l=box(false);
  String[] names={"Salaire","Loyer","Courses","Loisirs","Épargne"};
  int[] kinds={5,6,7,7,12};
  EditText[] fields=new EditText[names.length];
  info(l,"Montants mensuels en euros. Laisse les lignes inutiles vides.");
  for(int i=0;i<fields.length;i++){
   label(l,names[i],14,mint).setPadding(dp(6),dp(6),0,0);
   fields[i]=field(l,"Montant en €","");fields[i].setInputType(8194);
  }
  dialog("✨ Mon mois type",l,"Simuler",()->{
   Book b=copy();
   for(int i=0;i<fields.length;i++)if(!val(fields[i]).isEmpty()){
    long n=cents(val(fields[i]));if(n>0)Template.change(b,null,Template.line(kinds[i],names[i],n));
   }
   saveTemplate(b);
  });
 }
 void tools(){
  LinearLayout l=box(false);AlertDialog d=dialog("Outils",l,"Fermer",()->{});
  if(hidden)return;
  for(int k:new int[]{9,10}){
   btn(l,"＋  "+types[k],()->{d.dismiss();edit(null,k);});
   for(Row r:book.rows)if(r.kind==k&&!r.key.equals("bank-balance"))
    btn(l,r.name+"  "+(k==9?r.cat:cash(r.amount)),()->{d.dismiss();edit(r,k);});
  }
 }
 EditText field(LinearLayout l,String hint,String value){
  EditText e=new EditText(l.getContext());e.setTextColor(white);e.setHintTextColor(gold);e.setHint(hint);e.setText(value);e.setSingleLine();e.setSaveEnabled(false);e.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
  skin(e,soft);e.setPadding(dp(14),dp(13),dp(14),dp(13));e.setMinHeight(dp(50));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(dp(4),dp(4),dp(4),dp(4));l.addView(e,lp);return e;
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
 void saveTemplate(Book next){
  async(()->{vault.save(next);return ()->{book=next;draw();};});
 }
 Book copy(){Book b=new Book();b.rows.addAll(book.rows);return b;}
 void commit(Book next){
  async(()->{Book updated=Book.decode(next.encode());Classifier.fill(updated);vault.save(updated);return ()->{book=updated;draw();};});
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
   btn(l,"🏷️  Choisir une catégorie",()->{
    boolean receipt=k!=7&&k!=9&&!val(amount).isEmpty()&&!val(amount).startsWith("-");
    picker("Catégorie",receipt,receipt&&val(cat).startsWith("Remboursement"),false,null,(value,unused)->{if(k==7)name.setText(value);else cat.setText(value);});
   });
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
  CheckBox learn=new CheckBox(this);learn.setButtonTintList(android.content.res.ColorStateList.valueOf(mint));learn.setTextColor(white);learn.setText("Mémoriser pour les opérations similaires");if(k<5||k==13)l.addView(learn);
  TextView divide=old!=null&&old.budget()&&old.amount<0?btn(l,"Répartir en deux catégories",()->{}):null;
  TextView del=old==null?null:btn(l,"Supprimer",()->{});
  TextView undo=old!=null&&!old.batch.isEmpty()&&!old.batch.startsWith("date:")?btn(l,"Annuler tout cet import",()->{}):null;
  AlertDialog d=dialog(types[k],l,"Enregistrer",()->{
   int type=sp.getSelectedItemPosition();
   if((k<5||k==13)&&type>=5)throw new IllegalArgumentException();
   String label=val(name),category=k==7?label:val(cat);
   if((k==7||k==9)&&category.isEmpty()||k==9&&norm(label).isEmpty())throw new IllegalArgumentException();
   Row r=new Row(type,Statement.day(val(date)),label,k==9?0:cents(val(amount)),category.isEmpty()&&k<5?book.category(label,cents(val(amount))):category);
   if(k==8)for(Row x:book.rows)if(x!=old&&x.kind==8&&norm(x.name).equals(norm(label)))throw new IllegalArgumentException();
   if(k==8&&old!=null&&!label.equals(old.name)&&linked(old))throw new IllegalArgumentException();
   if(k==12&&old==null&&book.rows.stream().anyMatch(x->x.kind==12)){msg("Modifiez l’objectif existant dans Mon mois.");return;}
   if((type==11||type==0||type==2||type==3)&&r.date.isAfter(LocalDate.now()))throw new IllegalArgumentException();
   Book b=copy();
   if(old!=null){r.batch=old.batch;r.key=old.key;b.rows.set(b.rows.indexOf(old),r);}
   if(k==6)r.key=new String[]{"","quarter","annual"}[freq.getSelectedItemPosition()];
   if(k==8&&old==null&&!val(initial).isEmpty())b.rows.add(new Row(14,LocalDate.now(),"Déjà épargné",cents(val(initial)),label));
   if(old==null)b.rows.add(r);
   if(learn.isChecked()&&!r.cat.contains("|"))Classifier.learn(b,r);
   if(type<5&&b.rows.stream().anyMatch(x->x!=r&&x.kind<5&&x.fingerprint().equals(r.fingerprint())))confirm("Opération semblable existante. Ajouter quand même ?",()->commit(b));else commit(b);
  });
  if(old!=null&&k==0&&old.amount!=0&&!old.cat.startsWith("Remboursement")){
   int recurring=old.amount>0?5:6;
   if(book.rows.stream().noneMatch(x->x.kind==recurring&&(Plan.matches(x,old)||recurring==5&&Plan.salaryLabel(x.name)&&Plan.salaryLabel(old.name)))){
    TextView repeat=btn(l,recurring==5?"Copier dans le budget type · revenu":"Copier dans le budget type · charge",()->{});
    repeat.setOnClickListener(v->{
     if(busy)return;
     Book b=copy();b.rows.add(new Row(recurring,Template.UNDATED,old.name,Math.abs(old.amount),""));
     d.dismiss();saveTemplate(b);
    });
   }
  }
  if(divide!=null)divide.setOnClickListener(v->{
   d.dismiss();LinearLayout parts=box(false);
   EditText one=field(parts,"Première catégorie",old.cat.split("[|]")[0]);
   btn(parts,"🏷️  Choisir la première",()->picker("Première catégorie",false,false,false,null,(value,unused)->one.setText(value)));
   EditText first=field(parts,"Montant positif en €","");
   EditText two=field(parts,"Catégorie du reste","");
   btn(parts,"🏷️  Choisir la seconde",()->picker("Seconde catégorie",false,false,false,null,(value,unused)->two.setText(value)));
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
  menu("Importer un relevé",new String[]{"🏦  Compte courant","💳  Encours carte","🧾  Achats carte déjà réglés"},i->{mode=i;pick(1);});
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
   CheckBox check=new CheckBox(this);check.setButtonTintList(android.content.res.ColorStateList.valueOf(mint));check.setTextColor(white);check.setChecked(!same);boxes.add(check);l.addView(check);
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
 protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);if(!busy&&bank!=null){if("cap.envelopes".equals(i.getAction()))go(0);else callback(i);}}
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
  if(bank.config.has("token")){authorize(bank.config.optString("token"));return;}
  LinearLayout l=box(false);
  info(l,"Crédit Agricole • Accès réel en lecture seule. Saisissez le code CAP de production. Validez ensuite dans le parcours officiel de la banque.");
  EditText token=field(l,"Code CAP_TOKEN de production","");token.setInputType(129);token.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
  dialog("Connexion bancaire",l,"Choisir la banque",()->{
   String key=val(token);token.setText("");if(!key.matches("[a-zA-Z0-9]{40,128}"))throw new IllegalArgumentException();
   authorize(key);
  });
 }
 void authorize(String key){
   async(()->{
    Bank fresh=new Bank(getNoBackupFilesDir(),vault);
    fresh.config.put("token",key);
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
   return ()->chooseAccounts(grant,list,names);
  });
 }
 AlertDialog.Builder selector(String title){
  return new AlertDialog.Builder(this,dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setTitle(title);
 }
 void chooseAccounts(org.json.JSONObject grant,org.json.JSONArray list,String[] names){
  selector("1 · Choisis ton compte courant").setItems(names,(d,i)->{
   ArrayList<Integer> ids=new ArrayList<>();ArrayList<String> labels=new ArrayList<>();
   for(int j=0;j<names.length;j++)if(j!=i){ids.add(j);labels.add(names[j]);}
   if(!bank.config.has("cardIdentity")){labels.add("Compte courant uniquement");ids.add(-1);}
   if(ids.isEmpty()){msg("Autorise les deux comptes auprès de ta banque.");return;}
   selector("2 · Choisis ton encours carte").setItems(labels.toArray(new String[0]),(dialog,n)->{
    int j=ids.get(n);
    org.json.JSONObject a=list.optJSONObject(i),card=j<0?null:list.optJSONObject(j);
    String account=a.optString("identity"),cardId=card==null?"":card.optString("identity");
    if(bank.config.has("cardIdentity")&&(!account.equals(bank.config.optString("identity"))||!cardId.equals(bank.config.optString("cardIdentity")))){
     msg("Conserve le compte courant et la carte déjà associés, dans cet ordre.");chooseAccounts(grant,list,names);return;
    }
    if(!"EUR".equals(a.optString("currency","EUR"))||card!=null&&(!"EUR".equals(card.optString("currency","EUR"))||cardId.isEmpty()||a.optString("uid").equals(card.optString("uid")))||!Plan.accepts(book,account,cardId)){
     msg("Choisis deux comptes distincts en euros et conserve les comptes déjà synchronisés.");
     chooseAccounts(grant,list,names);return;
    }
    async(()->{
     Bank fresh=new Bank(getNoBackupFilesDir(),vault);
     bank.verify();
     fresh.config=new org.json.JSONObject().put("paired",bank.config.optBoolean("paired")).put("token",bank.config.getString("token")).put("session",grant.getString("session"))
      .put("uid",a.getString("uid")).put("identity",account).put("index",i);
     if(card!=null)fresh.config.put("cardUid",card.getString("uid")).put("cardIdentity",cardId).put("cardIndex",j);
     fresh.save();return ()->{bank=fresh;scheduleDaily();refresh();};
    });
   }).setNegativeButton("Retour",(dialog,n)->chooseAccounts(grant,list,names)).show();
  }).setNegativeButton("Annuler",null).show();
 }
 void menu(String title,String[] names,java.util.function.IntConsumer action){
  Dialog sheet=new Dialog(this);
  sheet.requestWindowFeature(Window.FEATURE_NO_TITLE);
  Window window=sheet.getWindow();
  window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));window.setGravity(Gravity.BOTTOM);
  LinearLayout root=box(false);skin(root,panel);root.setPadding(dp(16),dp(10),dp(16),dp(20));
  LinearLayout head=strip(root);weight(label(head,title,19,white));
  btn(head,"✕",sheet::dismiss).setLayoutParams(new LinearLayout.LayoutParams(dp(48),dp(48)));
  ScrollView scroll=new ScrollView(this);LinearLayout list=box(false);scroll.addView(list);root.addView(scroll);
  for(int i=0;i<names.length;i++){
   int index=i;
   TextView button=btn(list,names[i]+"    ›",()->{sheet.dismiss();action.accept(index);});
   button.setGravity(19);button.setMinHeight(dp(54));button.setPadding(dp(16),dp(10),dp(12),dp(10));button.setTextSize(16);
   if(names[i].startsWith("🗑")||names[i].startsWith("🔌")){button.setTextColor(coral);skin(button,panel);}
  }
  sheet.setContentView(root);sheet.show();window.setLayout(-1,-2);
 }
 void settings(){
  menu("CAP Duo   •   0.7.0",new String[]{"🧭  Règles et soldes",bank.ready()?"🏦  État bancaire":"🏦  Connecter ma banque",dark?"☀️  Mode clair":"🌙  Mode sombre","🔐  Sauvegarder","📥  Restaurer","🔌  Déconnecter la banque","🗑️  Effacer le carnet"},i->{
   if(i==0)tools();
   if(i==1){
    if(!bank.ready())connect();
    else if(!hidden)new AlertDialog.Builder(this,dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setMessage(bank.status()+"\n"+bank.config.optString("report")).setNeutralButton("Comptes",(a,x)->connect()).setPositiveButton("Actualiser",(a,x)->refresh()).setNegativeButton("Fermer",null).show();
   }
   if(i==2){getPreferences(0).edit().putBoolean("nuit",!dark).apply();draw();}
   if(i==3){if(book.rows.isEmpty())msg("Carnet vide");else pick(2);}
   if(i==4)pick(3);
   if(i==5)confirm("Révoquer la session et retirer la connexion ?",()->async(()->{
    if(bank.config.has("session")&&!bank.config.optBoolean("expired"))bank.call("disconnect",new org.json.JSONObject().put("session",bank.config.getString("session")));
    bank.clear();getSystemService(android.app.job.JobScheduler.class).cancel(72);return this::draw;
   }));
   if(i==6){if(bank.config.has("session"))msg("Déconnectez la banque avant effacement.");else confirm("Effacer définitivement les données locales ?",()->{bank.clear();commit(new Book());});}
  });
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
