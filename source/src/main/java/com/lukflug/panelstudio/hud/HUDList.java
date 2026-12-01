package com.lukflug.panelstudio.hud;

import java.awt.Color;

public interface HUDList {

	public int getSize();

	public String getItem (int index);

	public Color getItemColor (int index);

	public boolean sortUp();

	public boolean sortRight();
}
