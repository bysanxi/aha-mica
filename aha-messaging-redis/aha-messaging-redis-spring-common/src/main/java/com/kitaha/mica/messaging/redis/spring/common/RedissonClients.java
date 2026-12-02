package com.kitaha.mica.messaging.redis.spring.common;

import org.apache.commons.lang3.StringUtils;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.config.ConstantDelay;
import org.redisson.config.SingleServerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

public class RedissonClients {
    private Logger logger = LoggerFactory.getLogger(getClass());

    private RedisServers redisServers;
    private List<RedissonClient> redissonClients;

    public RedissonClients(RedisServers redisServers) {
        this.redisServers = redisServers;

        redissonClients = redisServers
                .getHostsAndPorts()
                .stream()
                .map(hostAndPort -> createRedissonClient(hostAndPort, redisServers.getPassword()))
                .collect(Collectors.toList());
    }

    public List<RedissonClient> getRedissonClients() {
        return redissonClients;
    }

    private RedissonClient createRedissonClient(RedisServers.HostAndPort hostAndPort, String password) {
        logger.info("Creating redisson client");
        Config config = new Config();
        // Redisson reserves one attempt for the initial connection.
        SingleServerConfig server = config.useSingleServer()
                .setRetryAttempts(Integer.MAX_VALUE - 1)
                .setRetryDelay(new ConstantDelay(Duration.ofMillis(100)))
                .setAddress(String.format("redis://%s:%s", hostAndPort.getHost(), hostAndPort.getPort()));
        if (StringUtils.isNotBlank(password)) {
            server.setPassword(password);
        }
        logger.info("Created redisson client");
        RedissonClient redissonClient = Redisson.create(config);
        return redissonClient;
    }
}

