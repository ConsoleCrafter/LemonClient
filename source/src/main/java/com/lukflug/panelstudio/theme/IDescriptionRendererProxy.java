package com.lukflug.panelstudio.theme;

import java.awt.Point;

import com.lukflug.panelstudio.base.IInterface;

@FunctionalInterface
public interface IDescriptionRendererProxy extends IDescriptionRenderer {
	@Override
	public default void renderDescription (IInterface inter, Point pos, String text) {
		getRenderer().renderDescription(inter,pos,text);
	}

	public IDescriptionRenderer getRenderer();
}
