package com.lukflug.panelstudio.theme;

import java.awt.Color;

public interface IColorScheme {

	public void createSetting (ITheme theme, String name, String description, boolean hasAlpha, boolean allowsRainbow, Color color, boolean rainbow);

	public Color getColor (String name);
}
