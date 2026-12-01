package com.lukflug.panelstudio.theme;

import com.lukflug.panelstudio.base.Context;

@FunctionalInterface
public interface IEmptySpaceRendererProxy<T> extends IEmptySpaceRenderer<T> {
	@Override
	public default void renderSpace (Context context, boolean focus, T state) {
		getRenderer().renderSpace(context,focus,state);
	}

	public IEmptySpaceRenderer<T> getRenderer();
}
