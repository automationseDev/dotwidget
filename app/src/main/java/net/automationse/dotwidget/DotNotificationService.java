package net.automationse.dotwidget;
import android.app.Notification;
import android.app.Person;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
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
        if(!"com.openai.chatgpt".equals(sbn.getPackageName())) return;
        boolean preview=Prefs.get(this).getBoolean("notices",false);
        boolean capture=Prefs.get(this).getBoolean("avatar_capture",false);
        if(!preview&&!capture)return;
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
        if(preview)Prefs.get(this).edit().putString("notice",text).putLong("notice_at",sbn.getPostTime()).apply();
        if(capture)captureCandidate(n,match);
        WidgetBase.refresh(this);
    }
    private void captureCandidate(Notification n,String match){
        try{
            Icon icon=null;
            if(android.os.Build.VERSION.SDK_INT>=30){
                for(Notification.MessagingStyle.Message message:Notification.MessagingStyle.Message.getMessagesFromBundleArray(n.extras.getParcelableArray(Notification.EXTRA_MESSAGES))){
                    Person sender=message.getSenderPerson();
                    if(sender!=null && sender.getName()!=null && sender.getName().toString().toLowerCase(Locale.ROOT).contains(match.toLowerCase(Locale.ROOT)) && sender.getIcon()!=null)icon=sender.getIcon();
                }
            }
            if(icon==null)icon=n.getLargeIcon();
            if(icon==null)return;
            Drawable image=icon.loadDrawable(this);
            if(image==null)return;
            Bitmap bitmap=Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888);
            Canvas canvas=new Canvas(bitmap);
            int w=image.getIntrinsicWidth(),h=image.getIntrinsicHeight();
            if(w>0&&h>0){
                float scale=Math.min(192f/w,192f/h);
                int dw=Math.max(1,Math.round(w*scale)),dh=Math.max(1,Math.round(h*scale));
                image.setBounds((192-dw)/2,(192-dh)/2,(192+dw)/2,(192+dh)/2);
            }else image.setBounds(0,0,192,192);
            image.draw(canvas);
            Prefs.saveBitmap(bitmap,Prefs.candidateFile(this));
        }catch(Exception ignored){/* No usable image in this notification. */}
    }
    @Override public void onListenerConnected(){ WidgetBase.refresh(this); }
    @Override public void onListenerDisconnected(){ Prefs.clearNotice(this); Prefs.clearCandidate(this); WidgetBase.refresh(this); }
    private static String str(CharSequence s){return s==null?"":s.toString();}
}
