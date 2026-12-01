package com.lukflug.panelstudio.config;

import java.awt.Dimension;
import java.awt.Point;

public interface IPanelConfig {

	public void savePositon (Point position);

	public void saveSize (Dimension size);

	public Point loadPosition();

	public Dimension loadSize();

	public void saveState (boolean state);

	public boolean loadState();
}
