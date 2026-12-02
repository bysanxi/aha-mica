package com.kitaha.mica.messaging.rabbitmq.spring.common;

import com.rabbitmq.client.Address;
import org.springframework.beans.factory.annotation.Value;

public class EventuateRabbitMQCommonConfigurationProperties {
    @Value("${rabbitmq.broker.addresses:#{null}}")
    private String brokerAddresses;

    @Value("${rabbitmq.url:#{null}}")
    private String url;

    @Value("${rabbitmq.username:#{'guest'}}")
    private String username;

    @Value("${rabbitmq.password:#{'guest'}}")
    private String password;

    public Address[] getBrokerAddresses() {
        if ((url == null && brokerAddresses == null) || (url != null && brokerAddresses != null)) {
            throw new IllegalArgumentException("One of rabbitmq.broker.addresses or rabbitmq.url should be specified");
        }

        return Address.parseAddresses(url == null ? brokerAddresses : url);
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
