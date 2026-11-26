package io.openems.edge.outback.mate3.meter;

import org.junit.jupiter.api.Test;

import io.openems.common.types.ChannelAddress;
import io.openems.edge.common.component.OpenemsComponent;
import io.openems.edge.common.test.AbstractComponentTest.TestCase;
import io.openems.edge.common.test.AbstractDummyOpenemsComponent;
import io.openems.edge.common.test.ComponentTest;
import io.openems.edge.meter.api.ElectricityMeter;
import io.openems.edge.outback.mate3.OutBackMate3;

public class OutBackMate3GridMeterImplTest {

	private static final ChannelAddress BUY = new ChannelAddress("mate0", "BuyPower");
	private static final ChannelAddress SELL = new ChannelAddress("mate0", "SellPower");

	private static class DummyMate3 extends AbstractDummyOpenemsComponent<DummyMate3> implements OutBackMate3 {

		private DummyMate3() {
			super("mate0", OpenemsComponent.ChannelId.values(), OutBackMate3.ChannelId.values());
		}

		@Override
		protected DummyMate3 self() {
			return this;
		}
	}

	@Test
	public void testGridPowerIsBuyMinusSell() throws Exception {
		new ComponentTest(new OutBackMate3GridMeterImpl()) //
				.addComponent(new DummyMate3()) //
				.addReference("mate", new DummyMate3()) //
				.activate(new MyConfig("meter0", "mate0")) //
				.next(new TestCase() //
						.input(BUY, 1.5F) //
						.input(SELL, 0.2F)) //
				.next(new TestCase() //
						.output(ElectricityMeter.ChannelId.ACTIVE_POWER, 1300)) //
				.next(new TestCase() //
						.input(BUY, null) //
						.input(SELL, null)) //
				.next(new TestCase() //
						.output(ElectricityMeter.ChannelId.ACTIVE_POWER, null));
	}
}
