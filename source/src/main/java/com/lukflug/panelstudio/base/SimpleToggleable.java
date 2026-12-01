package com.lukflug.panelstudio.base;

public class SimpleToggleable extends ConstantToggleable {

	public SimpleToggleable (boolean value) {
		super(value);
	}

	@Override
	public void toggle() {
		value=!value;
	}
}
