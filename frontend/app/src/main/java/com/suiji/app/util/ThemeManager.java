package com.suiji.app.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

/**
 * 主题色管理：保存/读取用户选择的主题色（纯前端，存 SharedPreferences）。
 */
public class ThemeManager {
    private static final String PREF = "suiji_theme";
    private static final String KEY_COLOR = "primaryColor";

    /** 预设主题色名称与色值（一一对应） */
    public static final String[] NAMES = {"清新绿", "天空蓝", "优雅紫", "活力橙", "甜美粉"};
    public static final int[] COLORS = {
            Color.parseColor("#4CAF50"),
            Color.parseColor("#2196F3"),
            Color.parseColor("#673AB7"),
            Color.parseColor("#FF9800"),
            Color.parseColor("#E91E63")
    };

    public static int getPrimaryColor(Context ctx) {
        SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return sp.getInt(KEY_COLOR, COLORS[0]);   // 默认清新绿
    }

    public static void setPrimaryColor(Context ctx, int color) {
        ctx.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit().putInt(KEY_COLOR, color).apply();
    }
}
