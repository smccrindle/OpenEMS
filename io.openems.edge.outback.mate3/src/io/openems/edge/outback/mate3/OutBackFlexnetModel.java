// CHECKSTYLE:OFF
package io.openems.edge.outback.mate3;

import static io.openems.common.channel.AccessMode.READ_ONLY;
import static io.openems.edge.bridge.modbus.sunspec.Point.ValuePoint.Type.UINT16;

import io.openems.common.channel.Unit;
import io.openems.edge.bridge.modbus.sunspec.Point;
import io.openems.edge.bridge.modbus.sunspec.Point.ValuePoint;
import io.openems.edge.bridge.modbus.sunspec.SunSpecModel;
import io.openems.edge.bridge.modbus.sunspec.SunSpecPoint;

/**
 * OutBack FLEXnet DC battery monitor status block.
 * Only state of charge is used. Per Table 19 of OutBack's application note
 * "SunSpec Data Blocks and the AXS Port" it sits at offset 27, so the fields
 * before it are placeholders. Confirm against a real FLEXnet DC.
 */
public enum OutBackFlexnetModel implements SunSpecModel {
	S_FLEXNET("OutBack FLEXnet DC Battery Monitor Status", S.values());

	public static final int FLEXNET_MODEL_ID = 64118;

	public static enum S implements SunSpecPoint {
		F02, F03, F04, F05, F06, F07, F08, F09, F10, F11, F12, F13, F14, F15, F16, F17, F18, F19, F20, F21, F22, F23,
		F24, F25, F26, //
		SOC("State of Charge", true, Unit.PERCENT);

/**	
 * 1. Find the device's table in the OutBack PDF you already have ("SunSpec Data Blocks and the AXS Port").
 * For the FLEXnet DC it's Table 19 on page 18. The DID column is the model number: 64118.
 * 2. Find the row you want. FN_State_Of_Charge is row 28, uint16, in percent, with no scale factor.
 * 3. Skip rows 1 and 2 (model number and length). OpenEMS reads those itself.
 * 4. Add a placeholder for every row before the one you want. Rows 3 to 27 are F02 to F26, because the code counts 
 * from 0 and the table counts from 1. Row 28 is SOC.
 * 
 * The count has to be exact. One missing or extra placeholder makes it read the value next to it	
 * For other values, check two more columns. If Size is 2, that row takes up two spots. If a Scale Factor is listed, 
 * the number has to be converted. OutBackRadianModel.java shows how to do the scaling.
 */
		private final Point point;

		private S() {
			this("Unused", false, Unit.NONE);
		}

		private S(String label, boolean mandatory, Unit unit) {
			// Channel IDs come from these names, so each point needs its own
			this.point = new ValuePoint("S_FLEXNET_" + this.name(), label, "", UINT16, mandatory, READ_ONLY, unit);
		}

		@Override
		public Point get() {
			return this.point;
		}
	}

	private final String label;
	private final SunSpecPoint[] points;

	private OutBackFlexnetModel(String label, SunSpecPoint[] points) {
		this.label = label;
		this.points = points;
	}

	@Override
	public int getBlockId() {
		return FLEXNET_MODEL_ID;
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