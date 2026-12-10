package io.openems.edge.outback.mate3;

import static io.openems.edge.bridge.modbus.api.ElementToChannelConverter.DIRECT_1_TO_1;
import static org.osgi.service.component.annotations.ReferenceCardinality.MANDATORY;
import static org.osgi.service.component.annotations.ReferenceCardinality.OPTIONAL;
import static org.osgi.service.component.annotations.ReferencePolicy.DYNAMIC;
import static org.osgi.service.component.annotations.ReferencePolicy.STATIC;
import static org.osgi.service.component.annotations.ReferencePolicyOption.GREEDY;

import java.util.List;

import org.osgi.service.component.ComponentContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.ConfigurationPolicy;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventHandler;
import org.osgi.service.event.propertytypes.EventTopics;
import org.osgi.service.metatype.annotations.Designate;

import io.openems.common.exceptions.OpenemsException;
import io.openems.common.referencetarget.GenerateTargetsFromReferences;
import io.openems.edge.bridge.modbus.api.BridgeModbus;
import io.openems.edge.bridge.modbus.api.ElementToChannelConverter;
import io.openems.edge.bridge.modbus.api.ModbusComponent;
import io.openems.edge.bridge.modbus.sunspec.AbstractOpenemsSunSpecComponent;
import io.openems.edge.bridge.modbus.sunspec.DefaultSunSpecModel;
import io.openems.edge.bridge.modbus.sunspec.DefaultSunSpecModel.S64111;
import io.openems.edge.bridge.modbus.sunspec.Point;
import io.openems.edge.bridge.modbus.sunspec.Point.ScaledValuePoint;
import io.openems.edge.bridge.modbus.sunspec.SunSpecModel;
import io.openems.edge.bridge.modbus.sunspec.SunSpecPoint;
import io.openems.edge.common.channel.Channel;
import io.openems.edge.common.component.OpenemsComponent;
import io.openems.edge.common.event.EdgeEventConstants;
import io.openems.edge.common.sum.GridMode;
import io.openems.edge.common.taskmanager.Priority;
import io.openems.edge.ess.api.HybridEss;
import io.openems.edge.ess.api.SymmetricEss;
import io.openems.edge.ess.dccharger.api.EssDcCharger;
import io.openems.edge.outback.mate3.OutBackRadianModel.S;
import io.openems.edge.timedata.api.Timedata;
import io.openems.edge.timedata.api.TimedataProvider;
import io.openems.edge.timedata.api.utils.CalculateEnergyFromPower;

