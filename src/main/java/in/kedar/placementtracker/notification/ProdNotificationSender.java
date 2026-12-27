package in.kedar.placementtracker.notification;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class ProdNotificationSender implements NotificationSender {
    @Override
    public void send(String studentRollNo, String message) {
        System.out.println("PROD NOTIFICATION -> " + studentRollNo + ": " + message);
    }
}
