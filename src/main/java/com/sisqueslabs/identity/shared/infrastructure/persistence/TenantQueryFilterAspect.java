package com.sisqueslabs.identity.shared.infrastructure.persistence;

import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import com.sisqueslabs.identity.shared.tenant.TenantContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.Session;
import org.springframework.stereotype.Component;

/**
 * Activates Hibernate's {@code tenantFilter} (see {@code MembershipView}) before any {@code
 * @QueryHandler} method runs, so tenant-scoped projections are automatically filtered on the
 * read side without every query having to add a {@code WHERE tenant_id = ...} by hand.
 *
 * <p>Mirrors {@code TenantCommandDispatchInterceptor}'s write-side propagation, but activates at
 * the persistence boundary (Hibernate session) rather than the command bus — hence living in
 * {@code infrastructure}, not {@code transport}: it never touches an HTTP request directly.
 *
 * <p>No-op when there is no active tenant — a query that doesn't need one (e.g. looking up an
 * account by email, which isn't tenant-scoped) just runs without the filter enabled.
 */
@Aspect
@Component
public class TenantQueryFilterAspect {

    static final String TENANT_FILTER_NAME = "tenantFilter";
    static final String TENANT_FILTER_PARAM = "tenantId";

    @PersistenceContext
    private EntityManager entityManager;

    private final TenantContext tenantContext;

    public TenantQueryFilterAspect(TenantContext tenantContext) {
        this.tenantContext = tenantContext;
    }

    @Around("@annotation(org.axonframework.queryhandling.QueryHandler)")
    public Object withTenantFilterEnabled(ProceedingJoinPoint joinPoint) throws Throwable {
        TenantId tenantId = tenantContext.get();
        if (tenantId == null) {
            return joinPoint.proceed();
        }

        Session session = entityManager.unwrap(Session.class);
        session.enableFilter(TENANT_FILTER_NAME).setParameter(TENANT_FILTER_PARAM, tenantId.value());
        try {
            return joinPoint.proceed();
        } finally {
            session.disableFilter(TENANT_FILTER_NAME);
        }
    }
}
