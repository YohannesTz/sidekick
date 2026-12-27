/*
 * Reduced from Telegram for Android. Colour names are from v8.9.3, the values are Sidekick's.
 * It is licensed under GNU GPL v. 2 or later. See LICENSES/GPL-2.0.txt.
 *
 * Copyright Nikolai Kudashov, 2013-2018.
 */
package org.telegram.ui.ActionBar;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.PorterDuffXfermode;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;

import org.telegram.messenger.AndroidUtilities;

import java.util.HashMap;

public final class Theme {
    public interface ResourcesProvider { Integer getColor(String key); }

    public static final String key_actionBarDefault = "actionBarDefault";
    public static final String key_actionBarDefaultIcon = "actionBarDefaultIcon";
    public static final String key_actionBarDefaultSelector = "actionBarDefaultSelector";
    public static final String key_actionBarDefaultSubtitle = "actionBarDefaultSubtitle";
    public static final String key_actionBarDefaultTitle = "actionBarDefaultTitle";
    public static final String key_actionBarTabActiveText = "actionBarTabActiveText";
    public static final String key_actionBarTabLine = "actionBarTabLine";
    public static final String key_actionBarTabSelector = "actionBarTabSelector";
    public static final String key_actionBarTabUnactiveText = "actionBarTabUnactiveText";
    public static final String key_chats_actionBackground = "chats_actionBackground";
    public static final String key_chats_actionIcon = "chats_actionIcon";
    public static final String key_chats_actionPressedBackground = "chats_actionPressedBackground";
    public static final String key_chats_menuBackground = "chats_menuBackground";
    public static final String key_chats_menuItemIcon = "chats_menuItemIcon";
    public static final String key_chats_menuItemText = "chats_menuItemText";
    public static final String key_chats_menuName = "chats_menuName";
    public static final String key_chats_menuPhoneCats = "chats_menuPhoneCats";
    public static final String key_chats_menuTopBackgroundCats = "chats_menuTopBackgroundCats";
    public static final String key_dialogBackground = "dialogBackground";
    public static final String key_dialogIcon = "dialogIcon";
    public static final String key_dialogSearchBackground = "dialogSearchBackground";
    public static final String key_dialogTextBlack = "dialogTextBlack";
    public static final String key_divider = "divider";
    public static final String key_featuredStickers_addButton = "featuredStickers_addButton";
    public static final String key_featuredStickers_addButtonPressed = "featuredStickers_addButtonPressed";
    public static final String key_featuredStickers_buttonText = "featuredStickers_buttonText";
    public static final String key_graySection = "graySection";
    public static final String key_graySectionText = "graySectionText";
    public static final String key_listSelector = "listSelector";
    public static final String key_progressCircle = "progressCircle";
    public static final String key_switch2Track = "switch2Track";
    public static final String key_switch2TrackChecked = "switch2TrackChecked";
    public static final String key_switchTrack = "switchTrack";
    public static final String key_switchTrackBlueSelector = "switchTrackBlueSelector";
    public static final String key_switchTrackBlueSelectorChecked = "switchTrackBlueSelectorChecked";
    public static final String key_switchTrackChecked = "switchTrackChecked";
    public static final String key_undo_background = "undo_background";
    public static final String key_undo_cancelColor = "undo_cancelColor";
    public static final String key_undo_infoColor = "undo_infoColor";
    public static final String key_windowBackgroundGray = "windowBackgroundGray";
    public static final String key_windowBackgroundGrayShadow = "windowBackgroundGrayShadow";
    public static final String key_windowBackgroundWhite = "windowBackgroundWhite";
    public static final String key_windowBackgroundWhiteBlackText = "windowBackgroundWhiteBlackText";
    public static final String key_windowBackgroundWhiteBlueHeader = "windowBackgroundWhiteBlueHeader";
    public static final String key_windowBackgroundWhiteBlueText = "windowBackgroundWhiteBlueText";
    public static final String key_windowBackgroundWhiteGrayIcon = "windowBackgroundWhiteGrayIcon";
    public static final String key_windowBackgroundWhiteGrayText = "windowBackgroundWhiteGrayText";
    public static final String key_windowBackgroundWhiteGrayText2 = "windowBackgroundWhiteGrayText2";
    public static final String key_windowBackgroundWhiteGrayText3 = "windowBackgroundWhiteGrayText3";
    public static final String key_windowBackgroundWhiteGrayText4 = "windowBackgroundWhiteGrayText4";
    public static final String key_windowBackgroundWhiteGreenText = "windowBackgroundWhiteGreenText";
    public static final String key_windowBackgroundWhiteHintText = "windowBackgroundWhiteHintText";
    public static final String key_windowBackgroundWhiteInputField = "windowBackgroundWhiteInputField";
    public static final String key_windowBackgroundWhiteInputFieldActivated = "windowBackgroundWhiteInputFieldActivated";
    public static final String key_windowBackgroundWhiteLinkText = "windowBackgroundWhiteLinkText";
    public static final String key_windowBackgroundWhiteRedText5 = "windowBackgroundWhiteRedText5";
    public static final String key_windowBackgroundWhiteValueText = "windowBackgroundWhiteValueText";

