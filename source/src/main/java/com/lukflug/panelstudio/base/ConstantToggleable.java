package com.lukflug.panelstudio.base;

public class ConstantToggleable implements IToggleable {

	protected boolean value;

	public ConstantToggleable (boolean value) {
		this.value=value;
	}

	@Override
	public boolean isOn() {
		return value;
	}

	@Override
	public void toggle() {
	}
}
