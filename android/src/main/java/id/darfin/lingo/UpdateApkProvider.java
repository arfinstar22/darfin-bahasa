package id.darfin.lingo;

import android.content.*;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

/** Exposes only the verified APK to the system installer through a temporary URI grant. */
public final class UpdateApkProvider extends ContentProvider {
    static final String NAME="verified-update.apk";
    static File file(Context context){return new File(new File(context.getFilesDir(),"updates"),NAME);}
    static Uri uri(Context context){return Uri.parse("content://"+context.getPackageName()+".update/"+NAME);}
    private void validate(Uri uri){if(!uri.equals(uri(getContext())))throw new IllegalArgumentException("Unknown APK URI");}
    @Override public boolean onCreate(){return true;}
    @Override public String getType(Uri uri){validate(uri);return "application/vnd.android.package-archive";}
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
        validate(uri);if(!"r".equals(mode))throw new FileNotFoundException("Read only");
        return ParcelFileDescriptor.open(file(getContext()),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    @Override public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort){
        validate(uri);String[] cols=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;
        MatrixCursor rows=new MatrixCursor(cols);Object[] row=new Object[cols.length];
        for(int i=0;i<cols.length;i++){if(OpenableColumns.DISPLAY_NAME.equals(cols[i]))row[i]="DarfinLingo.apk";else if(OpenableColumns.SIZE.equals(cols[i]))row[i]=file(getContext()).length();}
        rows.addRow(row);return rows;
    }
    @Override public Uri insert(Uri uri,ContentValues values){throw new UnsupportedOperationException();}
    @Override public int update(Uri uri,ContentValues values,String selection,String[] args){throw new UnsupportedOperationException();}
    @Override public int delete(Uri uri,String selection,String[] args){throw new UnsupportedOperationException();}
}
