package com.crownpeak.firstspirit.modules.example.ai.basicexamples.functions;

import com.crownpeak.firstspirit.modules.example.ai.basicexamples.RegisteredFunction;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServerCall;
import de.espirit.firstspirit.ai.dto.Function;
import de.espirit.firstspirit.ai.dto.FunctionParameter;
import de.espirit.firstspirit.ai.dto.JsonSchema;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Map;

/**
 * The {@link PersonInformationFunction} retrieves information about a person.
 * It takes an input JSON object in the form:
 * <pre>
 *     {
 *         "firstName": "John",
 *         "lastName", "Smith"
 *     }
 * </pre>
 * and returns a data record containing known information about the person such as age, phone number and occupation.
 * It can be used to answer prompts such as:
 * <ul>
 * 	<li>"What age is John Smith?"</li>
 * 	<li>"Return all information you have on user Jane Doe"</li>
 * </ul>
 * This example shows how to define a function taking a complex object as input and returning
 * a compound record as a result. See the code comments in the class for more information.
 */
@SuppressWarnings("UnstableApiUsage") /* Uses experimental FirstSpirit API */
public class PersonInformationFunction implements RegisteredFunction {

	// All the information that we have on people. In a real-world scenario, this data would be retrieved
	// from a database or a web service.
	private static final Map<String, Person> PERSON_INFORMATION = Map.of(
			"John Smith", new Person("John", "Smith", LocalDate.of(1986, Month.MAY, 15), "Accountant", "+1 70 70 777 5", List.of("EN", "ES")),
			"Jane Doe", new Person("Jane", "Doe", LocalDate.of(1982, Month.AUGUST, 22), "Lawyer", "+44 500 500 500", List.of("EN", "FR", "PL"))
	);


	@Override
	public @NotNull Function getFunction() {
		// Define the JSON schema of the "person" object.
		// See https://json-schema.org/ for more information
		final String personSchema = """
				{
					"type": "object",
					"description": "person",
					"properties": {
						"firstName": {
							"type": "string",
							"description": "The person's first name."
						},
						"lastName": {
							"type": "string",
							"description": "The person's last name."
						}
					},
					"required": ["firstName", "lastName"],
					"additionalProperties": false
				}
				""";


		// Parse the schema for the function parameter 'person'
		final JsonSchema schema;
		try {
			schema = JsonSchema.builder().json(personSchema).create();
		} catch (final IOException e) {
			throw new IllegalStateException(e);
		}

		// Define the function parameter 'person'
		final FunctionParameter personParameter = FunctionParameter.builder()
				.name("person")
				.required(true)
				.schema(schema)
				.create();

		// Return the function definition
		return Function.builder()
				.name("person-information")
				.description("Retrieves information about person 'person'.")
				.addParameter(personParameter)
				.create();
	}


	@Override
	public @NotNull Serializable perform(final @NotNull GenerativeAIFunctionServerCall functionCall) {
		// Fetch the function parameter 'person' we defined above. We must ensure it is actually present before continuing.
		final Object person = functionCall.getArguments().get("person").orElseThrow(
				() -> new RuntimeException("Missing argument 'person' for AI function call 'person-information'!")
		);

		// Complex arguments are given as a map. We therefore cast the result to Map<?, ?>
		final Map<?, ?> personData = (Map<?, ?>) person;

		// Verify the parameters
		final Object firstName = personData.get("firstName");
		final Object lastName = personData.get("lastName");
		if (firstName == null || lastName == null) {
			throw new RuntimeException("Parameter 'firstName' or 'lastName' missing for 'person'!");
		}

		// Construct the full name of the person to retrieve their data
		final String name = firstName + " " + lastName;
		if (!PERSON_INFORMATION.containsKey(name)) {
			return "No information on record for person " + name;
		}

		// Returns the information we have of the person.
		// The AI model will extract the desired information from this object if necessary.
		return PERSON_INFORMATION.get(name);
	}

	// This type holds information about a person.
	private record Person(
			@NotNull String firstName,
			@NotNull String lastName,
			@NotNull LocalDate dateOfBirth,
			@NotNull String occupation,
			@NotNull String phone,
			@NotNull List<String> knowsLanguages
	) implements Serializable {
	}

}
