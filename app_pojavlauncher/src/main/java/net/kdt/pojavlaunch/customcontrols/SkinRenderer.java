package net.kdt.pojavlaunch.customcontrols;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;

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
    private volatile boolean slim;
    private volatile boolean modelDirty = true;

    private boolean legacy;
    private int skinTexW = 64;
    private int skinTexH = 64;
    private int capeTexW = 64;
    private int capeTexH = 32;

    private final java.util.List<Part> skinParts = new java.util.ArrayList<>();
    private final java.util.List<Part> outerParts = new java.util.ArrayList<>();
    private Part capePart;

    private long start;

    public SkinRenderer(Context context) {
        this.context = context;
        this.start = System.currentTimeMillis();
        this.pendingSkin = createDefaultSkinBytes();
    }

    public void setSkinBytes(byte[] pngBytes) {
        pendingSkin = pngBytes;
    }

    public void setCapeBytes(byte[] pngBytes) {
        pendingCape = pngBytes;
    }

    public void setSlim(boolean slim) {
        if (this.slim != slim) {
            this.slim = slim;
            modelDirty = true;
        }
    }

    public void setDefaultSkin() {
        pendingSkin = createDefaultSkinBytes();
        modelDirty = true;
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES20.glClearColor(16f / 255f, 18f / 255f, 24f / 255f, 1f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glDisable(GLES20.GL_CULL_FACE);

        program = createProgram(VERT, FRAG);
        if (program != 0) {
            aPos = GLES20.glGetAttribLocation(program, "aPos");
            aUV = GLES20.glGetAttribLocation(program, "aUV");
            uMVP = GLES20.glGetUniformLocation(program, "uMVP");
            uTex = GLES20.glGetUniformLocation(program, "uTex");
        }

        texSkin = 0;
        texCape = 0;
        buildModel();
        modelDirty = false;
        start = System.currentTimeMillis();
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        if (width <= 0) width = 1;
        if (height <= 0) height = 1;
        GLES20.glViewport(0, 0, width, height);

        float aspect = (float) width / (float) height;
        float fov = 35f;
        Matrix.perspectiveM(proj, 0, fov, aspect, 0.1f, 100f);

        float halfHeight = 1.0f;   // model is 2 units tall
        float halfWidth = 0.5625f; // widest x extent
        double vFov = Math.toRadians(fov);
        double hFov = 2.0 * Math.atan(Math.tan(vFov / 2.0) * aspect);
        float distH = (float) (halfHeight / Math.tan(vFov / 2.0));
        float distW = (float) (halfWidth / Math.tan(hFov / 2.0));
        float dist = Math.max(distH, distW) * 1.25f;
        if (dist < 2.5f) dist = 2.5f;

        Matrix.setLookAtM(view, 0, 0f, 0f, dist, 0f, 0f, 0f, 0f, 1f, 0f);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        if (pendingSkin != null) {
            byte[] b = pendingSkin;
            pendingSkin = null;
            if (b != null && b.length > 0) {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(b, 0, b.length, opts);
                if (opts.outWidth > 0 && opts.outHeight > 0) {
                    boolean newLegacy = (opts.outHeight * 2 == opts.outWidth);
                    if (newLegacy != legacy || opts.outWidth != skinTexW || opts.outHeight != skinTexH) {
                        legacy = newLegacy;
                        skinTexW = opts.outWidth;
                        skinTexH = opts.outHeight;
                        modelDirty = true;
                    }
                }
                if (texSkin != 0) deleteTex(texSkin);
                texSkin = loadTexture(b);
            }
        }

        if (pendingCape != null) {
            byte[] b = pendingCape;
            pendingCape = null;
            if (b != null && b.length > 0) {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(b, 0, b.length, opts);
                if (opts.outWidth > 0 && opts.outHeight > 0) {
                    if (opts.outWidth != capeTexW || opts.outHeight != capeTexH) {
                        capeTexW = opts.outWidth;
                        capeTexH = opts.outHeight;
                        modelDirty = true;
                    }
                }
                if (texCape != 0) deleteTex(texCape);
                texCape = loadTexture(b);
            }
        }

        if (modelDirty) {
            buildModel();
            modelDirty = false;
        }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        if (program == 0 || texSkin == 0) return;

        float t = (System.currentTimeMillis() - start) / 1000f;
        float bob = (float) (Math.sin(t * 2.0) * 1.0 / 16.0);
        float headSway = (float) (Math.sin(t * 1.0) * 3.0);
        float armSwing = (float) (Math.sin(t * 1.0) * 5.0);
        float capeSway = (float) (Math.sin(t * 1.0) * 6.0);

        GLES20.glUseProgram(program);

        if (capePart != null && texCape != 0) {
            capePart.angle = capeSway;
            capePart.bob = 0;
            drawPart(capePart, texCape);
        }

        for (Part p : skinParts) {
            p.angle = 0;
            if (p.name.equals("head")) p.angle = headSway;
            else if (p.name.equals("rightArm")) p.angle = armSwing;
            else if (p.name.equals("leftArm")) p.angle = -armSwing;
            p.bob = (p.name.equals("body") || p.name.equals("head")) ? bob : 0f;
            drawPart(p, texSkin);
        }

        for (Part p : outerParts) {
            p.angle = 0;
            if (p.name.equals("head")) p.angle = headSway;
            else if (p.name.equals("rightArm")) p.angle = armSwing;
            else if (p.name.equals("leftArm")) p.angle = -armSwing;
            p.bob = (p.name.equals("body") || p.name.equals("head")) ? bob : 0f;
            drawPart(p, texSkin);
        }
    }

    private void drawPart(Part p, int tex) {
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, p.x, p.y + p.bob, p.z);

        if (p.pivot == 1) Matrix.translateM(model, 0, 0f, p.h / 2f, 0f);
        else if (p.pivot == 2) Matrix.translateM(model, 0, 0f, -p.h / 2f, 0f);

        if (p.axis == 0) Matrix.rotateM(model, 0, p.angle, 1f, 0f, 0f);
        else if (p.axis == 1) Matrix.rotateM(model, 0, p.angle, 0f, 1f, 0f);
        else Matrix.rotateM(model, 0, p.angle, 0f, 0f, 1f);

        if (p.pivot == 1) Matrix.translateM(model, 0, 0f, -p.h / 2f, 0f);
        else if (p.pivot == 2) Matrix.translateM(model, 0, 0f, p.h / 2f, 0f);

        Matrix.multiplyMM(tmp, 0, view, 0, model, 0);
        Matrix.multiplyMM(mvp, 0, proj, 0, tmp, 0);

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex);
        GLES20.glUniformMatrix4fv(uMVP, 1, false, mvp, 0);
        GLES20.glUniform1i(uTex, 0);

        p.vertexBuffer.position(0);
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 5 * 4, p.vertexBuffer);
        p.vertexBuffer.position(3);
        GLES20.glVertexAttribPointer(aUV, 2, GLES20.GL_FLOAT, false, 5 * 4, p.vertexBuffer);
        GLES20.glEnableVertexAttribArray(aPos);
        GLES20.glEnableVertexAttribArray(aUV);

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, p.indexCount, GLES20.GL_UNSIGNED_SHORT, p.indexBuffer);
    }

    private byte[] createDefaultSkinBytes() {
        Bitmap bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(bmp);
        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setColor(0xFFC9A679);
        canvas.drawRect(0, 0, 64, 64, paint);
        paint.setColor(0xFF3B2F2F);
        canvas.drawRect(8 * 2, 8 * 2, 8 * 2 + 2 * 2, 8 * 2 + 2 * 2, paint);
        canvas.drawRect(8 * 2 + 4 * 2, 8 * 2, 8 * 2 + 6 * 2, 8 * 2 + 2 * 2, paint);
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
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
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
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
        capePart = null;

        int aw = legacy ? 4 : (slim ? 3 : 4);

        // Base parts. Positions and sizes are in Minecraft pixels and converted inside box().
        skinParts.add(box("head", 0, 12, 0, 8, 8, 8, 0, 0, 8, 8, 8, skinTexW, skinTexH, 2, 1, false));
        skinParts.add(box("body", 0, 2, 0, 8, 12, 4, 16, 16, 8, 12, 4, skinTexW, skinTexH, 0, 0, false));
        skinParts.add(box("rightArm", 6, 2, 0, aw, 12, 4, 40, 16, aw, 12, 4, skinTexW, skinTexH, 1, 0, false));
        if (legacy) {
            skinParts.add(box("leftArm", -6, 2, 0, aw, 12, 4, 40, 16, aw, 12, 4, skinTexW, skinTexH, 1, 0, true));
        } else {
            skinParts.add(box("leftArm", -6, 2, 0, aw, 12, 4, 32, 48, aw, 12, 4, skinTexW, skinTexH, 1, 0, false));
        }
        skinParts.add(box("rightLeg", 2, -10, 0, 4, 12, 4, 0, 16, 4, 12, 4, skinTexW, skinTexH, 1, 0, false));
        if (legacy) {
            skinParts.add(box("leftLeg", -2, -10, 0, 4, 12, 4, 0, 16, 4, 12, 4, skinTexW, skinTexH, 1, 0, true));
        } else {
            skinParts.add(box("leftLeg", -2, -10, 0, 4, 12, 4, 16, 48, 4, 12, 4, skinTexW, skinTexH, 1, 0, false));
        }

        // Outer layer only for 64x64 skins.
        if (!legacy) {
            float o = 0.5f;
            outerParts.add(box("head", 0, 12, 0, 8 + o, 8 + o, 8 + o, 32, 0, 8, 8, 8, skinTexW, skinTexH, 2, 1, false));
            outerParts.add(box("body", 0, 2, 0, 8 + o, 12 + o, 4 + o, 16, 32, 8, 12, 4, skinTexW, skinTexH, 0, 0, false));
            outerParts.add(box("rightArm", 6, 2, 0, aw + o, 12 + o, 4 + o, 40, 32, aw, 12, 4, skinTexW, skinTexH, 1, 0, false));
            outerParts.add(box("leftArm", -6, 2, 0, aw + o, 12 + o, 4 + o, 48, 48, aw, 12, 4, skinTexW, skinTexH, 1, 0, false));
            outerParts.add(box("rightLeg", 2, -10, 0, 4 + o, 12 + o, 4 + o, 0, 32, 4, 12, 4, skinTexW, skinTexH, 1, 0, false));
            outerParts.add(box("leftLeg", -2, -10, 0, 4 + o, 12 + o, 4 + o, 0, 48, 4, 12, 4, skinTexW, skinTexH, 1, 0, false));
        }

        // Cape.
        capePart = box("cape", 0, 0, -3, 10, 16, 1, 0, 0, 10, 16, 1, capeTexW, capeTexH, 1, 0, false);
    }

    private Part box(String name,
                     float x, float y, float z,
                     float gw, float gh, float gd,
                     int u, int v,
                     float uw, float uh, float ud,
                     int tw, int th,
                     int pivot, int axis,
                     boolean mirrorU) {
        Part p = new Part();
        p.name = name;
        p.x = x / 16f;
        p.y = y / 16f;
        p.z = z / 16f;
        p.w = gw / 16f;
        p.h = gh / 16f;
        p.d = gd / 16f;
        p.pivot = pivot;
        p.axis = axis;

        float hx = gw / 32f;
        float hy = gh / 32f;
        float hz = gd / 32f;

        float[][] facePos = {
            {-hx, hy, hz,  hx, hy, hz,  -hx, -hy, hz,  hx, -hy, hz},
            {hx, hy, -hz,  -hx, hy, -hz,  hx, -hy, -hz,  -hx, -hy, -hz},
            {-hx, hy, -hz,  -hx, hy, hz,  -hx, -hy, -hz,  -hx, -hy, hz},
            {hx, hy, hz,  hx, hy, -hz,  hx, -hy, hz,  hx, -hy, -hz},
            {-hx, hy, -hz,  hx, hy, -hz,  -hx, hy, hz,  hx, hy, hz},
            {-hx, -hy, -hz,  hx, -hy, -hz,  -hx, -hy, hz,  hx, -hy, hz}
        };

        float[][] faceUV = {
            {u + ud, v + ud, u + uw + ud, v + ud + uh},
            {u + uw + ud * 2, v + ud, u + uw * 2 + ud * 2, v + ud + uh},
            {u, v + ud, u + ud, v + ud + uh},
            {u + uw + ud, v + ud, u + uw + ud * 2, v + ud + uh},
            {u + ud, v, u + uw + ud, v + ud},
            {u + uw + ud, v, u + uw * 2 + ud, v + ud}
        };

        float[] verts = new float[24 * 5];
        short[] idx = new short[36];
        int vi = 0;
        int ii = 0;
        for (int f = 0; f < 6; f++) {
            float u1 = faceUV[f][0] / (float) tw;
            float v1 = faceUV[f][1] / (float) th;
            float u2 = faceUV[f][2] / (float) tw;
            float v2 = faceUV[f][3] / (float) th;
            if (mirrorU) {
                float tmpU = u1;
                u1 = u2;
                u2 = tmpU;
            }

            for (int k = 0; k < 4; k++) {
                verts[vi++] = facePos[f][k * 3];
                verts[vi++] = facePos[f][k * 3 + 1];
                verts[vi++] = facePos[f][k * 3 + 2];
                if (k == 0 || k == 2) verts[vi++] = u1;
                else verts[vi++] = u2;
                if (k < 2) verts[vi++] = v1;
                else verts[vi++] = v2;
            }

            short base = (short) (f * 4);
            idx[ii++] = base;
            idx[ii++] = (short) (base + 2);
            idx[ii++] = (short) (base + 3);
            idx[ii++] = base;
            idx[ii++] = (short) (base + 3);
            idx[ii++] = (short) (base + 1);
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
        "void main(){ vec4 c = texture2D(uTex, vUV); if (c.a < 0.05) discard; gl_FragColor = c; }\n";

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