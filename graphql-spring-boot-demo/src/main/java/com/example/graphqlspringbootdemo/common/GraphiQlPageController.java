package com.example.graphqlspringbootdemo.common;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GraphiQlPageController {

    @GetMapping("/graphiql")
    public String graphiql() {
        return "forward:/graphiql/index.html";
    }
}
