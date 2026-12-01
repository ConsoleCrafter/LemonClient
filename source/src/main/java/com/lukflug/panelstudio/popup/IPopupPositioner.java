package com.lukflug.panelstudio.popup;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;

import com.lukflug.panelstudio.base.IInterface;

@FunctionalInterface
public interface IPopupPositioner {

	public Point getPosition (IInterface inter, Dimension popup, Rectangle component, Rectangle panel);
}
