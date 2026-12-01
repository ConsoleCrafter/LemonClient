package com.lukflug.panelstudio.setting;

import com.lukflug.panelstudio.base.IBoolean;

@FunctionalInterface
public interface ILabeled {

	public String getDisplayName();

	public default String getDescription() {
		return null;
	}

	public default IBoolean isVisible() {
		return ()->true;
	}
}
