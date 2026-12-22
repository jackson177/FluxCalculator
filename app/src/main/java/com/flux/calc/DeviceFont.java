package com.flux.calc;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.util.TypedValue;
import android.widget.TextView;
import java.io.*;

/** All app-owned text uses the actual default Android family, without named family or weight lookup.
 * An optional local font file helps ROMs which do not propagate their system UI font to third-party apps. */
final class DeviceFont {
 static final int REQUEST=26;
 private static Typeface imported;
 private static boolean loaded;
 private static File file(Context c){return new File(c.getFilesDir(),"user-font.ttf");}
 static boolean custom(Context c){return file(c).isFile();}
 static synchronized Typeface face(Context c){
  if(!loaded){
   File f=file(c);if(f.isFile()){try{imported=Typeface.createFromFile(f);}catch(RuntimeException e){imported=null;}}
   loaded=true;
  }
  return imported==null?Typeface.DEFAULT:imported;
 }
 static void apply(TextView text,boolean emphasized){
  text.setTypeface(face(text.getContext()));
  // Keep the same glyph family even on a ROM with no custom bold font.
  text.getPaint().setFakeBoldText(emphasized);
 }
 static void paint(Context c,Paint p,boolean emphasized){p.setTypeface(face(c));p.setFakeBoldText(emphasized);}
 static float sp(Context c,float size){return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,size,c.getResources().getDisplayMetrics());}
 static synchronized void reset(Context c){file(c).delete();imported=null;loaded=false;}
 static synchronized void install(Context c,Uri uri)throws IOException{
  File staging=new File(c.getFilesDir(),"user-font.tmp");
  try{
   try(InputStream in=c.getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(staging)){
    if(in==null)throw new IOException("Unable to open font");
    byte[] buf=new byte[16384];int n,total=0;
    while((n=in.read(buf))!=-1){total+=n;if(total>24*1024*1024)throw new IOException("Font must be smaller than 24 MB");out.write(buf,0,n);}
   }
   try(DataInputStream in=new DataInputStream(new FileInputStream(staging))){
    int magic=in.readInt();if(magic!=0x00010000&&magic!=0x4f54544f&&magic!=0x74746366&&magic!=0x74727565)throw new IOException("Choose a TTF, OTF or TTC font.");
   }
   try{Typeface.createFromFile(staging);}catch(RuntimeException e){throw new IOException("Android could not load this font",e);}
   if(!staging.renameTo(file(c)))throw new IOException("Could not save font");
   imported=null;loaded=false;
  }finally{staging.delete();}
 }
}
