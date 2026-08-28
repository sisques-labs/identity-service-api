package com.sisqueslabs.identity.contexts.auth.domain.events;

import com.sisqueslabs.identity.contexts.auth.domain.enums.AppRole;
import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.Email;
import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.HashedPassword;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;

/**
 * Template event for the Axon → Kafka pipeline (plan section 4/11): this is the one event that
 * gets wired all the way to a Kafka topic ({@code identity.auth.account-registered}) in the
 * infrastructure layer, as the pattern the rest of the events replicate.
 */
public record AccountRegisteredEvent(
        UserId accountId,
        Email email,
        HashedPassword passwordHash,
        AppRole appRole) {
}
