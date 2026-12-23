package org.springframework.samples.petclinic.owner;

/**
 * Preview row for one owner telephone.
 *
 * @param ownerId owner identifier
 * @param ownerName first and last name
 * @param originalPhone value stored in the database
 * @param proposedPhone normalized value, or {@code null} if it cannot be fixed
 * @param errorCode message key of the error, or {@code null}
 * @param digitCount number of characters left after cleaning
 */
public record PhoneCheckItem(Integer ownerId, String ownerName, String originalPhone, String proposedPhone,
		String errorCode, int digitCount) {

	public boolean isInvalid() {
		return this.errorCode != null;
	}

	public boolean isFixable() {
		return this.proposedPhone != null && !this.proposedPhone.equals(this.originalPhone);
	}

}
