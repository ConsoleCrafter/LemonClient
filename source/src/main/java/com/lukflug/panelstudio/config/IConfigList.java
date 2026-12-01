package com.lukflug.panelstudio.config;

public interface IConfigList {

	public void begin (boolean loading);

	public void end (boolean loading);

	public IPanelConfig addPanel (String title);

	public IPanelConfig getPanel (String title);
}
