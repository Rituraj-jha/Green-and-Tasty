package com.epam.edp.demo.utils;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.sqs.AmazonSQS;
import com.epam.edp.demo.aws_dynamodb_s3.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServiceUtils {

    @Bean
    public DishServiceAWS dishServiceAWS(AmazonDynamoDB dynamoDB) {
        return new DishServiceAWS(dynamoDB);
    }

    @Bean
    public FeedbackServiceAWS feedbackServiceAWS(AmazonDynamoDB dynamoDB, AmazonSQS amazonSQS) {
        return new FeedbackServiceAWS(dynamoDB,amazonSQS);
    }

    @Bean
    public LocationServiceAWS locationServiceAWS(AmazonDynamoDB dynamoDB) {
        return new LocationServiceAWS(dynamoDB);
    }

    @Bean
    public OrderServiceAWS orderServiceAWS(AmazonDynamoDB dynamoDB) {
        return new OrderServiceAWS(dynamoDB);
    }

    @Bean
    public ReservationServiceAWS reservationServiceAWS(AmazonDynamoDB dynamoDB) {
        return new ReservationServiceAWS(dynamoDB);
    }

    @Bean
    public S3ServiceAWS s3ServiceAWS(AmazonS3 amazonS3) {
        return new S3ServiceAWS(amazonS3);
    }

    @Bean
    public TablesServiceAWS tablesServiceAWS(AmazonDynamoDB dynamoDB) {
        return new TablesServiceAWS(dynamoDB);
    }

    @Bean
    public UserServiceAWS userServiceAWS(AmazonDynamoDB dynamoDB) {
        return new UserServiceAWS(dynamoDB);
    }

    @Bean
    public WaiterServiceAWS waiterServiceAWS(AmazonDynamoDB dynamoDB) {
        return new WaiterServiceAWS(dynamoDB);
    }
}
