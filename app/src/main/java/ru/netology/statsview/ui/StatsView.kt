package ru.netology.statsview.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.content.withStyledAttributes
import ru.netology.statsview.R
import ru.netology.statsview.utils.AndroidUtils
import kotlin.math.min

class StatsView @JvmOverloads constructor(
    context: Context,
    attributeSet: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : View(
    context,
    attributeSet,
    defStyleAttr,
    defStyleRes,
) {
    private var textSize = AndroidUtils.dp(context, 20).toFloat()
    private var lineWidth = AndroidUtils.dp(context, 5)
    private var colors = emptyList<Int>()

    private var currentRotation = 0f
    private var currentProgress = 0f
    private var progressAnimator: ValueAnimator? = null
    private var rotationAnimator: ValueAnimator? = null

    init {
        context.withStyledAttributes(attributeSet, R.styleable.StatsView) {
            textSize = getDimension(R.styleable.StatsView_textSize, textSize)
            lineWidth = getDimension(R.styleable.StatsView_lineWidth, lineWidth.toFloat()).toInt()
            colors = listOf(
                getColor(R.styleable.StatsView_color1, generateRandomColor()),
                getColor(R.styleable.StatsView_color2, generateRandomColor()),
                getColor(R.styleable.StatsView_color3, generateRandomColor()),
                getColor(R.styleable.StatsView_color4, generateRandomColor()),
            )
        }
    }

    private var rawData: List<Float> = emptyList()
    var data: List<Float> = emptyList()
        set(value) {
            rawData = value
            field = calculatePercentages(value)
            startAnimation()
        }

    private fun calculatePercentages(values: List<Float>): List<Float> {
        if (values.isEmpty()) return emptyList()

        val total = values.sum()
        if (total == 0F) return List(values.size) { 0F }

        return values.map { it / total }
    }

    private var radius = 0F
    private var center = PointF()
    private var oval = RectF()

    private val paint = Paint(
        Paint.ANTI_ALIAS_FLAG
    ).apply {
        strokeWidth = lineWidth.toFloat()
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = Paint(
        Paint.ANTI_ALIAS_FLAG
    ).apply {
        textSize = this@StatsView.textSize
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        radius = min(w, h) / 2F - lineWidth
        center = PointF(w / 2F, h / 2F)
        oval = RectF(
            center.x - radius,
            center.y - radius,
            center.x + radius,
            center.y + radius,
        )
    }

    private fun startAnimation() {
        progressAnimator?.cancel()
        progressAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 2000
            interpolator = LinearInterpolator()
            addUpdateListener { animator ->
                currentProgress = animator.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        if (data.isEmpty()) return

        val rotationAngle = currentProgress * 360f
        var startAngle = -90f + rotationAngle

        data.forEachIndexed { index, datum ->
            val angle = datum * 360F * currentProgress
            paint.color = colors.getOrNull(index) ?: generateRandomColor()

            canvas.drawArc(oval, startAngle, angle, false, paint)

            startAngle += datum * 360F
        }

        if (currentProgress >= 1f) {
            paint.color = colors.getOrNull(0) ?: generateRandomColor()
            canvas.drawArc(oval, -90f, 1f, false, paint)
        }

        canvas.drawText(
            "%.2f%%".format(data.sum() * 100 * currentProgress),
            center.x,
            center.y + textPaint.textSize / 4,
            textPaint
        )
    }

    fun generateRandomColor() = kotlin.random.Random.nextInt(0xFF000000.toInt(), 0xFFFFFFFF.toInt())
}