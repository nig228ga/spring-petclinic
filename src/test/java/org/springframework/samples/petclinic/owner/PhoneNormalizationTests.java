package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PhoneNormalizationTests {

	@Autowired
	private PhoneNormalizationService service;

	@Autowired
	private OwnerRepository owners;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private MockMvc mockMvc;

	@ParameterizedTest
	@CsvSource({ "6085551023, 6085551023", "(608) 555-1023, 6085551023", "' 608 555 10 23 ', 6085551023",
			"608-555-1023, 6085551023", "000 000 0000, 0000000000" })
	void normalizesValidNumbers(String input, String expected) {
		assertThat(this.service.normalize(input).value()).isEqualTo(expected);
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "  ", "()- " })
	void rejectsEmptyNumbers(String input) {
		assertThat(this.service.normalize(input).errorCode()).isEqualTo(PhoneNormalizationService.ERROR_EMPTY);
	}

	@ParameterizedTest
	@ValueSource(strings = { "+7 608 555 1023", "608.555.1023", "60855510AB" })
	void rejectsForbiddenCharacters(String input) {
		assertThat(this.service.normalize(input).errorCode()).isEqualTo(PhoneNormalizationService.ERROR_CHARACTERS);
	}

	@ParameterizedTest
	@ValueSource(strings = { "608555102", "60855510234" })
	void rejectsWrongLength(String input) {
		assertThat(this.service.normalize(input).errorCode()).isEqualTo(PhoneNormalizationService.ERROR_LENGTH);
	}

	@Test
	void creationSavesNormalizedNumber() throws Exception {
		this.mockMvc
			.perform(post("/owners/new").param("firstName", "Ivan")
				.param("lastName", "Phonetest")
				.param("address", "Main 1")
				.param("city", "Kazan")
				.param("telephone", "(900) 123-45-67"))
			.andExpect(status().is3xxRedirection());

		this.owners.flush();
		assertThat(this.jdbc.queryForObject("SELECT telephone FROM owners WHERE last_name = 'Phonetest'", String.class))
			.isEqualTo("9001234567");
	}

	@Test
	void editSavesNormalizedNumber() throws Exception {
		this.mockMvc
			.perform(post("/owners/1/edit").param("firstName", "George")
				.param("lastName", "Franklin")
				.param("address", "110 W. Liberty St.")
				.param("city", "Madison")
				.param("telephone", "900 123 45 67"))
			.andExpect(status().is3xxRedirection());

		this.owners.flush();
		assertThat(telephoneOf(1)).isEqualTo("9001234567");
	}

	@Test
	void formRejectsInvalidNumber() throws Exception {
		this.mockMvc
			.perform(post("/owners/new").param("firstName", "Ivan")
				.param("lastName", "Phonetest")
				.param("address", "Main 1")
				.param("city", "Kazan")
				.param("telephone", "12-34"))
			.andExpect(status().isOk())
			.andExpect(
					model().attributeHasFieldErrorCode("owner", "telephone", PhoneNormalizationService.ERROR_LENGTH));
	}

	@Test
	void previewDoesNotChangeData() throws Exception {
		store(1, "(608) 555-1023");

		this.mockMvc.perform(get("/owners/phones/normalization"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("(608) 555-1023")))
			.andExpect(content().string(containsString("6085551023")));

		assertThat(telephoneOf(1)).isEqualTo("(608) 555-1023");
	}

	@Test
	void postWithoutConfirmationDoesNotChangeData() throws Exception {
		store(1, "(608) 555-1023");

		this.mockMvc.perform(post("/owners/phones/normalization"))
			.andExpect(status().is3xxRedirection())
			.andExpect(flash().attribute("notConfirmed", true));

		assertThat(telephoneOf(1)).isEqualTo("(608) 555-1023");
	}

	@Test
	void confirmedPostUpdatesOnlyFixableNumbers() throws Exception {
		store(1, "(608) 555-1023");
		store(2, "608 555 1749");
		store(3, "12-34");

		this.mockMvc.perform(post("/owners/phones/normalization").param("confirm", "true"))
			.andExpect(status().is3xxRedirection())
			.andExpect(flash().attribute("updatedCount", 2));

		this.owners.flush();
		assertThat(telephoneOf(1)).isEqualTo("6085551023");
		assertThat(telephoneOf(2)).isEqualTo("6085551749");
		assertThat(telephoneOf(3)).isEqualTo("12-34");
		assertThat(this.service.applyAll()).isZero();
	}

	private void store(int id, String telephone) {
		Owner owner = this.owners.findById(id).orElseThrow();
		owner.setTelephone(telephone);
		this.owners.saveAndFlush(owner);
	}

	private String telephoneOf(int id) {
		return this.jdbc.queryForObject("SELECT telephone FROM owners WHERE id = ?", String.class, id);
	}

}
