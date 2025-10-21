package com.crownpeak.firstspirit.modules.example.ai.basicexamples;

import com.crownpeak.firstspirit.modules.example.ai.basicexamples.functions.HelloFunction;
import com.crownpeak.firstspirit.modules.example.ai.basicexamples.functions.PersonInformationFunction;
import com.crownpeak.firstspirit.modules.example.ai.basicexamples.functions.ReverseFunction;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServer;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServerCall;
import de.espirit.firstspirit.ai.dto.Function;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * The {@link BasicExamplesFunctionServer} defines the {@link Function functions}
 * to be registered with the FirstSpirit AI. The {@link #perform(GenerativeAIFunctionServerCall)}
 * function is called by FirstSpirit to execute a function call.
 */
@SuppressWarnings("UnstableApiUsage") /* Uses experimental FirstSpirit API */
public class BasicExamplesFunctionServer implements GenerativeAIFunctionServer {

	private static final Logger LOGGER = LoggerFactory.getLogger(BasicExamplesFunctionServer.class);

	private final Map<String, RegisteredFunction> _registeredFunctions;


	public BasicExamplesFunctionServer() {
		_registeredFunctions = registerFunctions();
	}


	/**
	 * Creates and registers the available functions in this module. The list is static and does not change after
	 * being initialized.
	 *
	 * @return A map associating the function name to the {@link RegisteredFunction} to retrieve the function later.
	 */
	private @NotNull Map<String, RegisteredFunction> registerFunctions() {
		LOGGER.info("Registering Functions...");
		return Stream.of(
				new HelloFunction(),
				new ReverseFunction(),
				new PersonInformationFunction()
		).collect(Collectors.toMap(fun -> fun.getFunction().getName(), fun -> fun));
	}


	/**
	 * Returns the name of the {@link BasicExamplesFunctionServer}.
	 *
	 * @return The plugin name
	 */
	@Override
	public @NotNull String getName() {
		return "basic-examples";
	}


	/**
	 * Returns all available functions.
	 *
	 * @return The list of available functions.
	 */
	@Override
	public @NotNull List<Function> getFunctions() {
		return _registeredFunctions.entrySet().stream()
				.sorted(Map.Entry.comparingByKey())
				.map(fun -> fun.getValue().getFunction())
				.toList();
	}


	/**
	 * Performs a {@link GenerativeAIFunctionServerCall} for a registered function.
	 *
	 * @param call The {@link GenerativeAIFunctionServerCall} containing the function and the arguments for the function call.
	 * @return The result of the function call, or {@code null}, if the function was not found.
	 * @throws IOException If an error occurs while executing the function.
	 */
	@Override
	public @Nullable Serializable perform(final @NotNull GenerativeAIFunctionServerCall call) throws IOException {
		// Retrieve the function we registered previously. If not present, we return null.
		final String functionName = call.getFunction().getName();
		final RegisteredFunction registeredFunction = _registeredFunctions.get(functionName);
		if (registeredFunction == null) {
			LOGGER.warn("Function '{}' not found!", functionName);
			return null;
		}
		try {
			// Attempt to execute the function
			LOGGER.debug("Executing function '{}'", functionName);
			return registeredFunction.perform(call);
		} catch (final Exception e) {
			// Exceptions are wrapped in java.io.IOException, indicating to FirstSpirit that the function call failed
			LOGGER.error("Error executing function '{}' - {}", functionName, e.getMessage(), e);
			throw new IOException(e.getMessage(), e);
		}
	}


	/**
	 * Optionally tears down the {@link BasicExamplesFunctionServer} and releases any held resources.
	 */
	@Override
	public void close() {
		// Nothing to do
	}
}
