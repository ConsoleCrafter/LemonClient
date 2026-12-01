package com.lukflug.panelstudio.base;

import java.util.function.Supplier;

public abstract class Animation {

	protected final Supplier<Long> time;

	protected double value;

	protected double lastValue;

	protected long lastTime;

	public Animation (Supplier<Long> time) {
		this.time=time;
		lastTime=time.get();
	}

	public void initValue (double value) {
		this.value=value;
		lastValue=value;
	}

	public double getValue() {
		if (getSpeed()==0) return value;
		double weight=(time.get()-lastTime)/(double)getSpeed();
		if (weight>=1) return value;
		else if (weight<=0) return lastValue;
		weight=interpolate(weight);
		return value*weight+lastValue*(1-weight);
	}

	public double getTarget() {
		return value;
	}

	public void setValue (double value) {
		lastValue=getValue();
		this.value=value;
		lastTime=time.get();
	}

	protected double interpolate (double weight) {
		return (weight-1)*(weight-1)*(weight-1)+1;
	}

	protected abstract int getSpeed();
}
