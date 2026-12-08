package dev.assessment;

import java.util.Scanner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class WaitlistApplication {
    public static void main(String[] args) {
        SpringApplication.run(WaitlistApplication.class, args);
    }

    @Bean
    CourseOffering offering(@Value("${course.capacity:2}") int capacity) {
        return new CourseOffering(capacity);
    }

    @Bean
    CommandLineRunner console(CourseOffering course) {
        return args -> {
            System.out.println("Commands: qualify ID, revoke ID, enroll ID, drop ID, state, quit");
            var input = new Scanner(System.in);
            while (input.hasNextLine()) {
                String line = input.nextLine().strip();
                if (line.equals("quit")) break;
                System.out.println(execute(course, line));
            }
        };
    }

    static Object execute(CourseOffering course, String line) {
        if (line.equals("state")) return course.state();
        String[] words = line.split("\\s+");
        if (words.length != 2) return "INVALID_COMMAND";
        return switch (words[0]) {
            case "qualify" -> course.prerequisite(words[1], true);
            case "revoke" -> course.prerequisite(words[1], false);
            case "enroll" -> course.enroll(words[1]);
            case "drop" -> course.drop(words[1]);
            default -> "INVALID_COMMAND";
        };
    }
}
