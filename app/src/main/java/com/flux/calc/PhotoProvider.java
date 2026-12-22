package com.flux.calc;
import android.content.*;import android.database.*;import android.net.Uri;import android.os.*;import android.provider.OpenableColumns;import java.io.*;
public class PhotoProvider extends ContentProvider{
 public boolean onCreate(){return true;}
 File file(Uri u)throws FileNotFoundException{if(!"/capture.jpg".equals(u.getPath()))throw new FileNotFoundException();return new File(getContext().getCacheDir(),"capture.jpg");}
 public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{return ParcelFileDescriptor.open(file(u),ParcelFileDescriptor.parseMode(mode));}
 public String getType(Uri u){return "image/jpeg";}
 public Cursor query(Uri u,String[] projection,String selection,String[] args,String sort){String[] cols=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;MatrixCursor c=new MatrixCursor(cols);Object[] vals=new Object[cols.length];try{for(int i=0;i<cols.length;i++)vals[i]=cols[i].equals(OpenableColumns.DISPLAY_NAME)?"capture.jpg":cols[i].equals(OpenableColumns.SIZE)?file(u).length():null;c.addRow(vals);}catch(Exception ignored){}return c;}
 public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}public int update(Uri u,ContentValues v,String s,String[] a){return 0;}public int delete(Uri u,String s,String[] a){return 0;}
}
