package com.example.SabkiCar.kafka;

import com.example.SabkiCar.user.model.User;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducer {

    private static final String TOPIC = "Login-registration";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void sendUser(User user) throws JsonProcessingException {
        String message = objectMapper.writeValueAsString(user);
        kafkaTemplate.send(TOPIC, message);
    }
}
