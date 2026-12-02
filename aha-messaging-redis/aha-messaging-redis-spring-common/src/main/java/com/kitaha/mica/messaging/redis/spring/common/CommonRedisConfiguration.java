package com.kitaha.mica.messaging.redis.spring.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class CommonRedisConfiguration {

    @Bean
    public RedisConfigurationProperties redisConfigurationProperties() {
        return new RedisConfigurationProperties();
    }

    @Bean
    public RedisServers redisServers(RedisConfigurationProperties redisConfigurationProperties) {
        return new RedisServers(redisConfigurationProperties.getServers(), redisConfigurationProperties.getPassword());
    }

    @Bean
    public LettuceConnectionFactory lettuceConnectionFactory(RedisServers redisServers) {
        RedisServers.HostAndPort mainServer = redisServers.getHostsAndPorts().get(0);
        RedisStandaloneConfiguration redisConfiguration = new RedisStandaloneConfiguration(mainServer.getHost(), mainServer.getPort());
        redisConfiguration.setPassword(redisServers.getPassword());
        return new LettuceConnectionFactory(redisConfiguration);
    }

    @Bean
    public RedisTemplate<String, String> redisTemplate(LettuceConnectionFactory lettuceConnectionFactory) {
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(lettuceConnectionFactory);
        template.setDefaultSerializer(stringRedisSerializer);
        template.setKeySerializer(stringRedisSerializer);
        template.setValueSerializer(stringRedisSerializer);
        template.setHashKeySerializer(stringRedisSerializer);
        return template;
    }

    @Bean
    public RedissonClients redissonClients(RedisServers redisServers) {
        return new RedissonClients(redisServers);
    }
}

