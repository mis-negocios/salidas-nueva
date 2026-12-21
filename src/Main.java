package mx.salidas.carrusel.nueva;
import android.app.*;import android.os.*;import android.webkit.*;import android.content.*;import android.net.Uri;import android.util.Base64;import java.io.*;import org.json.JSONObject;import org.json.JSONArray;import android.graphics.*;import android.graphics.pdf.PdfDocument;
public class Main extends Activity {
 WebView web; long lastFetch=0; boolean firstResume=true; final String authority="mx.salidas.carrusel.nueva.cartas";
 static final String SHEET_XLSX_URL="https://docs.google.com/spreadsheets/d/1rYumKTNbaT8q_dDhic1TQdA6dvfpkzPeWWe8vVvY9hY/export?format=xlsx";
 static final String BOSQUEJOS_XLSX_URL="https://docs.google.com/spreadsheets/d/1sf-QvVLlYwC2Fk7QMmIlLuFN-f2sSVnZyGmnfQ2c1AM/export?format=xlsx";
 static final String CEREBRO_URL="https://script.google.com/macros/s/AKfycbwdhRKZtcQePzd3_4ONzhNjHFF7Wq_MpmN4AH95ux3ke3V3H-al_vCA66dxZo4EUU__1A/exec";
 void status(String s){runOnUiThread(()->web.evaluateJavascript("notice.textContent="+JSONObject.quote(s),null));}
 public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff080e19);getWindow().setNavigationBarColor(0xff080e19);
 web=new WebView(this);web.setBackgroundColor(0xff080e19);setContentView(web);
 if(Build.VERSION.SDK_INT>=35)web.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets i=insets.getInsets(android.view.WindowInsets.Type.systemBars());v.setPadding(i.left,i.top,i.right,i.bottom);return insets;});
 WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setUseWideViewPort(false);s.setLoadWithOverviewMode(false);s.setTextZoom(100);s.setAllowFileAccess(true);s.setAllowContentAccess(false);
 web.addJavascriptInterface(new Bridge(),"Android");web.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if("https".equals(u.getScheme())){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){status("No se pudo abrir el enlace.");}}return true;}});
 web.loadUrl("file:///android_asset/index.html");}
 void choose(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet","application/octet-stream"});i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,21);}
 protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==21&&result==RESULT_OK&&data!=null&&data.getData()!=null){Uri u=data.getData();try{getContentResolver().takePersistableUriPermission(u,data.getFlags()&Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception e){} getPreferences(0).edit().putString("book",u.toString()).apply();read(u.toString());}}
 void read(String uri){new Thread(()->{try(InputStream in=getContentResolver().openInputStream(Uri.parse(uri));ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>20*1024*1024)throw new IOException("large");}String b64=Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP);runOnUiThread(()->web.evaluateJavascript("fromAndroid("+JSONObject.quote(b64)+")",null));}catch(Exception e){status("No se pudo leer el Excel. Toque Elegir Excel y selecciónelo de nuevo desde Drive.");}}).start();}
 String downloadXlsx(String url){try{
  java.net.URL u=new java.net.URL(url);
  java.net.HttpURLConnection c=(java.net.HttpURLConnection)u.openConnection();
  c.setConnectTimeout(10000);c.setReadTimeout(20000);c.setInstanceFollowRedirects(true);
  c.setUseCaches(false);c.setRequestProperty("Cache-Control","no-cache");c.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 13; TECNO LJ8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");
  int code=c.getResponseCode();
  if(code>=200&&code<300){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;
   try(InputStream in=c.getInputStream()){while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>20*1024*1024)throw new IOException("large");}}
   c.disconnect();return Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP);}
  c.disconnect();
 }catch(Exception e){}
  return null;}
 String fetchUrl(String url){try{
  java.net.URL u=new java.net.URL(url);
  java.net.HttpURLConnection c=(java.net.HttpURLConnection)u.openConnection();
  c.setConnectTimeout(10000);c.setReadTimeout(20000);c.setInstanceFollowRedirects(true);
  c.setUseCaches(false);c.setRequestProperty("Cache-Control","no-cache");c.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 13; TECNO LJ8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");
  int code=c.getResponseCode();
  if(code>=200&&code<300){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;
   try(InputStream in=c.getInputStream()){while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>1024*1024)throw new IOException("large");}}
   c.disconnect();return new String(out.toByteArray(),"UTF-8");}
  c.disconnect();
 }catch(Exception e){}
  return null;}
 void fetchSheetOrBook(){lastFetch=System.currentTimeMillis();new Thread(()->{
  String b64=downloadXlsx(SHEET_XLSX_URL+"&t="+System.currentTimeMillis());
  if(b64!=null){runOnUiThread(()->web.evaluateJavascript("fromAndroid("+JSONObject.quote(b64)+")",null));
   String b2=downloadXlsx(BOSQUEJOS_XLSX_URL+"&t="+System.currentTimeMillis());
   if(b2!=null)runOnUiThread(()->web.evaluateJavascript("fromBosquejos("+JSONObject.quote(b2)+")",null));
   return;}
  String uri=getPreferences(0).getString("book","");
  if(!uri.isEmpty()){status("No se pudo descargar la hoja; se leyó el Excel guardado.");read(uri);}
  else status("No se pudo descargar la hoja. Revise su conexión o toque Elegir Excel.");}).start();}

 float drawWrapped(Canvas cv,String text,Paint p,float x,float y,float maxW,float lh){
  String[] words=text.split(" ");
  String line="";float yy=y;
  for(String w:words){
   String t=line.isEmpty()?w:line+" "+w;
   if(p.measureText(t)<=maxW){line=t;continue;}
   if(!line.isEmpty()){cv.drawText(line,x,yy,p);yy+=lh;line="";}
   while(p.measureText(w)>maxW){int n=1;while(n<w.length()&&p.measureText(w.substring(0,n+1))<=maxW)n++;cv.drawText(w.substring(0,n),x,yy,p);yy+=lh;w=w.substring(n);}
   line=w;
  }
  if(!line.isEmpty()){cv.drawText(line,x,yy,p);yy+=lh;}
  return yy;
 }
 void drawCard(Canvas cv,JSONObject c)throws Exception{
  String speaker=c.optString("speaker",""),title=c.optString("title",""),place=c.optString("place",""),hour=c.optString("hour",""),number=c.optString("number","");
  int day=c.optInt("day",0),month=c.optInt("month",0),year=c.optInt("year",0);
  JSONObject map=c.optJSONObject("map");String mapUrl=map==null?"":map.optString("url","");
  String[] months={"enero","febrero","marzo","abril","mayo","junio","julio","agosto","septiembre","octubre","noviembre","diciembre"};
  String[] weekdays={"domingo","lunes","martes","miércoles","jueves","viernes","sábado"};
  java.util.Calendar cal=java.util.Calendar.getInstance();cal.set(year,month-1,day);
  String weekday=weekdays[cal.get(java.util.Calendar.DAY_OF_WEEK)-1];
  weekday=Character.toUpperCase(weekday.charAt(0))+weekday.substring(1);
  String monthName=(month>=1&&month<=12)?months[month-1]:"";
  String date=weekday+" "+day+" de "+monthName+" de "+year;
  if(title.isEmpty())title="Tema por confirmar";
  float m=48,W=595-2*m,y=64;
  Paint gold=new Paint();gold.setColor(0xffb08d3e);gold.setTextSize(13);gold.setTypeface(Typeface.create(Typeface.SANS_SERIF,Typeface.BOLD));gold.setAntiAlias(true);
  Paint name=new Paint();name.setColor(0xff1a2332);name.setTextSize(27);name.setTypeface(Typeface.create(Typeface.SANS_SERIF,Typeface.BOLD));name.setAntiAlias(true);
  Paint dateP=new Paint();dateP.setColor(0xff444444);dateP.setTextSize(16);dateP.setAntiAlias(true);
  Paint label=new Paint();label.setColor(0xff888888);label.setTextSize(12);label.setTypeface(Typeface.create(Typeface.SANS_SERIF,Typeface.BOLD));label.setAntiAlias(true);
  Paint body=new Paint();body.setColor(0xff1a2332);body.setTextSize(17);body.setAntiAlias(true);
  Paint titleP=new Paint();titleP.setColor(0xff1a2332);titleP.setTextSize(21);titleP.setTypeface(Typeface.create(Typeface.SANS_SERIF,Typeface.BOLD));titleP.setAntiAlias(true);
  Paint link=new Paint();link.setColor(0xff1a5fb4);link.setTextSize(14);link.setUnderlineText(true);link.setAntiAlias(true);
  Paint small=new Paint();small.setColor(0xff888888);small.setTextSize(11);small.setAntiAlias(true);
  cv.drawText("DISCURSO PÚBLICO",m,y,gold);y+=34;
  y=drawWrapped(cv,speaker,name,m,y,W,32)+8;
  cv.drawText(date,m,y,dateP);y+=30;
  Paint rule=new Paint();rule.setColor(0xffb08d3e);rule.setStrokeWidth(2);cv.drawLine(m,y,m+72,y,rule);y+=30;
  cv.drawText("Núm. "+(number.isEmpty()?"—":number),m,y,label);y+=26;
  y=drawWrapped(cv,title,titleP,m,y,W,26)+10;
  cv.drawText("HORARIO",m,y,label);y+=22;y=drawWrapped(cv,hour,body,m,y,W,22)+12;
  cv.drawText("CONGREGACIÓN",m,y,label);y+=22;y=drawWrapped(cv,place,body,m,y,W,22)+12;
  if(!mapUrl.isEmpty()){cv.drawText("UBICACIÓN · ABRIR EN GOOGLE MAPS",m,y,label);y+=22;y=drawWrapped(cv,mapUrl,link,m,y,W,20)+8;}
  cv.drawText("Tarjeta de salida · Salidas Nueva",m,812,small);
 }
 File buildCardPdf(JSONObject c)throws Exception{
  PdfDocument doc=new PdfDocument();
  PdfDocument.PageInfo info=new PdfDocument.PageInfo.Builder(595,842,1).create();
  PdfDocument.Page page=doc.startPage(info);
  drawCard(page.getCanvas(),c);
  doc.finishPage(page);
  File dir=new File(getCacheDir(),"cartas");dir.mkdirs();
  String base="Tarjeta_"+c.optString("speaker","")+"_"+String.format("%04d-%02d-%02d",c.optInt("year",0),c.optInt("month",0),c.optInt("day",0));
  File f=new File(dir,base.replaceAll("[^\\p{L}0-9_-]","_")+".pdf");
  try(FileOutputStream out=new FileOutputStream(f)){doc.writeTo(out);}
  doc.close();
  return f;
 }
 File buildDeckPdf(JSONArray arr)throws Exception{
  String speaker=arr.getJSONObject(0).optString("speaker","");
  PdfDocument doc=new PdfDocument();
  for(int i=0;i<arr.length();i++){
   PdfDocument.PageInfo info=new PdfDocument.PageInfo.Builder(595,842,i+1).create();
   PdfDocument.Page page=doc.startPage(info);
   drawCard(page.getCanvas(),arr.getJSONObject(i));
   doc.finishPage(page);
  }
  File dir=new File(getCacheDir(),"cartas");dir.mkdirs();
  File f=new File(dir,("Mazo_"+speaker).replaceAll("[^\\p{L}0-9_-]","_")+".pdf");
  try(FileOutputStream out=new FileOutputStream(f)){doc.writeTo(out);}
  doc.close();
  return f;
 }
 File buildCardJpeg(JSONObject c)throws Exception{
  int scale=2,W=595*scale,H=842*scale;
  Bitmap bm=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);
  Canvas cv=new Canvas(bm);cv.drawColor(Color.WHITE);cv.scale(scale,scale);
  drawCard(cv,c);
  File dir=new File(getCacheDir(),"cartas");dir.mkdirs();
  String base="Tarjeta_"+c.optString("speaker","")+"_"+String.format("%04d-%02d-%02d",c.optInt("year",0),c.optInt("month",0),c.optInt("day",0));
  File f=new File(dir,base.replaceAll("[^\\p{L}0-9_-]","_")+".jpg");
  try(FileOutputStream out=new FileOutputStream(f)){bm.compress(Bitmap.CompressFormat.JPEG,88,out);}
  bm.recycle();
  return f;
 }
 File buildCardPng(JSONObject c)throws Exception{
  int scale=2,W=595*scale,H=842*scale;
  Bitmap bm=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);
  Canvas cv=new Canvas(bm);cv.drawColor(Color.WHITE);cv.scale(scale,scale);
  drawCard(cv,c);
  File dir=new File(getCacheDir(),"cartas");dir.mkdirs();
  String base="Tarjeta_"+c.optString("speaker","")+"_"+String.format("%04d-%02d-%02d",c.optInt("year",0),c.optInt("month",0),c.optInt("day",0));
  File f=new File(dir,base.replaceAll("[^\\p{L}0-9_-]","_")+".png");
  try(FileOutputStream out=new FileOutputStream(f)){bm.compress(Bitmap.CompressFormat.PNG,100,out);}
  bm.recycle();
  return f;
 }
 java.util.ArrayList<File> buildDeckJpegFiles(JSONArray arr)throws Exception{
  java.util.ArrayList<File> files=new java.util.ArrayList<>();
  for(int i=0;i<arr.length();i++)files.add(buildCardJpeg(arr.getJSONObject(i)));
  return files;
 }
 public class Bridge {
 @JavascriptInterface public void chooseBook(){runOnUiThread(()->choose());}
 @JavascriptInterface public void restore(){fetchSheetOrBook();}
 @JavascriptInterface public void refresh(){status("Descargando la tabla de Salidas…");fetchSheetOrBook();}
 @JavascriptInterface public void sendFile(String name,String html){try{File dir=new File(getCacheDir(),"cartas");dir.mkdirs();String file="Salidas_"+name.replaceAll("[^\\p{L}0-9_-]","_")+".html";try(FileOutputStream out=new FileOutputStream(new File(dir,file))){out.write(html.getBytes("UTF-8"));}Uri u=new Uri.Builder().scheme("content").authority(authority).appendPath(file).build();runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/html");i.putExtra(Intent.EXTRA_STREAM,u);i.setClipData(ClipData.newRawUri("Tarjetas",u));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Enviar tarjetas por WhatsApp"));});}catch(Exception e){status("No se pudo preparar el envío.");}} @JavascriptInterface public void shareCardPdf(String json){try{File f=buildCardPdf(new JSONObject(json));Uri u=new Uri.Builder().scheme("content").authority(authority).appendPath(f.getName()).build();runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("application/pdf");i.putExtra(Intent.EXTRA_STREAM,u);i.setClipData(ClipData.newRawUri("Tarjeta",u));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Compartir tarjeta"));});}catch(Exception e){status("No se pudo crear la tarjeta en PDF.");}} @JavascriptInterface public void shareDeckPdf(String json){try{JSONArray arr=new JSONArray(json);if(arr.length()==0)return;File f=buildDeckPdf(arr);Uri u=new Uri.Builder().scheme("content").authority(authority).appendPath(f.getName()).build();runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("application/pdf");i.putExtra(Intent.EXTRA_STREAM,u);i.setClipData(ClipData.newRawUri("Mazo",u));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Compartir mazo"));});}catch(Exception e){status("No se pudo crear el mazo en PDF.");}} @JavascriptInterface public void shareLink(String url){runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,url);startActivity(Intent.createChooser(i,"Compartir carrusel"));});} @JavascriptInterface public void shareConfirmacion(String texto){runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,texto);startActivity(Intent.createChooser(i,"Enviar confirmación por WhatsApp"));});} @JavascriptInterface public void shareDeckChoice(String json){try{JSONArray arr=new JSONArray(json);if(arr.length()==0)return;runOnUiThread(()->{new AlertDialog.Builder(Main.this).setTitle("Compartir mazo como").setItems(new String[]{"PDF","JPEG"},(d,which)->{new Thread(()->{try{if(which==0)shareDeckPdf(json);else shareDeckJpeg(json);}catch(Exception e){status("No se pudo crear el archivo.");}}).start();}).show();});}catch(Exception e){status("No se pudo preparar el envío.");}} @JavascriptInterface public void shareDeckJpeg(String json){try{JSONArray arr=new JSONArray(json);if(arr.length()==0)return;java.util.ArrayList<File> files=buildDeckJpegFiles(arr);java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();for(File f:files)uris.add(new Uri.Builder().scheme("content").authority(authority).appendPath(f.getName()).build());runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_SEND_MULTIPLE);i.setType("image/jpeg");i.putParcelableArrayListExtra(Intent.EXTRA_STREAM,uris);ClipData clip=new ClipData("Mazo",new String[]{"image/jpeg"},new ClipData.Item(uris.get(0)));for(int k=1;k<uris.size();k++)clip.addItem(new ClipData.Item(uris.get(k)));i.setClipData(clip);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Compartir mazo en JPEG"));});}catch(Exception e){status("No se pudo crear el mazo en JPEG.");}} @JavascriptInterface public void shareCardJpeg(String json){try{File f=buildCardJpeg(new JSONObject(json));Uri u=new Uri.Builder().scheme("content").authority(authority).appendPath(f.getName()).build();runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("image/jpeg");i.putExtra(Intent.EXTRA_STREAM,u);i.setClipData(ClipData.newRawUri("Tarjeta",u));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Compartir tarjeta en JPEG"));});}catch(Exception e){status("No se pudo crear la tarjeta en JPEG.");}} @JavascriptInterface public void shareCardPng(String json){try{File f=buildCardPng(new JSONObject(json));Uri u=new Uri.Builder().scheme("content").authority(authority).appendPath(f.getName()).build();runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("image/png");i.putExtra(Intent.EXTRA_STREAM,u);i.setClipData(ClipData.newRawUri("Tarjeta",u));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Compartir tarjeta en PNG"));});}catch(Exception e){status("No se pudo crear la tarjeta en PNG.");}} @JavascriptInterface public void shareCardChoice(String cardJson,String deckJson,String carruselUrl){try{JSONArray deck=new JSONArray(deckJson);if(deck.length()==0)return;new JSONObject(cardJson);runOnUiThread(()->{new AlertDialog.Builder(Main.this).setTitle("Enviar tarjeta como").setItems(new String[]{"Compartir carrusel","JPG","PNG","PDF","Todo el mazo en PDF","Todo el mazo en JPEG"},(d,which)->{new Thread(()->{try{if(which==0){Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,carruselUrl);runOnUiThread(()->startActivity(Intent.createChooser(i,"Compartir carrusel")));}else if(which==1)shareCardJpeg(cardJson);else if(which==2)shareCardPng(cardJson);else if(which==3)shareCardPdf(cardJson);else if(which==4)shareDeckPdf(deckJson);else shareDeckJpeg(deckJson);}catch(Exception e){status("No se pudo crear el archivo.");}}).start();}).show();});}catch(Exception e){status("No se pudo preparar el envío.");}}
 @JavascriptInterface public String leerDato(String clave){try{return getPreferences(0).getString(clave,"");}catch(Exception e){return "";}}
 @JavascriptInterface public void guardarDato(String clave,String valor){try{getPreferences(0).edit().putString(clave,valor).apply();}catch(Exception e){}}
 @JavascriptInterface public void cerebroVersion(){new Thread(()->{String r=fetchUrl(CEREBRO_URL);runOnUiThread(()->web.evaluateJavascript("versionCerebro("+JSONObject.quote(r==null?"":r)+")",null));}).start();}
 @JavascriptInterface public void cerebroEnviar(String tag,String url){new Thread(()->{String r=fetchUrl(url);runOnUiThread(()->web.evaluateJavascript("respuestaCerebro("+JSONObject.quote(tag)+","+JSONObject.quote(r==null?"":r)+")",null));}).start();}

 }
 public void onResume(){super.onResume();if(firstResume){firstResume=false;return;}if(web!=null&&System.currentTimeMillis()-lastFetch>20000){status("Actualizando todas las tarjetas…");fetchSheetOrBook();}}
 public void onBackPressed(){web.evaluateJavascript("document.documentElement.classList.contains('ampliada')",r->{if("true".equals(r))web.evaluateJavascript("document.documentElement.classList.remove('ampliada')",null);else finish();});}
}
