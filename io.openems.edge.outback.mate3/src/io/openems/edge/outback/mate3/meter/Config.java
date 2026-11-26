package io.openems.edge.outback.mate3.meter;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(//
		name = "OutBack MATE3s Grid Meter", //
		description = "Grid power from the buy and sell values of an OutBack MATE3s.")
@interface Config {

	@AttributeDefinition(name = "Component-ID", description = "Unique ID of this Component")
	String id() default "meter0";

	@AttributeDefinition(name = "Alias", description = "Human-readable name of this Component; defaults to Component-ID")
	String alias() default "";

	@AttributeDefinition(name = "Is enabled?", description = "Is this Component enabled?")
	boolean enabled() default true;

	@AttributeDefinition(name = "MATE3s-ID", description = "Component-ID of the OutBack MATE3s component.")
	String mate_id() default "mate0";

	String webconsole_configurationFactory_nameHint() default "OutBack MATE3s Grid Meter [{id}]";

}
