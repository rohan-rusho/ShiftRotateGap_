package com.businessbudie00.budie11;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextDayShiftEnd, editTextNightShiftStart;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textShiftGapResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDayShiftEnd = findViewById(R.id.editTextDayShiftEnd);
        editTextNightShiftStart = findViewById(R.id.editTextNightShiftStart);
        btnCalculate = findViewById(R.id.btnCalculateGap);
        btnCopy = findViewById(R.id.btnCopyGap);
        btnShare = findViewById(R.id.btnShareGap);
        btnReset = findViewById(R.id.btnResetGap);
        resultCard = findViewById(R.id.resultCardShiftRotateGap);
        textShiftGapResult = findViewById(R.id.textShiftRotateGapResult);

        resultCard.setVisibility(View.VISIBLE);
        textShiftGapResult.setText("Gap hours will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateShiftGap());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateShiftGap() {
        String dayEndStr = editTextDayShiftEnd.getText().toString().trim();
        String nightStartStr = editTextNightShiftStart.getText().toString().trim();

        if (dayEndStr.isEmpty() || nightStartStr.isEmpty()) {
            Toast.makeText(this, "Enter both shift times.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float dayEnd = Float.parseFloat(dayEndStr);
            float nightStart = Float.parseFloat(nightStartStr);

            if (dayEnd < 0f || nightStart < 0f || dayEnd > 24f || nightStart > 24f) {
                resultText = "Enter times between 0.0 and 24.0 only.";
            } else {
                float diff = nightStart - dayEnd;
                if (diff < 0) diff += 24f; // rotates to next day, e.g. 22:00 to 06:00
                resultText = "Gap: " + String.format("%.2f", diff) + " hours between shifts.";
            }

            textShiftGapResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Gap:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Gap:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Enter valid numbers (e.g., 18.0, 22.5).";
            textShiftGapResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Gap:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("ShiftRotateGap Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Gap:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextDayShiftEnd.setText("");
        editTextNightShiftStart.setText("");
        resultText = "";
        textShiftGapResult.setText("Gap hours will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}