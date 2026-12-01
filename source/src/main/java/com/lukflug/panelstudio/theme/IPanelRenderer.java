package com.lukflug.panelstudio.theme;

import com.lukflug.panelstudio.base.Context;

public interface IPanelRenderer<T> extends IContainerRenderer {

	public void renderPanelOverlay (Context context, boolean focus, T state, boolean open);

	public void renderTitleOverlay (Context context, boolean focus, T state, boolean open);
}
