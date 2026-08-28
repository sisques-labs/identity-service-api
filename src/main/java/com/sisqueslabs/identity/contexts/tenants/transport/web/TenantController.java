package com.sisqueslabs.identity.contexts.tenants.transport.web;

import com.sisqueslabs.identity.contexts.tenants.application.queries.findmembersbytenant.FindMembersByTenantQuery;
import com.sisqueslabs.identity.contexts.tenants.application.services.TenantApplicationService;
import com.sisqueslabs.identity.contexts.tenants.domain.enums.TenantRole;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantName;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantSlug;
import com.sisqueslabs.identity.contexts.tenants.infrastructure.persistence.jpa.projections.MembershipView;
import com.sisqueslabs.identity.contexts.tenants.transport.web.dto.CreateTenantRequest;
import com.sisqueslabs.identity.contexts.tenants.transport.web.dto.CreateTenantResponse;
import com.sisqueslabs.identity.contexts.tenants.transport.web.dto.MembershipResponse;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import com.sisqueslabs.identity.shared.transport.security.AuthenticatedUser;
import com.sisqueslabs.identity.shared.transport.security.CurrentUser;
import com.sisqueslabs.identity.shared.transport.security.RequireTenantRole;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tenants")
public class TenantController {

    private final TenantApplicationService tenantApplicationService;
    private final QueryGateway queryGateway;

    // @Lazy: see AuthApplicationService's class doc — axon-spring-boot-starter's internal
    // commandBus/springAxonConfiguration circular dependency, same fix.
    public TenantController(TenantApplicationService tenantApplicationService, @Lazy QueryGateway queryGateway) {
        this.tenantApplicationService = tenantApplicationService;
        this.queryGateway = queryGateway;
    }

    @PostMapping
    public ResponseEntity<CreateTenantResponse> create(@Valid @RequestBody CreateTenantRequest request, @CurrentUser AuthenticatedUser currentUser) {
        TenantId tenantId = tenantApplicationService.createTenant(
                new TenantName(request.name()), new TenantSlug(request.slug()), currentUser.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(new CreateTenantResponse(tenantId.value(), request.name(), request.slug()));
    }

    /**
     * Exercises the Hibernate tenant filter end-to-end (plan section 11 milestone step 7): {@code
     * @RequireTenantRole} needs the caller's token to already carry OWNER/ADMIN for this specific
     * request to even reach the query, and the filter itself (activated from the caller's own
     * TenantContext, not from {@code id}) restricts what {@code FindMembersByTenantHandler} can
     * see regardless of what's asked for — see that handler's class doc.
     */
    @GetMapping("/{id}/members")
    @RequireTenantRole({TenantRole.OWNER, TenantRole.ADMIN})
    public ResponseEntity<List<MembershipResponse>> listMembers(@PathVariable UUID id) {
        List<MembershipView> members = queryGateway
                .query(new FindMembersByTenantQuery(new TenantId(id)), ResponseTypes.multipleInstancesOf(MembershipView.class))
                .join();
        return ResponseEntity.ok(members.stream().map(MembershipResponse::from).toList());
    }
}
