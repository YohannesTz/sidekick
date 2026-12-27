package io.github.n3p_tun3.sidekick.ui;

import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import io.github.n3p_tun3.sidekick.MainActivity;
import io.github.n3p_tun3.sidekick.R;

import org.telegram.ui.ActionBar.BackDrawable;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.CubicBezierInterpolator;

import java.util.function.Consumer;

final class TopBar extends FrameLayout {
    static final int HEIGHT = 56;
    private final int icon = Theme.getColor(Theme.key_actionBarDefaultIcon);
    private final TextView title;
    private final LinearLayout actions;
    private EditText search;
    private ImageView close;
    private Consumer<String> query;

    TopBar(MainActivity act, String name, boolean back) {
        super(act);
        setBackgroundColor(Theme.getColor(Theme.key_actionBarDefault));
        setClickable(true);
        title = Ui.label(act, name, 20, Theme.getColor(Theme.key_actionBarDefaultTitle), Ui.BOLD);
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setGravity(Gravity.CENTER_VERTICAL);
        if (android.os.Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        actions = Ui.row(act);
        if (back) addView(backButton(act.getString(R.string.back), v -> act.back()), at(48, Gravity.START, 4, 0));
        LinearLayout row = Ui.row(act);
        row.addView(title, Ui.lp(0, HEIGHT, 1, 0, 0, 8, 0));
        row.addView(actions);
        addView(row, at(Ui.MATCH, Gravity.START, back ? 68 : 21, 4));
    }

    private ImageView backButton(String name, View.OnClickListener l) {
        ImageView v = Ui.icon(getContext(), 0, icon, name, l);
        v.setImageTintList(null);
        BackDrawable d = new BackDrawable(false);
        d.setColor(icon);
        v.setImageDrawable(d);
        return v;
    }

    private static LayoutParams at(int width, int gravity, int left, int right) {
        LayoutParams p = new LayoutParams(width > 0 ? Ui.dp(width) : width, Ui.dp(HEIGHT), gravity | Gravity.BOTTOM);
        p.setMargins(Ui.dp(left), 0, Ui.dp(right), 0);
        return p;
    }

    void insets() {
        setPadding(0, Ui.top, 0, 0);
        setMinimumHeight(Ui.top + Ui.dp(HEIGHT));
    }

    ImageView action(int res, String name, OnClickListener l) {
        ImageView v = Ui.icon(getContext(), res, icon, name, l);
        actions.addView(v, Ui.lp(40, 48, 0, 0, 0, 0, 0));
        return v;
    }

    boolean searching() { return search != null; }

    void openSearch(String hint, Consumer<String> onText) {
        if (search != null) return;
        query = onText;
        search = new EditText(getContext());
        search.setHint(hint);
        search.setTextSize(18);
        search.setTextColor(icon);
        search.setHintTextColor(Ui.alpha(icon, 0.6f));
        search.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefault));
        search.setPadding(Ui.dp(68), 0, Ui.dp(16), 0);
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { onText.accept(s.toString()); }
        });
        close = backButton(getContext().getString(R.string.close_search), v -> closeSearch());
        addView(search, at(Ui.MATCH, Gravity.START, 0, 0));
        addView(close, at(48, Gravity.START, 4, 0));
        search.setAlpha(0);
        search.setTranslationX(Motion.rich() ? Ui.dp(24) : 0);
        search.animate().alpha(1).translationX(0).setDuration(Motion.ms(200)).setInterpolator(CubicBezierInterpolator.EASE_OUT_QUINT);
        Ui.showKeyboard(search);
    }

    void closeSearch() {
        if (search == null) return;
        Ui.hideKeyboard(search);
        View s = search, c = close;
        search = null;
        query.accept("");
        removeView(c);
        s.animate().alpha(0).setDuration(Motion.ms(150)).withEndAction(() -> removeView(s));
    }
}
