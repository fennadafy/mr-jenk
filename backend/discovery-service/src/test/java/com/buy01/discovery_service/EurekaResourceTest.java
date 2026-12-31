package com.buy01.discovery_service;

import com.netflix.appinfo.DataCenterInfo;
import com.netflix.appinfo.InstanceInfo;
import com.netflix.eureka.EurekaServerConfig;
import com.netflix.eureka.EurekaServerContext;
import com.netflix.eureka.EurekaServerContextHolder;
import com.netflix.eureka.registry.PeerAwareInstanceRegistry;
import com.netflix.eureka.resources.ApplicationResource;
import com.netflix.eureka.resources.ApplicationsResource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class EurekaResourceTest {
    // Eureka identifies the service by its uppercase application name.
    private static final String APP = "PRODUCT-SERVICE";

    // A single product instance is the target for heartbeats and cancellation.
    private static final String ID = "product-service:6060";

    // Mockito simulates the registry without starting peers or scheduling lease expiration.
    private final PeerAwareInstanceRegistry registry = mock(PeerAwareInstanceRegistry.class);

    // Use Eureka's real request handlers with an isolated server context during construction.
    private ApplicationResource application() {
        var context = mock(EurekaServerContext.class);
        when(context.getRegistry()).thenReturn(registry);
        when(context.getServerConfig()).thenReturn(mock(EurekaServerConfig.class));
        var holder = mock(EurekaServerContextHolder.class);
        when(holder.getServerContext()).thenReturn(context);
        try (var lookup = mockStatic(EurekaServerContextHolder.class)) {
            lookup.when(EurekaServerContextHolder::getInstance).thenReturn(holder);
            return new ApplicationsResource().getApplicationResource("v2", APP);
        }
    }

    // Create a local data center registration with a configurable service name.
    private InstanceInfo instance(String name) {
        return InstanceInfo.Builder.newBuilder()
                .setAppName(name).setInstanceId(ID).setHostName("product-service")
                .setIPAddr("192.0.2.1").setPort(6060)
                .setDataCenterInfo(() -> DataCenterInfo.Name.MyOwn).build();
    }

    // A valid registration should reach the registry as a direct client request.
    @Test
    void acceptsRegistration() {
        var info = instance(APP);
        var response = application().addInstance(info, "false");

        assertEquals(204, response.getStatus());
        verify(registry).register(info, false);
    }

    // Reject a request whose service name differs from the registration URL.
    @Test
    void rejectsMismatchedServiceName() {
        var response = application().addInstance(instance("MEDIA-SERVICE"), "false");

        assertEquals(400, response.getStatus());
        verify(registry, never()).register(any(InstanceInfo.class), anyBoolean());
    }

    // A registered instance can keep its lease alive with a heartbeat.
    @Test
    void acceptsHeartbeatForKnownInstance() {
        when(registry.renew(APP, ID, false)).thenReturn(true);
        var response = application().getInstanceInfo(ID).renewLease("false", null, null, null);
        assertEquals(200, response.getStatus());
    }

    // A missing lease should return 404 so the client can register again.
    @Test
    void reportsMissingLeaseOnHeartbeat() {
        when(registry.renew(APP, ID, false)).thenReturn(false);
        var response = application().getInstanceInfo(ID).renewLease("false", null, null, null);
        assertEquals(404, response.getStatus());
        verify(registry).renew(APP, ID, false);
    }

    // A shutting-down client can cancel its own registration.
    @Test
    void cancelsExistingLease() {
        when(registry.cancel(APP, ID, false)).thenReturn(true);
        var response = application().getInstanceInfo(ID).cancelLease("false");
        assertEquals(200, response.getStatus());
    }

    // Cancellation should report an unknown instance instead of claiming success.
    @Test
    void reportsMissingLeaseOnCancellation() {
        when(registry.cancel(APP, ID, false)).thenReturn(false);
        var response = application().getInstanceInfo(ID).cancelLease("false");
        assertEquals(404, response.getStatus());
        verify(registry).cancel(APP, ID, false);
    }
}
