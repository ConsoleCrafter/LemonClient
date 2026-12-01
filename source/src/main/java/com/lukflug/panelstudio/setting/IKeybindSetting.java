package com.lukflug.panelstudio.setting;

public interface IKeybindSetting extends ISetting<String> {

	public int getKey();

    public void setKey (int key);

	public String getKeyName();

	@Override
	public default String getSettingState() {
		return getKeyName();
	}

	@Override
	public default Class<String> getSettingClass() {
		return String.class;
	}
}
