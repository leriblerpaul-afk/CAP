package cap.finance;

import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.time.*;
import java.time.format.*;
import java.nio.*;
import java.nio.charset.*;
import javax.xml.parsers.*;
import org.xml.sax.*;
import org.xml.sax.helpers.DefaultHandler;
import static cap.finance.Book.*;

interface BankProvider {
 List<Row> read(byte[] file, Book book,int mode)throws Exception;
}
final class Statement implements BankProvider {
 int errors,skipped,headers;
 String batch=UUID.randomUUID().toString();
 List<Row> result=new ArrayList<>();
 static byte[] limit(InputStream in,int max)throws IOException{
  ByteArrayOutputStream buf=new ByteArrayOutputStream();
  byte[] block=new byte[8192];
  for(int n;(n=in.read(block))!=-1;){
   if(buf.size()+n>max)throw new IOException();
   buf.write(block,0,n);
  }
  return buf.toByteArray();
 }
 static LocalDate day(String s){
  if(s.matches("[0-9]{5}(\\.0+)?"))return LocalDate.of(1899,12,30).plusDays(Integer.parseInt(s.substring(0,5)));
  if(s.matches("\\d{2}/\\d{2}/\\d{4}"))return LocalDate.parse(s,DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT));
  return LocalDate.parse(s);
 }
 static String cell(List<String> l,int i){return i<0||i>=l.size()?"":l.get(i).trim();}
 static int col(List<String> l,String regex){
  for(int i=0;i<l.size();i++)if(norm(l.get(i)).matches(regex))return i;
  return -1;
 }
 void parse(List<List<String>> table,Book book,int mode){
  int d=-1,n=-1,a=-1,b=-1,c=-1;
  for(List<String> line:table){
   if(line.isEmpty())continue;
   int date=col(line,"date( d| de)?( operation| achat| paiement| comptable)?|jour");
   if(date>=0){
    d=date;n=col(line,"libelle.*|description|operation|commercant.*|detail.*");
    a=col(line,"montant( en)?( eur| euros)?|solde operation");
    b=col(line,"debit.*");c=col(line,"credit.*");
    if(n<0||a<0&&b<0&&c<0){d=-1;errors++;}else headers++;
    continue;
   }
   if(d<0||String.join("",line).trim().isEmpty())continue;
   try{
    String label=cell(line,n), debit=cell(line,b),credit=cell(line,c);
    if(norm(label).matches("(solde|sous total|total)( .*)?")){skipped++;continue;}
    long value;
    if(a>=0)value=cents(cell(line,a));
    else{
     if(debit.isEmpty()==credit.isEmpty())throw new IllegalArgumentException();
     value=credit.isEmpty()?-Math.abs(cents(debit)):cents(credit);
     if(!credit.isEmpty()&&value<0)throw new IllegalArgumentException();
    }
    int k=mode;
    if(mode==0&&norm(label).matches(".*(debit differe|releve carte|total carte|debit carte|facture carte|debit mensuel cb).*"))k=3;
    Row r=new Row(k,day(cell(line,d)),label,value,book.category(label,value));
    r.batch=batch;result.add(r);
   }catch(RuntimeException e){errors++;}
  }
 }
 public List<Row> read(byte[] file,Book book,int mode)throws Exception{
  if(file.length>6000000)throw new IOException();
  if(file.length>2&&file[0]=='P'&&file[1]=='K'){
   Map<String,byte[]> sheets=new TreeMap<>();
   int left=12000000,count=0;
   try(ZipInputStream zip=new ZipInputStream(new ByteArrayInputStream(file))){
    for(ZipEntry e;(e=zip.getNextEntry())!=null;){
     if(++count>256)throw new IOException();
     byte[] bytes=limit(zip,left);left-=bytes.length;
     if(e.getName().matches("content.xml|xl/sharedStrings.xml|xl/worksheets/sheet[0-9]+.xml"))sheets.put(e.getName(),bytes);
    }
   }
   Xml xml=new Xml();
   for(String path:sheets.keySet()){
    xml.load(sheets.get(path));
    if(!path.contains("sharedStrings"))parse(xml.table,book,mode);
   }
  }else{
   String s;
   try{s=StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(file)).toString();}
   catch(CharacterCodingException ex){s=new String(file,Charset.forName("windows-1252"));}
   char sep=s.contains(";")?';':s.contains("\t")?'\t':',';
   List<List<String>> table=new ArrayList<>();
   List<String> line=new ArrayList<>();StringBuilder v=new StringBuilder();boolean quoted=false;
   s+="\n";int cells=0;
   for(int i=0;i<s.length();i++){
    char ch=s.charAt(i);
    if(ch=='"'){
     if(quoted&&s.charAt(i+1)=='"'){v.append(ch);i++;}else quoted=!quoted;
    }else if(!quoted&&(ch==sep||ch=='\n')){
     if(++cells>120000||line.size()>256)throw new IOException();
     line.add(v.toString());v.setLength(0);
     if(ch=='\n'){table.add(line);line=new ArrayList<>();}
    }else v.append(ch);
   }
   if(quoted)throw new IOException();
   parse(table,book,mode);
  }
  if(headers==0||result.size()>5000)throw new IOException();
  return result;
 }
 static class Xml extends DefaultHandler{
  List<List<String>> table=new ArrayList<>();
  List<String> strings=new ArrayList<>(),line;
  StringBuilder val=new StringBuilder();
  String type,raw;
  int repeat=1,cells,depth;
  boolean capture;
  void load(byte[] data)throws Exception{
   table.clear();
   String xml=StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(data)).toString();
   if(xml.contains("<!DOCTYPE")||xml.contains("<!ENTITY")||xml.indexOf(0)>=0)throw new IOException();
   SAXParserFactory f=SAXParserFactory.newInstance();f.setNamespaceAware(true);
   f.newSAXParser().parse(new InputSource(new StringReader(xml)),this);
  }
  String attr(Attributes at,String name){
   for(int i=0;i<at.getLength();i++)if(at.getLocalName(i).equals(name))return at.getValue(i);
   return null;
  }
  public void startElement(String u,String e,String q,Attributes at)throws SAXException{
   if(++depth>80)throw new SAXException();
   switch(e){
    case "row":case "table-row":line=new ArrayList<>();break;
    case "si":val.setLength(0);break;
    case "c":case "table-cell":case "covered-table-cell":
     if(line==null)throw new SAXException();
     type=attr(at,"t");raw=attr(at,"date-value");if(raw==null)raw=attr(at,"value");
     String rep=attr(at,"number-columns-repeated");repeat=rep==null?1:Math.min(256,Integer.parseInt(rep));
     String ref=attr(at,"r");
     if(ref!=null){
      int pos=0;
      for(char ch:ref.toCharArray()){if(ch<'A'||ch>'Z')break;pos=pos*26+ch-64;if(pos>256)throw new SAXException();}
      while(line.size()<pos-1)line.add("");
     }
     val.setLength(0);break;
    case "t":case "v":case "p":capture=true;
   }
  }
  public void characters(char[] ch,int start,int len){if(capture)val.append(ch,start,len);}
  public void endElement(String u,String e,String q)throws SAXException{
   depth--;
   switch(e){
    case "t":case "v":case "p":capture=false;break;
    case "si":if(strings.size()>60000)throw new SAXException();strings.add(val.toString());break;
    case "c":case "table-cell":case "covered-table-cell":
     String s=raw==null?val.toString():raw;
     if("s".equals(type))s=strings.get(Integer.parseInt(s));
     if(s.length()>4096||repeat<1)throw new SAXException();
     for(int i=0;i<repeat&&line.size()<256;i++){
      if(++cells>180000)throw new SAXException();line.add(s);
     }
     break;
    case "row":case "table-row":if(table.size()>20000)throw new SAXException();table.add(line);line=null;
   }
  }
 }
}
