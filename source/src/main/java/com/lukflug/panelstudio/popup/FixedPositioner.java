package com.lukflug.panelstudio.popup;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;

import com.lukflug.panelstudio.base.IInterface;

public class FixedPositioner implements IPopupPositioner {

	protected Point pos;

	public FixedPositioner (Point pos) {
		this.pos=pos;
	}

	@Override
	public Point getPosition (IInterface inter, Dimension popup, Rectangle component, Rectangle panel) {
		return new Point(pos);
	}
}
