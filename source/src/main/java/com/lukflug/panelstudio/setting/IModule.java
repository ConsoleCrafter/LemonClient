package com.lukflug.panelstudio.setting;

import java.util.stream.Stream;

import com.lukflug.panelstudio.base.IToggleable;

public interface IModule extends ILabeled {

	public IToggleable isEnabled();

	public Stream<ISetting<?>> getSettings();
}
