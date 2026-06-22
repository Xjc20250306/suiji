package com.suiji.app.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 用 SharedPreferences 保存登录态（userId / username / nickname）。
 */
public class Session {
    private static final String PREF = "suiji_session";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_NICKNAME = "nickname";

    private final SharedPreferences sp;

    public Session(Context ctx) {
        sp = ctx.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void save(long userId, String username, String nickname) {
        sp.edit()
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USERNAME, username)
                .putString(KEY_NICKNAME, nickname)
                .apply();
    }

    public void setNickname(String nickname) {
        sp.edit().putString(KEY_NICKNAME, nickname).apply();
    }

    public long getUserId() { return sp.getLong(KEY_USER_ID, -1); }
    public String getUsername() { return sp.getString(KEY_USERNAME, ""); }
    public String getNickname() {
        String n = sp.getString(KEY_NICKNAME, "");
        return (n == null || n.isEmpty()) ? getUsername() : n;
    }
    public boolean isLoggedIn() { return getUserId() > 0; }
    public void clear() { sp.edit().clear().apply(); }
}
