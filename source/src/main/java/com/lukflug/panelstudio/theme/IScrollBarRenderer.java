package com.lukflug.panelstudio.theme;

import com.lukflug.panelstudio.base.Context;

public interface IScrollBarRenderer<T> extends IContainerRenderer {

	public default int renderScrollBar (Context context, boolean focus, T state, boolean horizontal, int height, int position) {
		return position;
	}

	public default int getThickness() {
		return 0;
	}
}
