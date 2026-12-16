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
import java.util.ArrayList;
import java.util.List;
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

    if(user == null) {

        ctx.response()
            .setStatusCode(404)
            .end("User Not Found");

        return;
    }

    JsonObject activeSub =
    user.getJsonObject("activeSubscription");

String userStatus = "PENDING";

    if(activeSub != null){

        String subscriptionStatus =
            activeSub.getString(
                "subscriptionStatus"
            );

        if("ACTIVE".equals(subscriptionStatus)) {

            userStatus = "ACTIVE";

        }

    }

    user.put("status", userStatus);

    mongo.updateCollection(

        "users",

        new JsonObject()
            .put(
                "userId",
                user.getString("userId")
            ),

        new JsonObject()
            .put(
                "$set",

                new JsonObject()
                    .put(
                        "status",
                        userStatus
                    )
            ),

        updateResult -> {}
    );

 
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
// GET USER BY EMAIL
// ====================================

router.get("/user/by-email/:email").handler(ctx -> {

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

                if(user == null) {

                    ctx.response()
                        .setStatusCode(404)
                        .end("User Not Found");

                    return;
                }

                ctx.response()

                    .putHeader(
                        "content-type",
                        "application/json"
                    )

                    .end(

                        new JsonObject()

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

                            .encode()

                    );

            }

            else {

                ctx.response()

                    .setStatusCode(500)

                    .end("Database Error");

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

           Object value =
    attendance.getValue("createdAt");

Long createdAt = null;

if(value instanceof Long) {

    createdAt = (Long) value;

}
else {

    continue;

}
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
// ADMIN DASHBOARD API
// ====================================

router.get("/admin/dashboard").handler(ctx -> {

    MongoClient mongo = MongoConfig.getMongoClient();

    mongo.find("users", new JsonObject(), usersResult -> {
System.out.println("Reached users callback");
        if (usersResult.failed()) {
            ctx.response().setStatusCode(500).end("Failed to fetch users");
            return;
        }

        List<JsonObject> users = usersResult.result();
System.out.println("Users found = " + users.size());
        int totalMembers = users.size();
        int activeSubscriptions = 0;
       

        int students = 0;
        int staff = 0;

        int monthlyPlans = 0;
        int annualPlans = 0;

        for (JsonObject user : users) {

            // Member Type
            String memberType = user.getString("memberType", "");

            if ("STUDENT".equalsIgnoreCase(memberType)) {
                students++;
            } else if ("STAFF".equalsIgnoreCase(memberType)) {
                staff++;
            }

            // Dashboard Snapshot
          

            // Active Subscription
            JsonObject subscription = user.getJsonObject("activeSubscription");

            if (subscription != null &&
                "ACTIVE".equalsIgnoreCase(subscription.getString("subscriptionStatus"))) {

                activeSubscriptions++;

                int duration =
                    subscription.getInteger("durationMonths", 1);

                if (duration == 1) {
                    monthlyPlans++;
                } else {
                    annualPlans++;
                }
            }
        }
final int finalTotalMembers = totalMembers;
final int finalActiveSubscriptions = activeSubscriptions;


final int finalStudents = students;
final int finalStaff = staff;

final int finalMonthlyPlans = monthlyPlans;
final int finalAnnualPlans = annualPlans;
        // Current Month & Year
        int currentMonth = java.time.LocalDate.now().getMonthValue();
        int currentYear = java.time.LocalDate.now().getYear();

        // Revenue variable
        final int[] monthlyRevenue = {0};
mongo.count(
    "attendance",
    new JsonObject().put("status", "CHECKED_IN"),
    attendanceResult -> {

        if (attendanceResult.failed()) {
            ctx.response().setStatusCode(500).end("Attendance Fetch Failed");
            return;
        }

        long totalCheckIns = attendanceResult.result();

        System.out.println("Current Members Inside = " + totalCheckIns);
        // ===========================
        // PAYMENTS COLLECTION
        // ===========================

System.out.println("Going to query payments...");
        mongo.find(
            "payments",
            new JsonObject().put("paymentStatus", "PAID"),
            paymentsResult -> {
System.out.println("Inside payments callback");
                if (paymentsResult.failed()) {
                    ctx.response().setStatusCode(500).end("Failed to fetch payments");
                    return;
                }
System.out.println("Payments Found = " + paymentsResult.result().size());
                for (JsonObject payment : paymentsResult.result()) {
System.out.println(payment.encodePrettily());
                    String paidAt = payment.getString("paidAt");

                    if (paidAt == null) {
                        continue;
                    }

                    try {

                        java.time.OffsetDateTime date =
                            java.time.OffsetDateTime.parse(paidAt);

                        if (date.getMonthValue() == currentMonth &&
                            date.getYear() == currentYear) {

                            monthlyRevenue[0] +=
                                payment.getInteger("amount", 0);
                                System.out.println("Payment Amount Added = " + payment.getInteger("amount", 0));
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }

                // ===========================
                // INSTALLMENTS COLLECTION
                // ===========================

                mongo.find(
                    "installments",
                    new JsonObject().put("installmentStatus", "PAID"),
                    installmentResult -> {

                        if (installmentResult.failed()) {
                            ctx.response().setStatusCode(500).end("Failed to fetch installments");
                            return;
                        }

                        for (JsonObject installment : installmentResult.result()) {

                            int month =
                                installment.getInteger("installmentMonth", 0);

                            int year =
                                installment.getInteger("installmentYear", 0);

                            if (month == currentMonth &&
                                year == currentYear) {

                                monthlyRevenue[0] +=
                                    installment.getInteger("amount", 0);
                                System.out.println("Installment Amount Added = " + installment.getInteger("amount", 0));
                            }
                        }

                        JsonObject response = new JsonObject()

                            .put("totalMembers", finalTotalMembers)

                            .put("activeSubscriptions", finalActiveSubscriptions)

                            .put("monthlyRevenue", monthlyRevenue[0])

                            .put("totalCheckIns", totalCheckIns)

                            .put(
                                "memberTypeDistribution",
                                new JsonObject()
                                    .put("students", finalStudents)
                                    .put("staff", finalStaff)
                            )

                          .put(
                                "subscriptionTypes",
                                new JsonObject()
                                    .put("monthly", finalMonthlyPlans)
                                    .put("annual", finalAnnualPlans)
                            );
System.out.println("Final Monthly Revenue = " + monthlyRevenue[0]);
System.out.println(response.encodePrettily());
                        ctx.response()

                            .putHeader("content-type", "application/json")

                            .end(response.encode());

                    });

            });

    });
});

});
// ====================================
// GET ALL SUBSCRIPTION PLANS
// ====================================

router.get("/admin/subscription-plans").handler(ctx -> {

    MongoClient mongo = MongoConfig.getMongoClient();

    mongo.find(
        "subscription_plans",
        new JsonObject(),
        result -> {

            if (result.failed()) {

                ctx.response()
                    .setStatusCode(500)
                    .end("Failed to fetch subscription plans");

                return;
            }

            ctx.response()
                .putHeader("content-type", "application/json")
                .end(new JsonArray(result.result()).encode());

        });

});
router.get("/user/weekly-attendance/:userId").handler(ctx -> {

    String userId =
        ctx.pathParam("userId");

    MongoClient mongo =
        MongoConfig.getMongoClient();

    mongo.find(

        "attendance",

        new JsonObject()
            .put("userId", userId),

        result -> {

            if(result.succeeded()) {

                int[] weekly =
                    {0,0,0,0,0,0,0};

                long sevenDaysAgo =

                    System.currentTimeMillis()

                    - (7L * 24 * 60 * 60 * 1000);

                for(Object obj : result.result()) {

                    JsonObject attendance =
                        (JsonObject) obj;

                    Object checkInObj =
    attendance.getValue(
        "checkInTime"
    );

Long checkInTime = null;

if(checkInObj instanceof Long) {

    checkInTime =
        (Long) checkInObj;

}
else {

    continue;

}

                    if(checkInTime == null) {
                        continue;
                    }

                    if(checkInTime < sevenDaysAgo) {
                        continue;
                    }

                    java.time.LocalDate date =

                        java.time.Instant
                            .ofEpochMilli(
                                checkInTime
                            )
                            .atZone(
                                java.time.ZoneId
                                    .systemDefault()
                            )
                            .toLocalDate();

                    int dayIndex =

                        date.getDayOfWeek()
                            .getValue() - 1;

                    weekly[dayIndex]++;
                }

                ctx.response()

                    .putHeader(
                        "content-type",
                        "application/json"
                    )

                    .end(

                        new JsonObject()

                            .put(
                                "monday",
                                weekly[0]
                            )

                            .put(
                                "tuesday",
                                weekly[1]
                            )

                            .put(
                                "wednesday",
                                weekly[2]
                            )

                            .put(
                                "thursday",
                                weekly[3]
                            )

                            .put(
                                "friday",
                                weekly[4]
                            )

                            .put(
                                "saturday",
                                weekly[5]
                            )

                            .put(
                                "sunday",
                                weekly[6]
                            )

                            .encode()

                    );

            }

            else {

                ctx.response()

                    .setStatusCode(500)

                    .end(
                        "Attendance Fetch Failed"
                    );

            }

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

router.get("/subscription/history/:userId").handler(ctx -> {

    String userId =
        ctx.pathParam("userId");

    MongoClient mongo =
        MongoConfig.getMongoClient();

    mongo.find(

        "installments",

        new JsonObject()
    .put("userId", userId)
    .put("subscriptionStatus", "EXPIRED"),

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

                    .end("History Fetch Failed");

            }

        }

    );

});
// ====================================
// LIVE GYM ACTIVITY API
// ====================================

router.get("/trainer/activity").handler(ctx -> {

    MongoClient mongo = MongoConfig.getMongoClient();

    String today = java.time.LocalDate.now().toString();

    mongo.find(
        "attendance",
        new JsonObject()
            .put("attendanceDate", today),

        result -> {

            if (result.succeeded()) {

                ctx.response()
                    .putHeader("content-type", "application/json")
                    .end(new JsonArray(result.result()).encode());

            } else {

                ctx.response()
                    .setStatusCode(500)
                    .end("Activity Fetch Failed");
            }
        });
});
System.out.println("CHECKIN API REGISTERED");
router.post("/trainer/checkin").handler(ctx -> {
System.out.println("CHECKIN API HIT");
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
                System.out.println(
    "STATUS = " +
    user.getString("status")
);
                if (

    !"ACTIVE".equals(
        user.getString("status")
    )

) {

    ctx.response()

        .setStatusCode(400)

        .end(
            "User does not have an active membership"
        );

    return;

}
                long startOfDay =

    java.time.LocalDate.now()

        .atStartOfDay(
            java.time.ZoneId.systemDefault()
        )

        .toInstant()

        .toEpochMilli();

long endOfDay =

    java.time.LocalDate.now()

        .plusDays(1)

        .atStartOfDay(
            java.time.ZoneId.systemDefault()
        )

        .toInstant()

        .toEpochMilli();

mongo.find(

    "attendance",

    new JsonObject()
        .put("userId", userId),

    attendanceResult -> {

        if(attendanceResult.succeeded()) {

            boolean alreadyVisitedToday =
                false;

            for(Object obj :
                attendanceResult.result()) {

                JsonObject attendance =
                    (JsonObject) obj;

                Object checkInObj =
    attendance.getValue(
        "checkInTime"
    );

if(!(checkInObj instanceof Long)) {

    continue;

}

Long checkInTime =
    (Long) checkInObj;

                if(checkInTime != null

                    &&

                    checkInTime >= startOfDay

                    &&

                    checkInTime < endOfDay) {

                    alreadyVisitedToday =
                        true;

                    break;
                }

            }

            if(alreadyVisitedToday) {

                ctx.response()

                    .setStatusCode(400)

                    .end(
                        "User already attended today"
                    );

                return;
            }

            // INSERT ATTENDANCE HERE

            JsonObject attendance =
                new JsonObject()
                .put(
    "attendanceDate",
    java.time.LocalDate.now().toString()
)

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

        } // if(attendanceResult.succeeded())

    } // attendanceResult ->

); // mongo.find()

        } // userResult ->

    ); // mongo.findOne()

}); // router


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

            Object checkInObj =
    record.getValue("checkInTime");

long checkInTime;

if(checkInObj instanceof Long) {

    checkInTime =
        (Long) checkInObj;

}
else if(checkInObj instanceof String) {

    checkInTime =
        Long.parseLong(
            (String) checkInObj
        );

}
else {

    ctx.response()

        .setStatusCode(500)

        .end("Invalid CheckIn Time");

    return;

}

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

                JsonArray users =
                    new JsonArray();

                for(JsonObject user : result.result()) {

                    JsonObject activeSubscription =
                        user.getJsonObject(
                            "activeSubscription"
                        );

                    String paymentStatus =
                        "Pending";

                    if(activeSubscription != null) {

                        paymentStatus =
                            "Paid";

                    }

                    user.put(
                        "paymentStatus",
                        paymentStatus
                    );

                    users.add(user);

                }

                ctx.response()

                    .putHeader(
                        "content-type",
                        "application/json"
                    )

                    .end(
                        users.encode()
                    );

            }

            else {

                ctx.response()

                    .setStatusCode(500)

                    .end(
                        "Database Error"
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
                JsonObject subscription =

    user.getJsonObject(
        "activeSubscription"
    );

if(subscription == null) {

    user.put(
        "status",
        "PENDING"
    );

}
else {

    String subscriptionStatus =

        subscription.getString(
            "subscriptionStatus"
        );

    if(

        "ACTIVE".equals(
            subscriptionStatus
        )

    ) {

        user.put(
            "status",
            "ACTIVE"
        );

    }
    else {

        user.put(
            "status",
            "PENDING"
        );

    }

}
mongo.updateCollection(

    "users",

    new JsonObject()
        .put(
            "userId",
            user.getString("userId")
        ),

    new JsonObject()
        .put(
            "$set",

            new JsonObject()
                .put(
                    "status",
                    user.getString("status")
                )
        ),

    updateResult -> {}

);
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

.put(
    "status",
    user.getString("status")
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
