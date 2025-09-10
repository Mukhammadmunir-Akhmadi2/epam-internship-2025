package com.epam.edp.demo.config;

import com.epam.edp.demo.model.Feedback;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.model.Workout;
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
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sts.StsClient;

@Configuration
public class AwsInfrastructureConfig {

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

    @Value("${aws.dynamodb.user.table}")
    private String userTable;

    @Value("${aws.dynamodb.workout.table}")
    private String workoutTable;

    @Value("${aws.dynamodb.feedback.table}")
    private String feedbackTable;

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
    public DynamoDbTable<UserProfile> userTable(DynamoDbEnhancedClient enhancedClient) {
        return enhancedClient.table(userTable, TableSchema.fromBean(UserProfile.class));
    }
    @Bean
    public DynamoDbTable<Workout> workoutTable(DynamoDbEnhancedClient enhancedClient) {
        return enhancedClient.table(workoutTable, TableSchema.fromBean(Workout.class));
    }
    @Bean
    public DynamoDbTable<Feedback> feedbackTable(DynamoDbEnhancedClient enhancedClient) {
        return enhancedClient.table(feedbackTable, TableSchema.fromBean(Feedback.class));
    }

    @Bean
    public SqsClient amazonSQS(AwsCredentialsProvider credentialsProvider) {
        return SqsClient.builder()
                .credentialsProvider(credentialsProvider)
                .region(Region.of(awsRegion))
                .build();
    }
}