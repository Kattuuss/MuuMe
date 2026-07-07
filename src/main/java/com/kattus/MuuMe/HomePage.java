package com.kattus.MuuMe;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomePage {

    @RequestMapping("/")
    public String greet() {
        return "Howdy, partner!";
    }

}
