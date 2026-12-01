package com.lukflug.panelstudio.base;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;

public interface IInterface {

	public static final int LBUTTON=0;

	public static final int RBUTTON=1;

	public static final int SHIFT=0;

	public static final int CTRL=1;

	public static final int ALT=2;

	public static final int SUPER=3;

	public long getTime();

	public Point getMouse();

	public boolean getButton (int button);

	public boolean getModifier (int modifier);

	public void drawString (Point pos, int height, String s, Color c);

	public int getFontWidth (int height, String s);

	public void fillTriangle (Point pos1, Point pos2, Point pos3, Color c1, Color c2, Color c3);

	public void drawLine (Point a, Point b, Color c1, Color c2);

	public void fillRect (Rectangle r, Color c1, Color c2, Color c3, Color c4);

	public void drawRect (Rectangle r, Color c1, Color c2, Color c3, Color c4);

	public int loadImage (String name);

	public default void drawImage (Rectangle r, int rotation, boolean parity, int image) {
		drawImage(r,rotation,parity,image,new Color(255,255,255));
	}

	public void drawImage (Rectangle r, int rotation, boolean parity, int image, Color color);

	public Dimension getWindowSize();

	public void window (Rectangle r);

	public void restore();
}
