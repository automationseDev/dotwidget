package net.automationse.dotwidget;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

public class OpenDotActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        open(this);
        finish();
    }
    static void open(Context c) {
        Uri uri=Uri.parse(Prefs.url(c));
        String mode=Prefs.get(c).getString("mode","app");
        if("launch".equals(mode)) {
            Intent launcher=c.getPackageManager().getLaunchIntentForPackage("com.openai.chatgpt");
            if(launcher!=null) try { c.startActivity(launcher); return; } catch(ActivityNotFoundException|SecurityException ignored) {}
        }
        if(!"web".equals(mode)) {
            Intent app=new Intent(Intent.ACTION_VIEW,uri).setPackage("com.openai.chatgpt");
            try { c.startActivity(app); return; } catch(ActivityNotFoundException|SecurityException ignored) {}
        }
        try {
            Intent web=new Intent(Intent.ACTION_VIEW,uri).addCategory(Intent.CATEGORY_BROWSABLE);
            c.startActivity(web);
        } catch(ActivityNotFoundException|SecurityException e) {
            Toast.makeText(c,"ChatGPTアプリまたはブラウザをインストールしてください",Toast.LENGTH_LONG).show();
        }
    }
}
