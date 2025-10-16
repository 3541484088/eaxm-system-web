package com.cjk.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.cjk.mapper")
public class MybatisPlusConfiguration {

}