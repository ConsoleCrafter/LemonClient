package com.lukflug.panelstudio.layout;

import com.lukflug.panelstudio.setting.IClient;
import com.lukflug.panelstudio.theme.ITheme;

@FunctionalInterface
public interface ILayout {

	public void populateGUI (IComponentAdder gui, IComponentGenerator components, IClient client, ITheme theme);
}
