package pe.nexora.pdf;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.util.Base64;
import com.getcapacitor.*;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.*;
@CapacitorPlugin(name="PdfReceiver")
public class PdfReceiver extends Plugin {
 @PluginMethod public void take(PluginCall call){
   Uri uri=((MainActivity)getActivity()).takePdf();
   if(uri==null){call.resolve(new JSObject());return;}
   new Thread(()->{
    try{
     String name="documento.pdf";
     try(Cursor c=getContext().getContentResolver().query(uri,null,null,null,null)){
      if(c!=null&&c.moveToFirst()){int i=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(i>=0&&c.getString(i)!=null)name=c.getString(i);}
     }
     try(InputStream in=getContext().getContentResolver().openInputStream(uri);ByteArrayOutputStream out=new ByteArrayOutputStream()){
      if(in==null)throw new IOException("No se puede abrir el archivo");
      byte[] b=new byte[65536];int n;long total=0;
      while((n=in.read(b))!=-1){total+=n;if(total>25L*1024*1024)throw new IOException("Archivo superior a 25 MB. Ábrelo con el selector interno.");out.write(b,0,n);}
      byte[] data=out.toByteArray();boolean pdf=false;for(int i=0;i+4<data.length&&i<1024;i++)if(data[i]==37&&data[i+1]==80&&data[i+2]==68&&data[i+3]==70&&data[i+4]==45){pdf=true;break;}
      if(!pdf)throw new IOException("El archivo no parece ser un PDF");
      JSObject result=new JSObject();result.put("name",name);result.put("base64",Base64.encodeToString(data,Base64.NO_WRAP));call.resolve(result);
     }
    }catch(Exception e){call.reject(e.getMessage(),e);}
   }).start();
 }
}