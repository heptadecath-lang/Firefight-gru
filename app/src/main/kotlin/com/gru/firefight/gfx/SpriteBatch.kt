package com.gru.firefight.gfx

import android.opengl.GLES30
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer

/**
 * Batched textured quads in screen pixels. Vertex layout: x, y, u, v, r, g, b, a.
 * Quad corners are given in order: top-left, top-right, bottom-right, bottom-left.
 */
class SpriteBatch(private val maxQuads: Int = 2048) {
    private val verts = FloatArray(maxQuads * 4 * FLOATS_PER_VERTEX)
    private val vertexBuffer: FloatBuffer =
        ByteBuffer.allocateDirect(verts.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
    private var used = 0
    private var current: Texture? = null
    private var viewW = 1f
    private var viewH = 1f
    private var program = 0
    private var uView = 0
    private var uTex = 0
    private var vao = 0
    private var vbo = 0
    private var ebo = 0

    var drawCalls = 0
        private set

    fun create() {
        program = GlUtil.program(VERTEX_SRC, FRAGMENT_SRC)
        uView = GLES30.glGetUniformLocation(program, "u_view")
        uTex = GLES30.glGetUniformLocation(program, "u_tex")

        val indices = ShortArray(maxQuads * 6)
        for (i in 0 until maxQuads) {
            val v = (i * 4).toShort()
            val o = i * 6
            indices[o] = v
            indices[o + 1] = (v + 1).toShort()
            indices[o + 2] = (v + 2).toShort()
            indices[o + 3] = (v + 2).toShort()
            indices[o + 4] = (v + 3).toShort()
            indices[o + 5] = v
        }
        val indexBuffer: ShortBuffer =
            ByteBuffer.allocateDirect(indices.size * 2).order(ByteOrder.nativeOrder()).asShortBuffer()
        indexBuffer.put(indices).position(0)

        val ids = IntArray(3)
        GLES30.glGenVertexArrays(1, ids, 0)
        vao = ids[0]
        GLES30.glGenBuffers(2, ids, 1)
        vbo = ids[1]
        ebo = ids[2]

        GLES30.glBindVertexArray(vao)
        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, ebo)
        GLES30.glBufferData(GLES30.GL_ELEMENT_ARRAY_BUFFER, indices.size * 2, indexBuffer, GLES30.GL_STATIC_DRAW)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, verts.size * 4, null, GLES30.GL_STREAM_DRAW)
        val stride = FLOATS_PER_VERTEX * 4
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, stride, 0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 2, GLES30.GL_FLOAT, false, stride, 8)
        GLES30.glEnableVertexAttribArray(2)
        GLES30.glVertexAttribPointer(2, 4, GLES30.GL_FLOAT, false, stride, 16)
        GLES30.glBindVertexArray(0)
    }

    fun begin(viewWidth: Float, viewHeight: Float) {
        viewW = viewWidth
        viewH = viewHeight
        used = 0
        current = null
        drawCalls = 0
        GLES30.glUseProgram(program)
        GLES30.glUniform2f(uView, viewW, viewH)
        GLES30.glUniform1i(uTex, 0)
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_ONE, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        GLES30.glBindVertexArray(vao)
    }

    fun quad(
        tex: Texture,
        x0: Float, y0: Float, x1: Float, y1: Float,
        x2: Float, y2: Float, x3: Float, y3: Float,
        u0: Float, v0: Float, u1: Float, v1: Float,
        r: Float = 1f, g: Float = 1f, b: Float = 1f, a: Float = 1f
    ) {
        if (current !== tex) {
            flush()
            current = tex
        }
        if (used + 4 * FLOATS_PER_VERTEX > verts.size) flush()
        vertex(x0, y0, u0, v0, r, g, b, a)
        vertex(x1, y1, u1, v0, r, g, b, a)
        vertex(x2, y2, u1, v1, r, g, b, a)
        vertex(x3, y3, u0, v1, r, g, b, a)
    }

    /** Axis-aligned screen rectangle with an optional horizontal flip. */
    fun rect(
        tex: Texture, x: Float, y: Float, w: Float, h: Float,
        u0: Float = 0f, v0: Float = 0f, u1: Float = 1f, v1: Float = 1f,
        flipX: Boolean = false,
        r: Float = 1f, g: Float = 1f, b: Float = 1f, a: Float = 1f
    ) {
        val ua = if (flipX) u1 else u0
        val ub = if (flipX) u0 else u1
        quad(tex, x, y, x + w, y, x + w, y + h, x, y + h, ua, v0, ub, v1, r, g, b, a)
    }

    private fun vertex(x: Float, y: Float, u: Float, v: Float, r: Float, g: Float, b: Float, a: Float) {
        val d = verts
        var i = used
        d[i++] = x; d[i++] = y; d[i++] = u; d[i++] = v
        d[i++] = r; d[i++] = g; d[i++] = b; d[i++] = a
        used = i
    }

    fun flush() {
        val tex = current
        if (used == 0 || tex == null) {
            used = 0
            return
        }
        vertexBuffer.clear()
        vertexBuffer.put(verts, 0, used)
        vertexBuffer.flip()
        tex.bind()
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo)
        GLES30.glBufferSubData(GLES30.GL_ARRAY_BUFFER, 0, used * 4, vertexBuffer)
        val quads = used / (4 * FLOATS_PER_VERTEX)
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, quads * 6, GLES30.GL_UNSIGNED_SHORT, 0)
        used = 0
        drawCalls++
    }

    fun end() {
        flush()
        GLES30.glBindVertexArray(0)
    }

    companion object {
        private const val FLOATS_PER_VERTEX = 8

        private const val VERTEX_SRC = """#version 300 es
layout(location = 0) in vec2 a_pos;
layout(location = 1) in vec2 a_uv;
layout(location = 2) in vec4 a_color;
uniform vec2 u_view;
out vec2 v_uv;
out vec4 v_color;
void main() {
    v_uv = a_uv;
    v_color = vec4(a_color.rgb * a_color.a, a_color.a);
    gl_Position = vec4(a_pos.x / u_view.x * 2.0 - 1.0, 1.0 - a_pos.y / u_view.y * 2.0, 0.0, 1.0);
}
"""

        private const val FRAGMENT_SRC = """#version 300 es
precision mediump float;
in vec2 v_uv;
in vec4 v_color;
uniform sampler2D u_tex;
out vec4 o_color;
void main() {
    o_color = texture(u_tex, v_uv) * v_color;
}
"""
    }
}
