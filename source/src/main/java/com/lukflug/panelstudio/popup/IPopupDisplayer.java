package com.lukflug.panelstudio.popup;

import java.awt.Rectangle;

import com.lukflug.panelstudio.base.IToggleable;

public interface IPopupDisplayer {

	public void displayPopup (IPopup popup, Rectangle rect, IToggleable visible, IPopupPositioner positioner);
}
