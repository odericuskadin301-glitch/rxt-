package com.gdlr.controller;

import com.gdlr.mapper.UserMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class TestController {

    private final JdbcTemplate jdbcTemplate;
    private final StringRedisTemplate stringRedisTemplate;
    private final UserMapper userMapper;

    public TestController(JdbcTemplate jdbcTemplate, StringRedisTemplate stringRedisTemplate,UserMapper userMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.stringRedisTemplate = stringRedisTemplate;
        this.userMapper = userMapper;
    }

    @GetMapping("/hello")
    public String hello(){
        return "hello";
    }

    @GetMapping("/db-test")
    public Map<String, Object> dbTest(){
        return jdbcTemplate.queryForMap("select 1 as result");
    }

    @GetMapping("/redis-test")
    public String redisTest(){
        try{
            String key = "argrifund:redis:test";
            String value = "1231322";
            stringRedisTemplate.opsForValue().set(key,value);
            String result = stringRedisTemplate.opsForValue().get(key);
            if(value.equals(result)){
                return "redis连接" + result;
            }
            return "redis读写不一致" + result;
        }catch (Exception e){
            return "连接失败" + e.getMessage();
        }
    }

    @GetMapping("/mapper-test")
    public Object mapperTest(){
        return userMapper.findByUsernameOrPhone("farmer001");
    }


}
