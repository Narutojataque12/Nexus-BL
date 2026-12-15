package com.nexus.ui;
import android.app.*;
import android.content.*;
import android.widget.*;
import android.view.*;
import android.net.Uri;
import java.util.*;

public final class Reports {
    private static final LinkedList<String> events=new LinkedList<String>();
    public static synchronized void event(String name){
        if(events.size()>=24)events.removeFirst();
        if(name.matches("[a-zA-Z_]{1,45}"))events.add(name);
    }
    public static void save(Context c,String report){
        if(c==null||report==null||!Engine.prefs(c).getBoolean("errors",true))return;
        StringBuilder b=new StringBuilder();
        for(String line:report.split("\n")){
            String s=line.trim();
            if(s.startsWith("--- Registro"))break;
            if(s.matches(".*(Exception|Error)(:.*)?"))s=s.split(":")[0];
            if(s.matches("[a-zA-Z0-9_.$]+(Exception|Error)|at [a-zA-Z0-9_.$]+[(][a-zA-Z0-9_.$: ]+[)]|#[0-9]+ +pc +[a-fA-F0-9]+ .*")){
                b.append(s.replaceAll("/[^ ]*/","")).append("\n");
            }
            if(b.length()>900)break;
        }
        Engine.prefs(c).edit().putString("failure",new Date()+"\n"+(b.length()==0?"Fallo sin traza compatible":b.toString())).commit();
    }
    static synchronized void clear(Context c){events.clear();Engine.prefs(c).edit().remove("failure").apply();}
    static void preview(Controls.Panel ui,boolean send){
        final Activity a=ui.a;
        SharedPreferences p=Engine.prefs(a);
        String status="Nexus · Android "+android.os.Build.VERSION.RELEASE+"\nMotor "+Engine.version(a)+" · API "+(p.getBoolean("api",false)?"activa":"inactiva")+"\n"+Engine.state.split(":",2)[0]+"\n"+p.getString("last","Sin comprobar");
        final Dialog sheet=new Dialog(a,android.R.style.Theme_Translucent_NoTitleBar);
        Window w=sheet.getWindow();
        w.setBackgroundDrawableResource(android.R.color.transparent);
        w.getDecorView().setSystemUiVisibility(a.getWindow().getDecorView().getSystemUiVisibility());
        w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        w.setDimAmount(.48f);
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN |
                           WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        sheet.setCanceledOnTouchOutside(true);
        LinearLayout panel=ui.box(true,0xff101b26);
        int pad=ui.d(16);
        panel.setPadding(pad,0,pad,pad);
        panel.setFocusableInTouchMode(true);
        LinearLayout head=ui.box(false,0);
        head.addView(ui.icon(8),ui.d(23),ui.d(23));
        TextView title=ui.label(send?"   Informe":"   Diagnóstico",18,ui.white);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        head.addView(title,new LinearLayout.LayoutParams(0,-1,1));
        TextView close=ui.label("×",24,ui.green);
        close.setContentDescription("Cerrar");
        close.setGravity(Gravity.CENTER);
        close.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){sheet.dismiss();}
        });
        head.addView(close,ui.d(48),-1);
        panel.addView(head,-1,ui.d(54));
        String report;
        synchronized(Reports.class){
            report=status+"\n"+p.getString("failure","Sin fallos guardados")+"\nModPE · "+
                (events.isEmpty()?"Sin eventos":events.toString());
        }
        LinearLayout card=ui.box(true,0xff202e3b);
        card.setPadding(pad,ui.d(10),pad,ui.d(10));
        final TextView box=send?new EditText(a):new TextView(a);
        box.setBackground(null);
        box.setPadding(0,0,0,0);
        box.setTextColor(ui.white);
        box.setTextSize(14);
        box.setLineSpacing(ui.d(4),1);
        box.setText(report);
        if(!send)box.setTextIsSelectable(true);
        card.addView(box,-1,-2);
        ScrollView scroll=new ScrollView(a);
        scroll.addView(card);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,-2,1));
        if(send){
            TextView hint=ui.label("Revisa el texto y pégalo en Nexus-BL. Tú decides si publicarlo.",13,0xffaec4da);
            hint.setPadding(0,ui.d(8),0,ui.d(8));
            panel.addView(hint,-1,-2);
            LinearLayout action=ui.box(false,ui.green);
            TextView copy=ui.label("Copiar y abrir GitHub",15,0xff101b26);
            copy.setGravity(Gravity.CENTER);
            copy.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            action.addView(copy,-1,-1);
            panel.addView(action,-1,ui.d(46));
            action.setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){
                    sheet.dismiss();
                    ((ClipboardManager)a.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Nexus",box.getText().toString()));
                    try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/Narutojataque12/Nexus-BL/issues/new?title=Nexus%20-%20Informe%20de%20error")));}
                    catch(ActivityNotFoundException e){Toast.makeText(a,"Informe copiado · No hay navegador",1).show();}
                }
            });
        }
        sheet.setContentView(panel);
        w.setLayout(Math.min(ui.d(360),a.getResources().getDisplayMetrics().widthPixels-2*pad),-2);
        sheet.show();
    }
}
