package com.gym.routes;

import com.gym.config.MongoConfig;

import io.vertx.ext.web.Router;

import io.vertx.redis.client.RedisAPI;

import io.vertx.ext.mongo.MongoClient;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.core.Vertx;
import io.vertx.ext.mail.MailClient;
import io.vertx.ext.mail.MailConfig;
import io.vertx.ext.mail.MailMessage;
import io.vertx.ext.mail.StartTLSOptions;


import java.util.Arrays;
public class AuthRoutes {

public static void configure(
Vertx vertx,  
    Router router,
    RedisAPI redisAPI
) {
        MailConfig mailConfig = new MailConfig()

    .setHostname("smtp.gmail.com")

    .setPort(587)

    .setStarttls(StartTLSOptions.REQUIRED)

    .setUsername(
        "collegegymkju@gmail.com"
    )

    .setPassword(
    "wfqtexurqppldrwf"
);

MailClient mailClient =

    MailClient.createShared(
        vertx,
        mailConfig
    );
        
        // ====================================
        // SEND OTP API
        // ====================================

        router.post("/send-otp").handler(ctx -> {
                System.out.println("SEND OTP API HIT");

            try {

                // Get Request Body
                JsonObject body =

                    ctx.body().asJsonObject();

                // Get Email
                String email =

                    body.getString("email")

                    .trim();

                // Mongo Client
                MongoClient mongo =

                    MongoConfig.getMongoClient();

                // Check User In MongoDB
                mongo.findOne(

                    "users",

                    new JsonObject()

                        .put("email", email),

                    null,

                    mongoResult -> {

                        // Mongo Success
                        if (mongoResult.succeeded()) {

                            // User Not Found
                            if (

                                mongoResult.result() == null

                            ) {

                                ctx.response()

                                    .setStatusCode(401)

                                    .end("User Not Found");

                                return;

                            }

                            // Generate OTP
                            String otp =

                                String.format(

                                    "%04d",

                                    (int)(Math.random() * 10000)

                                );

                            System.out.println(

                                "================================"

                            );

                            System.out.println(

                                "Valid User: " + email

                            );

                            System.out.println(

                                "Generated OTP: [" + otp + "]"

                            );

                            System.out.println(

                                "================================"

                            );

                            // ====================================
                            // STORE OTP IN REDIS
                            // EXPIRES IN 180 SECONDS
                            // ====================================

                         redisAPI.setex(

    "otp:" + email,

    "180",

    otp,

    redisResult -> {

        if (redisResult.succeeded()) {

            System.out.println(
                "OTP Stored In Redis"
            );
            MailMessage mail =

    new MailMessage()

        .setFrom(
            "collegegymkju@gmail.com"
        )

        .setTo(email)

        .setSubject(
            "KJU Fitness Centre OTP"
        )

        .setText(
            "Your OTP is: " + otp +
            "\n\nValid for 3 minutes."
        );
        System.out.println(
    "ATTEMPTING TO SEND EMAIL TO: " + email
);

mailClient.sendMail(

    mail,

    mailResult -> {
        

        if (mailResult.succeeded()) {

            System.out.println(
                "EMAIL SENT SUCCESSFULLY"
            );


            ctx.response()

                .putHeader(
                    "content-type",
                    "application/json"
                )

                .end(

                    new JsonObject()

                        .put(
                            "message",
                            "OTP Sent Successfully"
                        )

                        .encode()

                );

        }
else {

    System.out.println(
        "EMAIL FAILED"
    );

    mailResult.cause()
        .printStackTrace();

    ctx.response()

        .setStatusCode(500)

        .end(
            "Email Sending Failed"
        );

}

    }

);

           

        }

        else {

            redisResult.cause()
                .printStackTrace();

            ctx.response()

                .setStatusCode(500)

                .end("Redis Error");

        }

    }

);

                        }

                        else {

                            mongoResult.cause()

                                .printStackTrace();

                            ctx.response()

                                .setStatusCode(500)

                                .end("Database Error");

                        }

                    }

                );

            }

            catch (Exception e) {

                e.printStackTrace();

                ctx.response()

                    .setStatusCode(500)

                    .end("Internal Server Error");

            }

        });
        // ====================================
// USER DASHBOARD API
// ====================================

router.get("/user/dashboard/:email").handler(ctx -> {

    String email =
        ctx.pathParam("email");

    MongoClient mongo =
        MongoConfig.getMongoClient();

    mongo.findOne(

        "users",

        new JsonObject()
            .put("email", email),

        null,

        result -> {

            if(result.succeeded()) {

                JsonObject user =
                    result.result();

                ctx.response()

                    .putHeader(
                        "content-type",
                        "application/json"
                    )

                    .end(
                        user.encode()
                    );

            }

            else {

                ctx.response()

                    .setStatusCode(500)

                    .end("User Fetch Failed");

            }

        }

    );

});
// ====================================
// TRAINER DASHBOARD API
// ====================================

router.get("/trainer/dashboard").handler(ctx -> {

    MongoClient mongo =
        MongoConfig.getMongoClient();

    mongo.count(

        "users",

        new JsonObject(),

        usersResult -> {

            long totalMembers =
                usersResult.result();

            mongo.count(

                "attendance",

                new JsonObject()
                    .put(
                        "status",
                        "CHECKED_IN"
                    ),

                insideResult -> {

                    long currentlyInside =
                        insideResult.result();
                        mongo.find(

    "attendance",

    new JsonObject(),

    todayResult -> {

        long todayCheckins = 0;

        long todayStart =

            java.time.LocalDate.now()

                .atStartOfDay(

                    java.time.ZoneId.systemDefault()

                )

                .toInstant()

                .toEpochMilli();

        for (Object obj : todayResult.result()) {

            JsonObject attendance =
                (JsonObject) obj;

            Long createdAt =
                attendance.getLong(
                    "createdAt"
                );

            if (

                createdAt != null

                &&

                createdAt >= todayStart

            ) {

                todayCheckins++;

            }

        }

        // continue overdue calculation here

    }

);

                    mongo.find(

                        "attendance",

                        new JsonObject()
                            .put(
                                "status",
                                "CHECKED_IN"
                            ),

                        overdueResult -> {

                            long overdueMembers = 0;

                            for (Object obj : overdueResult.result()) {

                                JsonObject attendance =
                                    (JsonObject) obj;

                                Object checkInObj =
                                    attendance.getValue(
                                        "checkInTime"
                                    );

                                // Skip old records with String time values
                                if (!(checkInObj instanceof Long)) {
                                    continue;
                                }

                                Long checkInTime =
                                    (Long) checkInObj;

                                if (

                                    System.currentTimeMillis()

                                    - checkInTime

                                    >

                                    60 * 60 * 1000

                                ) {

                                    overdueMembers++;

                                }

                            }

                            ctx.response()

                                .putHeader(
                                    "content-type",
                                    "application/json"
                                )

                                .end(

                                    new JsonObject()

                                        .put(
                                            "totalMembers",
                                            totalMembers
                                        )

                                        .put(
                                            "currentlyInside",
                                            currentlyInside
                                        )

                                        .put(
    "todayCheckins",
    currentlyInside
)
                                        .put(
                                            "overdueMembers",
                                            overdueMembers
                                        )

                                        .encode()

                                );

                        }

                    );

                }

            );

        }

    );

});
// ====================================
// USER SUBSCRIPTION API
// ====================================

System.out.println(
    "REGISTERING USER SUBSCRIPTION API"
);

router.get("/user/subscription/:userId").handler(ctx -> {

    String userId =
        ctx.pathParam("userId");

    MongoClient mongo =
        MongoConfig.getMongoClient();

    mongo.findOne(

        "users",

        new JsonObject()
            .put(
                "userId",
                userId
            ),

        null,

        result -> {

            if (result.succeeded()) {

                JsonObject user =
                    result.result();

                if (user == null) {

                    ctx.response()
                        .setStatusCode(404)
                        .end("User not found");

                    return;
                }

                JsonObject subscription =
                    user.getJsonObject(
                        "activeSubscription"
                    );

                if (subscription == null) {

                    ctx.response()
                        .setStatusCode(404)
                        .end("No active subscription found");

                    return;
                }

                ctx.response()

                    .putHeader(
                        "content-type",
                        "application/json"
                    )

                    .end(
                        subscription.encode()
                    );

            }

            else {

                result.cause()
                    .printStackTrace();

                ctx.response()

                    .setStatusCode(500)

                    .end(
                        "Subscription Fetch Failed"
                    );

            }

        }

    );

});
// ====================================
// LIVE GYM ACTIVITY API
// ====================================

router.get("/trainer/activity").handler(ctx -> {

    MongoClient mongo =
        MongoConfig.getMongoClient();

    mongo.find(

        "attendance",

        new JsonObject(),

        result -> {

            if(result.succeeded()) {

                ctx.response()

                    .putHeader(
                        "content-type",
                        "application/json"
                    )

                    .end(

                        new io.vertx.core.json.JsonArray(
                            result.result()
                        ).encode()

                    );

            }

            else {

                ctx.response()

                    .setStatusCode(500)

                    .end("Activity Fetch Failed");

            }

        }

    );

});
router.post("/trainer/checkin").handler(ctx -> {

    JsonObject body =
        ctx.body().asJsonObject();

    String userId =
        body.getString("userId");

    MongoClient mongo =
        MongoConfig.getMongoClient();

    mongo.findOne(

        "users",

        new JsonObject()
            .put("userId", userId),

        null,

        userResult -> {

            if(userResult.failed()
                || userResult.result() == null) {

                ctx.response()

                    .setStatusCode(404)

                    .end("User not found");

                return;

            }

            JsonObject user =
                userResult.result();

            JsonObject attendance =
                new JsonObject()

                    .put(
                        "userId",
                        user.getString("userId")
                    )

                    .put(
                        "name",
                        user.getString("name")
                    )

                    .put(
                        "email",
                        user.getString("email")
                    )

                    .put(
                        "memberType",
                        user.getString("memberType")
                    )

                   .put(
    "checkInTime",
    System.currentTimeMillis()
)
.put(
    "expectedOutTime",
    System.currentTimeMillis()
        + (60 * 60 * 1000)
)
                    .put(
                        "status",
                        "CHECKED_IN"
                    )

                    .put(
                        "durationMinutes",
                        0
                    )

                    .put(
                        "overdueStatus",
                        false
                    )

                    .put(
                        "createdAt",
                        System.currentTimeMillis()
                    );

            mongo.insert(

                "attendance",

                attendance,

                insertResult -> {

                    ctx.response()

                        .putHeader(
                            "content-type",
                            "application/json"
                        )

                        .end(

                            new JsonObject()

                                .put(
                                    "message",
                                    "Checked In"
                                )

                                .encode()

                        );

                }

            );

        }

    );

});
router.post("/trainer/checkout").handler(ctx -> {

    JsonObject body =
        ctx.body().asJsonObject();

    String userId =
        body.getString("userId");

    MongoClient mongo =
        MongoConfig.getMongoClient();

    mongo.find(

        "attendance",

        new JsonObject()

            .put(
                "userId",
                userId
            )

            .put(
                "status",
                "CHECKED_IN"
            ),

        result -> {

            if(result.result().isEmpty()) {

                ctx.response()

                    .setStatusCode(404)

                    .end("No Active Check In");

                return;
            }

            JsonObject record =
                result.result().get(0);

            long checkInTime =
                record.getLong("checkInTime");

            long checkOutTime =
                System.currentTimeMillis();

            long durationMinutes =
                (checkOutTime - checkInTime)
                / 60000;

            mongo.updateCollection(

                "attendance",

                new JsonObject()

                    .put(
                        "_id",
                        record.getString("_id")
                    ),

                new JsonObject()

                    .put(
                        "$set",

                        new JsonObject()

                            .put(
                                "checkOutTime",
                                checkOutTime
                            )

                            .put(
                                "durationMinutes",
                                durationMinutes
                            )

                            .put(
                                "status",
                                "CHECKED_OUT"
                            )

                    ),

                updateResult -> {

                    ctx.response()

                        .end(

                            new JsonObject()

                                .put(
                                    "message",
                                    "Check Out Success"
                                )

                                .encode()

                        );

                }

            );

        }

    );

});
router.get("/trainer/reports").handler(ctx -> {

    MongoClient mongo =
        MongoConfig.getMongoClient();

    mongo.find(

        "users",

        new JsonObject(),

        result -> {

            if(result.succeeded()) {

                ctx.response()

                    .putHeader(
                        "content-type",
                        "application/json"
                    )

                    .end(

                        new JsonArray(
                            result.result()
                        ).encode()

                    );

            }

        }

    );

});
        // ====================================
        // VERIFY OTP API
        // ====================================

        router.post("/verify-otp").handler(ctx -> {

            try {

                // Get Request Body
                JsonObject body =

                    ctx.body().asJsonObject();

                // Get Email
                String email =

                    body.getString("email")

                    .trim();

                // Get Entered OTP
                String enteredOtp =

                    body.getString("otp")

                    .trim();

                System.out.println(

                    "Entered OTP From Frontend: ["

                    + enteredOtp +

                    "]"

                );
                

                // ====================================
// GET OTP FROM REDIS
// ====================================

redisAPI.get(

    "otp:" + email,

    redisResult -> {

        if (redisResult.succeeded()) {
                System.out.println("ABOUT TO SEND EMAIL");
System.out.println("TO EMAIL = " + email);

            // OTP Not Found / Expired
            if (redisResult.result() == null) {

                System.out.println(
                    "OTP NOT FOUND IN REDIS"
                );

                ctx.response()

                    .setStatusCode(401)

                    .end("OTP Expired");

                return;

            }

            // Stored OTP
            String storedOtp =

                redisResult

                    .result()

                    .toString()

                    .trim();

            System.out.println(
                "VERIFY EMAIL = [" + email + "]"
            );

            System.out.println(
                "STORED OTP = [" + storedOtp + "]"
            );

            System.out.println(
                "ENTERED OTP = [" + enteredOtp + "]"
            );

            // Compare OTPs
            if (

                storedOtp.equals(
                    enteredOtp.trim()
                )

            ) {

                System.out.println(
                    "OTP Verified Successfully"
                );

                // Delete OTP After Success
                redisAPI.del(

                    Arrays.asList(
                        "otp:" + email
                    )

                );

                MongoClient mongo =
    MongoConfig.getMongoClient();

mongo.findOne(

    "users",

    new JsonObject()
        .put("email", email),

    null,

    userResult -> {

        if (userResult.succeeded()) {

            JsonObject user =
                userResult.result();
                System.out.println("USER OBJECT = ");
System.out.println(user);

if(user != null){
    System.out.println("NAME = " + user.getString("name"));
    System.out.println("EMAIL = " + user.getString("email"));
    System.out.println("USERID = " + user.getString("userId"));
}

            ctx.response()

                .putHeader(
                    "content-type",
                    "application/json"
                )

                .end(

    new JsonObject()

        .put(
            "message",
            "OTP Verified Successfully"
        )

        .put(
            "name",
            user.getString("name")
        )

        .put(
            "email",
            user.getString("email")
        )

        .put(
            "userId",
            user.getString("userId")
        )

        .put(
            "role",
            user.getString("role")
        )

        .encode()

);

        }

        else {

            ctx.response()

                .setStatusCode(500)

                .end("User Fetch Failed");

        }

    }

);

            }

            else {

                System.out.println(
                    "OTP Mismatch"
                );

                System.out.println(
                    "REDIS OTP = [" + storedOtp + "]"
                );

                System.out.println(
                    "USER OTP = [" + enteredOtp + "]"
                );

                ctx.response()

                    .setStatusCode(401)

                    .end("Invalid OTP");

            }

        }

        else {

            redisResult.cause()

                .printStackTrace();

            ctx.response()

                .setStatusCode(500)

                .end("Redis Error");

        }

    }

);
            }

            catch (Exception e) {

                e.printStackTrace();

                ctx.response()

                    .setStatusCode(500)

                    .end("Server Error");

            }

        });

    }

}