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
    private static final int TAKE_PHOTO=4;
    private File capture;
    private android.net.Uri output;

    private void finishPhoto(boolean success){
        if(output!=null) revokeUriPermission(output,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        if(picker!=null){
            picker.onReceiveValue(success && capture!=null && capture.length()>0
                ? new android.net.Uri[]{output} : null);
            picker=null;
        }
        output=null;
        if(!success && capture!=null) capture.delete();
    }

    private void takePhoto(){
        if(picker==null)return;
        try{
            File dir=new File(getCacheDir(),"capture");
            if(!dir.isDirectory() && !dir.mkdirs()) throw new IOException();
            capture=File.createTempFile("product-", ".jpg",dir);
            output=androidx.core.content.FileProvider.getUriForFile(this,getPackageName()+".photos",capture);
            Intent camera=new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
                .putExtra(android.provider.MediaStore.EXTRA_OUTPUT,output)
                .addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_READ_URI_PERMISSION);
            camera.setClipData(android.content.ClipData.newRawUri("Product photo",output));
            startActivityForResult(camera,TAKE_PHOTO);
        }catch(IOException | RuntimeException error){
            finishPhoto(false);
            Toast.makeText(this,"Camera unavailable. Choose a gallery picture instead.",Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){
        super.onRequestPermissionsResult(request,permissions,results);
        if(request==TAKE_PHOTO){
            if(results.length>0 && results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)takePhoto();
            else{
                finishPhoto(false);
                Toast.makeText(this,"Allow camera access or choose a gallery picture.",Toast.LENGTH_LONG).show();
            }
        }
    }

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
        settings.setUserAgentString(settings.getUserAgentString()+" SariSync/1.2.1 (github.com/nhickjonel-ctrl/SariSync)");
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){return true;}
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onShowFileChooser(WebView view,ValueCallback<android.net.Uri[]> cb,FileChooserParams params){
                if(picker!=null) picker.onReceiveValue(null);
                picker=cb;
                if(params.isCaptureEnabled()){
                    if(checkSelfPermission(android.Manifest.permission.CAMERA)==android.content.pm.PackageManager.PERMISSION_GRANTED)takePhoto();
                    else requestPermissions(new String[]{android.Manifest.permission.CAMERA},TAKE_PHOTO);
                    return true;
                }
                startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType(java.util.Arrays.asList(params.getAcceptTypes()).contains("image/*") ? "image/*" : "*/*").addCategory(Intent.CATEGORY_OPENABLE),2);
                return true;
            }
        });
        web.addJavascriptInterface(new Object(){
            @JavascriptInterface public void photoLoaded(){
                runOnUiThread(()->{
                    if(output==null && capture!=null){capture.delete();capture=null;}
                });
            }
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
        if(request==TAKE_PHOTO){
            finishPhoto(result==RESULT_OK);
            return;
        }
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
