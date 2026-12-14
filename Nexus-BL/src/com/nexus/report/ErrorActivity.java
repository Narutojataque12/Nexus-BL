package com.nexus.report;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Dialog-style screen with a crash report. Runs in its own process. */
public final class ErrorActivity extends Activity {
	static final String EXTRA_REPORT = "nexus.report";

	@Override
	protected void onCreate(Bundle state) {
		super.onCreate(state);
		setTitle("Nexus: ocurrio un error");
		setFinishOnTouchOutside(false);
		final String report = getIntent().getStringExtra(EXTRA_REPORT);

		LinearLayout root = new LinearLayout(this);
		root.setOrientation(LinearLayout.VERTICAL);
		int pad = (int) (12 * getResources().getDisplayMetrics().density);
		root.setPadding(pad, pad, pad, pad);

		TextView text = new TextView(this);
		text.setText(report);
		text.setTextSize(11);
		text.setTypeface(Typeface.MONOSPACE);
		text.setTextIsSelectable(true);
		ScrollView scroll = new ScrollView(this);
		scroll.addView(text);
		root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

		LinearLayout buttons = new LinearLayout(this);
		addButton(buttons, "Copiar informe", new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
				clipboard.setPrimaryClip(ClipData.newPlainText("Informe de Nexus", report));
				Toast.makeText(ErrorActivity.this, "Informe copiado", Toast.LENGTH_SHORT).show();
			}
		});
		addButton(buttons, "Cerrar", new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				finish();
			}
		});
		root.addView(buttons);

		setContentView(root);
		getWindow().setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.92),
				(int) (getResources().getDisplayMetrics().heightPixels * 0.85));
	}

	private void addButton(LinearLayout parent, String label, View.OnClickListener listener) {
		Button button = new Button(this);
		button.setText(label);
		button.setOnClickListener(listener);
		parent.addView(button, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
	}
}
