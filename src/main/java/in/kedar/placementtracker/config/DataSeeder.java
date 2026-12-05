package in.kedar.placementtracker.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private int maxActiveApplications;

    public DataSeeder(@Value(value = "${placement.max-active-applications:3}") int maxActiveApplications) {
        this.maxActiveApplications = maxActiveApplications;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("DEV SEEDER: Active | Max active applications cap: " + maxActiveApplications);
    }
}
