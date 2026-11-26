// CHECKSTYLE:OFF
package io.openems.edge.outback.mate3;

import static io.openems.common.channel.AccessMode.READ_ONLY;
import static io.openems.edge.bridge.modbus.sunspec.Point.BitFieldPoint.Type.BITFIELD16;
import static io.openems.edge.bridge.modbus.sunspec.Point.EnumPoint.Type.ENUM16;
import static io.openems.edge.bridge.modbus.sunspec.Point.ValuePoint.Type.INT16;
import static io.openems.edge.bridge.modbus.sunspec.Point.ValuePoint.Type.UINT16;

import io.openems.common.channel.Level;
import io.openems.common.channel.Unit;
import io.openems.edge.bridge.modbus.sunspec.Point;
import io.openems.edge.bridge.modbus.sunspec.Point.BitFieldPoint;
import io.openems.edge.bridge.modbus.sunspec.Point.BitFieldPoint.SunSpecBitPoint;
import io.openems.edge.bridge.modbus.sunspec.Point.BitPoint;
import io.openems.edge.bridge.modbus.sunspec.Point.EnumPoint;
import io.openems.edge.bridge.modbus.sunspec.Point.ScaleFactorPoint;
import io.openems.edge.bridge.modbus.sunspec.Point.ScaledValuePoint;
import io.openems.edge.bridge.modbus.sunspec.Point.ValuePoint;
import io.openems.edge.bridge.modbus.sunspec.SunSpecModel;
import io.openems.edge.bridge.modbus.sunspec.SunSpecPoint;

/**
 * OutBack Radian split-phase inverter status block.
 *
 * <p>
 * Fields follow Table 7 of OutBack's application note "SunSpec Data Blocks and
 * the AXS Port". The note warns that blocks may change, so confirm against a real
 * MATE3s.
 */
public enum OutBackRadianModel implements SunSpecModel {
	S_RADIAN("OutBack Radian Split Phase Inverter Status", S.values());

	public static final int RADIAN_MODEL_ID = 64115;

