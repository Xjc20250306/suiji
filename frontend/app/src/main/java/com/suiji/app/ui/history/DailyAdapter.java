package com.suiji.app.ui.history;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suiji.app.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 每日汇总列表适配器。每项是后端返回的 Map：
 * {date, expense, calories, exerciseMin, studyMin, count}
 */
public class DailyAdapter extends RecyclerView.Adapter<DailyAdapter.VH> {

    private final List<Map<String, Object>> data = new ArrayList<>();

    public void setData(List<Map<String, Object>> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_daily, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Map<String, Object> m = data.get(position);
        h.date.setText((String) m.get("date"));
        int count = (int) num(m.get("count"));
        if (count == 0) {
            h.detail.setText("无记录");
        } else {
            h.detail.setText(String.format("💰 ¥%.2f   🍜 %d kcal   🏃 %d 分   📚 %d 分",
                    num(m.get("expense")), (int) num(m.get("calories")),
                    (int) num(m.get("exerciseMin")), (int) num(m.get("studyMin"))));
        }
    }

    @Override
    public int getItemCount() { return data.size(); }

    /** Gson 把 JSON 数字解析为 Double，这里统一转 double。 */
    private double num(Object o) {
        if (o instanceof Number) return ((Number) o).doubleValue();
        return 0;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView date, detail;
        VH(@NonNull View v) {
            super(v);
            date = v.findViewById(R.id.tvDate);
            detail = v.findViewById(R.id.tvDetail);
        }
    }
}
