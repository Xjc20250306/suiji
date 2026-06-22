package com.suiji.app.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.content.res.ColorStateList;
import android.graphics.Color;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.suiji.app.R;
import com.suiji.app.ui.expense.ExpenseFragment;
import com.suiji.app.ui.health.HealthFragment;
import com.suiji.app.ui.home.HomeFragment;
import com.suiji.app.ui.mine.MineFragment;
import com.suiji.app.ui.study.StudyFragment;
import com.suiji.app.util.ThemeManager;

/**
 * 主界面：底部导航 + Fragment 容器。
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        applyTheme(nav);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment f;
            if (id == R.id.nav_home) {
                f = new HomeFragment();
            } else if (id == R.id.nav_expense) {
                f = new ExpenseFragment();
            } else if (id == R.id.nav_health) {
                f = new HealthFragment();
            } else if (id == R.id.nav_study) {
                f = new StudyFragment();
            } else {
                f = new MineFragment();
            }
            switchTo(f);
            return true;
        });

        // 默认首页
        if (savedInstanceState == null) {
            switchTo(new HomeFragment());
        }
    }

    /** 应用主题色：状态栏 + 底部导航选中色。 */
    private void applyTheme(BottomNavigationView nav) {
        int color = ThemeManager.getPrimaryColor(this);
        getWindow().setStatusBarColor(color);
        ColorStateList csl = new ColorStateList(
                new int[][]{ new int[]{ android.R.attr.state_checked }, new int[]{} },
                new int[]{ color, Color.GRAY });
        nav.setItemIconTintList(csl);
        nav.setItemTextColor(csl);
    }

    private void switchTo(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
    }
}
