package com.sisqueslabs.identity.shared.infrastructure.axon;

import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import com.sisqueslabs.identity.shared.tenant.TenantContext;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.config.Configurer;
import org.axonframework.config.ConfigurerModule;
import org.springframework.stereotype.Component;

/**
 * Stamps the active tenant (from {@link TenantContext}) as {@code CommandMessage} metadata on
 * every dispatched command, so a tenant-scoped {@code @CommandHandler} can read it without the
 * caller having to pass it explicitly each time (plan section 5).
 *
 * <p>Registered by implementing {@link ConfigurerModule}: Axon's Spring Boot autoconfiguration
 * auto-detects any bean of this type and applies it to the {@code Configurer} while building the
 * Axon {@code Configuration} — the idiomatic extension point for this, rather than a manual
 * {@code @Bean} wiring a {@code CommandGateway} post-construction.
 *
 * <p>No-op when there is no active tenant (account registration, first tenant creation) — those
 * commands simply dispatch without the metadata.
 */
@Component
public class TenantCommandDispatchInterceptor implements ConfigurerModule {

    static final String TENANT_ID_METADATA_KEY = "tenantId";

    private final TenantContext tenantContext;

    public TenantCommandDispatchInterceptor(TenantContext tenantContext) {
        this.tenantContext = tenantContext;
    }

    @Override
    public void configureModule(Configurer configurer) {
        configurer.onInitialize(configuration ->
                configuration.commandBus().registerDispatchInterceptor(this::stampTenantId));
    }

    private BiFunction<Integer, CommandMessage<?>, CommandMessage<?>> stampTenantId(
            List<? extends CommandMessage<?>> messages) {
        return (index, command) -> {
            TenantId tenantId = tenantContext.get();
            return tenantId == null
                    ? command
                    : command.andMetaData(Map.of(TENANT_ID_METADATA_KEY, tenantId.toString()));
        };
    }
}
