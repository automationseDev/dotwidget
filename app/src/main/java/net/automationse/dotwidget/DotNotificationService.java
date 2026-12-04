package net.automationse.dotwidget;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.*;
import android.os.Bundle;
import android.service.notification.*;
import java.util.Locale;

public class DotNotificationService extends NotificationListenerService {
    static boolean hasAccess(Context c) {
        return c.getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(c,DotNotificationService.class));
    }
    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        if(!"com.openai.chatgpt".equals(sbn.getPackageName()) || !Prefs.get(this).getBoolean("notices",false)) return;
        Notification n=sbn.getNotification();
        if((n.flags & Notification.FLAG_GROUP_SUMMARY)!=0 || n.extras==null) return;
        Bundle e=n.extras;
        String title=str(e.getCharSequence(Notification.EXTRA_TITLE));
        String body=str(e.getCharSequence(Notification.EXTRA_BIG_TEXT));
        if(body.isEmpty()) body=str(e.getCharSequence(Notification.EXTRA_TEXT));
        String match=Prefs.get(this).getString("match",Prefs.name(this)).trim();
        if(match.isEmpty() || !(title+"\n"+body).toLowerCase(Locale.ROOT).contains(match.toLowerCase(Locale.ROOT))) return;
        String text=(title+(body.isEmpty()?"":"："+body)).trim();
        if(text.isEmpty()) return;
        if(text.length()>300)text=text.substring(0,300);
        Prefs.get(this).edit().putString("notice",text).putLong("notice_at",sbn.getPostTime()).apply();
        WidgetBase.refresh(this);
    }
    @Override public void onListenerConnected(){ WidgetBase.refresh(this); }
    @Override public void onListenerDisconnected(){ Prefs.clearNotice(this); WidgetBase.refresh(this); }
    private static String str(CharSequence s){return s==null?"":s.toString();}
}
