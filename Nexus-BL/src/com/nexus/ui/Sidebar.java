package com.nexus.ui;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

/** Compact runtime menu. Game actions stay in MainActivity. */
public final class Sidebar {
    public static final int MODS=1, TEXTURES=2, CAPTURE=3, SETTINGS=4, INSERT=5, RECORD=6;
    private static final int CLOSE=7, LOGO=8;
    private static final int LIME=0xffbcfa78, WHITE=0xfff1f5fa, INK=0xff14201b;

    private final Activity host;
    private final Dialog dialog;
    private final DialogInterface.OnClickListener listener;
    private final LinearLayout list;

    public static Dialog create(Activity host, boolean safe, boolean insert, boolean recorder,
                                boolean recording, DialogInterface.OnClickListener listener) {
        Sidebar menu = new Sidebar(host, safe, listener);
        menu.add(MODS, "Mods");
        menu.add(TEXTURES, "Texturas");
        menu.add(CAPTURE, "Captura");
        if (recorder) menu.add(RECORD, recording ? "Detener" : "Grabar");
        if (insert) menu.add(INSERT, "Texto");
        menu.add(SETTINGS, "Ajustes");
        return menu.dialog;
    }

    private Sidebar(Activity activity, boolean safe, DialogInterface.OnClickListener callback) {
        host = activity;
        listener = callback;
        dialog = new Dialog(host, android.R.style.Theme_Translucent_NoTitleBar);
        Window w = dialog.getWindow();
        w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        w.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        w.setDimAmount(.28f);
        w.getDecorView().setSystemUiVisibility(host.getWindow().getDecorView().getSystemUiVisibility());
        WindowManager.LayoutParams lp = w.getAttributes();
        lp.x = dp(14);
        w.setAttributes(lp);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout panel = new LinearLayout(host);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(shape(host, 0xfa101820, 22));
        panel.setPadding(dp(12), dp(5), dp(12), dp(12));
        LinearLayout header = new LinearLayout(host);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8),0,0,0);
        ImageView logo = new ImageView(host);
        logo.setImageDrawable(new Glyph(LOGO, safe ? 0xffff957b : LIME));
        header.addView(logo,dp(25),dp(25));
        TextView title = new TextView(host);
        title.setText(safe ? "Modo seguro" : "Nexus");
        title.setTextColor(WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextSize(safe ? 15 : 20);
        title.setPadding(dp(9),0,0,0);
        header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        ImageButton close = new ImageButton(host);
        close.setContentDescription("Cerrar");
        close.setBackground(states(host,0,0xff35404a));
        close.setImageDrawable(new Glyph(CLOSE,WHITE));
        close.setPadding(dp(13),dp(13),dp(13),dp(13));
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dialog.dismiss(); }
        });
        header.addView(close,dp(48),dp(48));
        panel.addView(header,-1,dp(54));
        header.setOnTouchListener(new View.OnTouchListener(){
            float startX,startY; int left,top;
            public boolean onTouch(View v,MotionEvent e){
                Window window=dialog.getWindow();
                WindowManager.LayoutParams attrs=window.getAttributes();
                View decor=window.getDecorView();
                if(e.getAction()==MotionEvent.ACTION_DOWN){
                    int[] pos=new int[2];decor.getLocationOnScreen(pos);
                    left=pos[0];top=pos[1];startX=e.getRawX();startY=e.getRawY();
                }else if(e.getAction()==MotionEvent.ACTION_MOVE){
                    android.util.DisplayMetrics dm=host.getResources().getDisplayMetrics();
                    attrs.gravity=Gravity.TOP|Gravity.LEFT;
                    attrs.x=Math.max(0,Math.min(dm.widthPixels-decor.getWidth(),left+(int)(e.getRawX()-startX)));
                    attrs.y=Math.max(0,Math.min(dm.heightPixels-decor.getHeight(),top+(int)(e.getRawY()-startY)));
                    window.setAttributes(attrs);
                }
                return true;
            }
        });
        ScrollView scroll = new ScrollView(host);
        list = new LinearLayout(host);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list,-1,-2);
        panel.addView(scroll,-1,-2);
        dialog.setContentView(panel);
        w.setLayout(Math.min(dp(238),host.getResources().getDisplayMetrics().widthPixels-dp(32)),
                    WindowManager.LayoutParams.WRAP_CONTENT);
    }

    private void add(final int action, String label) {
        boolean primary = action == MODS;
        TextView row = new TextView(host);
        row.setText(label);
        row.setTextSize(16);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        row.setTextColor(primary ? INK : WHITE);
        row.setBackground(states(host,primary ? LIME : 0xff202b35,
                                primary ? 0xff96dc4d : 0xff3b4c59));
        row.setPadding(dp(16),0,dp(10),0);
        Glyph icon = new Glyph(action, primary ? INK : WHITE);
        icon.setBounds(0,0,dp(22),dp(22));
        row.setCompoundDrawables(icon,null,null,null);
        row.setCompoundDrawablePadding(dp(14));
        row.setFocusable(true);
        row.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dialog.dismiss();
                listener.onClick(dialog,action);
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1,dp(49));
        params.topMargin = dp(6);
        list.addView(row,params);
    }

    public static void styleButton(ImageButton button, boolean safe) {
        Context context = button.getContext();
        int pad = Math.round(12*context.getResources().getDisplayMetrics().density);
        button.setPadding(pad,pad,pad,pad);
        button.setScaleType(ImageView.ScaleType.FIT_CENTER);
        button.setBackground(states(context,0xe6101820,0xff374453));
        button.setImageDrawable(new Glyph(LOGO,safe ? 0xffff957b : LIME));
        button.setContentDescription("Menú Nexus");
    }

    private int dp(int n) { return Math.round(n*host.getResources().getDisplayMetrics().density); }

    private static GradientDrawable shape(Context c, int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius*c.getResources().getDisplayMetrics().density);
        return d;
    }

    private static Drawable states(Context c, int normal, int pressed) {
        StateListDrawable d = new StateListDrawable();
        d.addState(new int[]{android.R.attr.state_pressed},shape(c,pressed,14));
        d.addState(new int[]{android.R.attr.state_focused},shape(c,pressed,14));
        d.addState(new int[0],shape(c,normal,14));
        return d;
    }

    /** Draw at any density without requiring vector drawable support. */
    static final class Glyph extends Drawable {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int type;
        Glyph(int type,int color) {
            this.type=type;
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.9f);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
        }
        public int getIntrinsicWidth(){return 24;}
        public int getIntrinsicHeight(){return 24;}
        public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        public void setAlpha(int a){p.setAlpha(a);invalidateSelf();}
        public void setColorFilter(ColorFilter f){p.setColorFilter(f);invalidateSelf();}
        public void draw(Canvas c) {
            Rect b=getBounds();
            c.save();
            c.translate(b.left,b.top);
            c.scale(b.width()/24f,b.height()/24f);
            switch(type) {
            case LOGO:
                p.setStrokeWidth(4);
                p.setStrokeCap(Paint.Cap.SQUARE);
                c.drawLine(4,19,4,5,p);
                c.drawLine(4,5,20,19,p);
                c.drawLine(20,19,20,5,p);
                break;
            case CLOSE:
                c.drawLine(6,6,18,18,p); c.drawLine(18,6,6,18,p); break;
            case MODS:
                c.drawRect(3,3,10,10,p); c.drawRect(3,14,10,21,p);
                c.drawRect(14,14,21,21,p);
                c.drawLine(14,6.5f,21,6.5f,p); c.drawLine(17.5f,3,17.5f,10,p); break;
            case TEXTURES:
                c.drawLines(new float[]{2,7,12,2,12,2,22,7,22,7,12,12,12,12,2,7,
                    2,12,12,17,12,17,22,12,2,17,12,22,12,22,22,17},p); break;
            case CAPTURE:
                Path outline=new Path();
                outline.moveTo(2,7);outline.lineTo(8,7);outline.lineTo(10,4);
                outline.lineTo(14,4);outline.lineTo(16,7);outline.lineTo(22,7);
                outline.lineTo(22,20);outline.lineTo(2,20);outline.close();
                c.drawPath(outline,p); c.drawCircle(12,13,3.7f,p); break;
            case SETTINGS:
                c.drawLines(new float[]{3,7,6,7,12,7,21,7,3,17,12,17,18,17,21,17},p);
                c.drawCircle(9,7,3,p); c.drawCircle(15,17,3,p); break;
            case INSERT:
                c.drawLine(4,5,20,5,p); c.drawLine(12,5,12,20,p); break;
            case 9:c.drawLines(new float[]{8,6,2,12,2,12,8,18,16,6,22,12,22,12,16,18,14,3,10,21},p);break;
            case 10:c.drawArc(new RectF(3,3,21,21),30,290,false,p);c.drawLines(new float[]{20,3,20,9,20,9,14,9},p);break;
            case 11:c.drawOval(new RectF(2,5,22,19),p);c.drawCircle(12,12,3,p);break;
            case RECORD: c.drawCircle(12,12,8,p); break;
            }
            c.restore();
        }
    }
}
