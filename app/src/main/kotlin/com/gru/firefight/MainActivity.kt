package com.gru.firefight

import android.app.Activity
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.View
import com.gru.firefight.gfx.Camera
import com.gru.firefight.input.CameraController

class MainActivity : Activity() {
    private lateinit var surface: GLSurfaceView
    private val camera = Camera()
    private lateinit var renderer: GameRenderer
    private lateinit var controller: CameraController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        surface = GLSurfaceView(this)
        surface.setEGLContextClientVersion(3)
        surface.setEGLConfigChooser(8, 8, 8, 8, 0, 0)
        surface.preserveEGLContextOnPause = true
        renderer = GameRenderer(camera, applicationContext)
        surface.setRenderer(renderer)
        controller = CameraController(surface, camera) { x, y -> renderer.onTap(x, y) }
        surface.setOnTouchListener { _, event -> controller.onTouch(event) }
        setContentView(surface)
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
