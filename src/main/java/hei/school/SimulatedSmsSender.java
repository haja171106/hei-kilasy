package hei.school;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SimulatedSmsSender implements SmsSender {

    private final boolean simulateFailure;

    public SimulatedSmsSender(@Value("${sms.simulate-failure:false}") boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
    }

    @Override
    public void send(String phoneNumber, String message) {
        if (simulateFailure) {
            throw new IllegalStateException("Panne simulee du fournisseur SMS");
        }
        System.out.println("[SMS] " + phoneNumber + " : " + message);
    }
}
