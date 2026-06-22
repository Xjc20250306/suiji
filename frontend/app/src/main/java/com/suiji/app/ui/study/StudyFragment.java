package com.suiji.app.ui.study;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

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
 * 学习模块：学习记录列表 + 累计时长。
 */
public class StudyFragment extends Fragment {

    private TextView tvSummary;
    private RecordAdapter adapter;
    private Session session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle b) {
        return inflater.inflate(R.layout.fragment_study, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        session = new Session(requireContext());
        tvSummary = v.findViewById(R.id.tvSummary);
        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RecordAdapter(this::confirmDelete);
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        RetrofitClient.api().records(session.getUserId(), "STUDY")
                .enqueue(new Callback<List<ApiRecord>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<ApiRecord>> call,
                                           @NonNull Response<List<ApiRecord>> resp) {
                        if (!isAdded()) return;
                        List<ApiRecord> list = resp.body() != null ? resp.body() : new ArrayList<>();
                        adapter.setData(list);
                        int total = 0;
                        for (ApiRecord r : list) if (r.duration != null) total += r.duration;
                        tvSummary.setText(String.format("累计学习 %d 分钟（%.1f 小时）· 共 %d 条",
                                total, total / 60.0, list.size()));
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