	public static enum S implements SunSpecPoint {
		PORT(new ValuePoint("S_RADIAN_PORT", "Port Number", "", UINT16, true, READ_ONLY, Unit.NONE)), //
		DC_V_SF(sf("DC_V_SF")), //
		AC_A_SF(sf("AC_A_SF")), //
		AC_V_SF(sf("AC_V_SF")), //
		AC_HZ_SF(sf("AC_HZ_SF")), //
		L1_INVERTER_A(scaled("L1_INVERTER_A", "L1 Inverter Current", Unit.AMPERE, "AC_A_SF")), //
		L1_CHARGE_A(scaled("L1_CHARGE_A", "L1 Charger Current", Unit.AMPERE, "AC_A_SF")), //
		L1_BUY_A(scaled("L1_BUY_A", "L1 Buy Current", Unit.AMPERE, "AC_A_SF")), //
		L1_SELL_A(scaled("L1_SELL_A", "L1 Sell Current", Unit.AMPERE, "AC_A_SF")), //
		L1_GRID_V(scaled("L1_GRID_V", "L1 Grid Input Voltage", Unit.VOLT, "AC_V_SF")), //
		L1_GEN_V(scaled("L1_GEN_V", "L1 Generator Input Voltage", Unit.VOLT, "AC_V_SF")), //
		L1_OUTPUT_V(scaled("L1_OUTPUT_V", "L1 Output Voltage", Unit.VOLT, "AC_V_SF")), //
		L2_INVERTER_A(scaled("L2_INVERTER_A", "L2 Inverter Current", Unit.AMPERE, "AC_A_SF")), //
		L2_CHARGE_A(scaled("L2_CHARGE_A", "L2 Charger Current", Unit.AMPERE, "AC_A_SF")), //
		L2_BUY_A(scaled("L2_BUY_A", "L2 Buy Current", Unit.AMPERE, "AC_A_SF")), //
		L2_SELL_A(scaled("L2_SELL_A", "L2 Sell Current", Unit.AMPERE, "AC_A_SF")), //
		L2_GRID_V(scaled("L2_GRID_V", "L2 Grid Input Voltage", Unit.VOLT, "AC_V_SF")), //
		L2_GEN_V(scaled("L2_GEN_V", "L2 Generator Input Voltage", Unit.VOLT, "AC_V_SF")), //
		L2_OUTPUT_V(scaled("L2_OUTPUT_V", "L2 Output Voltage", Unit.VOLT, "AC_V_SF")), //
		MODE(new EnumPoint("S_RADIAN_MODE", "Operating Mode", "", ENUM16, true, READ_ONLY, InverterMode.values())), //
		ERROR_FLAGS(new BitFieldPoint("S_RADIAN_ERROR_FLAGS", "Error Flags", "", BITFIELD16, true, READ_ONLY,
				S_Error.values())), //
		WARNING_FLAGS(new BitFieldPoint("S_RADIAN_WARNING_FLAGS", "Warning Flags", "", BITFIELD16, true, READ_ONLY,
				S_Warning.values())), //
		BATT_V(scaled("BATT_V", "Battery Voltage", Unit.VOLT, "DC_V_SF")), //
		TARGET_V(scaled("TARGET_V", "Temperature Compensated Target Voltage", Unit.VOLT, "DC_V_SF")), //
		AUX_OUTPUT(value("AUX_OUTPUT", "AUX Output State", Unit.NONE)), //
		AUX_RELAY(value("AUX_RELAY", "AUX Relay State", Unit.NONE)), //
		L_TRANSFORMER_TEMP(temperature("L_TRANSFORMER_TEMP", "L Module Transformer Temperature")), //
		L_CAPACITOR_TEMP(temperature("L_CAPACITOR_TEMP", "L Module Capacitor Temperature")), //
		L_FET_TEMP(temperature("L_FET_TEMP", "L Module FET Temperature")), //
		R_TRANSFORMER_TEMP(temperature("R_TRANSFORMER_TEMP", "R Module Transformer Temperature")), //
		R_CAPACITOR_TEMP(temperature("R_CAPACITOR_TEMP", "R Module Capacitor Temperature")), //
		R_FET_TEMP(temperature("R_FET_TEMP", "R Module FET Temperature")), //
		BATT_TEMP(temperature("BATT_TEMP", "Battery Temperature")), //
		AC_INPUT_SELECTION(value("AC_INPUT_SELECTION", "AC Input Selection", Unit.NONE)), //
		AC_INPUT_HZ(scaled("AC_INPUT_HZ", "AC Input Frequency", Unit.HERTZ, "AC_HZ_SF")), //
		AC_INPUT_V(scaled("AC_INPUT_V", "AC Input Voltage", Unit.VOLT, "AC_V_SF")), //
		AC_INPUT_STATE(value("AC_INPUT_STATE", "AC Input State", Unit.NONE)), //
		AC_INPUT_MIN_V(scaled("AC_INPUT_MIN_V", "Minimum AC Input Voltage", Unit.VOLT, "AC_V_SF")), //
		AC_INPUT_MAX_V(scaled("AC_INPUT_MAX_V", "Maximum AC Input Voltage", Unit.VOLT, "AC_V_SF")), //
		SELL_STATUS(value("SELL_STATUS", "Sell Status", Unit.NONE)), //
		KWH_SF(sf("KWH_SF")), //
		AC1_L1_BUY_KWH(kwh("AC1_L1_BUY_KWH", "Daily AC1 Buy L1")), //
		AC2_L1_BUY_KWH(kwh("AC2_L1_BUY_KWH", "Daily AC2 Buy L1")), //
		AC1_L1_SELL_KWH(kwh("AC1_L1_SELL_KWH", "Daily AC1 Sell L1")), //
		AC2_L1_SELL_KWH(kwh("AC2_L1_SELL_KWH", "Daily AC2 Sell L1")), //
		L1_OUTPUT_KWH(kwh("L1_OUTPUT_KWH", "Daily Output L1")), //
		AC1_L2_BUY_KWH(kwh("AC1_L2_BUY_KWH", "Daily AC1 Buy L2")), //
		AC2_L2_BUY_KWH(kwh("AC2_L2_BUY_KWH", "Daily AC2 Buy L2")), //
		AC1_L2_SELL_KWH(kwh("AC1_L2_SELL_KWH", "Daily AC1 Sell L2")), //
		AC2_L2_SELL_KWH(kwh("AC2_L2_SELL_KWH", "Daily AC2 Sell L2")), //
		L2_OUTPUT_KWH(kwh("L2_OUTPUT_KWH", "Daily Output L2")), //
		CHARGER_KWH(kwh("CHARGER_KWH", "Daily Charger")), //
		OUTPUT_KW(kw("OUTPUT_KW", "Output Power")), //
		BUY_KW(kw("BUY_KW", "Buy Power")), //
		SELL_KW(kw("SELL_KW", "Sell Power")), //
		CHARGE_KW(kw("CHARGE_KW", "Charge Power")), //
		LOAD_KW(kw("LOAD_KW", "Load Power")), //
		AC_COUPLE_KW(kw("AC_COUPLE_KW", "AC Coupled Power"));

		private final Point point;

		private S(Point point) {
			this.point = point;
		}

		@Override
		public Point get() {
			return this.point;
		}

