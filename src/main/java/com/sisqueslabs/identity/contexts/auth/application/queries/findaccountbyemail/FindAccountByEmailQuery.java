package com.sisqueslabs.identity.contexts.auth.application.queries.findaccountbyemail;

import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.Email;

/** Not tenant-scoped — accounts aren't owned by a tenant (plan section 5). */
public record FindAccountByEmailQuery(Email email) {
}
