package nhom11.nova.service;

public interface EmailService {
    void send(String to, String subject, String text);
}
