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


        TextView giftsTitle = new TextView(context);
        giftsTitle.setText("Visual gifts preview");
        giftsTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
        giftsTitle.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        giftsTitle.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        LinearLayout.LayoutParams giftsTitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        giftsTitleParams.topMargin = dp(30);
        content.addView(giftsTitle, giftsTitleParams);

        TextView giftsNote = new TextView(context);
        giftsNote.setText("Create a private visual gift list for your own Appearance Lab previews. These entries are stored on this device only; they are not Telegram gifts, purchases, transfers, or proof of ownership.");
        giftsNote.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        giftsNote.setTextColor(0xff777777);
        LinearLayout.LayoutParams giftsNoteParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        giftsNoteParams.topMargin = dp(6);
        content.addView(giftsNote, giftsNoteParams);

        EditText giftNameInput = new EditText(context);
        giftNameInput.setSingleLine(true);
        giftNameInput.setHint("Gift display name");
        giftNameInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        giftNameInput.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        giftNameInput.setHintTextColor(0xff888888);
        giftNameInput.setBackground(Theme.createRoundRectDrawable(dp(10), getThemedColor(Theme.key_windowBackgroundGray)));
        LinearLayout.LayoutParams giftNameParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50));
        giftNameParams.topMargin = dp(12);
        content.addView(giftNameInput, giftNameParams);

        EditText giftDescriptionInput = new EditText(context);
        giftDescriptionInput.setSingleLine(true);
        giftDescriptionInput.setHint("Description (optional)");
        giftDescriptionInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        giftDescriptionInput.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        giftDescriptionInput.setHintTextColor(0xff888888);
        giftDescriptionInput.setBackground(Theme.createRoundRectDrawable(dp(10), getThemedColor(Theme.key_windowBackgroundGray)));
        LinearLayout.LayoutParams giftDescriptionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50));
        giftDescriptionParams.topMargin = dp(8);
        content.addView(giftDescriptionInput, giftDescriptionParams);

        Button addGiftButton = new Button(context);
        addGiftButton.setText("Add visual gift");
        addGiftButton.setAllCaps(false);
        LinearLayout.LayoutParams addGiftParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        addGiftParams.topMargin = dp(8);
        content.addView(addGiftButton, addGiftParams);

        TextView giftsStatus = new TextView(context);
        giftsStatus.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        giftsStatus.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        LinearLayout.LayoutParams giftsStatusParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        giftsStatusParams.topMargin = dp(8);
        content.addView(giftsStatus, giftsStatusParams);

        LinearLayout giftsList = new LinearLayout(context);
        giftsList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams giftsListParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        giftsListParams.topMargin = dp(8);
        content.addView(giftsList, giftsListParams);

        Button clearGiftsButton = new Button(context);
        clearGiftsButton.setText("Clear visual gifts");
        clearGiftsButton.setAllCaps(false);
        LinearLayout.LayoutParams clearGiftsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clearGiftsParams.topMargin = dp(4);
        content.addView(clearGiftsButton, clearGiftsParams);

        String giftsKey = "visual_gifts_account_" + currentAccount;
        Runnable refreshGifts = () -> {
            giftsList.removeAllViews();
            try {
                JSONArray gifts = new JSONArray(preferences.getString(giftsKey, "[]"));
                if (gifts.length() == 0) {
                    TextView empty = new TextView(context);
                    empty.setText("No visual gifts added yet.");
                    empty.setTextColor(0xff777777);
                    empty.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                    giftsList.addView(empty);
                }
                for (int i = 0; i < gifts.length(); i++) {
                    JSONObject gift = gifts.getJSONObject(i);
                    String name = gift.optString("name", "Visual gift");
                    String details = gift.optString("description", "");
                    TextView row = new TextView(context);
                    row.setText(details.isEmpty() ? name : name + "\\n" + details);
                    row.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                    row.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
                    row.setPadding(dp(12), dp(12), dp(12), dp(12));
                    row.setBackground(Theme.createRoundRectDrawable(dp(8), getThemedColor(Theme.key_windowBackgroundGray)));
                    LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    rowParams.bottomMargin = dp(6);
                    giftsList.addView(row, rowParams);
                }
            } catch (JSONException e) {
                giftsStatus.setText("Visual gift data could not be read. Clear the list to start again.");
            }
        };
        refreshGifts.run();

        addGiftButton.setOnClickListener(v -> {
            String name = giftNameInput.getText().toString().trim();
            String details = giftDescriptionInput.getText().toString().trim();
            if (name.isEmpty()) {
                giftsStatus.setText("Enter a display name first.");
                return;
            }
            if (name.length() > 80 || details.length() > 180) {
                giftsStatus.setText("Keep the name under 80 characters and the description under 180.");
                return;
            }
            try {
                JSONArray gifts = new JSONArray(preferences.getString(giftsKey, "[]"));
                if (gifts.length() >= 50) {
                    giftsStatus.setText("The local preview list can contain up to 50 entries.");
                    return;
                }
                JSONObject gift = new JSONObject();
                gift.put("name", name);
                gift.put("description", details);
                gift.put("created_at", System.currentTimeMillis());
                gifts.put(gift);
                preferences.edit().putString(giftsKey, gifts.toString()).apply();
                giftNameInput.setText("");
                giftDescriptionInput.setText("");
                giftsStatus.setText("Visual gift saved on this device only.");
                refreshGifts.run();
            } catch (JSONException e) {
                giftsStatus.setText("Could not save this visual gift.");
            }
        });

        clearGiftsButton.setOnClickListener(v -> {
            preferences.edit().remove(giftsKey).apply();
            giftsStatus.setText("Visual gift list cleared. Telegram gift data was not changed.");
            refreshGifts.run();
        });

        return fragmentView = root;
    }
}
