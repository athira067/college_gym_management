package com.gym.routes;

import com.gym.config.MongoConfig;

import io.vertx.core.json.JsonObject;
import io.vertx.ext.mongo.MongoClient;
import io.vertx.ext.web.Router;
import java.util.Date;

public class AttendanceRoutes {


public static void configure(Router router) {

    System.out.println("==========");
    System.out.println("Attendance Routes Loaded");
    System.out.println("==========");

    MongoClient mongo =
        MongoConfig.getMongoClient();

    // =========================
    // CHECK-IN
    // =========================

    router.post("/attendance/checkin").handler(ctx -> {

        try {

            JsonObject body =
                ctx.body().asJsonObject();

            String userId =
                body.getString("userId");
                System.out.println("STEP 1");
System.out.println("USER ID = " + userId);

            Date checkInTime =
    new Date();

Date expectedOutTime =
    new Date(
        checkInTime.getTime()
        + (60 * 60 * 1000)
    );
            mongo.findOne(

                "users",

                new JsonObject()
                    .put("userId", userId),

                null,

                userResult -> {

                    if (userResult.succeeded()) {
                        System.out.println("STEP 2");

                        JsonObject user =
                            userResult.result();
                            System.out.println("STEP 3");
System.out.println(user);

                        if (user == null) {

                            ctx.response()

                                .setStatusCode(404)

                                .end("User Not Found");

                            return;

                        }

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
                                    checkInTime
                                )

                                .put(
                                    "expectedOutTime",
                                    expectedOutTime
                                )

                                .put(
                                    "checkOutTime",
                                    null
                                )

                                .put(
                                    "durationMinutes",
                                    0
                                )

                                .put(
                                    "status",
                                    "CHECKED_IN"
                                )

                                .put(
                                    "overdueStatus",
                                    false
                                )

                                .put(
                                    "checkInMethod",
                                    "RFID"
                                )

                                .put(
                                    "createdAt",
                                    checkInTime
                                )

                                .put(
                                    "updatedAt",
                                    checkInTime
                                );
                                System.out.println("STEP 4");

                                

                        mongo.insert(

                            "attendance",

                            attendance,

                            insertResult -> {

                                if (

                                    insertResult.succeeded()

                                ) {
                                    System.out.println("STEP 5");
System.out.println("INSERT SUCCESS");

                                    ctx.response()

                                        .putHeader(
                                            "content-type",
                                            "application/json"
                                        )

                                        .end(

                                            new JsonObject()

                                                .put(
                                                    "message",
                                                    "Check-In Successful"
                                                )

                                                .put(
                                                    "userId",
                                                    userId
                                                )

                                                .put(
                                                    "expectedOutTime",
                                                    expectedOutTime
                                                )

                                                .encode()

                                        );

                                }

                                else {

    System.out.println("STEP 6");

    System.out.println(
        "INSERT FAILED"
    );

    System.out.println(
        insertResult.cause()
            .getMessage()
    );

    insertResult.cause()
        .printStackTrace();

    ctx.response()

        .setStatusCode(500)

        .end("Insert Failed");

}

                            }

                        );

                    }

                    else {

                        userResult.cause()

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

                .end("Server Error");

        }

    });

    // =========================
    // CHECK-OUT
    // =========================

    router.post("/attendance/checkout").handler(ctx -> {

        try {

            JsonObject body =
                ctx.body().asJsonObject();

            String userId =
                body.getString("userId");

            mongo.findOne(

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

                null,

                attendanceResult -> {

                    if (

                        attendanceResult.succeeded()

                    ) {

                        JsonObject attendance =
                            attendanceResult.result();

                        if (

                            attendance == null

                        ) {

                            ctx.response()

                                .setStatusCode(404)

                                .end(
                                    "No Active Check-In Found"
                                );

                            return;

                        }

                       Date checkOutTime =
    new Date();
System.out.println(attendance);

Object checkInObj =
    attendance.getValue(
        "checkInTime"
    );

Date checkInTime;

if (checkInObj instanceof Long) {

    checkInTime =
        new Date((Long) checkInObj);

}
else if (checkInObj instanceof Integer) {

    checkInTime =
        new Date(
            ((Integer) checkInObj).longValue()
        );

}
else if (checkInObj instanceof Date) {

    checkInTime =
        (Date) checkInObj;

}
else if (checkInObj instanceof JsonObject) {

    JsonObject dateObject =
        (JsonObject) checkInObj;

    checkInTime =
        Date.from(
            java.time.Instant.parse(
                dateObject.getString("$date")
            )
        );

}
else {

    throw new RuntimeException(
        "Unknown checkInTime type: "
        + checkInObj.getClass()
    );

}

                        long durationMinutes =

    (checkOutTime.getTime()
     -
     checkInTime.getTime())

    / (1000 * 60);

                        boolean overdue =

                            durationMinutes > 60;

                        JsonObject query =

    new JsonObject()

        .put(
            "userId",
            userId
        )

        .put(
            "status",
            "CHECKED_IN"
        );

                        JsonObject update =

                            new JsonObject()

                                .put(
                                    "$set",

                                    new JsonObject()

                                        .put(
    "checkOutTime",
    new JsonObject()
        .put(
            "$date",
            checkOutTime.toInstant()
                .toString()
        )
)

                                        .put(
                                            "durationMinutes",
                                            durationMinutes
                                        )

                                        .put(
                                            "status",
                                            "CHECKED_OUT"
                                        )

                                        .put(
                                            "overdueStatus",
                                            overdue
                                        )

                                        .put(
    "updatedAt",
    new JsonObject()
        .put(
            "$date",
            checkOutTime.toInstant()
                .toString()
        )
)

                                );
                               

        

// ADD THESE HERE
System.out.println("QUERY = " + query);



                        mongo.updateCollection(

                            "attendance",

                            query,

                            update,

                            updateResult -> {

                                if (

                                    updateResult.succeeded()

                                ) {

                                    ctx.response()

                                        .putHeader(
                                            "content-type",
                                            "application/json"
                                        )

                                        .end(

                                            new JsonObject()

                                                .put(
                                                    "message",
                                                    "Check-Out Successful"
                                                )

                                                .put(
                                                    "durationMinutes",
                                                    durationMinutes
                                                )

                                                .put(
                                                    "overdueStatus",
                                                    overdue
                                                )

                                                .encode()

                                        );

                                }

                                else {

                                    updateResult.cause()

                                        .printStackTrace();
                                        System.out.println(
    updateResult.cause()
        .getMessage()
);

                                    ctx.response()

                                        .setStatusCode(500)

                                        .end(
                                            "Update Failed"
                                        );

                                }

                            }

                        );

                    }

                    else {

                        attendanceResult.cause()

                            .printStackTrace();

                        ctx.response()

                            .setStatusCode(500)

                            .end(
                                "Database Error"
                            );

                    }

                }

            );

        }

        catch (Exception e) {

            e.printStackTrace();

            ctx.response()

                .setStatusCode(500)

                .end(
                    "Checkout Failed"
                );

        }

    });

}
}


