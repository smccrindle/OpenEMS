package io.openems.edge.outback.mate3.meter;

import io.openems.common.test.AbstractComponentConfig;

@SuppressWarnings("all")
public class MyConfig extends AbstractComponentConfig implements Config {

	private final String mateId;

	public MyConfig(String id, String mateId) {
		super(Config.class, id);
		this.mateId = mateId;
	}

	@Override
	public String mate_id() {
		return this.mateId;
	}

}
