package com.crownpeak.firstspirit.modules.example.ai.basicexamples.functions;

import com.crownpeak.firstspirit.modules.example.ai.basicexamples.RegisteredFunction;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServerCall;
import de.espirit.firstspirit.ai.dto.Function;
import de.espirit.firstspirit.ai.dto.FunctionParameter;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

/**
 * The {@link ReverseFunction} reverses the string 'input'. This example shows how to define
 * a function taking a single required 'input' parameter. This function can be used to answer
 * prompts like:
 * "Reverse the string '123456789'".
 */
@SuppressWarnings("UnstableApiUsage") /* Uses experimental FirstSpirit API */
public class ReverseFunction implements RegisteredFunction {

	@Override
	public @NotNull Function getFunction() {
		// Define the parameter 'input'
		final FunctionParameter inputParameter = FunctionParameter.builder()
				.name("input")
				.description("The string to reverse")
				.required(true)
				.type("string")
				.create();

		// Return the function definition
		return Function.builder()
				.name("reverse")
				.description("Reverses the string 'input'")
				.addParameter(inputParameter)
				.create();
	}


	@Override
	public @NotNull Serializable perform(final @NotNull GenerativeAIFunctionServerCall functionCall) {
		// Fetch the parameter 'input' we defined above. We must ensure it is actually present before continuing.
		final String input = functionCall.getArguments().getString("input").orElseThrow(
				() -> new RuntimeException("Missing argument 'input' for AI function call 'reverse'!")
		);

		// Our implementation simply reverses the string using StringBuilder#reverse
		return new StringBuilder(input).reverse().toString();
	}

}
