package cap.finance;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.util.*;
import java.security.*;
import java.nio.*;

final class Crypto {
 static byte[] seal(SecretKey key,byte[] plain)throws Exception{
  Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
  c.init(Cipher.ENCRYPT_MODE,key);
  if(c.getIV().length!=12)throw new GeneralSecurityException();
  return ByteBuffer.allocate(plain.length+28).put(c.getIV()).put(c.doFinal(plain)).array();
 }
 static byte[] open(SecretKey key,byte[] data)throws Exception{
  Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
  c.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(128,Arrays.copyOf(data,12)));
  return c.doFinal(data,12,data.length-12);
 }
 static SecretKey derive(String pwd,byte[] salt)throws Exception{
  if(pwd.length()<12)throw new GeneralSecurityException();
  PBEKeySpec spec=new PBEKeySpec(pwd.toCharArray(),salt,600000,256);
  try{return new SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(),"AES");}
  finally{spec.clearPassword();}
 }
 static byte[] backup(Book b,String pwd)throws Exception{
  if(b.rows.isEmpty())throw new GeneralSecurityException();
  byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);
  byte[] encrypted=seal(derive(pwd,salt),b.encode());
  return ByteBuffer.allocate(16+encrypted.length).put(salt).put(encrypted).array();
 }
 static Book restore(byte[] file,String pwd)throws Exception{
  if(file.length<54)throw new GeneralSecurityException();
  return Book.decode(open(derive(pwd,Arrays.copyOf(file,16)),Arrays.copyOfRange(file,16,file.length)));
 }
}
