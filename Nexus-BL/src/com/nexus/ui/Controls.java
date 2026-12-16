package com.nexus.ui;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import net.zhuoweizhang.mcpelauncher.Utils;

public final class Controls {
    static int dp(Context c,int v){return Math.round(c.getResources().getDisplayMetrics().density*v);}
    public static void move(final PopupWindow pop,final View root,final View button){
        final Context c=button.getContext();
        final SharedPreferences p=Engine.prefs(c);
        final int size=dp(c,48);
        final int w=c.getResources().getDisplayMetrics().widthPixels-size;
        final int h=c.getResources().getDisplayMetrics().heightPixels-size;
        pop.setWidth(size);pop.setHeight(size);
        pop.showAtLocation(root,Gravity.TOP|Gravity.LEFT,Math.min(w,p.getInt("x",w-dp(c,18))),Math.min(h,p.getInt("y",dp(c,12))));
        button.setOnTouchListener(new View.OnTouchListener(){
            float sx,sy;int x,y;boolean dragged;
            public boolean onTouch(View v,MotionEvent e){
                float a=e.getRawX(),b=e.getRawY();
                switch(e.getActionMasked()){
                case 0:sx=a;sy=b;dragged=false;v.setPressed(true);break;
                case 2:
                    if(!dragged&&Math.hypot(a-sx,b-sy)<dp(c,6))break;
                    dragged=true;v.setPressed(false);
                    x=Math.max(0,Math.min(w,(int)a-size/2));
                    y=Math.max(0,Math.min(h,(int)b-size/2));
                    pop.update(x,y,-1,-1);break;
                case 1:
                    v.setPressed(false);
                    if(dragged)p.edit().putInt("x",x).putInt("y",y).apply();
                    else if(p.getBoolean("hidden",false))hide(v,false);
                    else v.performClick();
                    break;
                default:v.setPressed(false);
                }
                return true;
            }
        });
        hide(button,p.getBoolean("hidden",false));
    }
    static void hide(View v,boolean on){
        Engine.prefs(v.getContext()).edit().putBoolean("hidden",on).apply();
        v.setAlpha(on?0f:1f);
        v.setContentDescription(on?"Mostrar Nexus":"Menú Nexus");
        if(on)Toast.makeText(v.getContext(),"Toca la misma zona para mostrar la N",0).show();
    }

