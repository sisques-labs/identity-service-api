-- Axon's JPA Event Store schema (JpaEventStorageEngine), owned by Flyway like the rest of the
-- application schema since spring.jpa.hibernate.ddl-auto=none. Column shapes here are not
-- hand-typed: generated empirically by letting Hibernate create these tables from Axon's own
-- JPA entities (org.axonframework.eventsourcing.eventstore.jpa) against a scratch database,
-- then reverse-engineered via pg_dump, to guarantee they match exactly what Axon expects.
--
-- Only the tables this MVP actually uses are included: no sagas (association_value_entry,
-- saga_entry) and no dead-letter queue (dead_letter_entry) are configured, so those are left out
-- — add them via a later migration if/when that functionality is adopted.
--
-- Known trade-off: meta_data/payload use `oid` (Postgres large objects), Hibernate's default LOB
-- mapping for byte[] on this dialect. `bytea` is generally the more modern/recommended choice
-- (simpler backup/replication, no vacuum/leak concerns, works with poolers in transaction-pooling
-- mode) but getting Hibernate 6 to emit bytea for Axon's entities needs further investigation;
-- left as-is (matching Axon's own default) to not block the MVP — revisit if it becomes an issue.

CREATE SEQUENCE domain_event_entry_seq START WITH 1 INCREMENT BY 50 NO MINVALUE NO MAXVALUE CACHE 1;

CREATE TABLE domain_event_entry (
    global_index      BIGINT       NOT NULL,
    sequence_number    BIGINT       NOT NULL,
    aggregate_identifier VARCHAR(255) NOT NULL,
    event_identifier   VARCHAR(255) NOT NULL,
    payload_revision   VARCHAR(255),
    payload_type       VARCHAR(255) NOT NULL,
    time_stamp         VARCHAR(255) NOT NULL,
    type               VARCHAR(255),
    meta_data          OID,
    payload            OID          NOT NULL,
    CONSTRAINT domain_event_entry_pkey PRIMARY KEY (global_index),
    CONSTRAINT domain_event_entry_aggregate_identifier_sequence_number_key UNIQUE (aggregate_identifier, sequence_number),
    CONSTRAINT domain_event_entry_event_identifier_key UNIQUE (event_identifier)
);

CREATE TABLE snapshot_event_entry (
    sequence_number    BIGINT       NOT NULL,
    aggregate_identifier VARCHAR(255) NOT NULL,
    event_identifier   VARCHAR(255) NOT NULL,
    payload_revision   VARCHAR(255),
    payload_type       VARCHAR(255) NOT NULL,
    time_stamp         VARCHAR(255) NOT NULL,
    type               VARCHAR(255) NOT NULL,
    meta_data          OID,
    payload            OID          NOT NULL,
    CONSTRAINT snapshot_event_entry_pkey PRIMARY KEY (sequence_number, aggregate_identifier, type),
    CONSTRAINT snapshot_event_entry_event_identifier_key UNIQUE (event_identifier)
);

-- Tracking token store: used by the "kafka-publisher" tracking processor (infrastructure layer)
-- to resume where it left off after a restart. The "account-projection" processor runs in
-- subscribing mode and does not use this table.
CREATE TABLE token_entry (
    segment        INT          NOT NULL,
    processor_name VARCHAR(255) NOT NULL,
    owner          VARCHAR(255),
    "timestamp"    VARCHAR(255) NOT NULL,
    token_type     VARCHAR(255),
    token          OID,
    CONSTRAINT token_entry_pkey PRIMARY KEY (segment, processor_name)
);
