package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.CommandList;
import org.example.dto.SimulationResult;
import org.example.service.IntersectionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.io.File;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    public CommandLineRunner run(IntersectionService service, ObjectMapper objectMapper) {
        return (args) -> {
            if (args.length < 2) {
                System.out.println("Użycie: java -jar app.jar <input.json> <output.json>");
                return;
            }

            try {
                CommandList commands = objectMapper.readValue(new File(args[0]), CommandList.class);
                SimulationResult result = service.runSimulation(commands.getCommands());
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(args[1]), result);
                System.out.println("Symulacja zakończona pomyślnie.");
            } catch (Exception e) {
                System.err.println("Błąd symulacji: " + e.getMessage());
            }
        };
    }
}
