package com.suiji.app.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.suiji.app.R;
import com.suiji.app.model.ApiRecord;
import com.suiji.app.model.AuthModels.ParseRequest;
import com.suiji.app.net.RetrofitClient;
import com.suiji.app.util.Session;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 首页：今日概览 + 自然语言输入（核心入口）。
 */
public class HomeFragment extends Fragment {

    private TextView tvOverview, tvResult;
    private EditText etInput;
    private ProgressBar progress;
    private Session session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        session = new Session(requireContext());
        tvOverview = v.findViewById(R.id.tvOverview);
        tvResult = v.findViewById(R.id.tvResult);
        etInput = v.findViewById(R.id.etInput);
        progress = v.findViewById(R.id.progress);
        Button btnParse = v.findViewById(R.id.btnParse);
        btnParse.setOnClickListener(b -> parse());

        Button btnHistory = v.findViewById(R.id.btnHistory);
        btnHistory.setOnClickListener(b ->
                startActivity(new android.content.Intent(requireContext(),
                        com.suiji.app.ui.history.HistoryActivity.class)));

        loadOverview();
    }

    private void parse() {
        String text = etInput.getText().toString().trim();
        if (text.isEmpty()) {
            toast("请先输入内容");
            return;
        }
        progress.setVisibility(View.VISIBLE);
        RetrofitClient.api().parse(session.getUserId(), new ParseRequest(text))
                .enqueue(new Callback<List<ApiRecord>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<ApiRecord>> call,
                                           @NonNull Response<List<ApiRecord>> resp) {
                        progress.setVisibility(View.GONE);
                        if (resp.isSuccessful() && resp.body() != null) {
                            List<ApiRecord> records = resp.body();
                            if (records.isEmpty()) {
                                tvResult.setText("未识别出记录，换个说法试试～");
                            } else {
                                StringBuilder sb = new StringBuilder();
                                for (ApiRecord r : records) {
                                    sb.append(r.summary()).append("\n");
                                }
                                tvResult.setText(sb.toString().trim());
                                etInput.setText("");
                                loadOverview();   // 刷新概览
                            }
                        } else {
                            tvResult.setText("解析失败：" + resp.code());
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<ApiRecord>> call, @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        tvResult.setText("网络错误：" + t.getMessage());
                    }
                });
    }

    private void loadOverview() {
        RetrofitClient.api().overview(session.getUserId())
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(@NonNull Call<Map<String, Object>> call,
                                           @NonNull Response<Map<String, Object>> resp) {
                        if (resp.isSuccessful() && resp.body() != null) {
                            Map<String, Object> m = resp.body();
                            tvOverview.setText(String.format(
                                    "💰 支出 %s 元    🍜 摄入 %s kcal\n🏃 运动 %s 分钟    📚 学习 %s 分钟",
                                    str(m.get("expense")), str(m.get("calories")),
                                    str(m.get("exerciseMin")), str(m.get("studyMin"))));
                        } else {
                            tvOverview.setText("概览加载失败");
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Map<String, Object>> call, @NonNull Throwable t) {
                        tvOverview.setText("概览加载失败：" + t.getMessage());
                    }
                });
    }

    /** Gson 把数字解析为 Double，这里去掉多余的小数。 */
    private String str(Object o) {
        if (o == null) return "0";
        if (o instanceof Double) {
            double d = (Double) o;
            if (d == Math.floor(d)) return String.valueOf((long) d);
            return String.valueOf(d);
        }
        return o.toString();
    }

    private void toast(String msg) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
    }
}
