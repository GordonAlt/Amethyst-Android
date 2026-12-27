package net.kdt.pojavlaunch.customcontrols;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;

public class SkinViewerView extends GLSurfaceView {
    private final SkinRenderer renderer;
    public SkinViewerView(Context context) { this(context, null); }
    public SkinViewerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setEGLContextClientVersion(2);
        renderer = new SkinRenderer(context);
        setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }

    public void setSkinBytes(byte[] pngBytes) { renderer.setSkinBytes(pngBytes); }
    public void setDefaultSkin() { renderer.setDefaultSkin(); }
    public void setCapeBytes(byte[] pngBytes) { renderer.setCapeBytes(pngBytes); }
    public void setSlim(boolean slim) { renderer.setSlim(slim); }
}