package cap.finance;

import java.util.*;
import java.util.regex.*;
import static cap.finance.Book.*;

/** Local merchant aliases. The bank's original text and reference are never rewritten. */
final class Classifier {
 static final String UNKNOWN="À vérifier";
 static final String[] INCOMES={"Salaire","Prime","Aides","Vente","Intérêts","Cadeau reçu","Loyers reçus","Autres revenus"};
 static final String[] CHOICES={"Courses","Restaurants","Loyer","Logement","Transport","Carburant","Train","Abonnements","Santé","Sport","Loisirs","Shopping","Cadeaux","Vacances","Compléments","Assurances","Impôts","Frais bancaires","Énergie","Eau","Téléphone","Internet","Entretien auto","Recharge électrique","Péages","Stationnement","Animaux","Enfants","Beauté","Vêtements","Maison","Travaux","Formation","Culture","Jeux vidéo","Sorties","Dons","Espèces","Crédit","Autres"};
 static String custom(String value){
  String n=value.trim();
  if(n.length()>100||norm(n).isEmpty()||n.contains("|")||n.startsWith("#")||n.startsWith("@")||norm(n).startsWith("remboursement"))throw new IllegalArgumentException();
  return n;
 }
 static List<String> options(Book b,boolean positive){
  LinkedHashSet<String> options=new LinkedHashSet<>();
  if(positive)Collections.addAll(options,INCOMES);
  else for(Row r:b.rows)if(r.kind==7)options.add(r.cat);
  for(int i=b.rows.size()-1;i>=0;i--){
   Row r=b.rows.get(i);
   if(positive&&income(r)&&!r.cat.equals("Revenus"))options.add(r.cat);
   if(!positive&&expense(r))options.addAll(allocation(r).keySet());
  }
  if(!positive)Collections.addAll(options,CHOICES);
  options.remove(UNKNOWN);options.remove("");options.remove("Revenus");
  return new ArrayList<>(options);
 }
 static final class Alias {
  final Pattern p;final String category;
  Alias(String c,String re){category=c;p=Pattern.compile("(?:^| )(?:"+re+")(?= |$)");}
 }
 static final Alias[] aliases={
  new Alias("Recharge électrique","ionity|chargemap|fastned|tesla supercharger|electra recharge"),
  new Alias("Stationnement","parking|stationnement|indigo park|easypark"),
  new Alias("Péages","autoroutes?|peage|aprr|vinci autoroutes"),
  new Alias("Entretien auto","norauto|feu vert|speedy|controle technique"),
  new Alias("Énergie","edf|enedis|electricite|engie|gaz de france"),
  new Alias("Eau","veolia eau|suez eau|saur"),
  new Alias("Animaux","veterinaire|zooplus|maxi zoo"),
  new Alias("Beauté","sephora|nocibe|coiffure"),
  new Alias("Téléphone","free mobile|orange mobile"),
  new Alias("Internet","free haut debit|fibre internet"),
  new Alias("Espèces","retrait dab|retrait distributeur"),
  new Alias("Carburant","dac|automate carburant|station service|carburants?|essence|total ?energies|total access|esso|avia|shell|bp express|(?:super u|leclerc|intermarche|carrefour) station|station (?:u|intermarche|leclerc|carrefour)"),
  new Alias("Compléments","my ?protein|nutri ?muscle|nutri ?pure|bulk powders|proz[iy]s|whey isolate"),
  new Alias("Restaurants","mc ?donald ?s?|mcdo|mcdonalds|mcdonald|quick burger|burger ?king|kfc|subway|o tacos|otacos|pizza[a-z]*|domino s|sushi|restau[a-z]*|resto|brasserie|bistrot?|kebab|deliveroo|uber ?eats|just eat|au bureau|flunch|buffalo grill|tacos"),
  new Alias("Courses","(?:e )?leclerc|eleclerc|leclercdrive|scapest|grand ?frais|grandfrai|(?:super|hyper) ?u|u express|u drive|courses u|inter ?march[a-z]*|intermar|itm alim[a-z]*|carre ?four[a-z]*|carref|market carref|lidl|aldi|auchan|monoprix|franprix|biocoop|colruyt|netto|picard surgeles|prosol|boulangerie|boulangeri|boucherie|primeur|epicerie|casino supermarche|spar|naturalia|marche frais"),
  new Alias("Loyer","loyer|quittance"),
  new Alias("Logement","edf|electricite|enedis|engie|gaz de france|veolia eau|suez eau|eau du|saur|syndic|charges locatives|ikea|leroy merlin|castorama|brico depot"),
  new Alias("Assurances","assurances?|pacifica|macif|maif|matmut|groupama|axa france|allianz|mma iard|direct assurance"),
  new Alias("Train","sncf[a-z]*|ter|oui ?go|trainline|tgv inoui"),
  new Alias("Transport","autoroute[a-z]*|peage|aprr|area peage|vinci autoroutes|asf|parking|stationnement|indigo park|easypark|blablacar|uber|bolt|ionity|chargemap|fastned|electra|tesla supercharger|norauto|feu vert|speedy"),
  new Alias("Abonnements","netflix[a-z]*|spotify[a-z]*|prime video|amazon prime|disney plus|disneyplus|deezer|canal plus|canalplus|youtube premium|openai|chatgpt|icloud|google one|free mobile|free telecom|free haut debit|orange france|orange mobile|sosh|sfr|bouygues telecom|bouygues tel|b and you|basic mobile"),
  new Alias("Santé","pharmacie|pharmaci|pharma|parapharmacie|laboratoire|biogroup|hopital|clinique|medecin|dentiste|kine|doctolib|opticien|mutuelle|harmonie mutuelle"),
  new Alias("Sport","basic ?fit|fitness park|keep cool|l orange bleue|salle de sport|decathlon|intersport|sport 2000|strava|gym club"),
  new Alias("Loisirs","cinema[a-z]*|concert|ticketmaster|france billet|billetterie|fnac spectacles|pathe|ugc|steam games|steam purchase|playstation|nintendo|bowling|escalade|escape game"),
  new Alias("Vacances","airbnb|booking com|booking bv|hotel|easyjet|transavia|air france|french bee|air tahiti|ryanair|expedia|accor hotels"),
  new Alias("Shopping","amazon|amzn mktp|amzn marketplace|cdiscount|zalando|vinted|zara|kiabi|uniqlo|h m|celio|shein|la redoute|fnac|darty|boulanger|action france|gifi|ikea france"),
  new Alias("Impôts","impot[a-z]*|dgfip|finances publiques|tresor public|taxe fonciere"),
  new Alias("Frais bancaires","frais bancaires|frais de tenue|cotisation carte|cotis carte|cotisation compte|commission intervention|agios|cotisation offre"),
  new Alias("Revenus","salaire|salaires|paie|paye|traitement salaire|remuneration|bulletin de paie")
 };
 static final Pattern prefix=Pattern.compile("^(?:(?:achat|paiement|carte|cb|c b|sans contact|facture|du|prlv|prelevement|sepa|par|virement|vir|instantane|inst|emis|en faveur de|internet|fr|[0-9]+|x+[0-9]+) )+");
 static String merchant(String name){
  String key=prefix.matcher(norm(name)).replaceFirst("").replaceAll(" (?:ref|reference|mandat|carte|cb|facture|echeance) .*$","").replaceAll("(?: (?:[0-9]+|x+[0-9]+|fr|france))+$","").trim();
  return key;
 }
 static String classify(Book b,String name,long amount){
  String n=norm(name),padded=" "+n+" ";
  boolean wero=padded.contains(" wero ");
  if(wero&&padded.contains(" loyer "))return "Loyer";
  if(wero&&padded.contains(" concert "))return "Loisirs";
  String key=merchant(name);
  for(int i=b.rows.size()-1;i>=0;i--){
   Row r=b.rows.get(i);
   if(r.kind!=9)continue;
   if(r.key.startsWith("learn:")){
    if(r.key.equals("learn:"+Long.signum(amount))&&r.name.equals(key))return r.cat;
   }else if(!norm(r.name).isEmpty()&&padded.contains(" "+norm(r.name)+" "))return r.cat;
  }
  if(wero)return UNKNOWN;
  for(Alias rule:aliases)if(rule.p.matcher(n).find()){
   if(amount<0&&rule.category.equals("Revenus"))return UNKNOWN;
   if(amount>0&&!rule.category.equals("Revenus")){
    if(padded.matches(".* (?:remboursement|rembt|avoir|refund|annulation) .*"))return "Remboursement "+rule.category;
    return UNKNOWN;
   }
   return rule.category;
  }
  return UNKNOWN;
 }
 static int fill(Book b){
  int count=0;
  for(Row r:b.rows)if((r.budget()||r.kind==13)&&(UNKNOWN.equals(r.cat)||r.cat.isEmpty())){
   String guess=classify(b,r.name,r.amount);
   if(!UNKNOWN.equals(guess)){r.cat=guess;count++;}
  }
  return count;
 }
 static boolean learnable(String k){
  return k.length()>=4&&k.matches(".*[a-z].*")&&!k.matches("wero|paypal|paiement|carte|operation sans libelle|virement|prelevement|inconnu");
 }
 static void learn(Book b,Row r){
  String k=merchant(r.name);
  if(!learnable(k)||UNKNOWN.equals(r.cat)||r.cat.contains("|"))return;
  String id="learn:"+Long.signum(r.amount);
  b.rows.removeIf(x->x.kind==9&&x.key.equals(id)&&x.name.equals(k));
  Row rule=new Row(9,r.date,k,0,r.cat);rule.key=id;b.rows.add(rule);
 }
}
