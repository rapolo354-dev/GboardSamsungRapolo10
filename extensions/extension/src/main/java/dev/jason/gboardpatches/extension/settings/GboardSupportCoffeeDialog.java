package dev.jason.gboardpatches.extension.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Modal Support dialog matching SBrowserX's "Поддержать автора ☕" layout.
 */
final class GboardSupportCoffeeDialog {
    static final String BOOSTY_URL = "https://boosty.to/vortexnode/donate";
    static final String USDT_TRC20_ADDRESS = "TL1dvN9DLJMgo1zoKQ682BoUNr2wVYB6rW";
    static final String USDT_TON_ADDRESS = "UQBy-hdr5yjVBPV8W4cz-stesuYvvHRghALfqltCEyagM-8N";
    static final String BTC_ADDRESS = "17tzAY6JXuy6KzfZcDmb22DiHsxDKiNpx1";

    private GboardSupportCoffeeDialog() {
    }

    static void show(Activity activity, boolean nightMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        boolean es = "es".equals(java.util.Locale.getDefault().getLanguage());
        new android.app.AlertDialog.Builder(activity)
                .setTitle(es ? "Apoyar al autor" : "Support the author")
                .setMessage(es ? "Próximamente." : "Coming soon.")
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static void showLegacy(Activity activity, boolean nightMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            GboardChangelogLocales.Ui ui = GboardChangelogLocales.ui(activity);
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            int outerSurface = nightMode ? GboardDynamicColor.map(0xFF161B24) : GboardDynamicColor.map(0xFFFFFFFF);
            int outerStroke = nightMode ? GboardDynamicColor.map(0x22FFFFFF) : GboardDynamicColor.map(0x18243348);
            int textPrimary = nightMode ? GboardDynamicColor.map(0xFFEDF1F7) : GboardDynamicColor.map(0xFF141820);
            int textSecondary = nightMode ? GboardDynamicColor.map(0xFF8592A6) : GboardDynamicColor.map(0xFF4B5565);
            int closeBg = nightMode ? GboardDynamicColor.map(0xFF202734) : GboardDynamicColor.map(0xFFE7ECF4);
            int closeText = nightMode ? GboardDynamicColor.map(0xFFEDF1F7) : GboardDynamicColor.map(0xFF141820);

            FrameLayout root = new FrameLayout(activity);
            int padH = dp(activity, 16);
            int padV = dp(activity, 20);
            root.setPadding(padH, padV, padH, padV);

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            int cardPad = dp(activity, 20);
            card.setPadding(cardPad, cardPad, cardPad, cardPad);
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(outerSurface);
            cardBg.setCornerRadius(dp(activity, 26));
            cardBg.setStroke(dp(activity, 1), outerStroke);
            card.setBackground(cardBg);

            TextView title = new TextView(activity);
            title.setText(ui.support_title + " \u2615");
            title.setTextColor(textPrimary);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            card.addView(title);

            TextView subtitle = new TextView(activity);
            subtitle.setText(ui.support_dialog_subtitle);
            subtitle.setTextColor(textSecondary);
            subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subLp.topMargin = dp(activity, 4);
            subLp.bottomMargin = dp(activity, 16);
            card.addView(subtitle, subLp);

            ScrollView scroll = new ScrollView(activity);
            scroll.setVerticalScrollBarEnabled(false);

            LinearLayout rows = new LinearLayout(activity);
            rows.setOrientation(LinearLayout.VERTICAL);

            rows.addView(buildBoostyCard(activity, ui, nightMode), cardMarginParams(activity, 10));
            rows.addView(buildCryptoCard(
                    activity,
                    ui,
                    "USDT (TRC20)",
                    USDT_TRC20_ADDRESS,
                    nightMode ? GboardDynamicColor.map(0xFF34D399) : GboardDynamicColor.map(0xFF059669),
                    nightMode ? GboardDynamicColor.map(0x2010B981) : GboardDynamicColor.map(0x1410B981),
                    nightMode ? GboardDynamicColor.map(0xBB10B981) : GboardDynamicColor.map(0x88059669),
                    textPrimary,
                    textSecondary),
                    cardMarginParams(activity, 10));
            rows.addView(buildCryptoCard(
                    activity,
                    ui,
                    "USDT (TON)",
                    USDT_TON_ADDRESS,
                    nightMode ? GboardDynamicColor.map(0xFF60A5FA) : GboardDynamicColor.map(0xFF2563EB),
                    nightMode ? GboardDynamicColor.map(0x223B82F6) : GboardDynamicColor.map(0x143B82F6),
                    nightMode ? GboardDynamicColor.map(0xBB3B82F6) : GboardDynamicColor.map(0x882563EB),
                    textPrimary,
                    textSecondary),
                    cardMarginParams(activity, 10));
            rows.addView(buildCryptoCard(
                    activity,
                    ui,
                    "Bitcoin (BTC)",
                    BTC_ADDRESS,
                    nightMode ? GboardDynamicColor.map(0xFFFBBF24) : GboardDynamicColor.map(0xFFD97706),
                    nightMode ? GboardDynamicColor.map(0x20F59E0B) : GboardDynamicColor.map(0x14F59E0B),
                    nightMode ? GboardDynamicColor.map(0xBBF59E0B) : GboardDynamicColor.map(0x88D97706),
                    textPrimary,
                    textSecondary),
                    cardMarginParams(activity, 0));

            scroll.addView(rows);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            card.addView(scroll, scrollLp);

            Button closeBtn = new Button(activity);
            closeBtn.setAllCaps(false);
            closeBtn.setText(ui.close);
            closeBtn.setTextColor(closeText);
            closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            closeBtn.setTypeface(Typeface.DEFAULT_BOLD);
            closeBtn.setStateListAnimator(null);
            GradientDrawable btnBg = new GradientDrawable();
            btnBg.setColor(closeBg);
            btnBg.setCornerRadius(dp(activity, 999));
            closeBtn.setBackground(btnBg);
            closeBtn.setOnClickListener(v -> dialog.dismiss());

            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 48));
            btnLp.topMargin = dp(activity, 16);
            card.addView(closeBtn, btnLp);

