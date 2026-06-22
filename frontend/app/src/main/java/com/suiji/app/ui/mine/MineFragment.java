package com.suiji.app.ui.mine;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.suiji.app.R;
import com.suiji.app.net.RetrofitClient;
import com.suiji.app.ui.LoginActivity;
import com.suiji.app.util.Session;
import com.suiji.app.util.ThemeManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 我的：昵称展示 + 修改昵称 / 修改密码 / 主题颜色 / 退出登录。
 */
public class MineFragment extends Fragment {

    private Session session;
    private TextView tvNickname;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle b) {
        return inflater.inflate(R.layout.fragment_mine, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        session = new Session(requireContext());
        tvNickname = v.findViewById(R.id.tvNickname);
        TextView tvUsername = v.findViewById(R.id.tvUsername);
        tvNickname.setText(session.getNickname());
        tvUsername.setText("登录账号：" + session.getUsername());

        // 应用主题色到头部和操作按钮
        int color = ThemeManager.getPrimaryColor(requireContext());
        v.findViewById(R.id.headerBg).setBackgroundColor(color);
        Button btnNickname = v.findViewById(R.id.btnNickname);
        Button btnPassword = v.findViewById(R.id.btnPassword);
        Button btnTheme = v.findViewById(R.id.btnTheme);
        ColorStateList tint = ColorStateList.valueOf(color);
        btnNickname.setBackgroundTintList(tint);
        btnPassword.setBackgroundTintList(tint);
        btnTheme.setBackgroundTintList(tint);

        btnNickname.setOnClickListener(x -> showNicknameDialog());
        btnPassword.setOnClickListener(x -> showPasswordDialog());
        btnTheme.setOnClickListener(x -> showThemeDialog());
        v.findViewById(R.id.btnLogout).setOnClickListener(x -> logout());
    }

    // —— 修改昵称 ——
    private void showNicknameDialog() {
        EditText et = new EditText(requireContext());
        et.setText(session.getNickname());
        et.setHint("输入新昵称");
        new AlertDialog.Builder(requireContext())
                .setTitle("修改昵称")
                .setMessage("昵称仅用于显示，登录仍使用「用户名」")
                .setView(wrap(et))
                .setPositiveButton("保存", (d, w) -> {
                    String nick = et.getText().toString().trim();
                    if (nick.isEmpty()) { toast("昵称不能为空"); return; }
                    Map<String, String> body = new HashMap<>();
                    body.put("nickname", nick);
                    RetrofitClient.api().updateNickname(session.getUserId(), body)
                            .enqueue(new Callback<Map<String, Object>>() {
                                @Override public void onResponse(@NonNull Call<Map<String, Object>> c, @NonNull Response<Map<String, Object>> r) {
                                    if (r.isSuccessful()) {
                                        session.setNickname(nick);
                                        tvNickname.setText(nick);
                                        toast("昵称已更新");
                                    } else { toast("修改失败：" + r.code()); }
                                }
                                @Override public void onFailure(@NonNull Call<Map<String, Object>> c, @NonNull Throwable t) { toast("网络错误：" + t.getMessage()); }
                            });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // —— 修改密码 ——
    private void showPasswordDialog() {
        EditText etOld = new EditText(requireContext());
        etOld.setHint("原密码");
        etOld.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        EditText etNew = new EditText(requireContext());
        etNew.setHint("新密码");
        etNew.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        LinearLayout ll = new LinearLayout(requireContext());
        ll.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        ll.setPadding(pad, pad / 2, pad, 0);
        ll.addView(etOld);
        ll.addView(etNew);

        new AlertDialog.Builder(requireContext())
                .setTitle("修改密码")
                .setView(ll)
                .setPositiveButton("保存", (d, w) -> {
                    String oldP = etOld.getText().toString();
                    String newP = etNew.getText().toString();
                    if (oldP.isEmpty() || newP.isEmpty()) { toast("请填写完整"); return; }
                    Map<String, String> body = new HashMap<>();
                    body.put("oldPassword", oldP);
                    body.put("newPassword", newP);
                    RetrofitClient.api().changePassword(session.getUserId(), body)
                            .enqueue(new Callback<Map<String, String>>() {
                                @Override public void onResponse(@NonNull Call<Map<String, String>> c, @NonNull Response<Map<String, String>> r) {
                                    if (r.isSuccessful()) { toast("密码修改成功"); }
                                    else { toast("修改失败：原密码可能不对"); }
                                }
                                @Override public void onFailure(@NonNull Call<Map<String, String>> c, @NonNull Throwable t) { toast("网络错误：" + t.getMessage()); }
                            });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // —— 主题颜色 ——
    private void showThemeDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("选择主题颜色")
                .setItems(ThemeManager.NAMES, (d, which) -> {
                    ThemeManager.setPrimaryColor(requireContext(), ThemeManager.COLORS[which]);
                    toast("主题已切换为「" + ThemeManager.NAMES[which] + "」");
                    requireActivity().recreate();   // 重建以应用主题
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // —— 退出登录 ——
    private void logout() {
        new AlertDialog.Builder(requireContext())
                .setTitle("退出登录")
                .setMessage("确定要退出当前账号吗？")
                .setPositiveButton("退出", (d, w) -> {
                    session.clear();
                    Intent i = new Intent(requireContext(), LoginActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    requireActivity().finish();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /** 给单个 EditText 加内边距后放进对话框 */
    private View wrap(View child) {
        LinearLayout ll = new LinearLayout(requireContext());
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        ll.setPadding(pad, pad / 2, pad, 0);
        ll.addView(child);
        return ll;
    }

    private void toast(String m) { Toast.makeText(requireContext(), m, Toast.LENGTH_SHORT).show(); }
}
