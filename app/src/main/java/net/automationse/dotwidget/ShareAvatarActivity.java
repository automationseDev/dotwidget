package net.automationse.dotwidget;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

public class ShareAvatarActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Intent i=getIntent();
        Object stream=i.getParcelableExtra(Intent.EXTRA_STREAM);
        Uri uri=stream instanceof Uri?(Uri)stream:null;
        if(uri==null && i.getClipData()!=null && i.getClipData().getItemCount()==1) uri=i.getClipData().getItemAt(0).getUri();
        if(!Intent.ACTION_SEND.equals(i.getAction()) || i.getType()==null || !i.getType().startsWith("image/") || uri==null || !"content".equals(uri.getScheme())) {finish();return;}
        final Uri chosen=uri;
        new AlertDialog.Builder(this).setTitle("Dot Widget")
            .setMessage("共有された画像をウィジェットのアバターに設定しますか？画像は端末内にのみ保存します。")
            .setPositiveButton("設定する",(d,w)->{
                try{Prefs.importAvatar(this,chosen);WidgetBase.refresh(this);Toast.makeText(this,"アバターを設定しました",Toast.LENGTH_SHORT).show();}
                catch(Exception e){Toast.makeText(this,"画像を読み込めませんでした",Toast.LENGTH_LONG).show();}
                finish();
            }).setNegativeButton("キャンセル",(d,w)->finish()).setOnCancelListener(d->finish()).show();
    }
}
