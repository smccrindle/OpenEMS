package io.openems.edge.outback.mate3;

import io.openems.common.channel.Level;
import io.openems.common.channel.Unit;
import io.openems.common.types.OpenemsType;
import io.openems.edge.bridge.modbus.sunspec.DefaultSunSpecModel.S64111_ChargerSt;
import io.openems.edge.common.channel.Channel;
import io.openems.edge.common.channel.Doc;
import io.openems.edge.common.component.OpenemsComponent;

public interface OutBackMate3 extends OpenemsComponent {

	public enum ChannelId implements io.openems.edge.common.channel.ChannelId {
		BATTERY_VOLTAGE(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.VOLT)), //
		BATTERY_TEMPERATURE(Doc.of(OpenemsType.INTEGER) //
				.unit(Unit.DEGREE_CELSIUS)), //
		CHARGE_CONTROLLER_CURRENT(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.AMPERE) //
				.text("Current from the charge controller to the battery")), //
		PV_POWER(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.WATT)), //
		PV_VOLTAGE(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.VOLT)), //
		PV_CURRENT(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.AMPERE)), //
		PV_ENERGY_TODAY(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.KILOWATT_HOURS)), //
		CHARGER_STATE(Doc.of(S64111_ChargerSt.values())), //
		INVERTER_MODE(Doc.of(InverterMode.values())), //
		L1_OUTPUT_VOLTAGE(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.VOLT)), //
		L2_OUTPUT_VOLTAGE(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.VOLT)), //
		AC_INPUT_VOLTAGE(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.VOLT)), //
		AC_INPUT_FREQUENCY(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.HERTZ)), //
		AC_INPUT_STATE(Doc.of(OpenemsType.INTEGER) //
				.text("1 = AC Use, 0 = AC Drop")), //
		LOAD_POWER(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.KILOWATT)), //
		BUY_POWER(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.KILOWATT)), //
		SELL_POWER(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.KILOWATT)), //
		CHARGE_POWER(Doc.of(OpenemsType.FLOAT) //
				.unit(Unit.KILOWATT)), //
//		FN_STATE_OF_CHARGE(Doc.of(OpenemsType.INTEGER) //
//				.unit(Unit.PERCENT) //
//				.text("Battery state of charge from FLEXnet DC")), //
		RADIAN_BLOCK_MISSING(Doc.of(Level.WARNING) //
				.text("No Radian block found. Check the model IDs ignored in the log.")), //
		CHARGE_CONTROLLER_BLOCK_MISSING(Doc.of(Level.WARNING) //
				.text("No charge controller block found."));

		private final Doc doc;

		private ChannelId(Doc doc) {
			this.doc = doc;
		}

		@Override
		public Doc doc() {
			return this.doc;
		}
	}

	/**
	 * Gets the grid power from the Radian's buy and sell values.
	 *
	 * @return the power in [W], positive when buying; null if it is not available
	 */
	public default Integer getGridPower() {
		final Channel<Float> buy = this.channel(ChannelId.BUY_POWER);
		final Channel<Float> sell = this.channel(ChannelId.SELL_POWER);
		final var buyKw = buy.value().get();
		final var sellKw = sell.value().get();
		if (buyKw == null || sellKw == null) {
			return null;
		}
		return Math.round((buyKw - sellKw) * 1000);
	}

}
