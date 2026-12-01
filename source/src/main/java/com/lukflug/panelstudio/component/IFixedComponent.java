package com.lukflug.panelstudio.component;

import java.awt.Component;
import java.awt.Point;
import java.awt.Rectangle;

import com.lukflug.panelstudio.base.Context;
import com.lukflug.panelstudio.base.IInterface;
import com.lukflug.panelstudio.config.IPanelConfig;
import com.lukflug.panelstudio.popup.IPopup;
import com.lukflug.panelstudio.popup.IPopupPositioner;

public interface IFixedComponent extends IComponent,IPopup {

	public Point getPosition (IInterface inter);

	public void setPosition (IInterface inter, Point position);

	@Override
	public default void setPosition (IInterface inter, Rectangle component, Rectangle panel, IPopupPositioner positioner) {
		setPosition(inter,positioner.getPosition(inter,null,component,panel));
	}

	public int getWidth (IInterface inter);

	public boolean savesState();

	public void saveConfig (IInterface inter, IPanelConfig config);

	public void loadConfig (IInterface inter, IPanelConfig config);

	public String getConfigName();
}
