package com.myself.portfolio.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping({"/admin", "/admin/"})
    public String forwardAdmin() {
        return "forward:/index.html";
    }
}