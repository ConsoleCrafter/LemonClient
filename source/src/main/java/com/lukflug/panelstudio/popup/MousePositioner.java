package com.lukflug.panelstudio.popup;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;

import com.lukflug.panelstudio.base.IInterface;

public class MousePositioner implements IPopupPositioner {

	protected Point offset;

	public MousePositioner (Point offset) {
		this.offset=offset;
	}

	@Override
	public Point getPosition (IInterface inter, Dimension popup, Rectangle component, Rectangle panel) {
		Point pos=inter.getMouse();
		pos.translate(offset.x,offset.y);
		return pos;
	}
}
