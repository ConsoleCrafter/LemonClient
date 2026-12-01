package com.lukflug.panelstudio.popup;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;

import com.lukflug.panelstudio.base.IInterface;

public class PanelPositioner implements IPopupPositioner {

	protected Point offset;

	public PanelPositioner (Point offset) {
		this.offset=offset;
	}

	@Override
	public Point getPosition (IInterface inter, Dimension popup, Rectangle component, Rectangle panel) {
		return new Point(panel.x+panel.width+offset.x,component.y+offset.y);
	}
}
