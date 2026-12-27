package in.kedar.placementtracker.notification;

public interface NotificationSender {
    void send(String studentRollNo, String message);
}
