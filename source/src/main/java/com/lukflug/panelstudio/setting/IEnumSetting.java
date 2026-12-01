package com.lukflug.panelstudio.setting;

import java.util.Arrays;

public interface IEnumSetting extends ISetting<String> {

	public void increment();

	public void decrement();

	public String getValueName();

	public default int getValueIndex() {
		ILabeled stuff[]=getAllowedValues();
		String compare=getValueName();
		for (int i=0;i<stuff.length;i++) {
			if (stuff[i].getDisplayName().equals(compare)) return i;
		}
		return -1;
	}

	public void setValueIndex (int index);

	public ILabeled[] getAllowedValues();

	@Override
	public default String getSettingState() {
		return getValueName();
	}

	@Override
	public default Class<String> getSettingClass() {
		return String.class;
	}

	public static ILabeled[] getVisibleValues (IEnumSetting setting) {
		return Arrays.stream(setting.getAllowedValues()).filter(value->value.isVisible().isOn()).toArray(ILabeled[]::new);
	}
}
