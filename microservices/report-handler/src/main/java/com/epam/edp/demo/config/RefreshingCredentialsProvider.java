package com.epam.edp.demo.config;

import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.model.AssumeRoleRequest;
import software.amazon.awssdk.services.sts.model.AssumeRoleResponse;
import software.amazon.awssdk.services.sts.model.Credentials;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.locks.ReentrantLock;

public class RefreshingCredentialsProvider implements AwsCredentialsProvider {

    private final StsClient stsClient;
    private final String roleArn;
    private AwsSessionCredentials sessionCredentials;
    private Instant expiration;
    private final ReentrantLock lock = new ReentrantLock();

    public RefreshingCredentialsProvider(StsClient stsClient, String roleArn) {
        this.stsClient = stsClient;
        this.roleArn = roleArn;
        refreshCredentials();
    }

    @Override
    public AwsCredentials resolveCredentials() {
        if (Instant.now().isAfter(expiration.minus(Duration.ofMinutes(5)))) {
            refreshCredentials();
        }
        return sessionCredentials;
    }

    private void refreshCredentials() {
        lock.lock();
        try {
            AssumeRoleRequest assumeRoleRequest = AssumeRoleRequest.builder()
                    .roleArn(roleArn)
                    .roleSessionName("demo-session")
                    .build();

            AssumeRoleResponse assumeRoleResponse = stsClient.assumeRole(assumeRoleRequest);
            Credentials credentials = assumeRoleResponse.credentials();

            sessionCredentials = AwsSessionCredentials.create(
                    credentials.accessKeyId(),
                    credentials.secretAccessKey(),
                    credentials.sessionToken()
            );

            expiration = credentials.expiration();
        } finally {
            lock.unlock();
        }
    }
}