package com.example.geminiapp;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "GeminiDemo";

    private EditText editPrompt;
    private Button btnSend;
    private ProgressBar progress;
    private TextView txtAnswer;

    private Client client;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editPrompt = findViewById(R.id.editPrompt);
        btnSend = findViewById(R.id.btnSend);
        progress = findViewById(R.id.progress);
        txtAnswer = findViewById(R.id.txtAnswer);

        String apiKey = BuildConfig.GOOGLE_API_KEY;
        if (apiKey == null || apiKey.isEmpty()) {
            Log.w(TAG, "GOOGLE_API_KEY is empty – did you set it in local.properties?");
        } else {
            Log.d(TAG, "Loaded GOOGLE_API_KEY (length=" + apiKey.length() + ")");
        }

        client = Client.builder().apiKey(apiKey).build();

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Log.d(TAG, "Send button clicked");
                generateRandomNerdle();
            }
        });
    }

    private void generateRandomNerdle() {
        progress.setVisibility(View.VISIBLE);
        btnSend.setEnabled(false);
        txtAnswer.setText("");

        final String model = "gemini-2.5-flash";

        // Fixed prompt to Gemini — you can tune this wording
        final String nerdlePrompt =
                "Generate ONE random valid math equation exactly 8 characters long, " +
                        "like in the game Nerdle. " +
                        "Use only digits (0–9) and the symbols + - * / =. " +
                        "The equation must be mathematically correct and balanced. " +
                        "Example format: 91-34=67 or 56/8+1=8 or 12+34=46. " +
                        "Return only the equation, with no extra words.";

        new Thread(new Runnable() {
            @Override public void run() {
                long t0 = System.nanoTime();
                try {
                    GenerateContentResponse response = client.models.generateContent(
                            model,
                            nerdlePrompt,
                            null
                    );
                    long durMs = (System.nanoTime() - t0) / 1_000_000;
                    final String text = response.text();
                    Log.d(TAG, "Response received in " + durMs + " ms");

                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            progress.setVisibility(View.GONE);
                            btnSend.setEnabled(true);
                            txtAnswer.setText(text);
                        }
                    });
                } catch (final Exception e) {
                    final long durMs = (System.nanoTime() - t0) / 1_000_000;
                    Log.e(TAG, "Request failed after " + durMs + " ms: " + e.getMessage(), e);
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            progress.setVisibility(View.GONE);
                            btnSend.setEnabled(true);
                            txtAnswer.setText("שגיאה: " + e.getMessage());
                        }
                    });
                }
            }
        }).start();
    }
}
