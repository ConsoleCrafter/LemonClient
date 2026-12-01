package com.lukflug.panelstudio.setting;

public interface INumberSetting extends ISetting<String> {

	public double getNumber();

	public void setNumber (double value);

	public double getMaximumValue();

	public double getMinimumValue();

	public int getPrecision();

	@Override
	public default String getSettingState() {
		if (getPrecision()==0) return ""+(int)getNumber();
		else return String.format("%."+getPrecision()+"f",getNumber());
	}

	@Override
	public default Class<String> getSettingClass() {
		return String.class;
	}
}
