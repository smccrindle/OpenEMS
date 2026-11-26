package io.openems.edge.outback.mate3;

import io.openems.common.types.OptionsEnum;

/**
 * Radian operating modes, from GS_Split_Inverter_Operating_mode in OutBack's
 * application note "SunSpec Data Blocks and the AXS Port".
 */
public enum InverterMode implements OptionsEnum {
	UNDEFINED(-1, "Undefined"), //
	OFF(0, "Off"), //
	SEARCHING(1, "Searching"), //
	INVERTING(2, "Inverting"), //
	CHARGING(3, "Charging"), //
	SILENT(4, "Silent"), //
	FLOAT(5, "Float"), //
	EQ(6, "EQ"), //
	CHARGER_OFF(7, "Charger Off"), //
	SUPPORT(8, "Support"), //
	SELLING(9, "Selling"), //
	PASS_THROUGH(10, "Pass through"), //
	OFFSETTING(14, "Offsetting");

	private final int value;
	private final String name;

	private InverterMode(int value, String name) {
		this.value = value;
		this.name = name;
	}

	@Override
	public int getValue() {
		return this.value;
	}

	@Override
	public String getName() {
		return this.name;
	}

	@Override
	public OptionsEnum getUndefined() {
		return UNDEFINED;
	}
}
