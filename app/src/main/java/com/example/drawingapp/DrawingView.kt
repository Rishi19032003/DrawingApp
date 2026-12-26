package com.example.drawingapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.graphics.createBitmap

class DrawingView(context: Context, attrs: AttributeSet): View(context, attrs){
    //drawing path
    private lateinit var drawPath: FingerPath
    //defines what to draw
    private lateinit var canvasPaint: Paint
    //defines how to draw
    private lateinit var drawPaint: Paint

    private var color = Color.BLACK
    private lateinit var canvas: Canvas
    private lateinit var canvasBitmap: Bitmap
    private var brushSize: Float = 0.toFloat()

    init{
        setUpDrawing()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        canvasBitmap = createBitmap(w, h, Bitmap.Config.ARGB_8888)
        canvas = Canvas(canvasBitmap)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawBitmap(canvasBitmap,0f,0f,drawPaint)
        if(!drawPath.isEmpty){
            drawPaint.strokeWidth = drawPath.brushThickness
            drawPaint.color = drawPath.color
            canvas.drawPath(drawPath, drawPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        val touchx = event?.x
        val touchy = event?.y

        when(event?.action){
            //event fired when we put the finger on the screen
            MotionEvent.ACTION_DOWN -> {
                drawPath.color = color
                drawPath.brushThickness = brushSize

                drawPath.reset()
                drawPath.moveTo(touchx!!, touchy!!)
            }

            //event keeps firing continuously when the user keeps moving his fingers on the screen
            //until they dont pick it up or remove
            MotionEvent.ACTION_MOVE -> {
                drawPath.lineTo(touchx!!, touchy!!)
            }

            //event will fire when the user stop and picks up their finger from the screen
            MotionEvent.ACTION_UP -> {
                drawPath = FingerPath(color, brushSize)
            }
            else -> return false
        }
        invalidate() // refreshing the layout in order to update the drawing changes
        return true
    }

    private fun setUpDrawing(){
        drawPaint = Paint()
        drawPath = FingerPath(color, brushSize)
        drawPaint.color = color
        drawPaint.style = Paint.Style.STROKE
        drawPaint.strokeJoin = Paint.Join.ROUND
        drawPaint.strokeCap = Paint.Cap.ROUND
        canvasPaint = Paint(Paint.DITHER_FLAG)
        brushSize = 20.toFloat()
    }

    internal inner class FingerPath(var color: Int, var brushThickness: Float): Path()
}