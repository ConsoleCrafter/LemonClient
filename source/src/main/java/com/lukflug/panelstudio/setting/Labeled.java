package com.lukflug.panelstudio.setting;

import com.lukflug.panelstudio.base.IBoolean;

public class Labeled implements ILabeled {

	protected String title;

	protected String description;

	protected IBoolean visible;

	public Labeled (String title, String description, IBoolean visible) {
		this.title=title;
		this.description=description;
		this.visible=visible;
	}

	@Override
	public String getDisplayName() {
		return title;
	}

	@Override
	public String getDescription() {
		return description;
	}

	@Override
	public IBoolean isVisible() {
		return visible;
	}
}
