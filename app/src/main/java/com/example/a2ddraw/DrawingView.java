package com.example.a2ddraw;


import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class DrawingView extends View {

    public enum DrawObject {
        NONE, LINE, CURVE, CIRCLE, OVAL, SQUARE, RECT, TRIANGLE, TRAPEZOID, PARALLELOGRAM, CAT, DOG, HOUSE
    }

    private Paint strokePaint;
    private Paint fillPaint;
    private float unit;
    private DrawObject mode = DrawObject.NONE;

    // Позиции для кошки и собаки (левый верхний угол композиции)
    private float catX, catY;
    private float dogX, dogY;

    // Drag state
    private boolean draggingCat = false;
    private boolean draggingDog = false;
    private float lastTouchX, lastTouchY;

    // Примерные габариты (для hit-test’а), в unit
    private final float CAT_W_U = 14f, CAT_H_U = 18f;
    private final float DOG_W_U = 15f, DOG_H_U = 22f;

    public DrawingView(Context ctx) {
        super(ctx);
        init();
    }

    public DrawingView(Context ctx, AttributeSet attrs) {
        super(ctx, attrs);
        init();
    }

    public DrawingView(Context ctx, AttributeSet attrs, int defStyle) {
        super(ctx, attrs, defStyle);
        init();
    }

    private void init() {
        setLayerType(LAYER_TYPE_HARDWARE, null);

        strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setColor(Color.BLACK);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(dp(2));

        fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(Color.LTGRAY);

        unit = dp(12);

        // Стартовые координаты кошки/собаки
        catX = dp(24);
        catY = dp(120);

        dogX = dp(220);
        dogY = dp(110);
    }

    public void setMode(DrawObject m) {
        mode = m;

        // При включении кошки/собаки — просто перерисуем; перемещать можно будет жестом
        draggingCat = draggingDog = false;
        invalidate();
    }

    private float dp(float v) {
        return getResources().getDisplayMetrics().density * v;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.WHITE);
        canvas.translate(dp(16), dp(16));
int x=30;
int y=30;
        switch (mode) {
            case LINE:
                drawStraightLine(canvas, x, y);
                break;
            case CURVE:
                drawCurvedLine(canvas, x, y);
                break;
            case CIRCLE:
                drawCircle(canvas, x, y);
                break;
            case OVAL:
                drawOval(canvas, x, y);
                break;
            case SQUARE:
                drawSquare(canvas, x, y);
                break;
            case RECT:
                drawRectangle(canvas, x, y);
                break;
            case TRIANGLE:
                drawTriangle(canvas, x, y);
                break;
            case TRAPEZOID:
                drawTrapezoid(canvas, x, y);
                break;
            case PARALLELOGRAM:
                drawParallelogram(canvas, x, y);
                break;
            case HOUSE:
                drawHouse(canvas, x, y);
                break;
            case CAT:
                drawCat(canvas, catX, catY);
                break;
            case DOG:
                drawDog(canvas, dogX, dogY);
                break;
            case NONE:
            default:
                drawLabel(canvas, "Выберите фигуру/объект по кнопке сверху", 0, dp(12));
        }
    }

    /* =========================  Touch: перетаскивание кошки/собаки  ========================= */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Двигаем только если выбран режим CAT или DOG
        if (mode != DrawObject.CAT && mode != DrawObject.DOG) return false;

        float x = event.getX() - dp(16); // учитываем translate в onDraw
        float y = event.getY() - dp(16);

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (mode == DrawObject.CAT && hitCat(x, y)) {
                    draggingCat = true;
                    lastTouchX = x;
                    lastTouchY = y;
                    getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                } else if (mode == DrawObject.DOG && hitDog(x, y)) {
                    draggingDog = true;
                    lastTouchX = x;
                    lastTouchY = y;
                    getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                }
                return false;

            case MotionEvent.ACTION_MOVE:
                float dx = x - lastTouchX;
                float dy = y - lastTouchY;

                if (draggingCat) {
                    catX += dx;
                    catY += dy;
                    clampCat();
                    lastTouchX = x;
                    lastTouchY = y;
                    invalidate();
                    return true;
                } else if (draggingDog) {
                    dogX += dx;
                    dogY += dy;
                    clampDog();
                    lastTouchX = x;
                    lastTouchY = y;
                    invalidate();
                    return true;
                }
                return false;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                draggingCat = draggingDog = false;
                getParent().requestDisallowInterceptTouchEvent(false);
                return true;
        }
        return super.onTouchEvent(event);
    }

    private boolean hitCat(float x, float y) {
        RectF r = getCatBounds();
        return r.contains(x, y);
    }

    private boolean hitDog(float x, float y) {
        RectF r = getDogBounds();
        return r.contains(x, y);
    }

    private RectF getCatBounds() {
        // Примерная рамка вокруг рисунка кошки
        float w = CAT_W_U * unit, h = CAT_H_U * unit;
        return new RectF(catX, catY, catX + w, catY + h);
    }

    private RectF getDogBounds() {
        float w = DOG_W_U * unit, h = DOG_H_U * unit;
        return new RectF(dogX, dogY, dogX + w, dogY + h);
    }

    private void clampCat() {
        float w = CAT_W_U * unit, h = CAT_H_U * unit;
        float maxX = getWidth() - dp(16) - w;
        float maxY = getHeight() - dp(16) - h;
        catX = Math.max(0, Math.min(catX, maxX));
        catY = Math.max(0, Math.min(catY, maxY));
    }

    private void clampDog() {
        float w = DOG_W_U * unit, h = DOG_H_U * unit;
        float maxX = getWidth() - dp(16) - w;
        float maxY = getHeight() - dp(16) - h;
        dogX = Math.max(0, Math.min(dogX, maxX));
        dogY = Math.max(0, Math.min(dogY, maxY));
    }

    /* =========================  Блоки рисования фигур  ========================= */

    private void drawStraightLine(Canvas c, float x, float y) {
        drawLabel(c, "Прямая линия", x, y - dp(6));
        c.drawLine(x, y, x + 8 * unit, y, strokePaint);
        c.drawCircle(x, y, dp(2), strokePaint);
        c.drawCircle(x + 8 * unit, y, dp(2), strokePaint);
    }

    private void drawCurvedLine(Canvas c, float x, float y) {
        drawLabel(c, "Кривая линия (quad Bezier)", x, y - dp(6));
        Path p = new Path();
        p.moveTo(x, y);
        p.quadTo(x + 4 * unit, y - 6 * unit, x + 8 * unit, y);
        c.drawPath(p, strokePaint);

        Paint ctl = new Paint(strokePaint);
        ctl.setColor(Color.RED);
        c.drawCircle(x + 4 * unit, y - 6 * unit, dp(3), ctl);
    }

    private void drawCircle(Canvas c, float x, float y) {
        drawLabel(c, "Круг", x, y - dp(6));
        c.drawCircle(x + 4 * unit, y + 4 * unit, 4 * unit, strokePaint);
    }

    private void drawOval(Canvas c, float x, float y) {
        drawLabel(c, "Овал", x, y - dp(6));
        RectF r = new RectF(x, y, x + 10 * unit, y + 6 * unit);
        c.drawOval(r, strokePaint);
    }

    private void drawSquare(Canvas c, float x, float y) {
        drawLabel(c, "Квадрат", x, y - dp(6));
        RectF r = new RectF(x, y, x + 8 * unit, y + 8 * unit);
        c.drawRect(r, strokePaint);
    }

    private void drawRectangle(Canvas c, float x, float y) {
        drawLabel(c, "Прямоугольник", x, y - dp(6));
        RectF r = new RectF(x, y, x + 12 * unit, y + 8 * unit);
        c.drawRect(r, strokePaint);
    }

    private void drawTriangle(Canvas c, float x, float y) {
        drawLabel(c, "Треугольник", x, y - dp(6));
        Path p = new Path();
        p.moveTo(x + 6 * unit, y);
        p.lineTo(x, y + 8 * unit);
        p.lineTo(x + 12 * unit, y + 8 * unit);
        p.close();
        c.drawPath(p, strokePaint);
    }

    private void drawTrapezoid(Canvas c, float x, float y) {
        drawLabel(c, "Трапеция", x, y - dp(6));
        Path p = new Path();
        p.moveTo(x + 3 * unit, y);
        p.lineTo(x + 9 * unit, y);
        p.lineTo(x + 12 * unit, y + 8 * unit);
        p.lineTo(x, y + 8 * unit);
        p.close();
        c.drawPath(p, strokePaint);
    }

    private void drawParallelogram(Canvas c, float x, float y) {
        drawLabel(c, "Параллелограмм", x, y - dp(6));
        float shift = 3 * unit;
        Path p = new Path();
        p.moveTo(x + shift, y);
        p.lineTo(x + shift + 12 * unit, y);
        p.lineTo(x + 12 * unit, y + 8 * unit);
        p.lineTo(x, y + 8 * unit);
        p.close();
        c.drawPath(p, strokePaint);
    }

    /* =========================  Кошка/Собака/Дом  ========================= */

    private void drawCat(Canvas c, float x, float y) {
        drawLabel(c, "Кошка (перетаскивай)", x, y - dp(8));

        float r = 5 * unit;
        float cx = x + r + unit;
        float cy = y + r + unit;
        c.drawCircle(cx, cy, r, strokePaint);

        Path earL = new Path();
        earL.moveTo(cx - 3 * unit, cy - r);
        earL.lineTo(cx - unit, cy - r - 3 * unit);
        earL.lineTo(cx - unit / 2f, cy - r + unit);
        earL.close();
        c.drawPath(earL, strokePaint);

        Path earR = new Path();
        earR.moveTo(cx + 3 * unit, cy - r);
        earR.lineTo(cx + unit, cy - r - 3 * unit);
        earR.lineTo(cx + unit / 2f, cy - r + unit);
        earR.close();
        c.drawPath(earR, strokePaint);

        c.drawCircle(cx - 2 * unit, cy - unit, dp(2), strokePaint);
        c.drawCircle(cx + 2 * unit, cy - unit, dp(2), strokePaint);

        Path nose = new Path();
        nose.moveTo(cx, cy);
        nose.lineTo(cx - unit, cy + unit);
        nose.lineTo(cx + unit, cy + unit);
        nose.close();
        c.drawPath(nose, strokePaint);

        c.drawLine(cx - 2 * unit, cy + unit, cx - 6 * unit, cy + unit, strokePaint);
        c.drawLine(cx - 2 * unit, cy + 2 * unit, cx - 6 * unit, cy + 2 * unit, strokePaint);
        c.drawLine(cx + 2 * unit, cy + unit, cx + 6 * unit, cy + unit, strokePaint);
        c.drawLine(cx + 2 * unit, cy + 2 * unit, cx + 6 * unit, cy + 2 * unit, strokePaint);

        RectF body = new RectF(cx - 6 * unit, cy + 4 * unit, cx + 6 * unit, cy + 12 * unit);
        c.drawOval(body, strokePaint);

        Path tail = new Path();
        tail.moveTo(cx + 6 * unit, cy + 6 * unit);
        tail.quadTo(cx + 10 * unit, cy + 2 * unit, cx + 8 * unit, cy + 8 * unit);
        c.drawPath(tail, strokePaint);

        // Визуальная рамка hit-test (для отладки можно раскомментировать)
        // c.drawRect(getCatBounds(), strokePaint);
    }

    private void drawDog(Canvas c, float x, float y) {
        drawLabel(c, "Собака (перетаскивай)", x, y - dp(8));

        RectF head = new RectF(x, y, x + 10 * unit, y + 8 * unit);
        c.drawOval(head, strokePaint);

        RectF earL = new RectF(x - 2 * unit, y + unit, x + unit, y + 7 * unit);
        RectF earR = new RectF(x + 9 * unit, y + unit, x + 12 * unit, y + 7 * unit);
        c.drawOval(earL, strokePaint);
        c.drawOval(earR, strokePaint);

        c.drawCircle(x + 3 * unit, y + 3 * unit, dp(2), strokePaint);
        c.drawCircle(x + 7 * unit, y + 3 * unit, dp(2), strokePaint);

        c.drawCircle(x + 5 * unit, y + 5 * unit, dp(2.2f), strokePaint);

        c.drawLine(x + 5 * unit, y + 5 * unit, x + 6.5f * unit, y + 6.5f * unit, strokePaint);
        c.drawLine(x + 5 * unit, y + 5 * unit, x + 3.5f * unit, y + 6.5f * unit, strokePaint);

        RectF body = new RectF(x - unit, y + 8 * unit, x + 13 * unit, y + 16 * unit);
        c.drawRoundRect(body, dp(10), dp(10), strokePaint);

        c.drawRect(new RectF(x + unit, y + 16 * unit, x + 3 * unit, y + 20 * unit), strokePaint);
        c.drawRect(new RectF(x + 10 * unit, y + 16 * unit, x + 12 * unit, y + 20 * unit), strokePaint);

        Path tail = new Path();
        tail.moveTo(x + 13 * unit, y + 10 * unit);
        tail.quadTo(x + 16 * unit, y + 6 * unit, x + 14 * unit, y + 10 * unit);
        c.drawPath(tail, strokePaint);

        // c.drawRect(getDogBounds(), strokePaint);
    }

    private void drawHouse(Canvas c, float x, float y) {
        drawLabel(c, "Дом", x, y - dp(6));

        RectF body = new RectF(x, y + 4 * unit, x + 18 * unit, y + 20 * unit);
        c.drawRect(body, strokePaint);

        Path roof = new Path();
        roof.moveTo(x - unit, y + 4 * unit);
        roof.lineTo(x + 9 * unit, y - 4 * unit);
        roof.lineTo(x + 19 * unit, y + 4 * unit);
        roof.close();
        c.drawPath(roof, strokePaint);

        RectF chimney = new RectF(x + 13 * unit, y - 2 * unit, x + 15 * unit, y + 2 * unit);
        c.drawRect(chimney, strokePaint);

        RectF door = new RectF(x + 7.5f * unit, y + 12 * unit, x + 10.5f * unit, y + 20 * unit);
        c.drawRect(door, strokePaint);
        c.drawCircle(x + 10 * unit, y + 16 * unit, dp(2), strokePaint);

        RectF w1 = new RectF(x + 2 * unit, y + 8 * unit, x + 6 * unit, y + 12 * unit);
        RectF w2 = new RectF(x + 12 * unit, y + 8 * unit, x + 16 * unit, y + 12 * unit);
        c.drawRect(w1, strokePaint);
        c.drawRect(w2, strokePaint);
        c.drawLine(w1.centerX(), w1.top, w1.centerX(), w1.bottom, strokePaint);
        c.drawLine(w1.left, w1.centerY(), w1.right, w1.centerY(), strokePaint);
        c.drawLine(w2.centerX(), w2.top, w2.centerX(), w2.bottom, strokePaint);
        c.drawLine(w2.left, w2.centerY(), w2.right, w2.centerY(), strokePaint);

        Path path = new Path();
        path.moveTo(x + 7.5f * unit, y + 20 * unit);
        path.lineTo(x + 10.5f * unit, y + 20 * unit);
        path.lineTo(x + 13 * unit, y + 26 * unit);
        path.lineTo(x + 5 * unit, y + 26 * unit);
        path.close();
        c.drawPath(path, strokePaint);
    }

    /* =========================  Подписи  ========================= */
    private void drawLabel(Canvas c, String text, float x, float y) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTextSize(dp(10));
        p.setColor(0xFF333333);
        c.drawText(text, x, y, p);
    }
}
