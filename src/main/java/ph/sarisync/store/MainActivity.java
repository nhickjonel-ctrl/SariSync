package ph.sarisync.store;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView web;
    private String pending;
    private ValueCallback<android.net.Uri[]> picker;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        setContentView(web);
        web.setOnApplyWindowInsetsListener((v,insets)->{
            v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),
                         insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setUserAgentString(settings.getUserAgentString()+" SariSync/1.2.0 (github.com/nhickjonel-ctrl/SariSync)");
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){return true;}
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onShowFileChooser(WebView view,ValueCallback<android.net.Uri[]> cb,FileChooserParams params){
                if(picker!=null) picker.onReceiveValue(null);
                picker=cb;
                startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType(java.util.Arrays.asList(params.getAcceptTypes()).contains("image/*") ? "image/*" : "*/*").addCategory(Intent.CATEGORY_OPENABLE),2);
                return true;
            }
        });
        web.addJavascriptInterface(new Object(){
            @JavascriptInterface public void scan(){
                runOnUiThread(()->{
                    Intent intent=new Intent(MainActivity.this,com.journeyapps.barcodescanner.CaptureActivity.class)
                        .setAction("com.google.zxing.client.android.SCAN")
                        .putExtra("SCAN_FORMATS","EAN_13,EAN_8,UPC_A,UPC_E,CODE_128,CODE_39,ITF")
                        .putExtra("PROMPT_MESSAGE","Center the barcode inside the frame");
                    startActivityForResult(intent,3);
                });
            }
            @JavascriptInterface public void backup(String data){
                runOnUiThread(()->{
                    pending=data;
                    startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/json")
                        .putExtra(Intent.EXTRA_TITLE,"SariSync-"+System.currentTimeMillis()+".json"),1);
                });
            }
        },"StoreFiles");
        try(InputStream file=getAssets().open("index.html")){
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            byte[] bytes=new byte[8192];
            int count;
            while((count=file.read(bytes))!=-1) out.write(bytes,0,count);
            web.loadDataWithBaseURL("https://sarisync.invalid/",out.toString("UTF-8"),"text/html","UTF-8",null);
        }catch(IOException error){throw new IllegalStateException(error);}
    }

    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==3){
            String code=result==RESULT_OK && data!=null ? data.getStringExtra("SCAN_RESULT") : null;
            web.evaluateJavascript("scanned("+org.json.JSONObject.quote(code)+")",null);
            return;
        }
        if(request==2 && picker!=null){
            picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));
            picker=null;
        }
        if(request==1 && result==RESULT_OK && data!=null){
            try {
                if(pending==null) throw new IOException();
                try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
                    out.write(pending.getBytes(StandardCharsets.UTF_8));
                }
                Toast.makeText(this,"Backup saved",Toast.LENGTH_SHORT).show();
            }catch(Exception error){Toast.makeText(this,"Backup failed",Toast.LENGTH_LONG).show();}
        }
        pending=null;
    }
}