            root.addView(card, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            dialog.setContentView(root);

            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                DisplayMetrics dm = activity.getResources().getDisplayMetrics();
                int width = Math.min(dm.widthPixels, dp(activity, 460));
                window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                window.setDimAmount(nightMode ? 0.68f : 0.45f);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    window.getAttributes().setBlurBehindRadius(dp(activity, 20));
                }
            }

            dialog.show();
        } catch (Throwable ignored) {
        }
    }

    private static View buildBoostyCard(
            Activity activity, GboardChangelogLocales.Ui ui, boolean nightMode) {
        int accent = nightMode ? GboardDynamicColor.map(0xFFFF9248) : GboardDynamicColor.map(0xFFEA580C);
        int fill = nightMode ? GboardDynamicColor.map(0x26C2410C) : GboardDynamicColor.map(0x16EA580C);
        int stroke = nightMode ? GboardDynamicColor.map(0xCCEA580C) : GboardDynamicColor.map(0x99EA580C);
        int subColor = nightMode ? GboardDynamicColor.map(0xFFD1D5DB) : GboardDynamicColor.map(0xFF4B5563);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(activity, 16), dp(activity, 14), dp(activity, 16), dp(activity, 14));
        box.setBackground(makeBorderedBg(activity, fill, stroke, 16));
        box.setClickable(true);
        box.setFocusable(true);
        box.setOnClickListener(v -> openUrl(activity, BOOSTY_URL));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(activity);
        t.setText(ui.boosty_title);
        t.setTextColor(accent);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(t);

        TextView s = new TextView(activity);
        s.setText(ui.boosty_subtitle);
        s.setTextColor(subColor);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.topMargin = dp(activity, 4);
        texts.addView(s, sLp);

        box.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView arrow = new TextView(activity);
        arrow.setText("\u2192");
        arrow.setTextColor(accent);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        arrow.setTypeface(Typeface.DEFAULT_BOLD);
        arrow.setPadding(dp(activity, 10), 0, 0, 0);
        box.addView(arrow);

        return box;
    }

    private static View buildCryptoCard(
            Activity activity,
            GboardChangelogLocales.Ui ui,
            String label,
            String address,
            int accent,
            int fill,
            int stroke,
            int addressColor,
            int hintColor) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(activity, 16), dp(activity, 13), dp(activity, 16), dp(activity, 13));
        box.setBackground(makeBorderedBg(activity, fill, stroke, 16));
        box.setClickable(true);
        box.setFocusable(true);
        box.setOnClickListener(v -> copyAddress(activity, ui, label, address));

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView labelTv = new TextView(activity);
        labelTv.setText(label);
        labelTv.setTextColor(accent);
        labelTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        labelTv.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(labelTv, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView hintTv = new TextView(activity);
        hintTv.setText(ui.tap_to_copy);
        hintTv.setTextColor(hintColor);
        hintTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        header.addView(hintTv);

        box.addView(header);

        TextView addrTv = new TextView(activity);
        addrTv.setText(address);
        addrTv.setTextColor(addressColor);
        addrTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        addrTv.setTypeface(Typeface.MONOSPACE);
        LinearLayout.LayoutParams addrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        addrLp.topMargin = dp(activity, 6);
        box.addView(addrTv, addrLp);

        return box;
    }

    private static void copyAddress(
            Context context, GboardChangelogLocales.Ui ui, String label, String address) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, address));
            }
            String msg = String.format(ui.copied_fmt, label);
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }

    private static void openUrl(Context context, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    private static GradientDrawable makeBorderedBg(
            Context context, int fill, int stroke, int radiusDp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(context, radiusDp));
        bg.setStroke(Math.max(1, Math.round(1.2f * context.getResources().getDisplayMetrics().density)), stroke);
        return bg;
    }

    private static LinearLayout.LayoutParams cardMarginParams(Context context, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(context, bottomDp);
        return lp;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
