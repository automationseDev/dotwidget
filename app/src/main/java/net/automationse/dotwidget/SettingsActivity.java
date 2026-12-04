package net.automationse.dotwidget;
import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class SettingsActivity extends Activity {
    private LinearLayout content;
    private EditText name,url,match;
    private Spinner theme,mode;
    private Switch notices,capture;
    private ImageView avatar;
    private TextView permission;
    private final String[] themes={"violet","midnight","rose","light"};
    private final String[] modes={"app","launch","web"};
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(20),dp(20),dp(20),dp(28));
        scroll.addView(content);setContentView(scroll);
        text("Dot Widget",28,true);text("ホーム画面から、あなたのDotへ。",15,false);
        avatar=new ImageView(this);avatar.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(dp(88),dp(88));ap.gravity=Gravity.CENTER_HORIZONTAL;ap.topMargin=dp(12);content.addView(avatar,ap);updateAvatar();
        button("画像を選択",()->{
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);
            try{startActivityForResult(i,10);}catch(ActivityNotFoundException e){toast("画像選択アプリがありません");}
        });
        button("標準アイコンに戻す",()->{if(Prefs.avatarFile(this).exists()&&!Prefs.avatarFile(this).delete()){toast("削除できませんでした");return;}updateAvatar();WidgetBase.refresh(this);});
        button("通知から取得した画像候補を確認",()->showCandidate());
        text("ChatGPTやギャラリーから画像を共有して Dot Widget を選択することもできます。スクリーンショットの場合は、先にギャラリーでアバター部分を切り抜いてください。",13,false);
        section("外観");
        name=field("表示名",Prefs.name(this));name.setSingleLine(true);
        theme=spinner("テーマ",new String[]{"バイオレット","ミッドナイト","ローズ","ライト"},index(themes,Prefs.get(this).getString("theme","violet")));
        section("Dotsへのアクセス");
        url=field("起動URL（chatgpt.com のHTTPSリンク）",Prefs.url(this));url.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);url.setSingleLine(true);
        mode=spinner("起動方法",new String[]{"DotsをChatGPTアプリで開く（失敗時は通常リンク）","ChatGPTアプリのホームを開く","通常のHTTPSリンクを開く"},index(modes,Prefs.get(this).getString("mode","app")));
        text("Dots直接起動は非公式の動作です。機種やChatGPTのバージョンによっては、アプリのホームが表示されることがあります。",13,false);
        button("設定を保存して起動テスト",()->{if(save())OpenDotActivity.open(this);});
        section("通知プレビュー（任意）");
        notices=new Switch(this);notices.setText("一致したChatGPT通知を表示する");notices.setChecked(Prefs.get(this).getBoolean("notices",false));content.addView(notices);
        capture=new Switch(this);capture.setText("通知画像をアバター候補として取得する");capture.setChecked(Prefs.get(this).getBoolean("avatar_capture",false));content.addView(capture);
        match=field("通知の絞り込みキーワード",Prefs.get(this).getString("match",Prefs.name(this)));match.setSingleLine(true);
        text("通知へのアクセスを許可するとOS上は他アプリの通知も読み取れる権限になります。本アプリはChatGPTのパッケージ名と上記キーワードに一致する通知のみ保存し、外部送信しません。通知本文と画像候補はそれぞれ最新1件のみ端末内に保存します。画像は本物のDotとは限らないため、確認して適用します。ホーム画面に内容が表示されることに注意してください。",13,false);
        permission=text("",13,false);
        button("Androidの通知アクセス設定",()->{
            try{startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}catch(ActivityNotFoundException e){toast("通知アクセス設定を開けません");}
        });
        button("保存済み通知を消去",()->{Prefs.clearNotice(this);WidgetBase.refresh(this);toast("通知を消去しました");});
        button("保存済み画像候補を消去",()->{Prefs.clearCandidate(this);toast("画像候補を消去しました");});
        section("ホーム画面への追加");
        button("保存する",()->{if(save())toast("保存しました");});
        button("1×1 ミニを追加",()->pin(MiniWidget.class));
        button("2×2 コンパクトを追加",()->pin(CompactWidget.class));
        button("4×2 ダッシュボードを追加",()->pin(DashboardWidget.class));
        text("追加に対応しないホームアプリでは、ホーム画面を長押しし、ウィジェット一覧から Dot Widget を選択してください。設定は全ウィジェット共通です。",13,false);
        text("非公式アプリ / v0.2.0 / APIキー・アカウント情報不要",12,false);
        capture.setOnCheckedChangeListener((button,checked)->{if(!checked){Prefs.get(this).edit().putBoolean("avatar_capture",false).apply();Prefs.clearCandidate(this);}});
        notices.setOnCheckedChangeListener((button,checked)->{if(!checked){Prefs.get(this).edit().putBoolean("notices",false).apply();Prefs.clearNotice(this);WidgetBase.refresh(this);}});
    }
    @Override protected void onResume(){super.onResume();if(permission!=null)permission.setText(DotNotificationService.hasAccess(this)?"通知アクセス：許可済み":"通知アクセス：未許可");WidgetBase.refresh(this);}
    private void section(String title){TextView t=text(title,19,true);LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)t.getLayoutParams();lp.topMargin=dp(18);t.setLayoutParams(lp);}
    private TextView text(String s,int size,boolean strong){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.parseColor(strong?"#F3EFFF":"#C5C3D3"));if(strong)t.setTypeface(null,android.graphics.Typeface.BOLD);t.setPadding(0,dp(4),0,dp(4));content.addView(t,new LinearLayout.LayoutParams(-1,-2));return t;}
    private EditText field(String label,String value){text(label,13,false);EditText e=new EditText(this);e.setText(value);e.setTextSize(15);content.addView(e,new LinearLayout.LayoutParams(-1,-2));return e;}
    private Spinner spinner(String label,String[] options,int position){text(label,13,false);Spinner s=new Spinner(this);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,options);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(a);s.setSelection(position);content.addView(s,new LinearLayout.LayoutParams(-1,dp(48)));return s;}
    private void button(String label,Runnable action){Button b=new Button(this);b.setText(label);b.setAllCaps(false);content.addView(b,new LinearLayout.LayoutParams(-1,-2));b.setOnClickListener(v->action.run());}
    private int index(String[] arr,String value){for(int i=0;i<arr.length;i++)if(arr[i].equals(value))return i;return 0;}
    private boolean save(){
        String n=name.getText().toString().trim(),u=url.getText().toString().trim(),k=match.getText().toString().trim();
        if(n.isEmpty()||n.length()>40){name.setError("1〜40文字で入力");return false;}
        if(!Prefs.validUrl(u)){url.setError("https://chatgpt.com/ のURLを入力");return false;}
        if((notices.isChecked()||capture.isChecked())&&k.isEmpty()){match.setError("キーワードが必要です");return false;}
        if(!notices.isChecked()||!k.equals(Prefs.get(this).getString("match",Prefs.name(this))))Prefs.clearNotice(this);
        if(!capture.isChecked()||!k.equals(Prefs.get(this).getString("match",Prefs.name(this))))Prefs.clearCandidate(this);
        Prefs.get(this).edit().putBoolean("avatar_capture",capture.isChecked()).putString("name",n).putString("url",u).putString("theme",themes[theme.getSelectedItemPosition()]).putString("mode",modes[mode.getSelectedItemPosition()]).putBoolean("notices",notices.isChecked()).putString("match",k).apply();
        WidgetBase.refresh(this);return true;
    }
    private void pin(Class<?> clazz){
        if(!save())return;
        AppWidgetManager manager=AppWidgetManager.getInstance(this);
        if(!manager.isRequestPinAppWidgetSupported()){toast("ホーム画面のウィジェット一覧から追加してください");return;}
        try{if(!manager.requestPinAppWidget(new ComponentName(this,clazz),null,null))toast("ホーム画面から追加してください");}catch(RuntimeException e){toast("ホーム画面から追加してください");}
    }
    private void showCandidate(){
        if(!DotNotificationService.hasAccess(this)||!Prefs.get(this).getBoolean("avatar_capture",false)){toast("通知画像取得を保存・許可してください");return;}
        Bitmap b=Prefs.candidate(this);
        if(b==null){toast("画像候補はまだありません。通知に画像がない場合は取得できません。");return;}
        ImageView preview=new ImageView(this);preview.setImageBitmap(b);preview.setAdjustViewBounds(true);preview.setMaxHeight(dp(200));preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        new AlertDialog.Builder(this).setTitle("取得した画像候補").setMessage("実際のDotのアバターか確認してください。").setView(preview)
            .setPositiveButton("アバターに設定",(d,w)->{try{Prefs.saveBitmap(b,Prefs.avatarFile(this));updateAvatar();WidgetBase.refresh(this);toast("設定しました");}catch(Exception e){toast("保存できませんでした");}})
            .setNegativeButton("キャンセル",null).show();
    }
    private void updateAvatar(){Bitmap b=Prefs.avatar(this);if(b!=null)avatar.setImageBitmap(b);else avatar.setImageResource(R.drawable.orb);}
    @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==10&&result==RESULT_OK&&data!=null&&data.getData()!=null){try{Prefs.importAvatar(this,data.getData());updateAvatar();WidgetBase.refresh(this);}catch(Exception e){toast("画像を読み込めませんでした");}}}
    private void toast(String msg){Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();}
}
