
package com.example.kannadacartoon;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.view.View;
import android.widget.*;
import android.graphics.Typeface;
import java.util.Locale;

public class MainActivity extends Activity {

    TextToSpeech tts;
    EditText storyInput;
    CartoonView cartoon;
    boolean speaking = false;
    int videoFormat = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16,16,16,16);
        layout.setBackgroundColor(Color.rgb(245,245,255));

        TextView title = new TextView(this);
        title.setText("🎬 Kannada AI Cartoon Maker");
        title.setTextSize(23);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.BLACK);
        layout.addView(title);

        storyInput = new EditText(this);
        storyInput.setHint("ನಿಮ್ಮ ಕನ್ನಡ ಕಥೆಯನ್ನು ಇಲ್ಲಿ ಬರೆಯಿರಿ...");
        storyInput.setTextSize(18);
        storyInput.setMinLines(4);
        storyInput.setGravity(48);
        layout.addView(storyInput);

        cartoon = new CartoonView();
        layout.addView(cartoon,
            new LinearLayout.LayoutParams(
                -1, 350));

        Button speak = new Button(this);
        speak.setText("▶ ಮಾತನಾಡು (Speak)");
        layout.addView(speak);

        Button format = new Button(this);
        format.setText("16:9 / 9:16 Format");
        layout.addView(format);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("kn", "IN"));
                tts.setPitch(1.15f);
                tts.setSpeechRate(0.9f);
            }
        });

        speak.setOnClickListener(v -> {
            String story = storyInput.getText().toString();

            if (!story.trim().isEmpty()) {
                speaking = true;
                cartoon.invalidate();

                tts.speak(story,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "KANNADA_STORY");

                new android.os.Handler().postDelayed(
                    () -> {
                        speaking = false;
                        cartoon.invalidate();
                    }, 15000);
            } else {
                Toast.makeText(this,
                    "ಮೊದಲು ಕಥೆ ಬರೆಯಿರಿ",
                    Toast.LENGTH_SHORT).show();
            }
        });

        format.setOnClickListener(v -> {
            videoFormat = 1 - videoFormat;
            Toast.makeText(this,
                videoFormat == 0 ? "16:9 Format" : "9:16 Format",
                Toast.LENGTH_SHORT).show();
        });

        setContentView(layout);
    }

    class CartoonView extends View {
        Paint p = new Paint(3);

        CartoonView() {
            super(MainActivity.this);
        }

        void drawCircle(Canvas c, float x, float y,
                        float r, int color) {
            p.setColor(color);
            c.drawCircle(x,y,r,p);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            float w = getWidth();
            float h = getHeight();

            c.drawColor(Color.rgb(180,225,255));

            drawCircle(c,w/2,h*0.48f,95,
                Color.rgb(255,210,160));

            // Hair
            drawCircle(c,w/2,h*0.29f,100,
                Color.rgb(65,30,20));

            // Face
            drawCircle(c,w/2,h*0.40f,72,
                Color.rgb(255,210,160));

            // Eyes
            drawCircle(c,w/2-27,h*0.39f,7,Color.BLACK);
            drawCircle(c,w/2+27,h*0.39f,7,Color.BLACK);

            // Smile / Talking mouth
            p.setColor(Color.rgb(180,30,50));

            if (speaking) {
                c.drawOval(w/2-12,h*0.45f,
                    w/2+12,h*0.49f,p);
            } else {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(4);
                c.drawArc(w/2-18,h*0.43f,
                    w/2+18,h*0.48f,
                    0,180,false,p);
                p.setStyle(Paint.Style.FILL);
            }

            // Body
            p.setColor(Color.MAGENTA);
            c.drawRoundRect(w/2-65,h*0.57f,
                w/2+65,h*0.95f,30,30,p);

            p.setColor(Color.BLACK);
            p.setTextSize(20);
            c.drawText("Kannada Cartoon",20,h-15,p);

            if (speaking) {
                postInvalidateDelayed(200);
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
