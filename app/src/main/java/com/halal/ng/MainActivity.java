package com.halal.ng;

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
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextWake, editTextGoal;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";
    // recommendation: 8hr waking window, 200ml per drink, equal spacing
    private static final int WAKING_HOURS = 16;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextWake = findViewById(R.id.editTextWake);
        editTextGoal = findViewById(R.id.editTextGoal);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateNextDrinkTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateNextDrinkTime() {
        String wakeStr = editTextWake.getText().toString().trim();
        String goalStr = editTextGoal.getText().toString().trim();

        if (wakeStr.isEmpty() || goalStr.isEmpty()) {
            Toast.makeText(this, "Enter both wake time and water goal.", Toast.LENGTH_SHORT).show();
            return;
        }

        int goalMl;
        try {
            goalMl = Integer.parseInt(goalStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid number for water goal.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (goalMl <= 0) {
            resultText = "Daily water goal must be positive.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        // We'll recommend taking a drink every (wakingMinutes / numDrinks) minutes
        // numDrinks: goalMl/200ml (usual glass)
        int numDrinks = Math.max(1, goalMl / 200);
        int wakingMinutes = WAKING_HOURS * 60;
        int interval = wakingMinutes / numDrinks;

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
        try {
            Date wake = sdf.parse(wakeStr);
            if (wake == null) throw new ParseException("", 0);

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(wake);
            calendar.add(Calendar.MINUTE, interval);

            String nextDrinkTime = String.format(Locale.US, "%02d:%02d",
                    calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));

            resultText = "Next drink: " + nextDrinkTime + "\nInterval: every " + interval + " min (" + numDrinks + " drinks/day)";
            textResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (ParseException e) {
            Toast.makeText(this, "Enter wake time in HH:mm format.", Toast.LENGTH_SHORT).show();
            resultText = "Invalid time format. Use HH:mm";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("HydroClockX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextWake.setText("");
        editTextGoal.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}