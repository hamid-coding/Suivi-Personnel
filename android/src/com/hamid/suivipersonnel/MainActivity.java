package com.hamid.suivipersonnel;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebResourceRequest;
import android.webkit.JavascriptInterface;
import android.widget.Toast;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

public final class MainActivity extends Activity {
 private static final int EXPORT=101, IMPORT=102;
 private WebView web;
 private SharedPreferences storage;
 private String pendingExport="";
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  storage=getSharedPreferences("suivi_personnel",MODE_PRIVATE);
  web=new WebView(this);
  web.setBackgroundColor(0xfff1f5f3);
  WebSettings ws=web.getSettings();
  ws.setJavaScriptEnabled(true);
  ws.setDomStorageEnabled(true);
  ws.setAllowFileAccess(false);
  ws.setAllowContentAccess(false);
  ws.setAllowFileAccessFromFileURLs(false);
  ws.setAllowUniversalAccessFromFileURLs(false);
  ws.setSupportZoom(false);
  ws.setBlockNetworkLoads(true);
  web.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r){return !r.getUrl().toString().startsWith("file:///android_asset/");}
   @Override public boolean shouldOverrideUrlLoading(WebView v,String url){return !url.startsWith("file:///android_asset/");}
  });
  web.setWebChromeClient(new WebChromeClient());
  web.addJavascriptInterface(new Bridge(),"SuiviAndroid");
  setContentView(web);
  web.loadUrl("file:///android_asset/index.html");
 }
 public final class Bridge {
  @JavascriptInterface public String loadRecords(){return storage.getString("records","");}
  @JavascriptInterface public boolean storeRecords(String json){try{new JSONObject(json);boolean saved=storage.edit().putString("records",json).commit();return saved;}catch(Exception e){return false;}}
  @JavascriptInterface public void exportFile(String name,String data,String mime){
   if(!name.equals("Suivi_personnel_sauvegarde.json") && !name.equals("Suivi_personnel.csv")) return;
   runOnUiThread(new Runnable(){@Override public void run(){pendingExport=data; Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType(mime.startsWith("text/csv")?"text/csv":"application/json");intent.putExtra(Intent.EXTRA_TITLE,name);try{startActivityForResult(intent,EXPORT);}catch(Exception e){toast("Impossible d’ouvrir le sélecteur de documents.");}}});
  }
  @JavascriptInterface public void selectBackup(){
   runOnUiThread(new Runnable(){@Override public void run(){Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType("*/*");try{startActivityForResult(intent,IMPORT);}catch(Exception e){toast("Impossible de choisir le fichier.");}}});
  }
 }
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 @Override protected void onActivityResult(int req,int res,Intent data){
  super.onActivityResult(req,res,data);
  if(res!=RESULT_OK||data==null||data.getData()==null){pendingExport="";return;}
  Uri uri=data.getData();
  if(req==EXPORT){
   try(OutputStream out=getContentResolver().openOutputStream(uri)){ if(out==null)throw new IOException();out.write(pendingExport.getBytes(StandardCharsets.UTF_8));toast("Sauvegarde enregistrée."); }
   catch(Exception e){toast("Échec de la sauvegarde.");}finally{pendingExport="";}
  } else if(req==IMPORT){
   try(InputStream in=getContentResolver().openInputStream(uri);ByteArrayOutputStream buf=new ByteArrayOutputStream()){
    if(in==null)throw new IOException(); byte[] chunk=new byte[8192];int n;while((n=in.read(chunk))!=-1){buf.write(chunk,0,n);if(buf.size()>4*1024*1024)throw new IOException();}
    String json=new String(buf.toByteArray(),StandardCharsets.UTF_8);web.evaluateJavascript("restoreNative("+JSONObject.quote(json)+")",null);
   }catch(Exception e){toast("Fichier illisible ou trop volumineux.");}
  }
 }
 @Override public void onBackPressed(){web.evaluateJavascript("document.getElementById('daily').classList.contains('hide')",new android.webkit.ValueCallback<String>(){@Override public void onReceiveValue(String value){if("true".equals(value))web.evaluateJavascript("tab('daily')",null);else finish();}});}
 @Override protected void onDestroy(){if(web!=null){web.removeJavascriptInterface("SuiviAndroid");web.destroy();}super.onDestroy();}
}
