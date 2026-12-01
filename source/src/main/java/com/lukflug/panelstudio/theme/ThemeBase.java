package com.lukflug.panelstudio.theme;

import java.awt.Color;

import com.lukflug.panelstudio.base.IInterface;

public abstract class ThemeBase implements ITheme {

	protected final IColorScheme scheme;

	private Color overrideColor=null;

	public ThemeBase (IColorScheme scheme) {
		this.scheme=scheme;
	}

	@Override
	public void loadAssets (IInterface inter) {
	}

	@Override
	public void overrideMainColor (Color color) {
		overrideColor=color;
	}

	@Override
	public void restoreMainColor() {
		overrideColor=null;
	}

	protected Color getColor (Color color) {
		if (overrideColor==null) return color;
		else return overrideColor;
	}
}
