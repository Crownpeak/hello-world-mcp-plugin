package com.crownpeak.firstspirit.modules.example.ai.basicexamples;

import com.espirit.moddev.components.annotations.PublicComponent;
import de.espirit.firstspirit.access.BaseContext;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServerHost;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServerPlugin;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The {@link BasicExamplesFunctionServerPlugin} is the main entry point for the module.
 * This class registers the {@link BasicExamplesFunctionServer} with FirstSpirit.
 */
@PublicComponent(
		name = "BasicExamplesFunctionServerPlugin",
		displayName = "Basic Examples | Function Server Plugin"
)
@SuppressWarnings("UnstableApiUsage") /* Uses experimental FirstSpirit API */
public class BasicExamplesFunctionServerPlugin implements GenerativeAIFunctionServerPlugin {

	private static final Logger LOGGER = LoggerFactory.getLogger(BasicExamplesFunctionServerPlugin.class);

	private BaseContext _context;

	/**
	 * Initializes the plugin with the given {@link BaseContext}.
	 *
	 * @param baseContext The {@link BaseContext}
	 */
	@Override
	public void setUp(final @NotNull BaseContext baseContext) {
		_context = baseContext;
		_context.logInfo("Setting up BasicExamplesFunctionServerPlugin...");
	}


	/**
	 * Tears down the plugin.
	 */
	@Override
	public void tearDown() {
		_context.logInfo("Tearing down BasicExamplesFunctionServerPlugin...");
	}


	/**
	 * Initializes the plugin and registers the {@link BasicExamplesFunctionServer} with the FirstSpirit AI.
	 *
	 * @param host The {@link GenerativeAIFunctionServerHost}
	 */
	@Override
	public void init(final @NotNull GenerativeAIFunctionServerHost host) {
		LOGGER.info("Initializing BasicExamplesFunctionServer...");
		host.register(new BasicExamplesFunctionServer());
		LOGGER.info("BasicExamplesFunctionServer successfully initialized...");
	}
}