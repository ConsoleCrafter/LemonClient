package com.lukflug.panelstudio.theme;

import com.lukflug.panelstudio.base.Context;

public interface IContainerRenderer {

	public default void renderBackground (Context context, boolean focus) {
	}

	public default int getBorder() {
		return 0;
	}

	public default int getLeft() {
		return 0;
	}

	public default int getRight() {
		return 0;
	}

	public default int getTop() {
		return 0;
	}

	public default int getBottom() {
		return 0;
	}
}
