package com.lukflug.panelstudio.theme;

import com.lukflug.panelstudio.base.Context;

@FunctionalInterface
public interface IEmptySpaceRenderer<T> {

	public void renderSpace (Context context, boolean focus, T state);
}
