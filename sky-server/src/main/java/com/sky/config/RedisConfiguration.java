package com.sky.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.sky.json.JacksonObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class RedisConfiguration {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        log.info("redis加载");
        template.setConnectionFactory(factory);

        // key 和 hashKey 一律用 StringRedisSerializer，保证可读
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

        // value 和 hashValue 用 JSON，存储对象时不会乱码
        // 使用项目自定义的 JacksonObjectMapper，支持 LocalDateTime 等 JSR-310 类型
        JacksonObjectMapper mapper = new JacksonObjectMapper();
        // 开启默认类型信息，保证反序列化时能还原为原对象类型（如 List<DishVO>）
        mapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                JacksonObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY);
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(mapper);
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet(); // 显式触发初始化，确保配置生效
        return template;
    }
}
