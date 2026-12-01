package com.lukflug.panelstudio.theme;

import java.awt.Point;

import com.lukflug.panelstudio.base.IInterface;

@FunctionalInterface
public interface IDescriptionRenderer {

	public void renderDescription (IInterface inter, Point pos, String text);
}
