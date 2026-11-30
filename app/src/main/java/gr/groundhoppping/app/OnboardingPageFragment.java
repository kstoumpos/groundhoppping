package gr.groundhoppping.app;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

/**
 * One page of the onboarding slider: an accent-tinted icon, a headline and a description.
 * Content is supplied via arguments so the same layout/fragment serves all three slides.
 */
public class OnboardingPageFragment extends Fragment {

    private static final String ARG_ICON_RES = "icon_res";
    private static final String ARG_ACCENT_COLOR_RES = "accent_color_res";
    private static final String ARG_ACCENT_TINT_RES = "accent_tint_res";
    private static final String ARG_HEADLINE_RES = "headline_res";
    private static final String ARG_DESCRIPTION_RES = "description_res";

    public static OnboardingPageFragment newInstance(
            @DrawableRes int iconRes,
            @ColorRes int accentColorRes,
            @ColorRes int accentTintRes,
            @StringRes int headlineRes,
            @StringRes int descriptionRes) {
        Bundle args = new Bundle();
        args.putInt(ARG_ICON_RES, iconRes);
        args.putInt(ARG_ACCENT_COLOR_RES, accentColorRes);
        args.putInt(ARG_ACCENT_TINT_RES, accentTintRes);
        args.putInt(ARG_HEADLINE_RES, headlineRes);
        args.putInt(ARG_DESCRIPTION_RES, descriptionRes);
        OnboardingPageFragment fragment = new OnboardingPageFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_onboarding_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = requireArguments();

        int accentColor = ContextCompat.getColor(requireContext(), args.getInt(ARG_ACCENT_COLOR_RES));
        int accentTint = ContextCompat.getColor(requireContext(), args.getInt(ARG_ACCENT_TINT_RES));

        FrameLayout iconCircle = view.findViewById(R.id.icon_circle);
        Drawable circleBackground = iconCircle.getBackground().mutate();
        circleBackground.setTint(accentTint);
        iconCircle.setBackground(circleBackground);

        ImageView icon = view.findViewById(R.id.img_icon);
        icon.setImageResource(args.getInt(ARG_ICON_RES));
        icon.setImageTintList(ColorStateList.valueOf(accentColor));

        TextView headline = view.findViewById(R.id.txt_headline);
        headline.setText(args.getInt(ARG_HEADLINE_RES));

        TextView description = view.findViewById(R.id.txt_description);
        description.setText(args.getInt(ARG_DESCRIPTION_RES));
    }
}