		private static ValuePoint value(String name, String label, Unit unit) {
			return new ValuePoint("S_RADIAN_" + name, label, "", INT16, true, READ_ONLY, unit);
		}

		private static ValuePoint temperature(String name, String label) {
			return new ValuePoint("S_RADIAN_" + name, label, "", INT16, true, READ_ONLY, Unit.DEGREE_CELSIUS);
		}

		private static ScaleFactorPoint sf(String name) {
			return new ScaleFactorPoint("S_RADIAN_" + name, "", "");
		}

		private static ScaledValuePoint scaled(String name, String label, Unit unit, String scaleFactor) {
			return new ScaledValuePoint("S_RADIAN_" + name, label, "", INT16, true, READ_ONLY, unit, scaleFactor);
		}

		private static ScaledValuePoint kwh(String name, String label) {
			return unsignedScaled(name, label, Unit.KILOWATT_HOURS);
		}

		private static ScaledValuePoint kw(String name, String label) {
			return unsignedScaled(name, label, Unit.KILOWATT);
		}

		private static ScaledValuePoint unsignedScaled(String name, String label, Unit unit) {
			return new ScaledValuePoint("S_RADIAN_" + name, label, "", UINT16, true, READ_ONLY, unit, "KWH_SF");
		}
	}

	/** Table 8, GS_Error_Table. */
	public static enum S_Error implements SunSpecBitPoint {
		LOW_AC_OUTPUT_VOLTAGE(error(0, "LOW_AC_OUTPUT_VOLTAGE", "Low AC output voltage")), //
		STACKING_ERROR(error(1, "STACKING_ERROR", "Stacking error")), //
		OVER_TEMPERATURE(error(2, "OVER_TEMPERATURE", "Over temperature error")), //
		LOW_BATTERY_VOLTAGE(error(3, "LOW_BATTERY_VOLTAGE", "Low battery voltage")), //
		PHASE_LOSS(error(4, "PHASE_LOSS", "Phase loss")), //
		HIGH_BATTERY_VOLTAGE(error(5, "HIGH_BATTERY_VOLTAGE", "High battery voltage")), //
		AC_OUTPUT_SHORTED(error(6, "AC_OUTPUT_SHORTED", "AC output shorted")), //
		AC_BACKFEED(error(7, "AC_BACKFEED", "AC backfeed"));

		private final BitPoint point;

		private S_Error(BitPoint point) {
			this.point = point;
		}

		@Override
		public BitPoint get() {
			return this.point;
		}

		private static BitPoint error(int bit, String name, String label) {
			return new BitPoint(bit, "S_RADIAN_ERROR_" + name, label, Level.FAULT);
		}
	}

	/** Table 9, GS_Warning_Table. */
	public static enum S_Warning implements SunSpecBitPoint {
		AC_INPUT_FREQUENCY_TOO_HIGH(warning(0, "AC_INPUT_FREQUENCY_TOO_HIGH", "AC input frequency too high")), //
		AC_INPUT_FREQUENCY_TOO_LOW(warning(1, "AC_INPUT_FREQUENCY_TOO_LOW", "AC input frequency too low")), //
		AC_INPUT_VOLTAGE_TOO_LOW(warning(2, "AC_INPUT_VOLTAGE_TOO_LOW", "AC input voltage too low")), //
		AC_INPUT_VOLTAGE_TOO_HIGH(warning(3, "AC_INPUT_VOLTAGE_TOO_HIGH", "AC input voltage too high")), //
		AC_INPUT_CURRENT_EXCEEDS_MAX(warning(4, "AC_INPUT_CURRENT_EXCEEDS_MAX", "AC input current exceeds max")), //
		TEMPERATURE_SENSOR_BAD(warning(5, "TEMPERATURE_SENSOR_BAD", "Temperature sensor bad")), //
		COMMUNICATIONS_ERROR(warning(6, "COMMUNICATIONS_ERROR", "Communications error")), //
		COOLING_FAN_FAULT(warning(7, "COOLING_FAN_FAULT", "Cooling fan fault"));

		private final BitPoint point;

		private S_Warning(BitPoint point) {
			this.point = point;
		}

		@Override
		public BitPoint get() {
			return this.point;
		}

		private static BitPoint warning(int bit, String name, String label) {
			return new BitPoint(bit, "S_RADIAN_WARNING_" + name, label, Level.WARNING);
		}
	}

	private final String label;
	private final SunSpecPoint[] points;

	private OutBackRadianModel(String label, SunSpecPoint[] points) {
		this.label = label;
		this.points = points;
	}

	@Override
	public int getBlockId() {
		return RADIAN_MODEL_ID;
	}

	@Override
	public String label() {
		return this.label;
	}

	@Override
	public SunSpecPoint[] points() {
		return this.points;
	}
}
