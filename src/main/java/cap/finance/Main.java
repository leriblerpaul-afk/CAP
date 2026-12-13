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
 static final int navy=0xff0b2336,mint=0xff52d6ba,gold=0xffe9c686,panel=0xff16374b,white=0xfff5f7fa;
 final String[] tabs={"Accueil","Opérations","Budget","Objectifs","Coach"};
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
   try{end=t.run();}catch(Exception e){end=()->msg("Échec • Vérifiez le fichier, le mot de passe ou le stockage.");}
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
   try{vault=new Vault(getNoBackupFilesDir());book=vault.load();return this::draw;}
   catch(Exception e){return ()->loading.setText("Coffre inaccessible. Conservez les données de l’application.");}
  });
 }
 protected void onDestroy(){worker.shutdown();super.onDestroy();}
 public void onBackPressed(){if(!busy){if(tab!=0){tab=0;draw();}else super.onBackPressed();}}
 int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 void msg(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 LinearLayout box(boolean horizontal){
  LinearLayout l=new LinearLayout(this);l.setOrientation(horizontal?0:1);return l;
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
  v.setOnClickListener(x->{if(!busy)action.run();});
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
 void draw(){
  LinearLayout root=box(false);root.setBackgroundColor(navy);
  root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
  LinearLayout head=box(true);root.addView(head);
  ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.cap);head.addView(logo,dp(48),dp(48));
  label(head,"CAP",22,white);btn(head,hidden?"Afficher":"Masquer",()->{hidden=!hidden;draw();});btn(head,"Réglages",this::settings);
  ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  body=box(false);body.setPadding(dp(13),0,dp(13),dp(15));scroll.addView(body);
  LinearLayout nav=box(true);root.addView(nav);
  for(int i=0;i<5;i++){
   int j=i;TextView v=btn(nav,tabs[i],()->{tab=j;limit=60;draw();});v.setTextSize(12);v.setPadding(1,dp(8),1,dp(8));
   if(i==tab)skin(v,panel);else v.setTextColor(white);
  }
  if(tab!=3){
   LinearLayout dates=box(true);body.addView(dates);
   btn(dates,"‹",()->{month=month.minusMonths(1);draw();});
   label(dates,month.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy",Locale.FRANCE)),18,white);
   btn(dates,"›",()->{month=month.plusMonths(1);draw();});
  }
  Totals t=book.totals(month);
  LocalDate now=LocalDate.now();
  int days=month.equals(YearMonth.now())?month.lengthOfMonth()-now.getDayOfMonth()+1:month.lengthOfMonth();
  ArrayList<Row> sorted=new ArrayList<>(book.rows);
  sorted.sort((a,b)->b.date.compareTo(a.date));
  long charges=0,salary=0;Row balance=null;int unknown=0;
  for(Row r:sorted){
   if(r.kind==10&&balance==null&&!r.date.isAfter(now))balance=r;
   if(r.kind==0&&r.cat.equals("À vérifier")&&month.equals(YearMonth.from(r.date)))unknown++;
   if(YearMonth.from(r.date).isAfter(month))continue;
   if(r.kind==5)salary+=r.amount;
   if(r.kind==6)charges+=r.amount;
  }
  if(tab==0){
   LinearLayout hero=card("SOLDE BUDGÉTAIRE  /  SAISIES DU MOIS");
   label(hero,cash(t.net()),30,mint);
   info(hero,"Revenus   "+cash(t.income)+"\nDépenses nettes   "+cash(t.out)+"\nÉpargne versée   "+cash(t.saved));
   info(hero,"Données partielles • Les encours comptent dès l’achat. Les charges prévues restent séparées.");
   btn(hero,"＋   Nouvelle opération",()->edit(null,0));
   LinearLayout l=card("Trésorerie  •  compte courant");
   info(l,balance==null?"Solde inconnu":cash(balance.amount)+" au "+balance.date);
   info(l,"Mouvements du mois   "+cash(t.cash)+"\nEncours tous mois   "+cash(t.pending));
   btn(l,"Renseigner le solde",()->edit(null,10));
   info(card("Plan mensuel indicatif"),"Revenus prévus moins charges fixes\n"+cash(salary-charges)+" avant dépenses variables");
   if(book.rows.isEmpty())info(card("Premiers pas"),"Dans Budget, ajoutez votre salaire et vos charges. Dans Opérations, importez un relevé ou saisissez un achat.");
  }else if(tab==1){
   LinearLayout actions=box(true);body.addView(actions);
   btn(actions,"＋ Saisir",()->edit(null,0));btn(actions,"Importer",this::chooseImport);btn(actions,"Filtrer",this::filter);
   info(body,"Filtre  •  "+(query.isEmpty()?"Tous les libellés":query));
   int count=0;
   for(Row r:sorted)if((r.kind<5||r.kind>=10)&&month.equals(YearMonth.from(r.date))&&norm(r.name+" "+r.cat+" "+types[r.kind]).contains(norm(query))){
    if(++count<=limit)item(r);
   }
   if(count==0)info(body,"Aucune opération pour cette sélection.");
   if(count>limit)btn(body,"Voir la suite",()->{limit+=60;draw();});
  }else if(tab==2){
   LinearLayout l=card("Prévisions mensuelles");
   info(l,"Revenus   "+cash(salary)+"\nCharges   "+cash(charges)+"\nMarge avant dépenses variables   "+cash(salary-charges));
   for(int k:new int[]{5,6,7,9}){int kind=k;btn(l,"＋  "+types[k],()->edit(null,kind));}
   LinearLayout stats=card("Dépenses nettes par catégorie");
   Totals prev=book.totals(month.minusMonths(1));
   for(String cat:t.by.keySet())info(stats,cat+"   "+cash(t.by.get(cat))+"\nMois précédent   "+cash(prev.by.getOrDefault(cat,0L)));
   for(Row r:sorted)if(r.kind>=5&&r.kind<=9&&r.kind!=8){
    LinearLayout x=item(r);
    if(r.kind==7&&month.equals(YearMonth.from(r.date))){
     long left=r.amount-t.by.getOrDefault(r.cat,0L);
     info(x,"Reste   "+cash(left)+"   •   "+cash(left/days)+" / jour");
    }
   }
  }else if(tab==3){
   btn(body,"＋   Créer un projet",()->edit(null,8));
   for(Row r:sorted)if(r.kind==8){
    LinearLayout l=item(r);long saved=0;
    for(Row x:sorted)if(x.kind==11&&x.cat.equals(r.name))saved+=x.amount;
    ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
    bar.setMax(100);bar.setProgress(hidden?0:(int)(Math.min(saved,r.amount)*100/Math.max(1,r.amount)));l.addView(bar);
    info(l,"Versé   "+cash(saved)+"\nReste   "+cash(Math.max(0,r.amount-saved))+"\n"+(r.date.isBefore(now)?"Échéance passée":ChronoUnit.DAYS.between(now,r.date)+" jours   •   "+cash(monthly(r,now,saved))+" / mois, mois courant inclus"));
    btn(l,"Ajouter un versement",()->edit(null,11,r.name));
   }
  }else{
   info(card("Fiabilité du bilan"),unknown+" mouvement(s) du compte à vérifier. Contrôlez les débits globaux et les remboursements avant toute décision.");
   long delta=t.out-book.totals(month.minusMonths(1)).out;
   info(card("Écart avec le mois précédent"),cash(delta)+" de dépenses nettes en plus ou en moins. Comparaison brute, les périodes peuvent être incomplètes.");
   for(Row r:sorted)if(r.kind==7&&month.equals(YearMonth.from(r.date))){
    long spend=t.by.getOrDefault(r.cat,0L);
    if(spend*10>=r.amount*8)info(card(r.cat),spend>r.amount?"Dépassement de "+cash(spend-r.amount):"Au moins 80 % utilisés. Reste "+cash(r.amount-spend));
   }
   info(card("Simulation mensuelle"),"Marge avant dépenses variables   "+cash(salary-charges));
   long base=salary-charges;btn(body,"Tester une variation",()->simulate(base));
  }
  setContentView(root);
  if(ValueAnimatorCompat()) {body.setAlpha(0.35f);body.animate().alpha(1).setDuration(180);}
 }
 boolean ValueAnimatorCompat(){return android.animation.ValueAnimator.areAnimatorsEnabled();}
 LinearLayout item(Row r){
  LinearLayout l=card(r.date+"   •   "+types[r.kind]);info(l,r.name+"   "+cash(r.amount)+"\n"+r.cat);
  l.setOnClickListener(v->edit(r,r.kind));return l;
 }
 EditText field(LinearLayout l,String hint,String value){
  EditText e=new EditText(this);e.setHint(hint);e.setText(value);e.setSingleLine();e.setSaveEnabled(false);e.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
  l.addView(e);return e;
 }
 String val(EditText e){return e.getText().toString().trim();}
 AlertDialog dialog(String title,LinearLayout content,String yes,Runnable action){
  ScrollView s=new ScrollView(this);s.addView(content);content.setPadding(dp(15),0,dp(15),0);
  AlertDialog d=new AlertDialog.Builder(this).setTitle(title).setView(s).setNegativeButton("Annuler",null).setPositiveButton(yes,null).create();
  d.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);d.show();
  d.getButton(-1).setOnClickListener(v->{try{action.run();d.dismiss();}catch(Exception e){msg("Vérifiez les champs, la date et les montants.");}});return d;
 }
 void confirm(String s,Runnable action){new AlertDialog.Builder(this).setMessage(s).setNegativeButton("Annuler",null).setPositiveButton("Confirmer",(d,i)->action.run()).show();}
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
  Spinner sp=new Spinner(this);sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,k<5?Arrays.copyOf(types,5):types));sp.setSelection(k);l.addView(sp);
  sp.setEnabled(k<5);
  info(l,k<5?"Compte et carte • dépense négative, crédit positif. Pour un remboursement, catégorie « Remboursement Courses » par exemple.":k==8?"Nom unique, cible et échéance":k==9?"Motif du libellé et catégorie. La dernière règle ajoutée est prioritaire.":k==7?"Enveloppe valable pour le mois sélectionné. Catégorie exacte requise.":k==11?"Montant positif transféré vers le projet indiqué en catégorie.":k==10?"Solde signé et date du constat.":"Montant positif mensuel dès le mois indiqué.");
  EditText name=field(l,"Libellé",old!=null?old.name:k==8?"Polynésie 2027":k==10?"Compte courant":k==11?"Versement":"");
  EditText amount=field(l,"Montant en €",old==null?"":money(old.amount).replace(" €",""));
  if(k==9)amount.setVisibility(View.GONE);
  LocalDate def=k==8?LocalDate.of(2027,9,1):month.equals(YearMonth.now())?LocalDate.now():month.atDay(1);
  EditText date=field(l,"AAAA-MM-JJ",(old==null?def:old.date).toString());
  EditText cat=field(l,"Catégorie",old!=null?old.cat:preset.length>0?preset[0]:"");
  if(k==11)cat.setEnabled(false);
  CheckBox learn=new CheckBox(this);learn.setText("Mémoriser ce libellé pour les imports futurs");if(k<5)l.addView(learn);
  TextView del=old==null?null:btn(l,"Supprimer",()->{});
  TextView undo=old!=null&&!old.batch.isEmpty()?btn(l,"Annuler tout cet import",()->{}):null;
  AlertDialog d=dialog(types[k],l,"Enregistrer",()->{
   int type=sp.getSelectedItemPosition();
   if(k<5&&type>=5)throw new IllegalArgumentException();
   String label=val(name),category=val(cat);
   if((k==7||k==9)&&category.isEmpty()||k==9&&norm(label).isEmpty())throw new IllegalArgumentException();
   Row r=new Row(type,Statement.day(val(date)),label,k==9?0:cents(val(amount)),category.isEmpty()&&k<5?book.category(label):category);
   if(k==8)for(Row x:book.rows)if(x!=old&&x.kind==8&&norm(x.name).equals(norm(label)))throw new IllegalArgumentException();
   if(k==8&&old!=null&&!label.equals(old.name)&&linked(old))throw new IllegalArgumentException();
   if(k==11&&r.date.isAfter(LocalDate.now()))throw new IllegalArgumentException();
   Book b=copy();
   if(old!=null){r.batch=old.batch;r.key=old.key;b.rows.remove(old);}
   b.rows.add(r);
   if(learn.isChecked())b.rows.add(new Row(9,r.date,r.name,0,r.cat));
   if(k<5&&b.rows.stream().anyMatch(x->x!=r&&x.kind<5&&x.fingerprint().equals(r.fingerprint())))confirm("Opération semblable existante. Ajouter quand même ?",()->commit(b));else commit(b);
  });
  if(del!=null)del.setOnClickListener(v->{
   if(k==8&&linked(old)){msg("Retirez d’abord les versements associés.");return;}
   confirm("Supprimer cette ligne ?",()->{d.dismiss();Book b=copy();b.rows.remove(old);commit(b);});
  });
  if(undo!=null)undo.setOnClickListener(v->confirm("Supprimer les lignes de ce lot, corrections comprises ?",()->{d.dismiss();Book b=copy();b.rows.removeIf(x->x.batch.equals(old.batch));commit(b);}));
 }
 boolean linked(Row r){return book.rows.stream().anyMatch(x->x.kind==11&&x.cat.equals(r.name));}
 void chooseImport(){
  if(hidden){msg("Réaffichez les montants pour importer.");return;}
  new AlertDialog.Builder(this).setTitle("CSV, ODS ou XLSX • montants signés").setItems(new String[]{"Compte courant","Encours carte","Détail carte réglé"},(d,i)->{mode=i;pick(1);}).show();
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
   CheckBox check=new CheckBox(this);check.setChecked(!same);boxes.add(check);l.addView(check);
   Runnable update=()->check.setText((same?"Similaire • ":"")+r.date+"   "+money(r.amount)+"\n"+r.name+"\n"+types[r.kind]+" / "+r.cat);
   update.run();
   check.setOnLongClickListener(v->{new AlertDialog.Builder(this).setItems(Arrays.copyOf(types,5),(d,i)->{r.kind=i;update.run();}).show();return true;});
  }
  status.setText(rows.size()+" détectées • "+dup+" similaires • "+st.errors+" erreurs • "+st.skipped+" ignorées\nSélection initiale "+money(sum));
  dialog("Contrôle avant import",l,"Continuer",()->{
   Book b=copy();long total=0;int count=0;
   for(int i=0;i<rows.size();i++)if(boxes.get(i).isChecked()){Row r=rows.get(i);b.rows.add(r);total+=r.amount;count++;}
   if(count==0)throw new IllegalArgumentException();
   confirm("Importer "+count+" lignes pour "+money(total)+" (somme signée) ? "+st.errors+" erreur(s) exclue(s).",()->{month=YearMonth.from(b.rows.get(b.rows.size()-1).date);commit(b);});
  });
 }
 void settings(){
  new AlertDialog.Builder(this).setTitle("CAP  •  0.1.0").setItems(new String[]{"Sauvegarde chiffrée","Restaurer une sauvegarde","Effacer le carnet"},(d,i)->{
   if(i==0){if(book.rows.isEmpty())msg("Carnet vide");else pick(2);}
   if(i==1)pick(3);
   if(i==2)confirm("Effacer toutes les données locales ? Les fichiers sauvegardés resteront disponibles.",()->confirm("Effacement définitif ?",()->commit(new Book())));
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
