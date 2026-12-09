package com.gru.firefight

import android.app.Activity
import android.graphics.Color
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.gru.firefight.gfx.Camera
import com.gru.firefight.input.CameraController
import com.gru.firefight.orders.OrderType

class MainActivity : Activity() {
    private lateinit var surface: GLSurfaceView
    private val camera = Camera()
    private lateinit var renderer: GameRenderer
    private lateinit var controller: CameraController
    private lateinit var hud: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        surface = GLSurfaceView(this)
        surface.setEGLContextClientVersion(3)
        surface.setEGLConfigChooser(8, 8, 8, 8, 0, 0)
        surface.preserveEGLContextOnPause = true
        renderer = GameRenderer(camera, applicationContext)
        renderer.hudListener = { text -> runOnUiThread { hud.text = text } }
        surface.setRenderer(renderer)
        controller = CameraController(surface, camera) { x, y -> renderer.onTap(x, y) }
        surface.setOnTouchListener { _, event -> controller.onTouch(event) }

        hud = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 13f
            setBackgroundColor(0x99000000.toInt())
            setPadding(24, 16, 24, 16)
        }

        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (mode in OrderType.values()) {
            bar.addView(button(mode.label) { surface.queueEvent { renderer.setMode(mode) } })
        }
        bar.addView(button("Пауза") { surface.queueEvent { renderer.togglePause() } })
        bar.addView(button("x1/x2") { surface.queueEvent { renderer.toggleSpeed() } })

        val root = FrameLayout(this)
        root.addView(surface, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        root.addView(hud, FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT, Gravity.TOP))
        root.addView(bar, FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT, Gravity.BOTTOM))
        setContentView(root)
    }

    private fun button(label: String, onClick: () -> Unit): Button = Button(this).apply {
        text = label
        textSize = 11f
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
    }

    override fun onResume() {
        super.onResume()
        surface.onResume()
        surface.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
    }

    override fun onPause() {
        surface.onPause()
        super.onPause()
    }
}
