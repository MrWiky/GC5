package com.example.myapplication;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLUtils;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.opengles.GL10;

public class Cube {

    private FloatBuffer vertexBuffer;
    private FloatBuffer textureBuffer;

    private int[] textures = new int[1];

    private float scroll = 0;

    // 6 fețe cub (24 vertices)
    private float[] vertices = {
            // front
            -1, -1,  1,   1, -1,  1,   1,  1,  1,  -1,  1,  1,
            // back
            -1, -1, -1,  -1,  1, -1,   1,  1, -1,   1, -1, -1,
            // left
            -1, -1, -1,  -1, -1,  1,  -1,  1,  1,  -1,  1, -1,
            // right
            1, -1, -1,   1,  1, -1,   1,  1,  1,   1, -1,  1,
            // top
            -1,  1, -1,  -1,  1,  1,   1,  1,  1,   1,  1, -1,
            // bottom
            -1, -1, -1,   1, -1, -1,   1, -1,  1,  -1, -1,  1
    };

    private float[] texCoords = {
            0,0, 1,0, 1,1, 0,1,
            0,0, 1,0, 1,1, 0,1,
            0,0, 1,0, 1,1, 0,1,
            0,0, 1,0, 1,1, 0,1,
            0,0, 1,0, 1,1, 0,1,
            0,0, 1,0, 1,1, 0,1
    };

    public Cube() {

        vertexBuffer = makeBuffer(vertices);
        textureBuffer = makeBuffer(texCoords);
    }

    // ---------------- TEXTURE LOAD ----------------
    public void loadTexture(GL10 gl, Context context, int resId) {

        Bitmap bmp = BitmapFactory.decodeResource(
                context.getResources(),
                resId
        );

        gl.glGenTextures(1, textures, 0);
        gl.glBindTexture(GL10.GL_TEXTURE_2D, textures[0]);

        gl.glTexParameterf(GL10.GL_TEXTURE_2D,
                GL10.GL_TEXTURE_MIN_FILTER,
                GL10.GL_LINEAR);

        gl.glTexParameterf(GL10.GL_TEXTURE_2D,
                GL10.GL_TEXTURE_MAG_FILTER,
                GL10.GL_LINEAR);

        GLUtils.texImage2D(GL10.GL_TEXTURE_2D, 0, bmp, 0);

        bmp.recycle();
    }

    // ---------------- DRAW ----------------
    public void draw(GL10 gl) {

        scroll += 0.01f;

        float s = scroll % 1.0f;

        // optional UV animation
        float[] animated = new float[texCoords.length];
        for (int i = 0; i < texCoords.length; i += 2) {
            animated[i] = texCoords[i] + s;
            animated[i + 1] = texCoords[i + 1] + s;
        }

        textureBuffer.clear();
        textureBuffer.put(animated);
        textureBuffer.position(0);

        gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);
        gl.glEnableClientState(GL10.GL_TEXTURE_COORD_ARRAY);

        gl.glVertexPointer(3, GL10.GL_FLOAT, 0, vertexBuffer);
        gl.glTexCoordPointer(2, GL10.GL_FLOAT, 0, textureBuffer);

        gl.glBindTexture(GL10.GL_TEXTURE_2D, textures[0]);

        gl.glDrawArrays(GL10.GL_TRIANGLE_FAN, 0, 24);

        gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
        gl.glDisableClientState(GL10.GL_TEXTURE_COORD_ARRAY);
    }

    private FloatBuffer makeBuffer(float[] arr) {
        ByteBuffer bb = ByteBuffer.allocateDirect(arr.length * 4);
        bb.order(ByteOrder.nativeOrder());
        FloatBuffer fb = bb.asFloatBuffer();
        fb.put(arr);
        fb.position(0);
        return fb;
    }
}