package es.urjc.tfg.optitour.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import io.swagger.v3.oas.annotations.Hidden;

@Controller
@Hidden
public class SpaController {

    @GetMapping(value = {
            "/{path:^(?!api|v3|swagger-ui|assets|error)[^\\.]*}",
            "/{path:^(?!api|v3|swagger-ui|assets|error)[^\\.]*}/{subpath:[^\\.]*}",
            "/{path:^(?!api|v3|swagger-ui|assets|error)[^\\.]*}/{subpath:[^\\.]*}/{subsubpath:[^\\.]*}"
    })
    public String redirect() {
        return "forward:/index.html";
    }
}