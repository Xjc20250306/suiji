package com.suiji.app.ui.expense;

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

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.suiji.app.R;
import com.suiji.app.model.ApiRecord;
import com.suiji.app.net.RetrofitClient;
import com.suiji.app.ui.RecordAdapter;
import com.suiji.app.util.Session;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 记账模块：支出列表 + 按分类的饼图 + 合计。
 */
public class ExpenseFragment extends Fragment {

    private TextView tvTotal;
    private PieChart pieChart;
    private RecordAdapter adapter;
    private Session session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle b) {
        return inflater.inflate(R.layout.fragment_expense, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        session = new Session(requireContext());
        tvTotal = v.findViewById(R.id.tvTotal);
        pieChart = v.findViewById(R.id.pieChart);
        pieChart.getDescription().setEnabled(false);
        pieChart.setEntryLabelColor(android.graphics.Color.DKGRAY);

        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RecordAdapter(this::confirmDelete);
        rv.setAdapter(adapter);

        load();
    }

    private void load() {
        RetrofitClient.api().records(session.getUserId(), "EXPENSE")
                .enqueue(new Callback<List<ApiRecord>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<ApiRecord>> call,
                                           @NonNull Response<List<ApiRecord>> resp) {
                        if (!isAdded()) return;
                        List<ApiRecord> list = resp.body() != null ? resp.body() : new ArrayList<>();
                        adapter.setData(list);
                        render(list);
                    }
                    @Override
                    public void onFailure(@NonNull Call<List<ApiRecord>> call, @NonNull Throwable t) {
                        if (isAdded()) tvTotal.setText("加载失败：" + t.getMessage());
                    }
                });
    }

    private void render(List<ApiRecord> list) {
        double total = 0;
        Map<String, Float> byCat = new LinkedHashMap<>();
        for (ApiRecord r : list) {
            if (r.amount == null) continue;
            if ("INCOME".equals(r.direction)) continue;     // 只统计支出
            total += r.amount;
            String cat = r.category == null ? "其他" : r.category;
            byCat.put(cat, byCat.getOrDefault(cat, 0f) + r.amount.floatValue());
        }
        tvTotal.setText(String.format("支出合计 ¥%.2f", total));

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Float> e : byCat.entrySet()) {
            entries.add(new PieEntry(e.getValue(), e.getKey()));
        }
        if (entries.isEmpty()) {
            pieChart.clear();
            return;
        }
        PieDataSet ds = new PieDataSet(entries, "");
        ds.setColors(ColorTemplate.MATERIAL_COLORS);
        ds.setValueTextSize(12f);
        PieData data = new PieData(ds);
        pieChart.setData(data);
        pieChart.animateY(500);
        pieChart.invalidate();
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
