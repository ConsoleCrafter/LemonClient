package com.lukflug.panelstudio.theme;

import com.lukflug.panelstudio.base.Context;

@FunctionalInterface
public interface IScrollBarRendererProxy<T> extends IScrollBarRenderer<T>,IContainerRendererProxy {
	@Override
	public default int renderScrollBar (Context context, boolean focus, T state, boolean horizontal, int height, int position) {
		return getRenderer().renderScrollBar(context,focus,state,horizontal,height,position);
	}

	@Override
	public default int getThickness() {
		return getRenderer().getThickness();
	}

	public IScrollBarRenderer<T> getRenderer();
}
