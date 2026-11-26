package io.openems.edge.outback.mate3;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import io.openems.common.channel.AccessMode;
import io.openems.edge.bridge.modbus.sunspec.DefaultSunSpecModel;
import io.openems.edge.bridge.modbus.test.DummyModbusBridge;
import io.openems.edge.common.test.AbstractComponentTest.TestCase;
import io.openems.edge.common.sum.GridMode;
import io.openems.edge.common.test.ComponentTest;
import io.openems.edge.ess.api.HybridEss;
import io.openems.edge.ess.api.SymmetricEss;
import io.openems.edge.ess.dccharger.api.EssDcCharger;
import io.openems.edge.outback.mate3.OutBackMate3.ChannelId;
import io.openems.edge.outback.mate3.OutBackRadianModel.S_Error;
import io.openems.edge.outback.mate3.OutBackRadianModel.S_Warning;

public class OutBackMate3ImplTest {

	private static final int[] RADIAN = { //
			/* PORT */ 1, /* DC_V, AC_A, AC_V, AC_HZ SF */ 0xFFFF, 0, 0, 0xFFFF, //
			/* L1 INV, CHG, BUY, SELL, GRID, GEN, OUT */ 4, 0, 0, 0, 120, 0, 121, //
			/* L2 INV, CHG, BUY, SELL, GRID, GEN, OUT */ 5, 0, 0, 0, 120, 0, 119, //
			/* MODE */ 2, /* ERROR */ 0x0008, /* WARNING */ 0x0010, //
			/* BATT_V */ 523, /* TARGET_V */ 576, /* AUX */ 0, 0, //
			/* MODULE TEMPS */ 30, 31, 32, 33, 34, 35, /* BATT_TEMP */ 0xFFFD, //
			/* INPUT SEL, HZ, V, STATE, MIN, MAX */ 0, 600, 118, 1, 116, 124, //
			/* SELL */ 0, /* KWH_SF */ 0xFFFF, //
			/* BUY, SELL, OUTPUT KWH */ 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, /* CHARGER */ 11, //
			/* OUTPUT, BUY, SELL, CHARGE, LOAD, AC COUPLE KW */ 12, 13, 14, 15, 16, 17 };

	private static final int RADIAN_MODE_INDEX = 19;

	private static final int[] CHARGE_CONTROLLER = { //
			/* PORT */ 2, /* V, A, P, AH, KWH SF */ 0xFFFF, 0xFFFF, 0, 0, 0xFFFF, //
			/* BATT_V, ARRAY_V */ 525, 1240, /* OUTPUT_A, INPUT_A */ 400, 17, //
			/* CHARGER_ST */ 2, /* OUTPUT_W */ 2100, /* MIN, MAX */ 490, 530, //
			/* VOC, MAX_VOC */ 1400, 1410, /* TODAY KWH, AH */ 53, 95, //
			/* LIFETIME */ 0, 0, 0, 0, 0, //
			/* FM80 TEMP SF, FET, ENCLOSURE: not in S_64111 */ 0, 0, 0 };

	private static DummyModbusBridge bridge(int[] radian) {
		var bridge = new DummyModbusBridge("modbus0") //
				.withRegisters(40000, 0x5375, 0x6e53) //
				.withRegisters(40002, 1, 65) // Common: skipped
				.withRegisters(40069, 64110, 420); // OutBack system: skipped
		var address = 40491;
		if (radian != null) {
			bridge.withRegisters(address, OutBackRadianModel.RADIAN_MODEL_ID, radian.length) //
					.withRegisters(address + 2, radian);
			address += 2 + radian.length;
		}
		return bridge.withRegisters(address, 64111, CHARGE_CONTROLLER.length) //
				.withRegisters(address + 2, CHARGE_CONTROLLER) //
				.withRegisters(address + 2 + CHARGE_CONTROLLER.length, 0xFFFF, 0);
	}

