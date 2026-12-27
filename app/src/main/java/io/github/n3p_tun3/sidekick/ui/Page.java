package io.github.n3p_tun3.sidekick.ui;

import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import io.github.n3p_tun3.sidekick.MainActivity;
import io.github.n3p_tun3.sidekick.R;

import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.ShadowSectionCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Cells.TextSettingsCell;
import org.telegram.ui.Components.CombinedDrawable;

import java.util.function.Consumer;

abstract class Page extends Screen {
    private final int title;
    private final boolean back;
    TopBar bar;
    ScrollView scroll;
    LinearLayout body;
    FrameLayout frame;

    Page(MainActivity act, int title, boolean back) {
        super(act);
        this.title = title;
        this.back = back;
    }

    @Override
    View create() {
        scroll = new ScrollView(act);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(body = Ui.column(act));
        bar = new TopBar(act, act.getString(title), back);
        fill();
        LinearLayout all = Ui.column(act);
        all.addView(bar, new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP));
        all.addView(frame = shadowed(act, scroll), new LinearLayout.LayoutParams(Ui.MATCH, 0, 1));
        return all;
    }

    static FrameLayout shadowed(MainActivity act, View content) {
        Drawable shadow = act.getDrawable(R.drawable.header_shadow);
        FrameLayout f = new FrameLayout(act) {
            @Override
            protected void dispatchDraw(Canvas c) {
                super.dispatchDraw(c);
                shadow.setBounds(0, 0, getWidth(), shadow.getIntrinsicHeight());
                shadow.draw(c);
            }
        };
        f.addView(content, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        return f;
    }

    abstract void fill();

    @Override
    public void onInsets() {
        bar.insets();
        scroll.setPadding(0, 0, 0, Ui.navBottom + Ui.dp(16));
    }

    void add(View v) { body.addView(v, new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP)); }

    void header(int s) {
        HeaderCell h = new HeaderCell(act);
        h.setText(act.getString(s));
        h.setBackgroundColor(Ui.surface);
        add(h);
    }

    void gap() { add(new ShadowSectionCell(act)); }

    TextInfoPrivacyCell info(String s) {
        TextInfoPrivacyCell t = new TextInfoPrivacyCell(act);
        t.setText(s);
        CombinedDrawable d = new CombinedDrawable(new ColorDrawable(Ui.bg), Theme.getThemedDrawable(act, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
        d.setFullsize(true);
        t.setBackground(d);
        add(t);
        return t;
    }

    TextSettingsCell cell(int name, String value, boolean divider, View.OnClickListener l) {
        TextSettingsCell t = new TextSettingsCell(act);
        t.setTextAndValue(act.getString(name), value, divider);
        t.setBackground(Theme.getSelectorDrawable(true));
        t.setOnClickListener(l);
        t.setClickable(l != null);
        add(t);
        return t;
    }

    TextCheckCell check(String name, String detail, boolean on, boolean divider, Consumer<Boolean> change) {
        TextCheckCell t = new TextCheckCell(act);
        t.setTextAndValueAndCheck(name, detail, on, true, divider);
        t.setBackground(Theme.getSelectorDrawable(true));
        t.setOnClickListener(v -> {
            boolean next = !t.isChecked();
            t.setChecked(next);
            change.accept(next);
        });
        add(t);
        return t;
    }
}