    public static void settings(final Activity a,final View button,boolean debug){
        new Panel(a,button,debug);
    }
    static class Panel {
        final Activity a;
        final View button;
        final Dialog dialog;
        final SharedPreferences p,game;
        final LinearLayout group;
        final int green=0xffbcfa78,white=0xffedf4fc;
        int d(int n){return dp(a,n);}
        LinearLayout box(boolean vertical,int color){
            LinearLayout l=new LinearLayout(a);
            l.setOrientation(vertical?1:0);l.setGravity(Gravity.CENTER_VERTICAL);
            android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
            bg.setColor(color);bg.setCornerRadius(d(17));l.setBackground(bg);return l;
        }
        TextView label(String text,int size,int color){
            TextView t=new TextView(a);t.setText(text);t.setTextSize(size);t.setTextColor(color);
            t.setGravity(Gravity.CENTER_VERTICAL);return t;
        }
        ImageView icon(int id){
            ImageView i=new ImageView(a);i.setImageDrawable(new Sidebar.Glyph(id,green));
            i.setScaleType(ImageView.ScaleType.FIT_CENTER);return i;
        }
        Panel(Activity activity,View n,boolean debug){
            a=activity;button=n;p=Engine.prefs(a);game=Utils.getPrefs(0);
            dialog=new Dialog(a,android.R.style.Theme_Translucent_NoTitleBar);
            Window w=dialog.getWindow();
            w.setBackgroundDrawableResource(android.R.color.transparent);
            w.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setDimAmount(.3f);
            w.getDecorView().setSystemUiVisibility(a.getWindow().getDecorView().getSystemUiVisibility());
            WindowManager.LayoutParams attr=w.getAttributes();attr.x=d(12);w.setAttributes(attr);
            dialog.setCanceledOnTouchOutside(true);
            LinearLayout panel=box(true,0xff101b26);panel.setPadding(d(14),0,d(14),0);
            LinearLayout head=box(false,0);
            if(!debug)head.addView(icon(8),d(24),d(24));
            TextView title=label(debug?"Debugging":"  Nexus",17,white);title.setTypeface(Typeface.DEFAULT_BOLD);
            head.addView(title,new LinearLayout.LayoutParams(0,-1,1));
            if(!debug)head.addView(label("Motor v"+Engine.version(a),12,0xffabc0d4));
            head.addView(action(debug?"‹":"×",debug?9:8),d(46),-1);
            panel.addView(head,-1,d(50));
            ScrollView scroll=new ScrollView(a);
            group=box(true,0xff202e3b);scroll.addView(group);
            panel.addView(scroll,new LinearLayout.LayoutParams(-1,-2,1));
            LinearLayout foot=box(false,0);
            if(!debug){
                row("ModPE",1,1);
                row("Nexus API\nExperimental",2,9);
                if(!Engine.candidate(a))row("Autoactualizar",3,10);
                row("Mostrar N",4,11);
                if(!Engine.candidate(a))foot.addView(action("↻  Buscar versión",0),new LinearLayout.LayoutParams(0,-1,1));
                foot.addView(action("›_  Debugging   ›",1),new LinearLayout.LayoutParams(0,-1,1));
            }else{
                row("Registro ModPE\nAnota llamadas sin el chat",5,9);
                row("Guardar errores\nÚltimo fallo en este teléfono",6,1);
                row("Estado del motor",7,4);
                row("Ver informe y enviar a GitHub",10,9);
                row("Borrar registros locales",11,7);
                row("Restablecer posición de N",12,11);
                if(!Engine.candidate(a))foot.addView(action("Restaurar motor",2),-1,-1);
            }
            panel.addView(foot,-1,d(48));
            dialog.setContentView(panel);
            w.setLayout(Math.min(d(372),a.getResources().getDisplayMetrics().widthPixels-d(32)),-2);
            dialog.show();
        }
        TextView action(String text,final int id){
            TextView t=label(text,id==8||id==9?24:14,green);
            t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                dialog.dismiss();
                if(id==9||id==1)settings(a,button,id==1);
                if(id==0)Engine.check(a.getApplicationContext(),true);
                if(id==2){p.edit().remove("version").putBoolean("auto",false).putString("last","Base restaurada").apply();toast("Motor base · Reinicia Nexus");}
            }});return t;
        }
        void toast(String t){Toast.makeText(a,t,0).show();}
        void row(String text,final int id,int glyph){
            if(group.getChildCount()>0){View line=new View(a);line.setBackgroundColor(0xff33414f);group.addView(line,-1,1);}
            LinearLayout l=box(false,0);l.setPadding(d(13),0,d(13),0);
            l.addView(icon(glyph),d(19),d(19));
            TextView t=label(text,15,white);t.setPadding(d(12),0,0,0);
            int split=text.indexOf('\n');
            if(split>0){
                android.text.SpannableString ss=new android.text.SpannableString(text);
                ss.setSpan(new android.text.style.RelativeSizeSpan(.77f),split,text.length(),0);
                ss.setSpan(new android.text.style.ForegroundColorSpan(0xffaec4da),split,text.length(),0);
                t.setText(ss);
            }
            l.addView(t,new LinearLayout.LayoutParams(0,-2,1));
            final String key=new String[]{"","zz_script_enable","api","auto","hidden","trace","errors"}[id<7?id:0];
            final SharedPreferences pref=id==1?game:p;
            final Toggle sw=new Toggle(a);
            sw.on=pref.getBoolean(key,id==1||id==3||id==6)^(id==4);
            if(id<7)l.addView(sw,d(38),d(22));else l.addView(label("›",22,green));
            l.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                if(id<7){
                    sw.on=!sw.on;sw.invalidate();
                    pref.edit().putBoolean(key,sw.on^(id==4)).apply();
                    if(id==4)hide(button,!sw.on);
                    if(id==2&&sw.on)game.edit().putBoolean("zz_script_enable",true).apply();
                    if(id==1&&!sw.on)p.edit().putBoolean("api",false).apply();
                    if(id<=2){dialog.dismiss();toast("Reinicia Nexus para aplicar");}
                }else if(id==7||id==10)Reports.preview(Panel.this,id==10);
                else if(id==11){Reports.clear(a);toast("Registros borrados");}
                else if(id==12){p.edit().remove("x").remove("y").apply();hide(button,false);toast("Posición inicial al reiniciar");}
            }});
            group.addView(l,-1,d(split>0?56:46));
        }
    }
    static class Toggle extends View{
        boolean on;Paint paint=new Paint(1);
        Toggle(Context c){super(c);}
        protected void onDraw(Canvas c){
            float h=getHeight()/2f,w=getWidth();
            paint.setColor(on?0xffbcfa78:0xff607080);
            c.drawRoundRect(new RectF(0,0,w,h*2),h,h,paint);
            paint.setColor(on?0xff13212a:Color.WHITE);c.drawCircle(on?w-h:h,h,h*.73f,paint);
        }
    }
}
