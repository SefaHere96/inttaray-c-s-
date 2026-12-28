package com.sefahere96.srowser;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.*;
import android.net.Uri;
import android.webkit.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private FrameLayout root, content;
    private WebView web;
    private EditText address;
    private TextView status;
    private LinearLayout toolbar;
    private boolean controlsVisible=true, homeVisible=true, cursorMode=true;
    private float cursorX=0, cursorY=0;
    private CursorView cursor;
    private final String HOME_URL="https://www.google.com";
    private final String WEATHER_URL="https://sefahere96.github.io/havacepte/";
    private final int WHITE=Color.WHITE, MUTED=Color.rgb(177,199,231), BLUE=Color.rgb(54,151,255);

    @Override public void onCreate(Bundle state){super.onCreate(state); getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); getWindow().getDecorView().setSystemUiVisibility( View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY); buildShell(); showHome();}

    private void buildShell(){
        root=new FrameLayout(this); root.setBackgroundColor(Color.rgb(3,12,38));
        AnimatedSky sky=new AnimatedSky(this); root.addView(sky,new FrameLayout.LayoutParams(-1,-1));
        content=new FrameLayout(this); root.addView(content,new FrameLayout.LayoutParams(-1,-1));
        cursor=new CursorView(this); cursor.setElevation(1000); root.addView(cursor,new FrameLayout.LayoutParams(-1,-1));
        root.post(()->{cursorX=root.getWidth()*0.5f; cursorY=root.getHeight()*0.5f; cursor.invalidate();});
        setContentView(root);
    }

    private GradientDrawable panel(int alpha){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.argb(alpha,18,48,94),Color.argb(alpha,7,22,55)});d.setCornerRadius(24);d.setStroke(2,Color.argb(90,120,190,255));return d;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));t.setGravity(Gravity.CENTER_VERTICAL);return t;}
    private TextView tile(String title,String sub){TextView t=text(title+"\n"+sub,22,WHITE,true);t.setGravity(Gravity.CENTER);t.setPadding(18,14,18,14);t.setBackground(panel(205));t.setFocusable(true);t.setClickable(true);t.setOnFocusChangeListener((v,f)->{v.setScaleX(f?1.045f:1f);v.setScaleY(f?1.045f:1f);t.setBackground(f?panel(245):panel(205));});return t;}

    private void showHome(){homeVisible=true;content.removeAllViews();
        LinearLayout page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);page.setPadding(64,36,64,38);content.addView(page,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);page.addView(top,new LinearLayout.LayoutParams(-1,0,1.05f));
        LinearLayout brand=new LinearLayout(this);brand.setOrientation(LinearLayout.VERTICAL);TextView logo=text("SRowser",54,WHITE,true);TextView by=text("by SefaHere96  •  ANDROID TV BROWSER",14,MUTED,true);brand.addView(logo);brand.addView(by);top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView weather=tile("☁  HAVA CEPTE","Hava durumu • Tahminler • Haritalar");weather.setTextSize(18);top.addView(weather,new LinearLayout.LayoutParams(360,100));weather.setOnClickListener(v->loadPage(WEATHER_URL));
        TextView welcome=text("İnternete açılan sade ve hızlı ekran.",19,MUTED,false);page.addView(welcome,new LinearLayout.LayoutParams(-1,48));
        LinearLayout search=new LinearLayout(this);search.setGravity(Gravity.CENTER_VERTICAL);search.setPadding(20,8,12,8);search.setBackground(panel(225));search.setFocusable(false);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,68);sp.setMargins(0,10,0,24);page.addView(search,sp);
        EditText query=new EditText(this);query.setSingleLine(true);query.setTextSize(20);query.setTextColor(WHITE);query.setHintTextColor(MUTED);query.setHint("Google'da ara veya adres yaz");query.setBackgroundColor(Color.TRANSPARENT);search.addView(query,new LinearLayout.LayoutParams(0,-1,1));TextView go=tile("ARA","↵");search.addView(go,new LinearLayout.LayoutParams(100,-1));go.setOnClickListener(v->navigateText(query.getText().toString()));query.setOnEditorActionListener((v,a,e)->{navigateText(query.getText().toString());return true;});
        TextView heading=text("KISAYOLLAR",14,MUTED,true);page.addView(heading,new LinearLayout.LayoutParams(-1,32));
        LinearLayout shortcuts=new LinearLayout(this);shortcuts.setOrientation(LinearLayout.HORIZONTAL);page.addView(shortcuts,new LinearLayout.LayoutParams(-1,0,1.35f));
        addShortcut(shortcuts,"Google","Arama",HOME_URL);addShortcut(shortcuts,"YouTube","Videolar","https://www.youtube.com");addShortcut(shortcuts,"Hava Cepte","Hava durumu",WEATHER_URL); loadSavedShortcuts(shortcuts); addShortcut(shortcuts,"+ Ekle","Yeni kısayol",null);
        TextView footer=text("OK: seç  •  Yön tuşları: imleci hareket ettir  •  BACK: geri",13,MUTED,false);footer.setGravity(Gravity.CENTER);page.addView(footer,new LinearLayout.LayoutParams(-1,34));
        page.setFocusableInTouchMode(true);page.requestFocus();
    }
    private void addShortcut(LinearLayout row,String title,String sub,String url){TextView v=tile(title,sub);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);p.setMargins(0,0,18,0);row.addView(v,p);v.setOnClickListener(w->{if(url!=null)loadPage(url);else addCustomShortcut();});}
    private void loadSavedShortcuts(LinearLayout row){try{JSONArray a=new JSONArray(getPreferences(0).getString("shortcuts","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);addShortcut(row,o.optString("name","Site"),o.optString("url",""),o.optString("url",""));}}catch(Exception ignored){}}
    private void addCustomShortcut(){LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(18,8,18,0);EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Kısayol adı");EditText url=new EditText(this);url.setSingleLine(true);url.setHint("Site adresi (ornek.com)");form.addView(name);form.addView(url);new android.app.AlertDialog.Builder(this).setTitle("Ana ekrana kısayol ekle").setView(form).setNegativeButton("İptal",null).setPositiveButton("Ekle",(d,w)->{String n=name.getText().toString().trim(),u=url.getText().toString().trim();if(u.isEmpty())return;try{JSONArray a=new JSONArray(getPreferences(0).getString("shortcuts","[]"));JSONObject o=new JSONObject();o.put("name",n.isEmpty()?u:n);o.put("url",normalize(u));a.put(o);getPreferences(0).edit().putString("shortcuts",a.toString()).apply();showHome();}catch(Exception ignored){}}).show();}

    private void showBrowser(){homeVisible=false;content.removeAllViews();LinearLayout page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);content.addView(page,new FrameLayout.LayoutParams(-1,-1));
        toolbar=new LinearLayout(this);toolbar.setGravity(Gravity.CENTER_VERTICAL);toolbar.setPadding(22,12,22,8);page.addView(toolbar,new LinearLayout.LayoutParams(-1,72));
        Button home=button("⌂");toolbar.addView(home,buttonLp(66));home.setOnClickListener(v->showHome());
        address=new EditText(this);address.setSingleLine(true);address.setTextSize(17);address.setTextColor(WHITE);address.setHintTextColor(MUTED);address.setHint("Ara veya adres gir");address.setPadding(18,0,18,0);address.setBackground(panel(220));toolbar.addView(address,new LinearLayout.LayoutParams(0,54,1));
        Button go=button("Git");toolbar.addView(go,buttonLp(86));go.setOnClickListener(v->navigate());Button full=button("Tam ekran");toolbar.addView(full,buttonLp(120));full.setOnClickListener(v->toggleControls());
        status=text("Hazır",12,MUTED,false);status.setPadding(28,0,28,5);page.addView(status,new LinearLayout.LayoutParams(-1,25));
        web=new WebView(this);web.setBackgroundColor(Color.WHITE);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setDatabaseEnabled(true);s.setLoadWithOverviewMode(true);s.setUseWideViewPort(true);s.setMediaPlaybackRequiresUserGesture(false);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);s.setJavaScriptCanOpenWindowsAutomatically(true);
        web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,String u){if(u.startsWith("http://")||u.startsWith("https://"))return false;try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)));}catch(Exception ignored){}return true;}@Override public void onPageFinished(WebView v,String u){if(address!=null)address.setText(u);if(status!=null)status.setText(v.getTitle()==null?"Sayfa hazır":v.getTitle());}});
        web.setWebChromeClient(new WebChromeClient(){@Override public void onProgressChanged(WebView v,int p){if(status!=null)status.setText("Yükleniyor  %"+p);}});page.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        address.setOnEditorActionListener((v,a,e)->{navigate();return true;});address.setOnKeyListener((v,k,e)->{if(k==KeyEvent.KEYCODE_DPAD_DOWN&&e.getAction()==KeyEvent.ACTION_DOWN){web.requestFocus();return true;}return false;});web.setFocusable(true);web.setFocusableInTouchMode(true);web.loadUrl(HOME_URL);
    }
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(WHITE);b.setTextSize(15);b.setAllCaps(false);b.setBackground(panel(230));b.setFocusable(true);return b;}
    private LinearLayout.LayoutParams buttonLp(int w){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,54);p.setMargins(6,0,6,0);return p;}
    private void loadPage(String u){showBrowser();if(web!=null)web.loadUrl(u);}
    private String normalize(String raw){if(raw.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*"))return raw;if(raw.contains(" ")||!raw.contains("."))return "https://www.google.com/search?q="+Uri.encode(raw);return "https://"+raw;}
    private void navigateText(String q){if(q==null||q.trim().isEmpty())return;loadPage(normalize(q.trim()));}
    private void navigate(){if(address!=null)navigateText(address.getText().toString());((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(address.getWindowToken(),0);}
    private void toggleControls(){controlsVisible=!controlsVisible;if(toolbar!=null)toolbar.setVisibility(controlsVisible?View.VISIBLE:View.GONE);if(status!=null)status.setVisibility(controlsVisible?View.VISIBLE:View.GONE);}

    @Override public boolean dispatchKeyEvent(KeyEvent e){if(e.getAction()!=KeyEvent.ACTION_DOWN)return super.dispatchKeyEvent(e);int k=e.getKeyCode();if(k==KeyEvent.KEYCODE_BACK){onBackPressed();return true;}if(k==KeyEvent.KEYCODE_MENU){toggleControls();return true;}
        if(k==KeyEvent.KEYCODE_DPAD_LEFT||k==KeyEvent.KEYCODE_DPAD_RIGHT||k==KeyEvent.KEYCODE_DPAD_UP||k==KeyEvent.KEYCODE_DPAD_DOWN){float step=e.isLongPress()?34:18;if(cursorX==0&&cursorY==0){cursorX=root.getWidth()/2f;cursorY=root.getHeight()/2f;}if(k==KeyEvent.KEYCODE_DPAD_LEFT)cursorX-=step;if(k==KeyEvent.KEYCODE_DPAD_RIGHT)cursorX+=step;if(k==KeyEvent.KEYCODE_DPAD_UP)cursorY-=step;if(k==KeyEvent.KEYCODE_DPAD_DOWN)cursorY+=step;cursorX=Math.max(8,Math.min(root.getWidth()-8,cursorX));cursorY=Math.max(8,Math.min(root.getHeight()-8,cursorY));cursor.invalidate();return true;}
        if(k==KeyEvent.KEYCODE_DPAD_CENTER||k==KeyEvent.KEYCODE_ENTER){long now=android.os.SystemClock.uptimeMillis();android.view.MotionEvent down=MotionEvent.obtain(now,now,MotionEvent.ACTION_DOWN,cursorX,cursorY,0);android.view.MotionEvent up=MotionEvent.obtain(now,now+70,MotionEvent.ACTION_UP,cursorX,cursorY,0);cursor.setVisibility(View.INVISIBLE);root.dispatchTouchEvent(down);root.dispatchTouchEvent(up);cursor.setVisibility(View.VISIBLE);down.recycle();up.recycle();return true;}return super.dispatchKeyEvent(e);}
    @Override public void onBackPressed(){if(web!=null&&!homeVisible&&web.canGoBack()){web.goBack();return;}if(!homeVisible){if(web!=null){web.stopLoading();web.destroy();web=null;}showHome();}else super.onBackPressed();}
    @Override protected void onDestroy(){if(web!=null){web.stopLoading();web.destroy();}super.onDestroy();}

    private class CursorView extends View{Paint p=new Paint(3);CursorView(Context c){super(c);setBackgroundColor(Color.TRANSPARENT);setClickable(false);setFocusable(false);}@Override protected void onDraw(Canvas c){super.onDraw(c);if(cursorX==0)return;p.setColor(Color.WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawCircle(cursorX,cursorY,12,p);p.setStyle(Paint.Style.FILL);p.setColor(Color.argb(100,65,160,255));c.drawCircle(cursorX,cursorY,4,p);p.setColor(Color.WHITE);c.drawLine(cursorX-19,cursorY,cursorX-7,cursorY,p);c.drawLine(cursorX+7,cursorY,cursorX+19,cursorY,p);c.drawLine(cursorX,cursorY-19,cursorX,cursorY-7,p);c.drawLine(cursorX,cursorY+7,cursorX,cursorY+19,p);}}
    private class AnimatedSky extends View{Paint p=new Paint(3);long start=System.currentTimeMillis();AnimatedSky(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}@Override protected void onDraw(Canvas c){float w=getWidth(),h=getHeight(),t=(System.currentTimeMillis()-start)/1000f;c.drawColor(Color.rgb(3,10,31));p.setShader(new LinearGradient(0,0,w,h,new int[]{Color.rgb(5,25,75),Color.rgb(4,10,37),Color.rgb(0,5,22)},null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);for(int i=0;i<4;i++){Path path=new Path();float y=h*(.28f+i*.19f);path.moveTo(0,y);for(int x=0;x<=w;x+=24){float yy=y+(float)Math.sin(x*.006f+t*.38f+i*.9f)*32+(float)Math.sin(x*.0025f-t*.22f)*22;path.lineTo(x,yy);}path.lineTo(w,h);path.lineTo(0,h);path.close();p.setShader(new LinearGradient(0,y-70,0,h,Color.argb(15+i*7,65,145,255),Color.argb(0,0,25,90),Shader.TileMode.CLAMP));c.drawPath(path,p);}p.setShader(null);postInvalidateDelayed(40);}}
}
