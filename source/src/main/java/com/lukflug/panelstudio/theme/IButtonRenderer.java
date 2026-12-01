package com.lukflug.panelstudio.theme;

import com.lukflug.panelstudio.base.Context;

public interface IButtonRenderer<T> {

	public void renderButton (Context context, String title, boolean focus, T state);

	public int getDefaultHeight();
}
