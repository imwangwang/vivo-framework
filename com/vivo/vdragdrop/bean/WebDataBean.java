package com.vivo.vdragdrop.bean;

/* loaded from: classes.dex */
public class WebDataBean {
    private int mColor;
    private double mFontSize;
    private int mHeight;
    private String mSelectedText;
    private int mWidth;

    public WebDataBean() {
    }

    public WebDataBean(double fontSize, String selectText) {
        this.mFontSize = fontSize;
        this.mSelectedText = selectText;
    }

    public int getHeight() {
        return this.mHeight;
    }

    public void setHeight(int height) {
        this.mHeight = height;
    }

    public int getWidth() {
        return this.mWidth;
    }

    public void setWidth(int width) {
        this.mWidth = width;
    }

    public String getSelectedText() {
        return this.mSelectedText;
    }

    public float getFontSize() {
        return (float) this.mFontSize;
    }

    public int getColor() {
        return this.mColor;
    }

    public void setColor(int color) {
        this.mColor = color;
    }
}
