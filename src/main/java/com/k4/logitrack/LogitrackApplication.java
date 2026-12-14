package com.k4.logitrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//Punto de arranque: al ejecutar esta clase se enciende todo el programa
@SpringBootApplication
public class LogitrackApplication {

    //Al arrancar, el sistema queda en http://localhost:8080
    //y la documentacion de Swagger en http://localhost:8080/swagger-ui.html
    public static void main(String[] args) {
        SpringApplication.run(LogitrackApplication.class, args);
    }
}
