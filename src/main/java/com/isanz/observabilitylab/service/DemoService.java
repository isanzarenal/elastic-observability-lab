package com.isanz.observabilitylab.service;

import java.util.concurrent.ThreadLocalRandom;

import com.isanz.observabilitylab.exception.DemoException;
import org.springframework.stereotype.Service;

@Service
public class DemoService {

    public String okMessage() {
        return "Request procesada correctamente";
    }

    public String slowMessage() {
        sleepRandomMillis(1000, 3000);
        return "Request procesada con latencia simulada";
    }

    public String errorMessage() {
        throw new DemoException("Error simulado");
    }

    public String randomMessage() {
        int outcome = ThreadLocalRandom.current().nextInt(3);
        if (outcome == 0) {
            return okMessage();
        }
        if (outcome == 1) {
            return slowMessage();
        }
        return errorMessage();
    }

    private void sleepRandomMillis(int minInclusive, int maxInclusive) {
        int delay = ThreadLocalRandom.current().nextInt(minInclusive, maxInclusive + 1);
        try {
            Thread.sleep(delay);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new DemoException("La espera simulada fue interrumpida");
        }
    }
}
