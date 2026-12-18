package pe.nexora.pdf;
import android.net.Uri;
import android.content.Intent;
import android.app.Activity;
import androidx.activity.result.ActivityResult;
import com.getcapacitor.annotation.ActivityCallback;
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

 @PluginMethod public void openUpdate(PluginCall call){
  try{
   Uri u=Uri.parse(call.getString("url",""));
   if(!"https".equals(u.getScheme())||!"github.com".equals(u.getHost())||u.getPath()==null||!u.getPath().startsWith("/luisortizx31-cyber/Pdf_aplicacion/releases/download/"))throw new IOException("Enlace inválido");
   getActivity().startActivity(new Intent(Intent.ACTION_VIEW,u));call.resolve();
  }catch(Exception e){call.reject(e.getMessage(),e);}
 }
 @PluginMethod public void saveFile(PluginCall call){
  String mime=call.getString("mime","application/pdf");
  if(!mime.equals("application/pdf")&&!mime.equals("application/json")&&!mime.equals("text/plain")){call.reject("Tipo no permitido");return;}
  Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType(mime);intent.putExtra(Intent.EXTRA_TITLE,call.getString("name","documento.pdf"));
  startActivityForResult(call,intent,"savedFile");
 }
 @ActivityCallback private void savedFile(PluginCall call,ActivityResult result){
  if(call==null)return;
  if(result.getResultCode()!=Activity.RESULT_OK||result.getData()==null){call.resolve();return;}
  try(OutputStream out=getContext().getContentResolver().openOutputStream(result.getData().getData())){
   if(out==null)throw new IOException("No se pudo guardar");
   out.write(Base64.decode(call.getString("base64",""),Base64.DEFAULT));call.resolve();
  }catch(Exception e){call.reject(e.getMessage(),e);}
 }
}