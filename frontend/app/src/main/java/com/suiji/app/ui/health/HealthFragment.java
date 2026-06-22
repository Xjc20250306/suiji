package com.suiji.app.ui.health;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suiji.app.R;
import com.suiji.app.model.ApiRecord;
import com.suiji.app.net.RetrofitClient;
import com.suiji.app.ui.RecordAdapter;
import com.suiji.app.util.Session;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 健康模块：饮食(DIET) + 健身(FITNESS) 记录，顶部显示摄入/消耗汇总。
 */
public class HealthFragment extends Fragment {

    private TextView tvSummary;
    private RecordAdapter adapter;
    private Session session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle b) {
        return inflater.inflate(R.layout.fragment_health, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        session = new Session(requireContext());
        tvSummary = v.findViewById(R.id.tvSummary);
        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RecordAdapter(this::confirmDelete);
        rv.setAdapter(adapter);

        Button btnAnalyze = v.findViewById(R.id.btnAnalyze);
        btnAnalyze.setOnClickListener(view -> analyze(btnAnalyze));

        load();
    }

    /** 调用后端 AI 健康分析，结果用对话框展示。 */
    private void analyze(Button btn) {
        btn.setEnabled(false);
        btn.setText("分析中…");
        RetrofitClient.api().analyzeHealth(session.getUserId())
                .enqueue(new Callback<Map<String, String>>() {
                    @Override
                    public void onResponse(@NonNull Call<Map<String, String>> call,
                                           @NonNull Response<Map<String, String>> resp) {
                        if (!isAdded()) return;
                        btn.setEnabled(true);
                        btn.setText("🤖 AI 健康分析（今日）");
                        String text = resp.body() != null ? resp.body().get("analysis") : null;
                        if (text == null) text = "分析失败：" + resp.code();
                        new AlertDialog.Builder(requireContext())
                                .setTitle("🤖 AI 健康分析")
                                .setMessage(text)
                                .setPositiveButton("知道了", null)
                                .show();
                    }
                    @Override
                    public void onFailure(@NonNull Call<Map<String, String>> call, @NonNull Throwable t) {
                        if (!isAdded()) return;
                        btn.setEnabled(true);
                        btn.setText("🤖 AI 健康分析（今日）");
                        Toast.makeText(requireContext(), "网络错误：" + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void load() {
        // type 传 null 取全部，再筛 DIET + FITNESS
        RetrofitClient.api().records(session.getUserId(), null)
                .enqueue(new Callback<List<ApiRecord>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<ApiRecord>> call,
                                           @NonNull Response<List<ApiRecord>> resp) {
                        if (!isAdded()) return;
                        List<ApiRecord> all = resp.body() != null ? resp.body() : new ArrayList<>();
                        List<ApiRecord> health = new ArrayList<>();
                        int intake = 0, burned = 0;
                        for (ApiRecord r : all) {
                            if ("DIET".equals(r.type)) {
                                health.add(r);
                                if (r.calories != null) intake += r.calories;
                            } else if ("FITNESS".equals(r.type)) {
                                health.add(r);
                                if (r.caloriesBurned != null) burned += r.caloriesBurned;
                            }
                        }
                        adapter.setData(health);
                        tvSummary.setText(String.format("摄入 %d kcal · 消耗 %d kcal · 净 %d kcal",
                                intake, burned, intake - burned));
                    }
                    @Override
                    public void onFailure(@NonNull Call<List<ApiRecord>> call, @NonNull Throwable t) {
                        if (isAdded()) tvSummary.setText("加载失败：" + t.getMessage());
                    }
                });
    }

    private void confirmDelete(ApiRecord r) {
        new AlertDialog.Builder(requireContext())
                .setTitle("删除记录")
                .setMessage(r.summary())
                .setPositiveButton("删除", (d, w) -> doDelete(r))
                .setNegativeButton("取消", null)
                .show();
    }

    private void doDelete(ApiRecord r) {
        if (r.id == null) return;
        RetrofitClient.api().deleteRecord(r.id).enqueue(new Callback<Void>() {
            @Override public void onResponse(@NonNull Call<Void> c, @NonNull Response<Void> resp) {
                Toast.makeText(requireContext(), "已删除", Toast.LENGTH_SHORT).show();
                load();
            }
            @Override public void onFailure(@NonNull Call<Void> c, @NonNull Throwable t) {
                Toast.makeText(requireContext(), "删除失败：" + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
