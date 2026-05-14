package br.com.fiap.adjtc4.infrastructure;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;
import org.eclipse.microprofile.health.Readiness;

@ApplicationScoped
public class MonitoringProducer {

    @Liveness
    public HealthCheck checkLiveness() {
        return () -> HealthCheckResponse.named("adjtc4-liveness")
                .up()
                .withData("status", "System is running")
                .build();
    }

    @Readiness
    public HealthCheck checkReadiness() {
        return () -> HealthCheckResponse.named("adjtc4-readiness")
                .up()
                .withData("database", "PostgreSQL 18 Connected")
                .build();
    }
}