	private static ComponentTest prepareTest(int[] radian) throws Exception {
		return new ComponentTest(new OutBackMate3Impl()) //
				.addReference("setModbus", bridge(radian)) //
				.activate(MyConfig.create() //
						.setId("mate0") //
						.setModbusId("modbus0") //
						.setModbusUnitId(1) //
						.build()) //
				.next(new TestCase(), 100);
	}

	@Test
	public void testReadsAndScalesValues() throws Exception {
		prepareTest(RADIAN) //
				.next(new TestCase() //
						.output(ChannelId.RADIAN_BLOCK_MISSING, false) //
						.output(ChannelId.CHARGE_CONTROLLER_BLOCK_MISSING, false) //
						.output(ChannelId.BATTERY_VOLTAGE, 52.3F) //
						.output(ChannelId.BATTERY_TEMPERATURE, -3) //
						.output(ChannelId.CHARGE_CONTROLLER_CURRENT, 40F) //
						.output(ChannelId.PV_POWER, 2100F) //
						.output(ChannelId.PV_VOLTAGE, 124F) //
						.output(ChannelId.PV_CURRENT, 17F) //
						.output(ChannelId.PV_ENERGY_TODAY, 5.3F) //
						.output(ChannelId.CHARGER_STATE, DefaultSunSpecModel.S64111_ChargerSt.BULK) //
						.output(ChannelId.INVERTER_MODE, InverterMode.INVERTING) //
						.output(S_Error.LOW_BATTERY_VOLTAGE.get().channelId, true) //
						.output(S_Error.AC_BACKFEED.get().channelId, false) //
						.output(S_Warning.AC_INPUT_CURRENT_EXCEEDS_MAX.get().channelId, true) //
						.output(S_Warning.COOLING_FAN_FAULT.get().channelId, false) //
						.output(ChannelId.L1_OUTPUT_VOLTAGE, 121F) //
						.output(ChannelId.L2_OUTPUT_VOLTAGE, 119F) //
						.output(ChannelId.AC_INPUT_FREQUENCY, 60F) //
						.output(ChannelId.LOAD_POWER, 1.6F) //
						.output(ChannelId.BUY_POWER, 1.3F) //
						.output(EssDcCharger.ChannelId.ACTUAL_POWER, 2100) //
						// Load 1600 W, grid -100 W (buy 1.3 kW, sell 1.4 kW)
						.output(SymmetricEss.ChannelId.ACTIVE_POWER, 1700) //
						.output(HybridEss.ChannelId.DC_DISCHARGE_POWER, -400) //
						.output(SymmetricEss.ChannelId.CAPACITY, 12_000) //
						.output(SymmetricEss.ChannelId.GRID_MODE, GridMode.ON_GRID) //
						.output(SymmetricEss.ChannelId.SOC, null));
	}

	@Test
	public void testMissingRadianBlockWarnsButKeepsReading() throws Exception {
		prepareTest(null) //
				.next(new TestCase() //
						.output(ChannelId.RADIAN_BLOCK_MISSING, true) //
						.output(ChannelId.CHARGE_CONTROLLER_BLOCK_MISSING, false) //
						.output(ChannelId.PV_POWER, 2100F));
	}

	@Test
	public void testOffsettingMode() throws Exception {
		final var radian = RADIAN.clone();
		radian[RADIAN_MODE_INDEX] = 14;
		prepareTest(radian) //
				.next(new TestCase() //
						.output(ChannelId.INVERTER_MODE, InverterMode.OFFSETTING));
	}

	@Test
	public void testAllPointsAreReadOnly() {
		Stream.of(OutBackRadianModel.S_RADIAN.points(), DefaultSunSpecModel.S_64111.points()) //
				.flatMap(Stream::of) //
				.forEach(point -> assertEquals(AccessMode.READ_ONLY, point.get().accessMode, point.name()));
	}

	@Test
	public void testRadianBlockHasExpectedLength() {
		assertEquals(RADIAN.length, OutBackRadianModel.S_RADIAN.points().length);
		assertEquals(58, RADIAN.length);
	}
}
