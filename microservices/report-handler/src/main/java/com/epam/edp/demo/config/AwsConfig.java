package com.epam.edp.demo.config;


import com.epam.edp.demo.entity.Report;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sts.StsClient;

@Configuration
public class AwsConfig {
    @Value("${aws.access.key.id}")
    private String awsAccessKeyId;

    @Value("${aws.secret.access.key}")
    private String awsSecretAccessKey;

    @Value("${aws.session.token}")
    private String awsSessionToken;

    @Value("${aws.region}")
    private String awsRegion;

    @Value("${aws.role.arn}")
    private String roleArn;

    @Value("${aws.dynamodb.report.table}")
    private String reportTable;


    @Bean
    public AwsCredentialsProvider assumedRoleCredentialsProvider(StsClient stsClient) {
        return new RefreshingCredentialsProvider(stsClient, roleArn);
    }

    @Bean
    public StsClient stsClient() {
        AwsSessionCredentials baseCredentials = AwsSessionCredentials.create(
                awsAccessKeyId,
                awsSecretAccessKey,
                awsSessionToken
        );
        return StsClient.builder()
                .credentialsProvider(StaticCredentialsProvider.create(baseCredentials))
                .region(Region.of(awsRegion))
                .build();
    }
    @Bean
    public DynamoDbEnhancedClient dynamoDbEnhancedClient(AwsCredentialsProvider credentialsProvider) {
        DynamoDbClient dynamoDbClient = DynamoDbClient.builder()
                .region(Region.of(awsRegion))
                .credentialsProvider(credentialsProvider)
                .build();

        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
    }

    @Bean
    public DynamoDbTable<Report> reportTable(DynamoDbEnhancedClient enhancedClient) {
        return enhancedClient.table(reportTable, TableSchema.fromBean(Report.class));
    }
    @Bean
    public SqsClient amazonSQS(AwsCredentialsProvider credentialsProvider) {
        return SqsClient.builder()
                .credentialsProvider(credentialsProvider)
                .region(Region.of(awsRegion))
                .build();
    }


    @Bean
    public SesClient amazonSESWithAssumedRole(AwsCredentialsProvider credentialsProvider) {
        return SesClient.builder()
                .credentialsProvider(credentialsProvider)
                .region(Region.of(awsRegion))
                .build();
    }
}