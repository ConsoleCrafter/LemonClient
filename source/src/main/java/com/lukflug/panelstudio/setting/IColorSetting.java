package com.lukflug.panelstudio.setting;

import java.awt.Color;

public interface IColorSetting extends ISetting<Color> {

	public Color getValue();

	public void setValue (Color value);

	public Color getColor();

	public boolean getRainbow();

	public void setRainbow (boolean rainbow);

	public default boolean hasAlpha() {
		return false;
	}

	public default boolean allowsRainbow() {
		return true;
	}

	public default boolean hasHSBModel() {
		return false;
	}

	@Override
	public default Color getSettingState() {
		return getValue();
	}

	@Override
	public default Class<Color> getSettingClass() {
		return Color.class;
	}
}
