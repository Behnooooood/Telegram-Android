package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.R;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.DateFormat;
import java.util.Date;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

public class VisualGramActivity extends BaseFragment {

    private static final String PREFERENCES_NAME = "visualgram_local";
    private static final String STARS_OVERRIDE_PREFIX = "stars_display_override_account_";
    private static final String STARS_HISTORY_PREFIX = "stars_local_history_account_";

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


        TextView historyTitle = new TextView(context);
        historyTitle.setText("Local Stars history");
        historyTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
        historyTitle.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        historyTitle.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        LinearLayout.LayoutParams historyTitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        historyTitleParams.topMargin = dp(30);
        content.addView(historyTitle, historyTitleParams);

        TextView historyNote = new TextView(context);
        historyNote.setText("A private, on-device log for your own notes. Entries are not Telegram transactions and do not send or receive Stars.");
        historyNote.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        historyNote.setTextColor(0xff777777);
        LinearLayout.LayoutParams historyNoteParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        historyNoteParams.topMargin = dp(6);
        content.addView(historyNote, historyNoteParams);

        EditText historyAmountInput = new EditText(context);
        historyAmountInput.setSingleLine(true);
        historyAmountInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        historyAmountInput.setHint("Amount (whole Stars)");
        historyAmountInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        historyAmountInput.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        historyAmountInput.setHintTextColor(0xff888888);
        historyAmountInput.setBackground(Theme.createRoundRectDrawable(
                dp(10), getThemedColor(Theme.key_windowBackgroundGray)));
        LinearLayout.LayoutParams historyAmountParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50));
        historyAmountParams.topMargin = dp(12);
        content.addView(historyAmountInput, historyAmountParams);

        EditText historyDescriptionInput = new EditText(context);
        historyDescriptionInput.setSingleLine(true);
        historyDescriptionInput.setHint("Note (optional)");
        historyDescriptionInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        historyDescriptionInput.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        historyDescriptionInput.setHintTextColor(0xff888888);
        historyDescriptionInput.setBackground(Theme.createRoundRectDrawable(
                dp(10), getThemedColor(Theme.key_windowBackgroundGray)));
        LinearLayout.LayoutParams historyDescriptionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50));
        historyDescriptionParams.topMargin = dp(8);
        content.addView(historyDescriptionInput, historyDescriptionParams);

        android.widget.Spinner historyTypeSpinner = new android.widget.Spinner(context);
        android.widget.ArrayAdapter<String> historyTypeAdapter = new android.widget.ArrayAdapter<>(
                context, android.R.layout.simple_spinner_item,
                new String[]{"Added (local note)", "Spent (local note)"});
        historyTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        historyTypeSpinner.setAdapter(historyTypeAdapter);
        LinearLayout.LayoutParams historyTypeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
        historyTypeParams.topMargin = dp(4);
        content.addView(historyTypeSpinner, historyTypeParams);

        Button addHistoryButton = new Button(context);
        addHistoryButton.setText("Add local history entry");
        addHistoryButton.setAllCaps(false);
        LinearLayout.LayoutParams addHistoryParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        addHistoryParams.topMargin = dp(6);
        content.addView(addHistoryButton, addHistoryParams);

        TextView historyStatus = new TextView(context);
        historyStatus.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        historyStatus.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        LinearLayout.LayoutParams historyStatusParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        historyStatusParams.topMargin = dp(8);
        content.addView(historyStatus, historyStatusParams);

        LinearLayout historyList = new LinearLayout(context);
        historyList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams historyListParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        historyListParams.topMargin = dp(8);
        content.addView(historyList, historyListParams);

        Button clearHistoryButton = new Button(context);
        clearHistoryButton.setText("Clear local history");
        clearHistoryButton.setAllCaps(false);
        LinearLayout.LayoutParams clearHistoryParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clearHistoryParams.topMargin = dp(4);
        content.addView(clearHistoryButton, clearHistoryParams);

        String historyKey = STARS_HISTORY_PREFIX + currentAccount;
        Runnable refreshHistory = () -> {
            historyList.removeAllViews();
            String rawHistory = preferences.getString(historyKey, "[]");
            try {
                JSONArray entries = new JSONArray(rawHistory);
                if (entries.length() == 0) {
                    TextView empty = new TextView(context);
                    empty.setText("No local history entries yet.");
                    empty.setTextColor(0xff777777);
                    empty.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                    historyList.addView(empty);
                }
                DateFormat dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);
                for (int i = entries.length() - 1; i >= 0; i--) {
                    JSONObject entry = entries.getJSONObject(i);
                    long timestamp = entry.optLong("timestamp", 0L);
                    String kind = entry.optString("kind", "Added");
                    String amount = entry.optString("amount", "0");
                    String note = entry.optString("note", "");
                    TextView row = new TextView(context);
                    String line = kind + "  " + amount + " Stars\n"
                            + dateFormat.format(new Date(timestamp))
                            + (note.isEmpty() ? "" : "\n" + note);
                    row.setText(line);
                    row.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                    row.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
                    row.setPadding(dp(12), dp(10), dp(12), dp(10));
                    row.setBackground(Theme.createRoundRectDrawable(
                            dp(8), getThemedColor(Theme.key_windowBackgroundGray)));
                    LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    rowParams.bottomMargin = dp(6);
                    historyList.addView(row, rowParams);
                }
            } catch (JSONException e) {
                historyStatus.setText("Local history data could not be read. Clear it to start a fresh log.");
            }
        };
        refreshHistory.run();

        addHistoryButton.setOnClickListener(v -> {
            String amountText = historyAmountInput.getText().toString().trim();
            if (amountText.isEmpty()) {
                historyStatus.setText("Enter a whole-number amount.");
                return;
            }
            try {
                long amount = Long.parseLong(amountText);
                if (amount <= 0) {
                    historyStatus.setText("Enter an amount greater than zero.");
                    return;
                }
                JSONArray entries = new JSONArray(preferences.getString(historyKey, "[]"));
                JSONObject entry = new JSONObject();
                entry.put("timestamp", System.currentTimeMillis());
                entry.put("kind", historyTypeSpinner.getSelectedItemPosition() == 0 ? "Added" : "Spent");
                entry.put("amount", Long.toString(amount));
                entry.put("note", historyDescriptionInput.getText().toString().trim());
                entries.put(entry);
                preferences.edit().putString(historyKey, entries.toString()).apply();
                historyAmountInput.setText("");
                historyDescriptionInput.setText("");
                historyStatus.setText("Saved on this device only. No Telegram transaction was made.");
                refreshHistory.run();
            } catch (NumberFormatException e) {
                historyStatus.setText("Amount is too large. Enter a smaller whole number.");
            } catch (JSONException e) {
                historyStatus.setText("Could not save this local entry.");
            }
        });

        clearHistoryButton.setOnClickListener(v -> {
            preferences.edit().remove(historyKey).apply();
            historyStatus.setText("Local history cleared. Real Telegram data was not changed.");
            refreshHistory.run();
        });

        return fragmentView = root;
    }
}
