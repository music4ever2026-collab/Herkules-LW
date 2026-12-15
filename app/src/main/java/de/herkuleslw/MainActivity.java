package de.herkuleslw;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Html;
import android.text.InputFilter;
import android.text.InputType;
import android.text.method.LinkMovementMethod;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    static final String PREFS = "herkules_settings";
    static final String KEY_WEATHER_ENABLED = "weather_enabled";
    static final String KEY_POSTAL_CODE = "postal_code";

    private Switch weatherSwitch;
    private EditText postalCodeInput;
    private TextView statusText;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(24));
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView title = new TextView(this);
        title.setText(R.string.settings_title);
        title.setTextSize(26);
        title.setGravity(Gravity.START);
        root.addView(title);

        weatherSwitch = new Switch(this);
        weatherSwitch.setText(R.string.weather_enabled);
        weatherSwitch.setTextSize(17);
        weatherSwitch.setChecked(prefs.getBoolean(KEY_WEATHER_ENABLED, true));
        LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        switchParams.topMargin = dp(28);
        root.addView(weatherSwitch, switchParams);

        postalCodeInput = new EditText(this);
        postalCodeInput.setSingleLine(true);
        postalCodeInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        postalCodeInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(5)});
        postalCodeInput.setHint(R.string.postal_code_hint);
        postalCodeInput.setText(prefs.getString(KEY_POSTAL_CODE, ""));
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputParams.topMargin = dp(20);
        root.addView(postalCodeInput, inputParams);

        Button saveButton = new Button(this);
        saveButton.setText(R.string.postal_code_save);
        root.addView(saveButton);

        statusText = new TextView(this);
        statusText.setTextSize(14);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = dp(12);
        root.addView(statusText, statusParams);

        TextView providerInfo = new TextView(this);
        providerInfo.setText(R.string.provider_info);
        providerInfo.setTextSize(13);
        LinearLayout.LayoutParams providerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        providerParams.topMargin = dp(24);
        root.addView(providerInfo, providerParams);

        TextView attribution = new TextView(this);
        attribution.setText(Html.fromHtml(getString(R.string.data_attribution),
                Html.FROM_HTML_MODE_LEGACY));
        attribution.setTextSize(13);
        attribution.setMovementMethod(LinkMovementMethod.getInstance());
        LinearLayout.LayoutParams attributionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        attributionParams.topMargin = dp(14);
        root.addView(attribution, attributionParams);

        weatherSwitch.setOnCheckedChangeListener((button, enabled) -> {
            prefs.edit().putBoolean(KEY_WEATHER_ENABLED, enabled).apply();
            updateWeatherSettingState();
        });

        saveButton.setOnClickListener(view -> {
            String postalCode = postalCodeInput.getText().toString().trim();
            if (!postalCode.matches("\\d{5}")) {
                Toast.makeText(this, R.string.postal_code_invalid, Toast.LENGTH_SHORT).show();
                return;
            }
            String previous = prefs.getString(KEY_POSTAL_CODE, "");
            if (!postalCode.equals(previous)) WeatherRepository.clearCache(prefs);
            prefs.edit().putString(KEY_POSTAL_CODE, postalCode).apply();
            Toast.makeText(this, R.string.postal_code_saved, Toast.LENGTH_SHORT).show();
        });

        setContentView(root);
        updateWeatherSettingState();
    }

    private void updateWeatherSettingState() {
        boolean enabled = weatherSwitch.isChecked();
        postalCodeInput.setEnabled(enabled);
        statusText.setText(enabled ? R.string.weather_enabled_hint : R.string.weather_disabled_hint);
        statusText.setAlpha(enabled ? 1f : 0.65f);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
