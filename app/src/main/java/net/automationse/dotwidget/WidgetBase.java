package net.automationse.dotwidget;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.RemoteViews;
import java.text.DateFormat;
import java.util.Date;

public abstract class WidgetBase extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { for(int id:ids) render(c,m,id); }
    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle opts) { render(c,m,id); }
    static void refresh(Context c) {
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        for(Class<?> provider:new Class<?>[]{MiniWidget.class,CompactWidget.class,DashboardWidget.class})
            for(int id:m.getAppWidgetIds(new ComponentName(c,provider))) render(c,m,id);
    }
    static void render(Context c, AppWidgetManager m, int id) {
        Bundle b=m.getAppWidgetOptions(id);
        int w=b.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,0), h=b.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,0);
        AppWidgetProviderInfo info=m.getAppWidgetInfo(id);
        int type=w>=220&&h>=100?2:w>=100&&h>=100?1:0;
        if(w<=0||h<=0) type=info!=null&&info.provider.getClassName().equals(DashboardWidget.class.getName())?2:info!=null&&info.provider.getClassName().equals(CompactWidget.class.getName())?1:0;
        RemoteViews v=new RemoteViews(c.getPackageName(),type==2?R.layout.widget_dashboard:type==1?R.layout.widget_compact:R.layout.widget_mini);
        String theme=Prefs.get(c).getString("theme","violet");
        int bg=R.drawable.bg_violet;
        switch(theme){case "midnight":bg=R.drawable.bg_midnight;break;case "rose":bg=R.drawable.bg_rose;break;case "light":bg=R.drawable.bg_light;break;}
        boolean light="light".equals(theme);
        int fg=Color.parseColor(light?"#28233C":"#FFFFFF"), accent=Color.parseColor(light?"#55438B":"#C5B5FF");
        v.setInt(R.id.root,"setBackgroundResource",bg);
        v.setTextViewText(R.id.name,Prefs.name(c)); v.setTextColor(R.id.name,fg);
        Bitmap bitmap=Prefs.avatar(c);
        if(bitmap!=null) v.setImageViewBitmap(R.id.avatar,bitmap); else v.setImageViewResource(R.id.avatar,R.drawable.orb);
        PendingIntent open=PendingIntent.getActivity(c,id,new Intent(c,OpenDotActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        PendingIntent settings=PendingIntent.getActivity(c,id,new Intent(c,SettingsActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.root,open); v.setOnClickPendingIntent(R.id.avatar,open);
        if(type>=1){v.setTextColor(R.id.chat,accent);v.setTextColor(R.id.settings,accent);v.setOnClickPendingIntent(R.id.chat,open);v.setOnClickPendingIntent(R.id.settings,settings);}
        if(type==2){
            v.setTextColor(R.id.subtitle,accent);v.setTextColor(R.id.notice,fg);
            boolean enabled=Prefs.get(c).getBoolean("notices",false) && DotNotificationService.hasAccess(c);
            String notice=enabled?Prefs.get(c).getString("notice",""):"";
            long time=Prefs.get(c).getLong("notice_at",0);
            v.setTextViewText(R.id.notice,notice.isEmpty()?(enabled?"新しい通知を待っています":"タップして会話を開く"):DateFormat.getDateTimeInstance(DateFormat.SHORT,DateFormat.SHORT).format(new Date(time))+"  "+notice);
            v.setOnClickPendingIntent(R.id.notice,open);
        }
        m.updateAppWidget(id,v);
    }
}
