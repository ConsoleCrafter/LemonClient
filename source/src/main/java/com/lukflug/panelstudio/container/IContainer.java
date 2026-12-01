package com.lukflug.panelstudio.container;

import com.lukflug.panelstudio.base.IBoolean;
import com.lukflug.panelstudio.component.IComponent;

public interface IContainer<T extends IComponent> {

	public boolean addComponent (T component);

	public boolean addComponent (T component, IBoolean visible);

	public boolean removeComponent (T component);
}
