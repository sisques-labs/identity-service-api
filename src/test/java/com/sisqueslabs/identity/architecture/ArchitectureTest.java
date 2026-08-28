package com.sisqueslabs.identity.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Java equivalent of the boundary rules {@code eslint-plugin-boundaries} enforces in gardenia-api
 * (plan section 9). Kept to what the concrete design actually honors — see each rule's comment
 * for a case that was deliberately NOT included and why.
 */
@AnalyzeClasses(packages = "com.sisqueslabs.identity", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule domain_must_not_depend_on_infrastructure_or_transport =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..", "..transport..")
                    .because("aggregates are event-sourced (plan section 3) — their state must be "
                            + "reconstructable from the event stream alone, with zero framework/JPA/HTTP coupling");

    @ArchTest
    static final ArchRule domain_must_not_depend_on_jpa_or_spring_web =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "jakarta.persistence..", "org.springframework.web..", "org.springframework.data..")
                    .because("the domain layer stays framework-agnostic even where it happens to compile "
                            + "against something framework-shaped");

    /**
     * NOT enforced here: "transport must not depend on infrastructure." TenantController /
     * MembershipResponse do depend on MembershipView (a JPA projection, infrastructure) —
     * a direct consequence of the plan section 3 decision that @QueryHandlers return the JPA
     * projection itself as the query response, rather than a separate read-model DTO. Once a
     * query returns that type, every caller — including transport — necessarily touches it.
     * Revisit only if that decision changes (e.g. introducing dedicated view-model DTOs).
     */
    @ArchTest
    static final ArchRule tenants_context_must_not_depend_on_auth_context_except_its_declared_adapter =
            noClasses().that().resideInAPackage("..contexts.tenants..")
                    .and().resideOutsideOfPackage("..contexts.tenants.infrastructure.adapters..")
                    .should().dependOnClassesThat().resideInAPackage("..contexts.auth..")
                    .because("tenants -> auth communication goes through TenantMembershipPortAdapter "
                            + "implementing auth's own port (plan section 8) — nothing else in tenants "
                            + "should reach into auth directly");

    @ArchTest
    static final ArchRule auth_context_must_not_depend_on_tenants_context =
            noClasses().that().resideInAPackage("..contexts.auth..")
                    .should().dependOnClassesThat().resideInAPackage("..contexts.tenants..")
                    .because("auth only knows about tenants through its own TenantMembershipPort "
                            + "contract, never tenants' concrete types");
}
