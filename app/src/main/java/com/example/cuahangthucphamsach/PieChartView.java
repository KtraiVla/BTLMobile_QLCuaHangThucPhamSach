package com.example.cuahangthucphamsach;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PieChartView extends View {
    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private RectF rectF = new RectF();
    private List<PieEntry> entries = new ArrayList<>();
    private int[] colors = {
        Color.parseColor("#4CAF50"), Color.parseColor("#2196F3"),
        Color.parseColor("#FF9800"), Color.parseColor("#F44336"),
        Color.parseColor("#9C27B0"), Color.parseColor("#00BCD4")
    };

    public static class PieEntry {
        String label;
        float value;

        public PieEntry(String label, float value) {
            this.label = label;
            this.value = value;
        }
    }

    public PieChartView(Context context) {
        super(context);
        init();
    }

    public PieChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(30f);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
    }

    public void setData(List<PieEntry> entries) {
        this.entries = entries;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (entries == null || entries.isEmpty()) return;

        float totalValue = 0;
        for (PieEntry entry : entries) {
            totalValue += entry.value;
        }
        if (totalValue == 0) return;

        float width = getWidth();
        float height = getHeight();
        float centerX = width / 2;
        float centerY = height / 2;
        float radius = Math.min(width, height) / 2 * 0.8f;
        rectF.set(centerX - radius, centerY - radius, centerX + radius, centerY + radius);

        float startAngle = 0;
        for (int i = 0; i < entries.size(); i++) {
            PieEntry entry = entries.get(i);
            float sweepAngle = (entry.value / totalValue) * 360;
            
            // Draw arc
            paint.setColor(colors[i % colors.length]);
            canvas.drawArc(rectF, startAngle, sweepAngle, true, paint);

            // Draw percentage text
            float percentage = (entry.value / totalValue) * 100;
            if (percentage > 5) { // Only show text if slice is large enough
                float middleAngle = startAngle + sweepAngle / 2;
                double radians = Math.toRadians(middleAngle);
                
                // Position text in the middle of the slice
                float textRadius = radius * 0.75f; 
                float x = (float) (centerX + textRadius * Math.cos(radians));
                float y = (float) (centerY + textRadius * Math.sin(radians));

                // Adjust y to center text vertically
                float textHeight = textPaint.descent() - textPaint.ascent();
                float textOffset = (textHeight / 2) - textPaint.descent();

                String label = String.format(Locale.getDefault(), "%.1f%%", percentage);
                canvas.drawText(label, x, y + textOffset, textPaint);
            }

            startAngle += sweepAngle;
        }

        // Draw center hole (Donut style)
        paint.setColor(Color.WHITE);
        canvas.drawCircle(centerX, centerY, radius * 0.55f, paint);
    }
}
