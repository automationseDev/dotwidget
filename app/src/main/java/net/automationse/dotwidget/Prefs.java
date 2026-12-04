package net.automationse.dotwidget;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.net.Uri;
import java.io.*;

final class Prefs {
    static final String DEFAULT_URL = "https://chatgpt.com/dots";
    static SharedPreferences get(Context c) { return c.getSharedPreferences("dot_widget", Context.MODE_PRIVATE); }
    static String name(Context c) { return get(c).getString("name", "Lunoa"); }
    static String url(Context c) { String u = get(c).getString("url", DEFAULT_URL); return validUrl(u) ? u : DEFAULT_URL; }
    static boolean validUrl(String s) {
        Uri u = Uri.parse(s);
        return "https".equalsIgnoreCase(u.getScheme()) && "chatgpt.com".equalsIgnoreCase(u.getHost()) && u.getUserInfo() == null && (u.getPort() == -1 || u.getPort() == 443);
    }
    static File avatarFile(Context c) { return new File(c.getFilesDir(), "avatar.png"); }
    static Bitmap avatar(Context c) { return BitmapFactory.decodeFile(avatarFile(c).getAbsolutePath()); }
    static void importAvatar(Context c, Uri uri) throws IOException {
        ImageDecoder.Source src = ImageDecoder.createSource(c.getContentResolver(), uri);
        Bitmap raw = ImageDecoder.decodeBitmap(src, (decoder, info, source) -> {
            int w=info.getSize().getWidth(), h=info.getSize().getHeight();
            double scale=Math.min(1.0, 512.0/Math.max(w,h));
            decoder.setTargetSize(Math.max(1,(int)(w*scale)),Math.max(1,(int)(h*scale)));
            decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
        });
        if(raw==null) throw new IOException("画像を読み込めません");
        saveBitmap(raw,avatarFile(c));
    }
    static File candidateFile(Context c){return new File(c.getFilesDir(),"notification_avatar_candidate.png");}
    static Bitmap candidate(Context c){return BitmapFactory.decodeFile(candidateFile(c).getAbsolutePath());}
    static void clearCandidate(Context c){new android.util.AtomicFile(candidateFile(c)).delete();}
    static void saveBitmap(Bitmap raw, File destination) throws IOException {
        int d=Math.min(raw.getWidth(),raw.getHeight());
        Bitmap out=Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(out);
        Path path=new Path(); path.addCircle(96,96,96,Path.Direction.CW); canvas.clipPath(path);
        int x=(raw.getWidth()-d)/2, y=(raw.getHeight()-d)/2;
        canvas.drawBitmap(raw,new Rect(x,y,x+d,y+d),new Rect(0,0,192,192),new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG));
        android.util.AtomicFile file=new android.util.AtomicFile(destination);
        FileOutputStream stream=file.startWrite();
        try { if(!out.compress(Bitmap.CompressFormat.PNG,100,stream)) throw new IOException("保存失敗"); file.finishWrite(stream); }
        catch(IOException|RuntimeException e){ file.failWrite(stream); throw e; }
    }
    static void clearNotice(Context c){ get(c).edit().remove("notice").remove("notice_at").apply(); }
}
