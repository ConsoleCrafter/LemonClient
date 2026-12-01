package com.lukflug.panelstudio.container;

import java.awt.Point;

import com.lukflug.panelstudio.base.Context;
import com.lukflug.panelstudio.base.IBoolean;
import com.lukflug.panelstudio.base.IInterface;
import com.lukflug.panelstudio.component.IFixedComponent;
import com.lukflug.panelstudio.config.IConfigList;
import com.lukflug.panelstudio.popup.IPopupPositioner;
import com.lukflug.panelstudio.theme.IDescriptionRenderer;

public class GUI implements IContainer<IFixedComponent> {

	protected FixedContainer container;

	protected IInterface inter;

	protected IDescriptionRenderer descriptionRenderer;

	protected IPopupPositioner descriptionPosition;

	public GUI (IInterface inter, IDescriptionRenderer descriptionRenderer, IPopupPositioner descriptionPosition) {
		this.inter=inter;
		this.descriptionRenderer=descriptionRenderer;
		this.descriptionPosition=descriptionPosition;
		container=new FixedContainer(()->"GUI",null,false);
	}

	@Override
	public boolean addComponent (IFixedComponent component) {
		return container.addComponent(component);
	}

	@Override
	public boolean addComponent (IFixedComponent component, IBoolean visible) {
		return container.addComponent(component,visible);
	}

	@Override
	public boolean removeComponent (IFixedComponent component) {
		return container.removeComponent(component);
	}

	public void render() {
		Context context=getContext();
		container.render(context);
		if (context.getDescription()!=null) {
			Point pos=descriptionPosition.getPosition(inter,null,context.getDescription().getComponentPos(),context.getDescription().getPanelPos());
			descriptionRenderer.renderDescription(inter,pos,context.getDescription().getContent());
		}
	}

	public void handleButton (int button) {
		container.handleButton(getContext(),button);
	}

	public void handleKey (int scancode) {
		container.handleKey(getContext(),scancode);
	}

	public void handleChar (char character) {
		container.handleChar(getContext(),character);
	}

	public void handleScroll (int diff) {
		container.handleScroll(getContext(),diff);
	}

	public void enter() {
		container.enter();
	}

	public void exit() {
		container.exit();
	}

	public void saveConfig (IConfigList config) {
		container.saveConfig(inter,config);
	}

	public void loadConfig (IConfigList config) {
		container.loadConfig(inter,config);
	}

	protected Context getContext() {
		return new Context(inter,0,new Point(0,0),true,true);
	}
}