    private static final HashMap<String, int[]> COLORS = new HashMap<>();

    static {
        COLORS.put(key_actionBarDefault, new int[]{0xffffffff, 0xff1c1c24});
        COLORS.put(key_actionBarDefaultIcon, new int[]{0xff111111, 0xfff2f2f2});
        COLORS.put(key_actionBarDefaultSelector, new int[]{0x14000000, 0x1effffff});
        COLORS.put(key_actionBarDefaultSubtitle, new int[]{0xff6b6b6b, 0xffa0a0a0});
        COLORS.put(key_actionBarDefaultTitle, new int[]{0xff111111, 0xfff2f2f2});
        COLORS.put(key_actionBarTabActiveText, new int[]{0xff111111, 0xfff2f2f2});
        COLORS.put(key_actionBarTabLine, new int[]{0xff111111, 0xffffffff});
        COLORS.put(key_actionBarTabSelector, new int[]{0xfff1f1f1, 0xff262626});
        COLORS.put(key_actionBarTabUnactiveText, new int[]{0xff6b6b6b, 0xffa0a0a0});
        COLORS.put(key_chats_actionBackground, new int[]{0xff4f46e5, 0xffa5a3ff});
        COLORS.put(key_chats_actionIcon, new int[]{0xffffffff, 0xff16143a});
        COLORS.put(key_chats_actionPressedBackground, new int[]{0xff4338ca, 0xff8f8cf0});
        COLORS.put(key_chats_menuBackground, new int[]{0xffffffff, 0xff1a1a1a});
        COLORS.put(key_chats_menuItemIcon, new int[]{0xff111111, 0xfff2f2f2});
        COLORS.put(key_chats_menuItemText, new int[]{0xff111111, 0xfff2f2f2});
        COLORS.put(key_chats_menuName, new int[]{0xff111111, 0xfff2f2f2});
        COLORS.put(key_chats_menuPhoneCats, new int[]{0xff6b6b6b, 0xffa0a0a0});
        COLORS.put(key_chats_menuTopBackgroundCats, new int[]{0xffffffff, 0xff1a1a1a});
        COLORS.put(key_dialogBackground, new int[]{0xffffffff, 0xff1c1c24});
        COLORS.put(key_dialogIcon, new int[]{0xff676b70, 0xff8b9baa});
        COLORS.put(key_dialogSearchBackground, new int[]{0xfff2f4f5, 0xff2a394b});
        COLORS.put(key_dialogTextBlack, new int[]{0xff222222, 0xfff6f6f6});
        COLORS.put(key_divider, new int[]{0xffe6e6ec, 0xff2c2c37});
        COLORS.put(key_featuredStickers_addButton, new int[]{0xff4f46e5, 0xffa5a3ff});
        COLORS.put(key_featuredStickers_addButtonPressed, new int[]{0xff4338ca, 0xff8f8cf0});
        COLORS.put(key_featuredStickers_buttonText, new int[]{0xffffffff, 0xff16143a});
        COLORS.put(key_graySection, new int[]{0xfff3f3f3, 0xff0b0b0b});
        COLORS.put(key_graySectionText, new int[]{0xff6b6b6b, 0xffa0a0a0});
        COLORS.put(key_listSelector, new int[]{0x0f000000, 0x14ffffff});
        COLORS.put(key_progressCircle, new int[]{0xff111111, 0xffffffff});
        COLORS.put(key_switch2Track, new int[]{0xffc4c4c4, 0xff4d4d4d});
        COLORS.put(key_switch2TrackChecked, new int[]{0xff4f46e5, 0xff8f8cf0});
        COLORS.put(key_switchTrack, new int[]{0xffc4c4c4, 0xff4d4d4d});
        COLORS.put(key_switchTrackBlueSelector, new int[]{0x14000000, 0x1effffff});
        COLORS.put(key_switchTrackBlueSelectorChecked, new int[]{0x214f46e5, 0x328f8cf0});
        COLORS.put(key_switchTrackChecked, new int[]{0xff4f46e5, 0xff8f8cf0});
        COLORS.put(key_undo_background, new int[]{0xf2111111, 0xf5333333});
        COLORS.put(key_undo_cancelColor, new int[]{0xffa5a3ff, 0xffa5a3ff});
        COLORS.put(key_undo_infoColor, new int[]{0xffffffff, 0xffffffff});
        COLORS.put(key_windowBackgroundGray, new int[]{0xfff1f1f6, 0xff101014});
        COLORS.put(key_windowBackgroundGrayShadow, new int[]{0xff000000, 0xff000000});
        COLORS.put(key_windowBackgroundWhite, new int[]{0xffffffff, 0xff1c1c24});
        COLORS.put(key_windowBackgroundWhiteBlackText, new int[]{0xff111111, 0xfff2f2f2});
        COLORS.put(key_windowBackgroundWhiteBlueHeader, new int[]{0xff4f46e5, 0xffa5a3ff});
        COLORS.put(key_windowBackgroundWhiteBlueText, new int[]{0xff111111, 0xfff2f2f2});
        COLORS.put(key_windowBackgroundWhiteGrayIcon, new int[]{0xff6b6b6b, 0xffa0a0a0});
        COLORS.put(key_windowBackgroundWhiteGrayText, new int[]{0xff6b6b6b, 0xffa0a0a0});
        COLORS.put(key_windowBackgroundWhiteGrayText2, new int[]{0xff6b6b6b, 0xffa0a0a0});
        COLORS.put(key_windowBackgroundWhiteGrayText3, new int[]{0xff6b6b6b, 0xffa0a0a0});
        COLORS.put(key_windowBackgroundWhiteGrayText4, new int[]{0xff6b6b6b, 0xffa0a0a0});
        COLORS.put(key_windowBackgroundWhiteGreenText, new int[]{0xff14833b, 0xff2bd86a});
        COLORS.put(key_windowBackgroundWhiteHintText, new int[]{0xff6b6b6b, 0xffa0a0a0});
        COLORS.put(key_windowBackgroundWhiteInputField, new int[]{0xfff0f0f6, 0xff2a2a35});
        COLORS.put(key_windowBackgroundWhiteInputFieldActivated, new int[]{0xff111111, 0xffffffff});
        COLORS.put(key_windowBackgroundWhiteLinkText, new int[]{0xff4f46e5, 0xffa5a3ff});
        COLORS.put(key_windowBackgroundWhiteRedText5, new int[]{0xffe11900, 0xffff6b57});
        COLORS.put(key_windowBackgroundWhiteValueText, new int[]{0xff4f46e5, 0xffa5a3ff});
    }

