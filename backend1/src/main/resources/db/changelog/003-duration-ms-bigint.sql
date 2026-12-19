--liquibase formatted sql

--changeset synchronous-backend-benchmark:003-duration-ms-bigint
ALTER TABLE benchmark_run
    ALTER COLUMN duration_ms TYPE BIGINT USING ROUND(duration_ms)::BIGINT;

--rollback ALTER TABLE benchmark_run ALTER COLUMN duration_ms TYPE DOUBLE PRECISION USING duration_ms::DOUBLE PRECISION;
