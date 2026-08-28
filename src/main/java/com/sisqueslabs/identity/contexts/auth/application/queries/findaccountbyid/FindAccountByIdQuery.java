package com.sisqueslabs.identity.contexts.auth.application.queries.findaccountbyid;

import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;

/** Used by the refresh-token flow to re-fetch current role/email before reissuing an access token. */
public record FindAccountByIdQuery(UserId accountId) {
}
