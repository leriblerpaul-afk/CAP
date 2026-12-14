package cap.finance;

import android.security.keystore.*;
import android.util.AtomicFile;
import java.io.*;
import java.security.*;
import javax.crypto.*;
import java.util.*;

public final class Vault {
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
 byte[] prior;
 Book load()throws Exception{synchronized(Vault.class){return read();}}
 Book read()throws Exception{
  try{prior=file.readFully();return Book.decode(Crypto.open(key,prior));}
  catch(FileNotFoundException e){if(file.getBaseFile().exists())throw e;return new Book();}
 }
 void save(Book book)throws Exception{synchronized(Vault.class){
  if(!Arrays.equals(prior,file.getBaseFile().exists()?file.readFully():null))throw new IOException();
  byte[] data=Crypto.seal(key,book.encode());
  FileOutputStream out=file.startWrite();
  try{out.write(data);out.getFD().sync();file.finishWrite(out);}
  catch(Exception e){file.failWrite(out);throw e;}
  if(!Arrays.equals(data,file.readFully()))throw new IOException();prior=data;}
 }
}
