package org.springframework.samples.petclinic.owner;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Normalizes owner telephones: removes spaces, parentheses and hyphens, then requires
 * exactly 10 digits.
 */
@Service
public class PhoneNormalizationService {

	public static final String ERROR_EMPTY = "phone.empty";

	public static final String ERROR_CHARACTERS = "phone.characters";

	public static final String ERROR_LENGTH = "phone.length";

	// \u00A0, \u2007 and \u202F are non-breaking spaces, not covered by \s
	private static final Pattern SEPARATORS = Pattern.compile("[\\s\\u00A0\\u2007\\u202F()\\-]");

	private static final Pattern DIGITS = Pattern.compile("[0-9]*");

	private static final int REQUIRED_LENGTH = 10;

	private final OwnerRepository owners;

	public PhoneNormalizationService(OwnerRepository owners) {
		this.owners = owners;
	}

	/**
	 * Result of normalization: either {@code value} or {@code errorCode} is set.
	 */
	public record Result(String value, String errorCode, int length) {

		public boolean isValid() {
			return this.errorCode == null;
		}

	}

	public Result normalize(String telephone) {
		String cleaned = telephone == null ? "" : SEPARATORS.matcher(telephone).replaceAll("");
		int length = cleaned.length();
		if (cleaned.isEmpty()) {
			return new Result(null, ERROR_EMPTY, length);
		}
		if (!DIGITS.matcher(cleaned).matches()) {
			return new Result(null, ERROR_CHARACTERS, length);
		}
		if (length != REQUIRED_LENGTH) {
			return new Result(null, ERROR_LENGTH, length);
		}
		return new Result(cleaned, null, length);
	}

	@Transactional(readOnly = true)
	public List<PhoneCheckItem> preview() {
		return this.owners.findAll().stream().sorted(Comparator.comparing(Owner::getId)).map(this::toItem).toList();
	}

	/**
	 * Recalculates all values on the server and updates only fixable telephones.
	 * @return number of updated owners
	 */
	@Transactional
	public int applyAll() {
		List<Owner> changed = new ArrayList<>();
		for (Owner owner : this.owners.findAll()) {
			Result result = normalize(owner.getTelephone());
			if (result.isValid() && !result.value().equals(owner.getTelephone())) {
				owner.setTelephone(result.value());
				changed.add(owner);
			}
		}
		this.owners.saveAll(changed);
		return changed.size();
	}

	private PhoneCheckItem toItem(Owner owner) {
		Result result = normalize(owner.getTelephone());
		return new PhoneCheckItem(owner.getId(), owner.getFirstName() + " " + owner.getLastName(), owner.getTelephone(),
				result.value(), result.errorCode(), result.length());
	}

}
