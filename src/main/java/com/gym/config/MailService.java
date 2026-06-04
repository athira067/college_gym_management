package com.gym.config;

import io.vertx.core.Vertx;

import io.vertx.ext.mail.MailClient;

import io.vertx.ext.mail.MailConfig;

import io.vertx.ext.mail.MailMessage;

public class MailService {

    private static MailClient mailClient;

    // Initialize Mail Service
    public static void initialize(Vertx vertx) {

        MailConfig config = new MailConfig()

            // Gmail SMTP
            .setHostname("smtp.gmail.com")

            .setPort(587)

            .setStarttls(

                io.vertx.ext.mail.StartTLSOptions.REQUIRED

            )

            // Sender Gmail
            .setUsername("YOUR_GMAIL@gmail.com")

            // Google App Password
            .setPassword("YOUR_APP_PASSWORD");

        mailClient = MailClient.createShared(

            vertx,

            config

        );

        System.out.println(

            "Mail Service Initialized"

        );

    }

    // Send OTP Email
    public static void sendOtp(

        String receiverEmail,

        String otp

    ) {

        MailMessage message = new MailMessage()

            // Sender Mail
            .setFrom("YOUR_GMAIL@gmail.com")

            // Receiver Mail
            .setTo(receiverEmail)

            // Subject
            .setSubject(

                "KJU Fitness Centre OTP Login"

            )

            // Email Body
            .setText(

                "Your OTP for KJU Fitness Centre Login is: "

                + otp +

                "\n\nThis OTP is valid for 5 minutes."

            );

        // Send Mail
        mailClient.sendMail(

            message,

            result -> {

                if (result.succeeded()) {

                    System.out.println(

                        "OTP Email Sent Successfully"

                    );

                }

                else {

                    System.out.println(

                        "Failed To Send OTP Email"

                    );

                    result.cause().printStackTrace();

                }

            }

        );

    }

}