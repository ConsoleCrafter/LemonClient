package com.lukflug.panelstudio.theme;

import com.lukflug.panelstudio.base.Context;

@FunctionalInterface
public interface IButtonRendererProxy<T> extends IButtonRenderer<T> {
	@Override
	public default void renderButton (Context context, String title, boolean focus, T state) {
		getRenderer().renderButton(context,title,focus,state);
	}

	@Override
	public default int getDefaultHeight() {
		return getRenderer().getDefaultHeight();
	}

	public IButtonRenderer<T> getRenderer();
}
