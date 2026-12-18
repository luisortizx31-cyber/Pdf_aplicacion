package pe.nexora.pdf;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import com.getcapacitor.BridgeActivity;
public class MainActivity extends BridgeActivity {
  private Uri pending;
  @Override public void onCreate(Bundle state) {
    registerPlugin(PdfReceiver.class);
    capture(getIntent());
    super.onCreate(state);
  }
  @Override protected void onNewIntent(Intent intent) {
    super.onNewIntent(intent); setIntent(intent); capture(intent);
    if(getBridge()!=null && getBridge().getWebView()!=null)
      getBridge().getWebView().post(()->getBridge().getWebView().evaluateJavascript("window.dispatchEvent(new Event('nexora-native-pdf'))",null));
  }
  private synchronized void capture(Intent intent) {
    if(intent==null)return;
    Uri uri=null;
    if(Intent.ACTION_VIEW.equals(intent.getAction())) uri=intent.getData();
    else if(Intent.ACTION_SEND.equals(intent.getAction())) uri=intent.getParcelableExtra(Intent.EXTRA_STREAM);
    if(uri!=null && "content".equals(uri.getScheme())) pending=uri;
  }
  public synchronized Uri takePdf(){Uri uri=pending;pending=null;return uri;}
}