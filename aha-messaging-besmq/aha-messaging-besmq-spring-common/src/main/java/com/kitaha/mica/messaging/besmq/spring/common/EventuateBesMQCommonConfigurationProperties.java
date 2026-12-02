package com.kitaha.mica.messaging.besmq.spring.common;

import org.springframework.beans.factory.annotation.Value;

public class EventuateBesMQCommonConfigurationProperties {
    @Value("${besmq.broker.addresses:#{null}}")
    private String brokerAddresses;

    @Value("${besmq.broker-url:#{null}}")
    private String url;

    @Value("${besmq.username:#{'guest'}}")
    private String username;

    @Value("${besmq.password:#{'guest'}}")
    private String password;

//    public Address[] getBrokerAddresses() {
//        if ((url == null && brokerAddresses == null) || (url != null && brokerAddresses != null)) {
//            throw new IllegalArgumentException("One of besmq.broker.addresses or besmq.url should be specified");
//        }
//
//        return Address.parseAddresses(url == null ? brokerAddresses : url);
//    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
