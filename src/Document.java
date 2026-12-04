package mx.salidas.carrusel.nueva;
import android.content.*;import android.database.*;import android.net.Uri;import android.os.*;import android.provider.OpenableColumns;import java.io.*;
public class Document extends ContentProvider {
 public boolean onCreate(){return true;}
 File file(Uri u)throws FileNotFoundException{String n=u.getLastPathSegment();if(n==null||n.contains("/")||n.contains("..")||!(n.endsWith(".html")||n.endsWith(".pdf")||n.endsWith(".jpg")||n.endsWith(".jpeg")||n.endsWith(".png")))throw new FileNotFoundException();File f=new File(new File(getContext().getCacheDir(),"cartas"),n);if(!f.isFile())throw new FileNotFoundException();return f;}
 public String getType(Uri u){String n=u.getLastPathSegment();if(n!=null&&(n.endsWith(".jpg")||n.endsWith(".jpeg")))return "image/jpeg";if(n!=null&&n.endsWith(".png"))return "image/png";return n!=null&&n.endsWith(".pdf")?"application/pdf":"text/html";}
 public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{if(!"r".equals(mode))throw new FileNotFoundException();return ParcelFileDescriptor.open(file(u),ParcelFileDescriptor.MODE_READ_ONLY);}
 public Cursor query(Uri u,String[] projection,String selection,String[] args,String order){try{File f=file(u);String[] cols=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;MatrixCursor c=new MatrixCursor(cols);Object[] row=new Object[cols.length];for(int i=0;i<cols.length;i++)row[i]=OpenableColumns.DISPLAY_NAME.equals(cols[i])?f.getName():OpenableColumns.SIZE.equals(cols[i])?f.length():null;c.addRow(row);return c;}catch(Exception e){return null;}}
 public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
}
