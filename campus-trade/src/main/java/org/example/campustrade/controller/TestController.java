package org.example.campustrade.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: TestController
 *
 * @Author 高宇
 * @Create 2026/5/22 15:04
 * @Version 1.0
 */

    @RestController
    public class TestController {

        @GetMapping("/hello")
        public String hello() {
            return "环境OK";
        }
    }

