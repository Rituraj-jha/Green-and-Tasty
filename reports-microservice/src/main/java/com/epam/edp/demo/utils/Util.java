package com.epam.edp.demo.utils;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicSessionCredentials;
import com.amazonaws.auth.STSAssumeRoleSessionCredentialsProvider;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.securitytoken.AWSSecurityTokenService;
import com.amazonaws.services.securitytoken.AWSSecurityTokenServiceClient;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailServiceClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.epam.edp.demo.aws_dynamodb_s3.ReportServiceAWS;
import com.epam.edp.demo.aws_dynamodb_s3.UserServiceAWS;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Util {

    @Value("${aws.access.key.id}")
    private String accessKey;
    @Value("${aws.secret.access.key}")
    private String secretAccessKey;
    @Value("${aws.session.token}")
    private String sessionToken;
    @Value("${aws.region}")
    private String region;
    @Value("${aws.role.arn}")
    private String roleArn;


    @Bean
    public AWSCredentialsProvider awsCredentialsProvider() {
        AWSStaticCredentialsProvider awsStaticCredentialsProvider = new AWSStaticCredentialsProvider(
                new BasicSessionCredentials(
                        accessKey,
                        secretAccessKey,
                        sessionToken
                )
        );

        AWSSecurityTokenService stsClient = AWSSecurityTokenServiceClient.builder()
                .withCredentials(awsStaticCredentialsProvider)
                .withRegion(region).build();

        return new STSAssumeRoleSessionCredentialsProvider.Builder(roleArn, "Team-8").withStsClient(stsClient).build();
    }

    @Bean
    public AmazonDynamoDB dynamoDB(AWSCredentialsProvider awsCredentialsProvider) {
        return AmazonDynamoDBClientBuilder.standard()
                .withCredentials(awsCredentialsProvider)
                .withRegion(region)
                .build();
    }

    @Bean
    public AmazonS3 amazonS3(AWSCredentialsProvider awsCredentialsProvider) {
        return AmazonS3ClientBuilder.standard()
                .withCredentials(awsCredentialsProvider)
                .withRegion(region)
                .build();
    }

    @Bean
    public AmazonSQS amazonSQS(AWSCredentialsProvider awsCredentialsProvider) {
        return AmazonSQSClientBuilder.standard()
                .withCredentials(awsCredentialsProvider)
                .withRegion(region)
                .build();
    }

    @Bean
    public AmazonSimpleEmailService amazonSimpleEmailService(AWSCredentialsProvider awsCredentialsProvider) {
        return AmazonSimpleEmailServiceClientBuilder.standard()
                .withCredentials(awsCredentialsProvider)
                .withRegion(region)
                .build();
    }

    @Bean
    public UserServiceAWS userService(AmazonDynamoDB dynamoDB) {
        return new UserServiceAWS(dynamoDB);
    }

    @Bean
    public ReportServiceAWS reportService(AmazonDynamoDB dynamoDB, AmazonS3 amazonS3, AmazonSimpleEmailService amazonSimpleEmailService, UserServiceAWS userService) {
        return new ReportServiceAWS(dynamoDB, amazonS3, amazonSimpleEmailService, userService);
    }
}
