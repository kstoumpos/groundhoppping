package gr.groundhoppping.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View continueButton = findViewById(R.id.btn_continue);
        continueButton.setOnClickListener(v -> {
            startActivity(new Intent(SplashActivity.this, OnboardingActivity.class));
            finish();
        });
    }
}
