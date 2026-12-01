package com.lukflug.panelstudio.setting;

import java.util.stream.Stream;

public interface ISetting<T> extends ILabeled {

	public T getSettingState();

	public Class<T> getSettingClass();

	public default Stream<ISetting<?>> getSubSettings() {
		return null;
	}
}
