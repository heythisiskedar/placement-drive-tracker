package in.kedar.placementtracker.notification;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class ConsoleNotificationSender implements NotificationSender {

    @Override
    public void send(String studentRollNo, String message) {
        System.out.println("DEV NOTIFICATION -> " + studentRollNo + ": " + message);
    }
}
