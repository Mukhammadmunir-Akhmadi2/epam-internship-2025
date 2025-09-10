package com.epam.edp.demo.listener;

import com.epam.edp.demo.service.MessageProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

import java.util.List;

@Component
public class SqsListener {

    private static final Logger logger = LoggerFactory.getLogger(SqsListener.class);

    private final SqsClient sqsClient;
    private final MessageProcessor messageProcessor;

    @Value("${aws.sqs.queue-name}")
    private String queueName;

    @Autowired
    public SqsListener(SqsClient sqsClient, MessageProcessor messageProcessor) {
        this.sqsClient = sqsClient;
        this.messageProcessor = messageProcessor;
    }

    @Scheduled(fixedRate = 5000)
    public void pollMessages() {
        logger.debug("Polling messages from SQS queue: {}", queueName);
        try {
            String queueUrl = sqsClient.getQueueUrl(r -> r.queueName(queueName)).queueUrl();
            ReceiveMessageRequest request = ReceiveMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .maxNumberOfMessages(10)
                    .build();

            List<Message> messages = sqsClient.receiveMessage(request).messages();
            logger.info("Received {} messages from SQS queue: {}", messages.size(), queueName);

            for (Message message : messages) {
                try {
                    messageProcessor.processMessage(message.body());
                    sqsClient.deleteMessage(r -> r.queueUrl(queueUrl).receiptHandle(message.receiptHandle()));
                    logger.info("Message with ID: {} successfully processed and deleted.", message.messageId());
                } catch (Exception e) {
                    logger.error("Error processing message: {}", message.body(), e);
                }
            }
        } catch (Exception e) {
            logger.error("Error polling messages from SQS queue: {}", queueName, e);
        }
    }
}