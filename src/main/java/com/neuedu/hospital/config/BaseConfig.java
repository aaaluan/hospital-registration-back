package com.neuedu.hospital.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.time.Duration;

/**
 * 基础配置：跨域 + Redis。
 *
 * <p>这些对象都不是我们自己的业务类，而是 Spring / Spring Data 提供的，
 * 所以不能用"扫描包 + 注解"的方式交给 IOC，只能在 @Configuration 里用 @Bean 手动注册。</p>
 */
@Configuration

public class BaseConfig {
    /**
     * 跨域过滤器。
     *
     * <p>前端域是 http://127.0.0.1（80 端口），后端是 8080，端口不同 = 不同域，
     * 浏览器会按同源策略拦掉响应，所以必须由后端声明"允许这个来源访问"。</p>
     *
     * <p>为什么用 Filter 而不是在 WebMvcConfigurer 里配 addCorsMappings：
     * 预检请求（OPTIONS）不会带 token，如果用拦截器配 CORS，
     * 预检会先被 Sa-Token 的登录校验拦掉；Filter 在 DispatcherServlet 之前执行，
     * 预检请求到不了拦截器，就不会出现"预检 401"的问题。</p>
     */
    @Bean
    CorsFilter corsFilter(){
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration configuration=new CorsConfiguration();
        // 开发阶段允许本地任意端口（vite 默认 5173，课件里配的是 80）
        configuration.addAllowedOriginPattern("http://localhost:*");
        configuration.addAllowedOriginPattern("http://127.0.0.1:*");
        configuration.addAllowedMethod("*");
        // 必须允许所有请求头，否则自定义的 satoken 头会被拦
        configuration.addAllowedHeader("*");
        source.registerCorsConfiguration("/**",configuration);
        return new CorsFilter(source);


    }
    /**
     * 自己定义字符流 RedisTemplate。
     *
     * <p>Spring 默认的 RedisTemplate 用 JDK 序列化，存进去是二进制乱码，
     * Python、Node 等其他程序读不懂；换成 JSON 后所有语言都能解析。</p>
     */
    @Bean(name = "wyRedisTemplate")
    RedisTemplate<String,Object> wyRedisTemplate(RedisConnectionFactory factory){
        RedisTemplate<String,Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        // key 用字符串，方便用 redis-cli 直接看
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        //value用Json
        GenericJackson2JsonRedisSerializer json = jsonSerializer();
        template.setValueSerializer(json);
        template.setHashValueSerializer(json);
        return template;
    }
    /**
     * Spring Cache 的缓存管理器：@Cacheable / @CacheEvict 最终都交给它。
     *
     * <p>不配这个的话，Boot 会用 JDK 序列化，而我们的实体没有实现 Serializable，
     * 一加 @Cacheable 运行时就报错。这里统一改成 JSON 序列化。</p>
     */
    @Bean
    CacheManager cacheManager(RedisConnectionFactory factory){
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
        // 缓存 30 分钟：科室/职称是字典数据，允许短暂不一致，过期后自动回源数据库
                .entryTtl(Duration.ofMinutes(30))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(jsonSerializer()));
        return RedisCacheManager
                .builder(RedisCacheWriter.nonLockingRedisCacheWriter(factory))
                .cacheDefaults(config)
                .build();
    }




    /**
     * 统一的 JSON 序列化器。
     *
     * <p>两个关键点：
     * 1）注册 JavaTimeModule，否则实体里的 LocalDateTime 序列化会报错；
     * 2）GenericJackson2JsonRedisSerializer 会自动写入类型信息，
     *    这样读出来才知道该还原成 List<SysDept> 还是别的类型。</p>
     */
    private GenericJackson2JsonRedisSerializer jsonSerializer(){
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        // 时间按 ISO 字符串存，而不是存成一串数字时间戳，方便人看
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return new GenericJackson2JsonRedisSerializer(mapper);
    }
}
