package gr.groundhoppping.app;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class OnboardingPagerAdapter extends FragmentStateAdapter {

    private static final int PAGE_COUNT = 3;

    public OnboardingPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return OnboardingPageFragment.newInstance(
                        R.drawable.ic_radar,
                        R.color.brand_orange,
                        R.color.brand_orange_tint,
                        R.string.onboarding1_headline,
                        R.string.onboarding1_description);
            case 1:
                return OnboardingPageFragment.newInstance(
                        R.drawable.ic_shield_check,
                        R.color.brand_green,
                        R.color.brand_green_tint,
                        R.string.onboarding2_headline,
                        R.string.onboarding2_description);
            default:
                return OnboardingPageFragment.newInstance(
                        R.drawable.ic_people,
                        R.color.brand_green,
                        R.color.brand_green_tint,
                        R.string.onboarding3_headline,
                        R.string.onboarding3_description);
        }
    }

    @Override
    public int getItemCount() {
        return PAGE_COUNT;
    }
}
