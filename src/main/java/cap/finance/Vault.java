package cap.finance;

import android.security.keystore.*;
import android.util.AtomicFile;
import java.io.*;
import java.security.*;
import javax.crypto.*;
import java.util.*;

final class Vault {
 final AtomicFile file;
 final SecretKey key;
 Vault(File dir)throws Exception{
  file=new AtomicFile(new File(dir,"ledger"));
  KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
  if(!store.containsAlias("cap1")){
   KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");
   g.init(new KeyGenParameterSpec.Builder("cap1",KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
    .setKeySize(256).setBlockModes("GCM").setEncryptionPaddings("NoPadding").build());
   g.generateKey();
  }
  key=(SecretKey)store.getKey("cap1",null);
 }
 Book load()throws Exception{
  try{return Book.decode(Crypto.open(key,file.readFully()));}
  catch(FileNotFoundException e){if(file.getBaseFile().exists())throw e;return new Book();}
 }
 void save(Book book)throws Exception{
  byte[] data=Crypto.seal(key,book.encode());
  FileOutputStream out=file.startWrite();
  try{out.write(data);out.getFD().sync();file.finishWrite(out);}
  catch(Exception e){file.failWrite(out);throw e;}
  if(!Arrays.equals(data,file.readFully()))throw new IOException();
 }
}