@Designate(ocd = Config.class, factory = true)
@Component(//
		name = "OutBack.Mate3", //
		immediate = true, //
		configurationPolicy = ConfigurationPolicy.REQUIRE //
)
@EventTopics({ //
		EdgeEventConstants.TOPIC_CYCLE_BEFORE_PROCESS_IMAGE //
})
@GenerateTargetsFromReferences("Modbus")
public class OutBackMate3Impl extends AbstractOpenemsSunSpecComponent implements OutBackMate3, HybridEss, SymmetricEss,
		EssDcCharger, ModbusComponent, OpenemsComponent, EventHandler, TimedataProvider {

	// Not required: one missing block must not stop the other from being monitored
	private static final List<SunSpecModelEntry> ACTIVE_MODELS = List.of(//
			SunSpecModelEntry.create(DefaultSunSpecModel.S_64111).setPriority(Priority.LOW).setRequired(false).build(),
			SunSpecModelEntry.create(OutBackRadianModel.S_RADIAN).setPriority(Priority.LOW).setRequired(false).build());
			//SunSpecModelEntry.create(OutBackRadianModel.S_64118).setPriority(Priority.LOW).setRequired(false).build());

	private static final int READ_FROM_MODBUS_BLOCK = 1;

	private final CalculateEnergyFromPower calculateActualEnergy = new CalculateEnergyFromPower(this,
			EssDcCharger.ChannelId.ACTUAL_ENERGY);
	private final CalculateEnergyFromPower calculateAcChargeEnergy = new CalculateEnergyFromPower(this,
			SymmetricEss.ChannelId.ACTIVE_CHARGE_ENERGY);
	private final CalculateEnergyFromPower calculateAcDischargeEnergy = new CalculateEnergyFromPower(this,
			SymmetricEss.ChannelId.ACTIVE_DISCHARGE_ENERGY);
	private final CalculateEnergyFromPower calculateDcChargeEnergy = new CalculateEnergyFromPower(this,
			HybridEss.ChannelId.DC_CHARGE_ENERGY);
	private final CalculateEnergyFromPower calculateDcDischargeEnergy = new CalculateEnergyFromPower(this,
			HybridEss.ChannelId.DC_DISCHARGE_ENERGY);
	// Do we create a new CalculateEnergyFromPower object for State of Charge (SOC)?

	@Reference(policy = DYNAMIC, policyOption = GREEDY, cardinality = OPTIONAL)
	private volatile Timedata timedata = null;

	@Override
	@Reference(//
			policy = STATIC, policyOption = GREEDY, cardinality = MANDATORY, //
			target = "(&(id=${config.modbus_id})(enabled=true))")
	protected void setModbus(BridgeModbus modbus) {
		super.setModbus(modbus);
	}

	public OutBackMate3Impl() {
		super(//
				ACTIVE_MODELS, //
				OpenemsComponent.ChannelId.values(), //
				ModbusComponent.ChannelId.values(), //
				SymmetricEss.ChannelId.values(), //
				HybridEss.ChannelId.values(), //
				EssDcCharger.ChannelId.values(), //
				OutBackMate3.ChannelId.values() //
		);
	}

	@Activate
	private void activate(ComponentContext context, Config config) throws OpenemsException {
		super.activate(context, config.id(), config.alias(), config.enabled(), config.modbusUnitId(),
				READ_FROM_MODBUS_BLOCK);
		this._setCapacity(config.capacity());
	}

	@Override
	@Deactivate
	protected void deactivate() {
		super.deactivate();
	}

	@Override
	protected void onSunSpecInitializationCompleted() {
		this.channel(OutBackMate3.ChannelId.RADIAN_BLOCK_MISSING)
				.setNextValue(!this.hasModelRead(OutBackRadianModel.S_RADIAN));
		this.channel(OutBackMate3.ChannelId.CHARGE_CONTROLLER_BLOCK_MISSING)
				.setNextValue(!this.hasModelRead(DefaultSunSpecModel.S_64111));

		// Prefers the Radian reading; falls back to the charge controller if it's missing
		this.map(OutBackMate3.ChannelId.BATTERY_VOLTAGE, S.BATT_V, S64111.BATT_V);
		this.map(OutBackMate3.ChannelId.BATTERY_TEMPERATURE, S.BATT_TEMP);
		this.map(OutBackMate3.ChannelId.CHARGE_CONTROLLER_CURRENT, S64111.OUTPUT_A);
		this.map(OutBackMate3.ChannelId.PV_POWER, S64111.OUTPUT_W);
		this.map(OutBackMate3.ChannelId.PV_VOLTAGE, S64111.ARRAY_V);
		this.map(OutBackMate3.ChannelId.PV_CURRENT, S64111.INPUT_A);
		this.map(OutBackMate3.ChannelId.PV_ENERGY_TODAY, S64111.TODAYK_WH_OUTPUT);
		this.map(OutBackMate3.ChannelId.CHARGER_STATE, S64111.CHARGER_ST);
		this.map(OutBackMate3.ChannelId.INVERTER_MODE, S.MODE);
		this.map(OutBackMate3.ChannelId.L1_OUTPUT_VOLTAGE, S.L1_OUTPUT_V);
		this.map(OutBackMate3.ChannelId.L2_OUTPUT_VOLTAGE, S.L2_OUTPUT_V);
		this.map(OutBackMate3.ChannelId.AC_INPUT_VOLTAGE, S.AC_INPUT_V);
		this.map(OutBackMate3.ChannelId.AC_INPUT_FREQUENCY, S.AC_INPUT_HZ);
		this.map(OutBackMate3.ChannelId.AC_INPUT_STATE, S.AC_INPUT_STATE);
		this.map(OutBackMate3.ChannelId.LOAD_POWER, S.LOAD_KW);
		this.map(OutBackMate3.ChannelId.BUY_POWER, S.BUY_KW);
		this.map(OutBackMate3.ChannelId.SELL_POWER, S.SELL_KW);
		this.map(OutBackMate3.ChannelId.CHARGE_POWER, S.CHARGE_KW);
		// Example if mapping to a custom channel on OutBackMate3.ChannelId:
		//this.map(OutBackMate3.ChannelId.FN_STATE_OF_CHARGE, S64118.FN_STATE_OF_CHARGE);
	}

	@Override
	protected ElementToChannelConverter generateElementToChannelConverter(SunSpecModel model, Point point) {
		final var converter = super.generateElementToChannelConverter(model, point);
		if (!(point instanceof ScaledValuePoint)) {
			return converter;
		}
		// The scale factor truncates integers: 523 x 0.1 would become 52 instead of 52.3
		return new ElementToChannelConverter(//
				value -> value == null || !point.isDefined(value) //
						? null
						: converter.elementToChannel(((Number) value).floatValue()), //
				value -> value);
	}

	private void map(OutBackMate3.ChannelId target, SunSpecPoint... points) {
		this.mapFirstPointToChannel(target, DIRECT_1_TO_1, points);
	}

	@Override
	public void handleEvent(Event event) {
		if (!this.isEnabled()) {
			return;
		}
		if (EdgeEventConstants.TOPIC_CYCLE_BEFORE_PROCESS_IMAGE.equals(event.getTopic())) {
			this.updateEnergyChannels();
		}
	}

	/**
	 * Fills the channels the energy view reads. The Radian's output is whatever the
	 * loads use beyond what the grid supplies. Without a battery monitor, DC power
	 * ignores conversion losses and state of charge stays undefined.
	 */
	private void updateEnergyChannels() {
		final var pvPower = this.watts(OutBackMate3.ChannelId.PV_POWER, 1);
		final var loadPower = this.watts(OutBackMate3.ChannelId.LOAD_POWER, 1000);
		final var gridPower = this.getGridPower();
		final var activePower = loadPower == null || gridPower == null ? null : loadPower - gridPower;

		this._setActualPower(pvPower);
		this._setActivePower(activePower);
		final var dcDischargePower = activePower == null || pvPower == null ? null : activePower - pvPower;
		this._setDcDischargePower(dcDischargePower);

		this.calculateActualEnergy.update(pvPower);
		updateEnergy(this.calculateAcChargeEnergy, this.calculateAcDischargeEnergy, activePower);
		updateEnergy(this.calculateDcChargeEnergy, this.calculateDcDischargeEnergy, dcDischargePower);

		final Channel<Integer> acInputState = this.channel(OutBackMate3.ChannelId.AC_INPUT_STATE);
		final var inUse = acInputState.value().get();
		this.getGridModeChannel()
				.setNextValue(inUse == null ? GridMode.UNDEFINED : inUse == 1 ? GridMode.ON_GRID : GridMode.OFF_GRID);
		
//		final Channel<Integer> fnSocChannel = this.channel(OutBackMate3.ChannelId.FN_STATE_OF_CHARGE);
//		final var socValue = fnSocChannel.value().get();
//		this._setSoc(socValue); // if SymmetricEss setter is available, or channel(SymmetricEss.ChannelId.SOC).setNextValue(socValue)
	}

	// Positive power counts as discharge, negative as charge
	private static void updateEnergy(CalculateEnergyFromPower charge, CalculateEnergyFromPower discharge,
			Integer power) {
		if (power == null) {
			charge.update(null);
			discharge.update(null);
		} else {
			charge.update(Math.max(-power, 0));
			discharge.update(Math.max(power, 0));
		}
	}

	private Integer watts(OutBackMate3.ChannelId channelId, int factor) {
		final Channel<Float> channel = this.channel(channelId);
		final var value = channel.value().get();
		return value == null ? null : Math.round(value * factor);
	}

	@Override
	public Timedata getTimedata() {
		return this.timedata;
	}

	@Override
	public Integer getSurplusPower() {
		return null;
	}

	@Override
	public String debugLog() {
		return "Batt:" + this.channel(OutBackMate3.ChannelId.BATTERY_VOLTAGE).value().asString() //
				+ "|PV:" + this.channel(OutBackMate3.ChannelId.PV_POWER).value().asString() //
				+ "|Load:" + this.channel(OutBackMate3.ChannelId.LOAD_POWER).value().asString() //
				+ "|" + this.channel(OutBackMate3.ChannelId.INVERTER_MODE).value().asOptionString() //
				+ "|" + this.channel(OutBackMate3.ChannelId.CHARGER_STATE).value().asOptionString();
	}
}
