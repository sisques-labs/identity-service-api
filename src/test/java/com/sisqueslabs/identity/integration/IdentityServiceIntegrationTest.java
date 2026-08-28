package com.sisqueslabs.identity.integration;

import com.sisqueslabs.identity.contexts.auth.infrastructure.persistence.jpa.projections.AccountView;
import com.sisqueslabs.identity.contexts.auth.infrastructure.persistence.jpa.projections.AccountViewJpaRepository;
import com.sisqueslabs.identity.contexts.auth.transport.web.dto.RegisterAccountRequest;
import com.sisqueslabs.identity.contexts.auth.transport.web.dto.RegisterAccountResponse;
import com.sisqueslabs.identity.contexts.tenants.application.queries.findmembersbytenant.FindMembersByTenantQuery;
import com.sisqueslabs.identity.contexts.tenants.domain.commands.AddMemberCommand;
import com.sisqueslabs.identity.contexts.tenants.domain.commands.CreateTenantCommand;
import com.sisqueslabs.identity.contexts.tenants.domain.enums.TenantRole;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.MembershipId;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantName;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantSlug;
import com.sisqueslabs.identity.contexts.tenants.infrastructure.persistence.jpa.projections.MembershipView;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import com.sisqueslabs.identity.shared.tenant.TenantContext;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The end-to-end proof for milestone 1 (plan section 11): a single domain event
 * ({@code AccountRegisteredEvent}) traveling the full pipeline — HTTP → command → aggregate →
 * event store → projection (Postgres) → Kafka — against real Postgres and Kafka, not the shared
 * local-dev-stack this was also manually verified against while building each layer.
 *
 * <p>Also covers the Hibernate tenant filter's actual isolation behavior (not just that it's
 * wired), the same scenario validated with a throwaway smoke test in the application-layer PR,
 * now a permanent, repeatable test.
 */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class IdentityServiceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"));

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("apache/kafka:3.8.0"));

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("axon.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private AccountViewJpaRepository accountViewJpaRepository;

    @Autowired
    private CommandGateway commandGateway;

    @Autowired
    private QueryGateway queryGateway;

    @Autowired
    private TenantContext tenantContext;

    @Test
    void registeringAnAccountProjectsToPostgresAndPublishesToKafka() {
        String email = "itest+" + UUID.randomUUID() + "@example.com";

        ResponseEntity<RegisterAccountResponse> response = restTemplate.postForEntity(
                "http://localhost:" + port + "/auth/register",
                new RegisterAccountRequest(email, "s3cretpass"),
                RegisterAccountResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        UUID accountId = response.getBody().id();

        assertThat(accountViewJpaRepository.findById(accountId))
                .isPresent()
                .get()
                .extracting(AccountView::getEmail)
                .isEqualTo(email);

        ConsumerRecord<String, byte[]> published = consumeOneRecord("identity.auth.account-registered");
        assertThat(published.key()).isEqualTo(accountId.toString());
        assertThat(new String(published.value())).contains(email);
    }

    @Test
    void theHibernateTenantFilterIsolatesMembershipsAcrossTenants() {
        UserId ownerId = UserId.newId();
        TenantId ownTenant = TenantId.newId();
        commandGateway.sendAndWait(new CreateTenantCommand(ownTenant, new TenantName("Own Tenant"), new TenantSlug("own-tenant-" + ownTenant)));
        commandGateway.sendAndWait(new AddMemberCommand(MembershipId.newId(), ownTenant, ownerId, TenantRole.OWNER));

        tenantContext.set(ownTenant);
        try {
            List<MembershipView> ownResults = queryGateway
                    .query(new FindMembersByTenantQuery(ownTenant), ResponseTypes.multipleInstancesOf(MembershipView.class))
                    .join();
            assertThat(ownResults).hasSize(1);
        } finally {
            tenantContext.clear();
        }

        TenantId otherTenant = TenantId.newId();
        tenantContext.set(otherTenant);
        try {
            // asks for ownTenant's members explicitly, but TenantContext is scoped to a
            // different tenant — the ambient Hibernate filter must still win
            List<MembershipView> crossTenantAttempt = queryGateway
                    .query(new FindMembersByTenantQuery(ownTenant), ResponseTypes.multipleInstancesOf(MembershipView.class))
                    .join();
            assertThat(crossTenantAttempt).isEmpty();
        } finally {
            tenantContext.clear();
        }
    }

    private static ConsumerRecord<String, byte[]> consumeOneRecord(String topic) {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "itest-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, org.apache.kafka.common.serialization.ByteArrayDeserializer.class.getName());

        try (KafkaConsumer<String, byte[]> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(Collections.singletonList(topic));
            long deadline = System.currentTimeMillis() + Duration.ofSeconds(15).toMillis();
            while (System.currentTimeMillis() < deadline) {
                ConsumerRecords<String, byte[]> records = consumer.poll(Duration.ofMillis(500));
                for (ConsumerRecord<String, byte[]> record : records) {
                    return record;
                }
            }
            throw new AssertionError("No message consumed from topic " + topic + " within timeout");
        }
    }
}
