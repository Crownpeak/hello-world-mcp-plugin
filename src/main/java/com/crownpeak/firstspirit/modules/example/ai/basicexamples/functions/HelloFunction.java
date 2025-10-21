package com.crownpeak.firstspirit.modules.example.ai.basicexamples.functions;

import com.crownpeak.firstspirit.modules.example.ai.basicexamples.RegisteredFunction;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServerCall;
import de.espirit.firstspirit.ai.dto.Function;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

/**
 * The {@link HelloFunction} is the most simple function.
 * It has no parameters and always returns the constant string "Hello World".
 */
@SuppressWarnings("UnstableApiUsage") /* Uses experimental FirstSpirit API */
public class HelloFunction implements RegisteredFunction {

	@Override
	public @NotNull Function getFunction() {
		// Define the function
		return Function.builder()
				.name("hello")
				.description("Returns the string 'Hello World'")
				.create();
	}


	@Override
	public @NotNull Serializable perform(final @NotNull GenerativeAIFunctionServerCall functionCall) {
		// Return the constant string "Hello World"
		return "Hello World";
	}

}
