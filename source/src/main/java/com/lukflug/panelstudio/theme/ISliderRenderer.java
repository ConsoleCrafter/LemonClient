package com.lukflug.panelstudio.theme;

import java.awt.Rectangle;

import com.lukflug.panelstudio.base.Context;

public interface ISliderRenderer {

	public void renderSlider (Context context, String title, String state, boolean focus, double value);

	public int getDefaultHeight();

	public default Rectangle getSlideArea (Context context, String title, String state) {
		return context.getRect();
	}
}
