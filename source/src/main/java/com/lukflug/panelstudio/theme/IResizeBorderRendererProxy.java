package com.lukflug.panelstudio.theme;

import com.lukflug.panelstudio.base.Context;

@FunctionalInterface
public interface IResizeBorderRendererProxy extends IResizeBorderRenderer {
	@Override
	public default void drawBorder (Context context, boolean focus) {
		getRenderer().drawBorder(context,focus);
	}

	@Override
	public default int getBorder() {
		return getRenderer().getBorder();
	}

	public IResizeBorderRenderer getRenderer();
}
