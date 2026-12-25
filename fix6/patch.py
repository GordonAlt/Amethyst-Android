import io

CB = 'app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/customcontrols/buttons/ControlButton.java'
CI = 'app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/customcontrols/buttons/ControlInterface.java'


def sub(path, pairs):
    s = io.open(path, encoding='utf-8').read()
    for old, new in pairs:
        assert s.count(old) == 1, (path, s.count(old), old[:70])
        s = s.replace(old, new)
    io.open(path, 'w', encoding='utf-8').write(s)


OLD1 = """        setContentDescription(properties.name);
        if (ControlTheme.isThemed()) {"""
NEW1 = """        setContentDescription(properties.name);
        if (mIconDrawable != null) {
            // The whole button is the chosen icon: no label, no card behind it.
            setText("");
            setGravity(Gravity.CENTER);
            setPadding(0, 0, 0, 0);
            setMaxLines(1);
            setEllipsize(null);
            setBackground(null);
            if (mProperties.isToggle) {
                mRectPaint.setColor(0xFF2E7D32);
                mRectPaint.setAlpha(120);
            } else {
                mRectPaint.setColor(Color.WHITE);
                mRectPaint.setAlpha(70);
            }
        } else if (ControlTheme.isThemed()) {"""

OLD2 = """        float maxSize = Math.min(getWidth(), getHeight()) * (ControlTheme.isThemed() ? 0.58f : 0.72f);
        float scale = Math.min(maxSize / intrinsicWidth, maxSize / intrinsicHeight);
        int drawWidth = Math.max(1, Math.round(intrinsicWidth * scale));
        int drawHeight = Math.max(1, Math.round(intrinsicHeight * scale));
        int left = (getWidth() - drawWidth) / 2;
        int top;
        if (ControlTheme.isThemed()) {
            top = Math.max(Math.round(getHeight() * 0.05f), Math.round((getHeight() * 0.72f - drawHeight) / 2f));
        } else {
            top = (getHeight() - drawHeight) / 2;
        }
        mIconDrawable.setBounds(left, top, left + drawWidth, top + drawHeight);
        mIconDrawable.draw(canvas);"""
NEW2 = """        // Fill the whole button with the icon, cropping the overflow evenly (center crop).
        float scale = Math.max(getWidth() / (float) intrinsicWidth, getHeight() / (float) intrinsicHeight);
        int drawWidth = Math.max(1, Math.round(intrinsicWidth * scale));
        int drawHeight = Math.max(1, Math.round(intrinsicHeight * scale));
        int left = (getWidth() - drawWidth) / 2;
        int top = (getHeight() - drawHeight) / 2;
        mIconDrawable.setBounds(left, top, left + drawWidth, top + drawHeight);
        mIconDrawable.draw(canvas);"""

OLD3 = """    protected void onDraw(Canvas canvas) {
        if (ControlTheme.isThemed() && (mProperties.icon == null || mProperties.icon.isEmpty())) {
            ControlTheme.drawIcon(canvas, getContext(), mProperties, getWidth(), getHeight());
        }
        if (mIconDrawable != null) {
            drawChosenIcon(canvas);
        }
        super.onDraw(canvas);"""
NEW3 = """    protected void onDraw(Canvas canvas) {
        if (mIconDrawable != null) {
            drawChosenIcon(canvas);
        } else {
            if (ControlTheme.isThemed()) {
                ControlTheme.drawIcon(canvas, getContext(), mProperties, getWidth(), getHeight());
            }
            super.onDraw(canvas);
        }"""

OLD4 = """    default void setBackground() {
        ControlLayout parent = getControlLayoutParent();"""
NEW4 = """    default void setBackground() {
        if (getProperties().icon != null && !getProperties().icon.isEmpty()) {
            // A chosen icon replaces the whole button, so no card is drawn behind it.
            getControlView().setBackground(null);
            return;
        }
        ControlLayout parent = getControlLayoutParent();"""

sub(CB, [(OLD1, NEW1), (OLD2, NEW2), (OLD3, NEW3)])
sub(CI, [(OLD4, NEW4)])
print('patched ok')
