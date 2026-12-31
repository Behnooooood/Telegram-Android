package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

public class VisualGramActivity extends BaseFragment {

    private static final String PREFERENCES_NAME = "visualgram_local";
    private static final String STARS_OVERRIDE_PREFIX = "stars_display_override_account_";

    private EditText starsAmountInput;
    private TextView starsStatus;

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);

        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setTitle("VisualGram");
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
        simpleActionBar.setBackground(null);

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(getThemedColor(Theme.key_windowBackgroundWhite));

        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        root.addView(scrollView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(24), dp(20), dp(32));
        scrollView.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT));

        TextView heading = new TextView(context);
        heading.setText("VisualGram workspace");
        heading.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22);
        heading.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        heading.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        content.addView(heading, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView description = new TextView(context);
        description.setText("Local customization tools. Settings on this screen are stored on this device.");
        description.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        description.setTextColor(0xff777777);
        LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        descriptionParams.topMargin = dp(8);
        content.addView(description, descriptionParams);

        TextView starsTitle = new TextView(context);
        starsTitle.setText("Local Stars display preview");
        starsTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
        starsTitle.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        starsTitle.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = dp(28);
        content.addView(starsTitle, titleParams);

        TextView warning = new TextView(context);
        warning.setText("This changes only the number shown in this VisualGram preview. It does not change your real Telegram Stars balance, purchases, payments, or transaction history.");
        warning.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        warning.setTextColor(0xff777777);
        LinearLayout.LayoutParams warningParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        warningParams.topMargin = dp(7);
        content.addView(warning, warningParams);

        starsAmountInput = new EditText(context);
        starsAmountInput.setSingleLine(true);
        starsAmountInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        starsAmountInput.setHint("Enter a local preview amount");
        starsAmountInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        starsAmountInput.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        starsAmountInput.setHintTextColor(0xff888888);
        starsAmountInput.setPadding(dp(14), dp(11), dp(14), dp(11));
        starsAmountInput.setBackground(Theme.createRoundRectDrawable(
                dp(10), getThemedColor(Theme.key_windowBackgroundGray)));
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52));
        inputParams.topMargin = dp(16);
        content.addView(starsAmountInput, inputParams);

        Button saveButton = new Button(context);
        saveButton.setText("Save local preview");
        saveButton.setAllCaps(false);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        saveParams.topMargin = dp(10);
        content.addView(saveButton, saveParams);

        Button clearButton = new Button(context);
        clearButton.setText("Clear local preview");
        clearButton.setAllCaps(false);
        LinearLayout.LayoutParams clearParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        clearParams.topMargin = dp(4);
        content.addView(clearButton, clearParams);

        starsStatus = new TextView(context);
        starsStatus.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        starsStatus.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = dp(12);
        content.addView(starsStatus, statusParams);

        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        String preferenceKey = STARS_OVERRIDE_PREFIX + currentAccount;
        String savedAmount = preferences.getString(preferenceKey, null);
        if (savedAmount == null) {
            starsStatus.setText("No local preview amount is saved.");
        } else {
            starsAmountInput.setText(savedAmount);
            starsStatus.setText("Saved local preview amount: " + savedAmount + " Stars");
        }

        saveButton.setOnClickListener(v -> {
            String amount = starsAmountInput.getText().toString().trim();
            if (amount.isEmpty()) {
                starsStatus.setText("Enter a non-negative whole number first.");
                return;
            }
            try {
                long parsedAmount = Long.parseLong(amount);
                if (parsedAmount < 0) {
                    starsStatus.setText("Enter a non-negative whole number.");
                    return;
                }
                String normalizedAmount = Long.toString(parsedAmount);
                preferences.edit().putString(preferenceKey, normalizedAmount).apply();
                starsAmountInput.setText(normalizedAmount);
                starsStatus.setText("Saved local preview amount: " + normalizedAmount + " Stars");
            } catch (NumberFormatException e) {
                starsStatus.setText("The amount is too large. Enter a smaller whole number.");
            }
        });

        clearButton.setOnClickListener(v -> {
            preferences.edit().remove(preferenceKey).apply();
            starsAmountInput.setText("");
            starsStatus.setText("Local preview amount cleared. Your real Telegram balance was not changed.");
        });

        return fragmentView = root;
    }
}
