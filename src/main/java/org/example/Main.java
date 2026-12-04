package org.example;

import java.time.Clock;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        RateLimiter limiter = new RateLimiter(5, Clock.systemUTC());

        for (int i = 1; i <= 7; i++) {

            boolean allowed = limiter.allowRequest();

            System.out.println(
                    "Request " + i + " : " + allowed
            );
        }
    }
}