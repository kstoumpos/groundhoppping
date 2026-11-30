package gr.groundhoppping.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;

public class OnboardingActivity extends AppCompatActivity {

    private static final int PAGE_COUNT = 3;

    private ViewPager2 pager;
    private LinearLayout dotsContainer;
    private MaterialButton nextButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        pager = findViewById(R.id.pager);
        dotsContainer = findViewById(R.id.dots_container);
        nextButton = findViewById(R.id.btn_next);

        pager.setAdapter(new OnboardingPagerAdapter(this));
        buildDots();
        updateDots(0);
        updateNextButton(0);

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateDots(position);
                updateNextButton(position);
            }
        });

        findViewById(R.id.txt_skip).setOnClickListener(v -> goToHome());

        nextButton.setOnClickListener(v -> {
            int current = pager.getCurrentItem();
            if (current < PAGE_COUNT - 1) {
                pager.setCurrentItem(current + 1);
            } else {
                goToHome();
            }
        });
    }

    private void buildDots() {
        dotsContainer.removeAllViews();
        for (int i = 0; i < PAGE_COUNT; i++) {
            android.widget.ImageView dot = new android.widget.ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i != PAGE_COUNT - 1) {
                params.rightMargin = dpToPx(8);
            }
            dot.setLayoutParams(params);
            dotsContainer.addView(dot);
        }
    }

    private void updateDots(int activePosition) {
        for (int i = 0; i < dotsContainer.getChildCount(); i++) {
            android.widget.ImageView dot = (android.widget.ImageView) dotsContainer.getChildAt(i);
            dot.setImageResource(i == activePosition ? R.drawable.dot_active : R.drawable.dot_inactive);
        }
    }

    private void updateNextButton(int position) {
        if (position == PAGE_COUNT - 1) {
            nextButton.setText(R.string.onboarding_get_started);
        } else {
            nextButton.setText(R.string.onboarding_next);
        }
    }

    private void goToHome() {
        startActivity(new Intent(OnboardingActivity.this, MainActivity.class));
        finish();
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}
