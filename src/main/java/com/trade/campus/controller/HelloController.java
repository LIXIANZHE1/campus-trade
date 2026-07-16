package com.trade.campus.controller;

import com.trade.campus.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 第一个 Spring Boot 接口 —— 验证项目能跑起来
 *
 * @RestController = @Controller + @ResponseBody
 *   意思是：这个类里的方法，返回值直接写成 JSON 返回给浏览器
 *
 * @GetMapping("/hello") = 处理 GET 请求，路径为 /hello
 *
 * 跑起来后，浏览器访问：http://localhost:8080/hello
 * Postman 测试：GET http://localhost:8080/hello?name=张三
 */
@RestController
public class HelloController {

    @GetMapping("/hello")
    public Result<Map<String, Object>> hello(@RequestParam(defaultValue = "同学") String name) {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "你好，" + name + "！欢迎来到 Spring Boot");
        data.put("time", LocalDateTime.now().toString());
        data.put("status", "服务运行正常");
        return Result.success(data);
    }
}