    private static boolean dark;
    public static final Paint dividerPaint = new Paint();
    public static final Paint checkboxSquare_eraserPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    static {
        dividerPaint.setStrokeWidth(1);
        checkboxSquare_eraserPaint.setColor(0);
        checkboxSquare_eraserPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
    }

    public static void apply(boolean night) {
        dark = night;
        dividerPaint.setColor(getColor(key_divider));
    }

    public static boolean isDark() { return dark; }

    public static int getColor(String key) {
        int[] c = COLORS.get(key);
        return c == null ? 0xffff0000 : c[dark ? 1 : 0];
    }

    public static int getColor(String key, ResourcesProvider provider) {
        Integer c = provider == null ? null : provider.getColor(key);
        return c != null ? c : getColor(key);
    }

    public static Drawable getThemedDrawable(Context context, int res, int color) {
        Drawable d = context.getDrawable(res).mutate();
        d.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.MULTIPLY));
        return d;
    }

    public static Drawable getThemedDrawable(Context context, int res, String key) { return getThemedDrawable(context, res, getColor(key)); }

    public static Drawable getSelectorDrawable(boolean white) {
        ColorDrawable mask = new ColorDrawable(0xffffffff);
        return new RippleDrawable(ColorStateList.valueOf(getColor(key_listSelector)), white ? new ColorDrawable(getColor(key_windowBackgroundWhite)) : null, mask);
    }

    /** Borderless round ripple, as on action bar buttons. */
    public static Drawable createSelectorDrawable(int color) { return createSelectorDrawable(color, 1); }

    public static Drawable createSelectorDrawable(int color, int maskType) {
        RippleDrawable r = new RippleDrawable(ColorStateList.valueOf(color), null, maskType == 2 ? new ColorDrawable(0xffffffff) : null);
        if (maskType == 1) r.setRadius(AndroidUtilities.dp(20));
        return r;
    }

    public static Drawable createSimpleSelectorCircleDrawable(int size, int color, int pressed) {
        ShapeDrawable d = new ShapeDrawable(new OvalShape());
        d.setIntrinsicWidth(size);
        d.setIntrinsicHeight(size);
        d.getPaint().setColor(color);
        ShapeDrawable mask = new ShapeDrawable(new OvalShape());
        mask.getPaint().setColor(0xffffffff);
        return new RippleDrawable(ColorStateList.valueOf(pressed), d, mask);
    }

    public static Drawable createSimpleSelectorRoundRectDrawable(int radius, int color, int pressed) {
        GradientDrawable d = new GradientDrawable(), mask = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        mask.setColor(0xffffffff);
        mask.setCornerRadius(radius);
        return new RippleDrawable(ColorStateList.valueOf(pressed), d, mask);
    }

    private Theme() {}
}
