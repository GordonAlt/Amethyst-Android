package net.kdt.pojavlaunch.customcontrols;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;

import java.util.ArrayList;
import java.util.List;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class SkinRenderer implements GLSurfaceView.Renderer {
    private final Context context;
    private int program;
    private int aPos, aUV, uMVP, uTex;
    private int texSkin, texCape;
    private final float[] proj = new float[16];
    private final float[] view = new float[16];
    private final float[] model = new float[16];
    private final float[] tmp = new float[16];
    private final float[] mvp = new float[16];
    private volatile byte[] pendingSkin;
    private volatile byte[] pendingCape;
    private boolean legacy;
    private boolean slim;
    private final List<Part> skinParts = new ArrayList<>();
    private final List<Part> outerParts = new ArrayList<>();
    private Part capePart;
    private long start;

    public SkinRenderer(Context context) {
        this.context = context;
        this.start = System.currentTimeMillis();
        this.pendingSkin = createDefaultSkinBytes();
    }

    public void setSkinBytes(byte[] pngBytes) { pendingSkin = pngBytes; }
    public void setCapeBytes(byte[] pngBytes) { pendingCape = pngBytes; }
    public void setSlim(boolean slim) { if (this.slim != slim) { this.slim = slim; buildModel(); } }
    public void setDefaultSkin() { pendingSkin = createDefaultSkinBytes(); }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES20.glClearColor(0.06f, 0.07f, 0.10f, 1f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        program = createProgram(VERT, FRAG);
        if (program != 0) {
            aPos = GLES20.glGetAttribLocation(program, "aPos");
            aUV = GLES20.glGetAttribLocation(program, "aUV");
            uMVP = GLES20.glGetUniformLocation(program, "uMVP");
            uTex = GLES20.glGetUniformLocation(program, "uTex");
        }
        buildModel();
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        float aspect = (float) width / (float) (height == 0 ? 1 : height);
        Matrix.perspectiveM(proj, 0, 40f, aspect, 0.1f, 100f);
        Matrix.setLookAtM(view, 0, 0f, 1f, 7f, 0f, 0.9f, 0f, 0f, 1f, 0f);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        if (pendingSkin != null) {
            byte[] b = pendingSkin; pendingSkin = null;
            if (b == null || b.length == 0) return;
            android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            android.graphics.BitmapFactory.decodeByteArray(b, 0, b.length, o);
            boolean newLegacy = (o.outHeight == 32);
            if (newLegacy != legacy) { legacy = newLegacy; buildModel(); }
            if (texSkin != 0) deleteTex(texSkin);
            texSkin = loadTexture(b);
        }
        if (pendingCape != null) {
            byte[] b = pendingCape; pendingCape = null;
            if (texCape != 0) deleteTex(texCape);
            texCape = loadTexture(b);
        }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        if (program == 0 || texSkin == 0) return;

        float t = (System.currentTimeMillis() - start) / 1000f;
        float bob = (float) (Math.sin(t * 2.0) * 0.3 / 16.0);
        float headSway = (float) (Math.sin(t * 1.0) * 2.0);
        float armSwing = (float) (Math.sin(t * 1.0) * 4.0);
        float capeSway = (float) (Math.sin(t * 1.0) * 4.7);

        GLES20.glUseProgram(program);

        // cape first
        if (capePart != null && texCape != 0) {
            capePart.angle = capeSway;
            drawPart(capePart, texCape, 1, 0, 0, 0, 0);
        }

        // body parts
        for (Part p : skinParts) {
            p.angle = 0;
            // assign animation by name
            if (p.name.equals("head")) p.angle = headSway;
            else if (p.name.equals("rightArm")) p.angle = armSwing;
            else if (p.name.equals("leftArm")) p.angle = -armSwing;
            p.bob = (p.name.equals("body") || p.name.equals("head")) ? bob : 0;
            drawPart(p, texSkin, p.axis, p.bob, 0, 0, 0);
        }
        // outer layer
        for (Part p : outerParts) {
            p.angle = 0;
            if (p.name.equals("head")) p.angle = headSway;
            else if (p.name.equals("rightArm")) p.angle = armSwing;
            else if (p.name.equals("leftArm")) p.angle = -armSwing;
            p.bob = (p.name.equals("body") || p.name.equals("head")) ? bob : 0;
            drawPart(p, texSkin, p.axis, p.bob, 0, 0, 0);
        }
    }

    private void drawPart(Part p, int tex, int axis, float bob, float rx, float ry, float rz) {
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, p.x, p.y + bob, p.z);
        // pivot
        if (p.pivot == 1) Matrix.translateM(model, 0, 0, p.h / 2f, 0);
        else if (p.pivot == 2) Matrix.translateM(model, 0, 0, -p.h / 2f, 0);
        if (axis == 0) Matrix.rotateM(model, 0, p.angle, 1, 0, 0);
        else if (axis == 1) Matrix.rotateM(model, 0, p.angle, 0, 1, 0);
        else Matrix.rotateM(model, 0, p.angle, 0, 0, 1);
        if (p.pivot == 1) Matrix.translateM(model, 0, 0, -p.h / 2f, 0);
        else if (p.pivot == 2) Matrix.translateM(model, 0, 0, p.h / 2f, 0);

        Matrix.multiplyMM(tmp, 0, view, 0, model, 0);
        Matrix.multiplyMM(mvp, 0, proj, 0, tmp, 0);

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex);
        GLES20.glUniformMatrix4fv(uMVP, 1, false, mvp, 0);
        GLES20.glUniform1i(uTex, 0);

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 5 * 4, p.vertexBuffer);
        // uv offset
        p.vertexBuffer.position(3);
        GLES20.glVertexAttribPointer(aUV, 2, GLES20.GL_FLOAT, false, 5 * 4, p.vertexBuffer);
        GLES20.glEnableVertexAttribArray(aPos);
        GLES20.glEnableVertexAttribArray(aUV);

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, p.indexCount, GLES20.GL_UNSIGNED_SHORT, p.indexBuffer);
    }

    private byte[] createDefaultSkinBytes() {
        android.graphics.Bitmap bmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(bmp);
        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setColor(0xFFC9A679);
        canvas.drawRect(0, 0, 64, 64, paint);
        paint.setColor(0xFF3B2F2F);
        canvas.drawRect(8 * 2, 8 * 2, 8 * 2 + 2 * 2, 8 * 2 + 2 * 2, paint);
        canvas.drawRect(8 * 2 + 4 * 2, 8 * 2, 8 * 2 + 6 * 2, 8 * 2 + 2 * 2, paint);
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out);
        bmp.recycle();
        return out.toByteArray();
    }

    private int loadTexture(byte[] pngBytes) {
        Bitmap bmp = BitmapFactory.decodeByteArray(pngBytes, 0, pngBytes.length);
        if (bmp == null) return 0;
        int[] t = new int[1];
        GLES20.glGenTextures(1, t, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, t[0]);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST);
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0);
        bmp.recycle();
        return t[0];
    }

    private void deleteTex(int t) {
        int[] a = {t};
        GLES20.glDeleteTextures(1, a, 0);
    }

    private void buildModel() {
        skinParts.clear();
        outerParts.clear();
        float s = 1f / 16f;
        // head
        skinParts.add(box("head", 0, 1.5f, 0, 8, 8, 8, uv(0, 8, 8, 8, 16, 8, 8, 8, 8, 0, 8, 8, 16, 0, 8, 8, 8, 8, 8, 8, 24, 8, 8, 8), 1, 0));
        // body
        skinParts.add(box("body", 0, 0.625f, 0, 8, 12, 4, uv(16, 20, 4, 12, 28, 20, 4, 12, 20, 16, 8, 4, 28, 16, 8, 4, 20, 20, 8, 12, 32, 20, 8, 12), 0, 0));
        int aw = slim ? 3 : 4;
        // right arm
        skinParts.add(box("rightArm", 0.3125f, 0.625f, 0, aw, 12, 4, uv(40, 20, 4, 12, 44, 20, 4, 12, 44, 16, 4, 4, 48, 16, 4, 4, 44, 20, 4, 12, 48, 20, 4, 12), 0, 2));
        // left arm
        skinParts.add(box("leftArm", -0.3125f, 0.625f, 0, aw, 12, 4, uv(40, 20, 4, 12, 44, 20, 4, 12, 44, 16, 4, 4, 48, 16, 4, 4, 44, 20, 4, 12, 48, 20, 4, 12), 0, 2));
        // right leg
        skinParts.add(box("rightLeg", 0.125f, -0.375f, 0, 4, 12, 4, uv(0, 20, 4, 12, 4, 20, 4, 12, 4, 16, 4, 4, 8, 16, 4, 4, 4, 20, 4, 12, 8, 20, 4, 12), 0, 2));
        // left leg
        skinParts.add(box("leftLeg", -0.125f, -0.375f, 0, 4, 12, 4, uv(0, 20, 4, 12, 4, 20, 4, 12, 4, 16, 4, 4, 8, 16, 4, 4, 4, 20, 4, 12, 8, 20, 4, 12), 0, 2));

        // outer layer (scaled slightly)
        float o = 0.03125f;
        outerParts.add(box("head", 0, 1.5f, 0, 8 + o, 8 + o, 8 + o, uv(32, 8, 8, 8, 48, 8, 8, 8, 40, 0, 8, 8, 48, 0, 8, 8, 40, 8, 8, 8, 56, 8, 8, 8), 1, 0));
        outerParts.add(box("body", 0, 0.625f, 0, 8 + o, 12 + o, 4 + o, uv(16, 36, 4, 12, 28, 36, 4, 12, 20, 32, 8, 4, 28, 32, 8, 4, 20, 36, 8, 12, 32, 36, 8, 12), 0, 0));
        outerParts.add(box("rightArm", 0.3125f, 0.625f, 0, (slim?3:4) + o, 12 + o, 4 + o, uv(40, 36, 4, 12, 44, 36, 4, 12, 44, 32, 4, 4, 48, 32, 4, 4, 44, 36, 4, 12, 48, 36, 4, 12), 0, 2));
        outerParts.add(box("leftArm", -0.3125f, 0.625f, 0, (slim?3:4) + o, 12 + o, 4 + o, uv(40, 36, 4, 12, 44, 36, 4, 12, 44, 32, 4, 4, 48, 32, 4, 4, 44, 36, 4, 12, 48, 36, 4, 12), 0, 2));
        outerParts.add(box("rightLeg", 0.125f, -0.375f, 0, 4 + o, 12 + o, 4 + o, uv(0, 36, 4, 12, 4, 36, 4, 12, 4, 32, 4, 4, 8, 32, 4, 4, 4, 36, 4, 12, 8, 36, 4, 12), 0, 2));
        outerParts.add(box("leftLeg", -0.125f, -0.375f, 0, 4 + o, 12 + o, 4 + o, uv(0, 36, 4, 12, 4, 36, 4, 12, 4, 32, 4, 4, 8, 32, 4, 4, 4, 36, 4, 12, 8, 36, 4, 12), 0, 2));

        // cape
        capePart = box("cape", 0, 0.75f, -0.125f, 10, 16, 1, uvCape(), 2, 2);
    }

    // helper to convert pixel UV array of 6 faces * 4 floats (x,y,w,h) to float[] of 24*2? We'll store in Part via box
    private float[] uv(float... v) { return v; }

    private float[] uvCape() {
        // whole texture for front/back
        return new float[] {
            0,0,64,32, 0,0,64,32, 0,0,64,32, 0,0,64,32, 0,0,64,32, 0,0,64,32
        };
    }

    private Part box(String name, float x, float y, float z, float w, float h, float d, float[] uvs, int pivot, int axis) {
        Part p = new Part();
        p.name = name;
        p.x = x * (1f/16f);
        p.y = y * (1f/16f);
        p.z = z * (1f/16f);
        p.w = w * (1f/16f);
        p.h = h * (1f/16f);
        p.d = d * (1f/16f);
        p.pivot = pivot;
        p.axis = axis;
        // build vertices
        float hw = p.w/2, hh = p.h/2, hd = p.d/2;
        float[] verts = new float[24 * 5];
        float[][] faceVerts = {
            {hw,-hh,-hd, hw,-hh,hd, hw,hh,hd, hw,hh,-hd}, // right
            {-hw,-hh,hd, -hw,-hh,-hd, -hw,hh,-hd, -hw,hh,hd}, // left
            {-hw,hh,-hd, hw,hh,-hd, hw,hh,hd, -hw,hh,hd}, // top
            {-hw,-hh,hd, hw,-hh,hd, hw,-hh,-hd, -hw,-hh,-hd}, // bottom
            {-hw,-hh,-hd, hw,-hh,-hd, hw,hh,-hd, -hw,hh,-hd}, // front
            {hw,-hh,hd, -hw,-hh,hd, -hw,hh,hd, hw,hh,hd} // back
        };
        short[] idx = new short[36];
        int vi = 0, ii = 0;
        for (int f = 0; f < 6; f++) {
            float ux = uvs[f*4], uy = uvs[f*4+1], uw = uvs[f*4+2], uh = uvs[f*4+3];
            float vScale = legacy ? 2f : 1f;
            float u0 = ux / 64f;
            float v0 = (uy * vScale) / 64f;
            float u1 = (ux + uw) / 64f;
            float v1 = ((uy + uh) * vScale) / 64f;
            for (int k = 0; k < 4; k++) {
                verts[vi++] = faceVerts[f][k*3];
                verts[vi++] = faceVerts[f][k*3+1];
                verts[vi++] = faceVerts[f][k*3+2];
                if (k == 0) { verts[vi++] = u0; verts[vi++] = v0; }
                else if (k == 1) { verts[vi++] = u1; verts[vi++] = v0; }
                else if (k == 2) { verts[vi++] = u1; verts[vi++] = v1; }
                else { verts[vi++] = u0; verts[vi++] = v1; }
            }
            short base = (short)((f)*4);
            idx[ii++] = base; idx[ii++] = (short)(base+1); idx[ii++] = (short)(base+2);
            idx[ii++] = base; idx[ii++] = (short)(base+2); idx[ii++] = (short)(base+3);
        }
        ByteBuffer vb = ByteBuffer.allocateDirect(verts.length * 4);
        vb.order(ByteOrder.nativeOrder());
        FloatBuffer fb = vb.asFloatBuffer();
        fb.put(verts);
        fb.position(0);
        ByteBuffer ib = ByteBuffer.allocateDirect(idx.length * 2);
        ib.order(ByteOrder.nativeOrder());
        ShortBuffer sb = ib.asShortBuffer();
        sb.put(idx);
        sb.position(0);
        p.vertexBuffer = fb;
        p.indexBuffer = ib;
        p.indexCount = idx.length;
        return p;
    }

    private static final String VERT =
        "uniform mat4 uMVP;\n" +
        "attribute vec3 aPos;\n" +
        "attribute vec2 aUV;\n" +
        "varying vec2 vUV;\n" +
        "void main(){ gl_Position = uMVP * vec4(aPos,1.0); vUV = aUV; }\n";

    private static final String FRAG =
        "precision mediump float;\n" +
        "uniform sampler2D uTex;\n" +
        "varying vec2 vUV;\n" +
        "void main(){ gl_FragColor = texture2D(uTex, vUV); }\n";

    private int createProgram(String v, String f) {
        int vs = compile(GLES20.GL_VERTEX_SHADER, v);
        int fs = compile(GLES20.GL_FRAGMENT_SHADER, f);
        int p = GLES20.glCreateProgram();
        GLES20.glAttachShader(p, vs);
        GLES20.glAttachShader(p, fs);
        GLES20.glLinkProgram(p);
        return p;
    }
    private int compile(int type, String src) {
        int s = GLES20.glCreateShader(type);
        GLES20.glShaderSource(s, src);
        GLES20.glCompileShader(s);
        return s;
    }

    private static class Part {
        String name;
        float x, y, z, w, h, d;
        int pivot;
        int axis;
        float angle;
        float bob;
        FloatBuffer vertexBuffer;
        ByteBuffer indexBuffer;
        int indexCount;
    }
}
