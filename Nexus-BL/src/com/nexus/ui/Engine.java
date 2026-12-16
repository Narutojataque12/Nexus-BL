package com.nexus.ui;

import android.content.*;
import android.util.Log;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import org.json.*;
import net.zhuoweizhang.mcpelauncher.ScriptManager;

public final class Engine {
    static final String BASE="0.3.1";
    static final String REPO="Narutojataque12/Nexus-Minecraft-PE";
    static volatile String state="Sin cargar";
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("nexus",0);}
    static boolean candidate(Context c){return "com.nexus.candidate".equals(c.getPackageName());}
    static String version(Context c){
        return candidate(c) ? "1.0.0-rc.1" : prefs(c).getString("version",BASE);
    }
    static String name(String v){return "Nexus_V"+v+".js";}
    public static void load(Context c){
        if(!prefs(c).getBoolean("api",false))return;
        String v=version(c);
        try {
            InputStream in=(candidate(c)||v.equals(BASE))?c.getAssets().open(name(v)):c.openFileInput(name(v));
            try {ScriptManager.loadScript(new InputStreamReader(in,"UTF-8"),name(v));}
            finally {in.close();}
            state="Cargado "+v;
        } catch(Exception e){state="Error "+e;Log.e("Nexus",state,e);}
    }
    static byte[] read(String url)throws Exception{
        HttpURLConnection h=(HttpURLConnection)new URL(url).openConnection();
        h.setRequestProperty("User-Agent","Nexus-Android");
        h.setConnectTimeout(8000);h.setReadTimeout(12000);
        try{
            InputStream in=h.getInputStream();
            ByteArrayOutputStream data=new ByteArrayOutputStream();
            byte[] buf=new byte[8192];int n;
            while((n=in.read(buf))!=-1){
                if(data.size()+n>2097152)throw new IOException("Archivo demasiado grande");
                data.write(buf,0,n);
            }
            return data.toByteArray();
        }finally{h.disconnect();}
    }
    static int compare(String a,String b){
        String[] x=a.split("[.]"),y=b.split("[.]");
        for(int i=0;i<3;i++){
            int d=Integer.parseInt(x[i])-Integer.parseInt(y[i]);
            if(d!=0)return d;
        }
        return 0;
    }
    static synchronized String update(Context c,boolean manual)throws Exception{
        JSONArray list=new JSONArray(new String(read("https://api.github.com/repos/"+REPO+"/contents/engine?ref=main"),"UTF-8"));
        String best=version(c),sha="";
        for(int i=0;i<list.length();i++){
            JSONObject obj=list.getJSONObject(i);
            String file=obj.getString("name");
            if(!file.matches("Nexus_V[0-9]{1,5}[.][0-9]{1,5}[.][0-9]{1,5}[.]js"))continue;
            String v=file.substring(7,file.length()-3);
            if(compare(v,best)>0){best=v;sha=obj.getString("sha");}
        }
        if(sha.isEmpty())return "Al día · "+best;
        byte[] data=read("https://raw.githubusercontent.com/"+REPO+"/main/engine/"+name(best));
        MessageDigest md=MessageDigest.getInstance("SHA-1");
        md.update(("blob "+data.length+"\0").getBytes("UTF-8"));
        StringBuilder hash=new StringBuilder();
        for(byte b:md.digest(data))hash.append(String.format(java.util.Locale.US,"%02x",b&255));
        if(!sha.equals(hash.toString())||data.length==0)throw new IOException("Verificación fallida");
        File tmp=File.createTempFile("nexus",".tmp",c.getFilesDir());
        FileOutputStream out=new FileOutputStream(tmp);
        try{out.write(data);}finally{out.close();}
        if(!tmp.renameTo(new File(c.getFilesDir(),name(best))))throw new IOException("No se pudo guardar");
        if(!manual&&!prefs(c).getBoolean("auto",true))return "Actualizaciones pausadas";
        prefs(c).edit().putString("version",best).apply();
        return "Listo · "+best+" · Reinicia Nexus";
    }
    public static void check(final Context c,final boolean manual){
        if(candidate(c))return;
        if(!manual&&(!prefs(c).getBoolean("api",false)||!prefs(c).getBoolean("auto",true)))return;
        new Thread(new Runnable(){public void run(){
            String msg;
            try{msg=update(c,manual);}catch(Exception e){msg="Sin actualizar · "+e.getClass().getSimpleName();}
            prefs(c).edit().putString("last",msg).apply();
            final String result=msg;
            if(manual||msg.startsWith("Listo"))new android.os.Handler(c.getMainLooper()).post(new Runnable(){
                public void run(){android.widget.Toast.makeText(c,result,1).show();}
            });
        }},"NexusUpdate").start();
    }
}
