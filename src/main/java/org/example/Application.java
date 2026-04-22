package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.CommandList;
import org.example.dto.SimulationResult;
import org.example.model.TrafficLight;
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
        return args -> {
            if (args.length < 2) {
                System.out.println("Sposób użycia: java -jar app.jar input.json output.json");
                return;
            }

            String inputPath = args[0];
            String outputPath = args[1];

            try {
                //Odczyt komend z pliku
                CommandList commandList = objectMapper.readValue(new File(inputPath), CommandList.class);
                
                //Uruchomienie symulacji
                SimulationResult result = service.runSimulation(commandList.getCommands());
                
                //Zapis wyniku do pliku
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(outputPath), result);
                
                System.out.println("Symulacja zakończona sukcesem. Wynik zapisano w: " + outputPath);
                
            } catch (Exception e) {
                System.err.println("Błąd podczas wykonywania symulacji: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }
}