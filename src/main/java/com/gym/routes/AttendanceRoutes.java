package com.gym.routes;

import com.gym.config.MongoConfig;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.mongo.MongoClient;
import io.vertx.ext.web.Router;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
                        JsonObject activeSubscription =
    user.getJsonObject(
        "activeSubscription"
    );

if (activeSubscription == null) {

    ctx.response()
        .putHeader(
            "content-type",
            "application/json"
        )
        .end(
            new JsonObject()
                .put("success", false)
                .put(
                    "message",
                    "No Active Subscription"
                )
                .encode()
        );

    return;
}

System.out.println(
    "PLAN NAME = "
    + activeSubscription.getString(
        "planName"
    )
);

String planName =
    activeSubscription.getString(
        "planName",
        ""
    );

boolean isMonthlyPlan =
    planName.equalsIgnoreCase(
        "Student Monthly"
    )
    ||
    planName.equalsIgnoreCase(
        "Staff Monthly"
    );
if (activeSubscription == null) {

    ctx.response()
        .putHeader(
            "content-type",
            "application/json"
        )
        .end(
            new JsonObject()
                .put("success", false)
                .put(
                    "message",
                    "No Active Subscription"
                )
                .encode()
        );

    return;
}
String subscriptionStatus =
    activeSubscription.getString(
        "subscriptionStatus"
    );

if (
    !"ACTIVE".equals(
        subscriptionStatus
    )
) {

    ctx.response()
        .putHeader(
            "content-type",
            "application/json"
        )
        .end(
            new JsonObject()
                .put("success", false)
                .put(
                    "message",
                    "Subscription Expired"
                )
                .encode()
        );

    return;
}



/* monthly plans only */

LocalDate today = LocalDate.now();

JsonObject installmentQuery =
    new JsonObject()
        .put("userId", userId)
        .put("installmentMonth", today.getMonthValue())
        .put("installmentYear", today.getYear());

mongo.findOne(
    "installments",
    installmentQuery,
    null,
    installmentResult -> {
if (!installmentResult.succeeded()) {

    ctx.response()

        .setStatusCode(500)

        .end("Database Error");

    return;
}   
        if (
            installmentResult.result()
            == null
        ) {

            ctx.response()
                .putHeader(
                    "content-type",
                    "application/json"
                )
                .end(
                    new JsonObject()
                        .put("success", false)
                        .put(
                            "message",
                            "Monthly Fee Pending"
                        )
                        .encode()
                );

            return;
        }

        JsonObject installment =
            installmentResult.result();

        Boolean gymAccess =
            installment.getBoolean(
                "gymAccess",
                false
            );

        if (!gymAccess) {

            ctx.response()
                .putHeader(
                    "content-type",
                    "application/json"
                )
                .end(
                    new JsonObject()
                        .put("success", false)
                        .put(
                            "message",
                            "Monthly Fee Pending"
                        )
                        .encode()
                );

            return;
        }

        mongo.find(

    "attendance",

    new JsonObject()
        .put("userId", userId),

    attendanceHistory -> {
        if (!attendanceHistory.succeeded()) {

    ctx.response()
        .setStatusCode(500)
        .end("Database Error");

    return;
}

        java.time.LocalDate todayDate =
            java.time.LocalDate.now();

        for (JsonObject visit : attendanceHistory.result()) {

            if (
                "CHECKED_OUT".equals(
                    visit.getString("status")
                )
            ) {

                Object checkInObj =
                    visit.getValue(
                        "checkInTime"
                    );

               if (!(checkInObj instanceof Long)) {
    continue;
}

Date visitDate =
    new Date((Long) checkInObj);

                java.time.LocalDate dbDate =
                    visitDate
                        .toInstant()
                        .atZone(
                            java.time.ZoneId.systemDefault()
                        )
                        .toLocalDate();

                if (
                    dbDate.equals(
                        todayDate
                    )
                ) {

                    ctx.response()
                        .putHeader(
                            "content-type",
                            "application/json"
                        )
                        .end(
                            new JsonObject()
                                .put("success", false)
                                .put(
                                    "message",
                                    "ALREADY USED GYM TODAY"
                                )
                                .encode()
                        );

                    return;
                }
            }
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
    checkInTime.getTime()
)

                                .put(
    "expectedOutTime",
    expectedOutTime.getTime()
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
    checkInTime.getTime()
)

                                .put(
    "updatedAt",
    checkInTime.getTime()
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
            .put("success", true)
            .put("message", "Check-In Successful")
            .put("userId", userId)
            .put("name", user.getString("name"))
            .put(
                "expectedOutTime",
                expectedOutTime.getTime()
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

} // END insertResult

); // END mongo.insert
} // END attendanceHistory

); // END attendance find
} // END installmentResult

); // END installments findOne
} // END if(userResult.succeeded())
          
                
                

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
        
System.out.println("CHECKOUT API HIT");
        try {

            JsonObject body =
                ctx.body().asJsonObject();

            String userId =
                body.getString("userId");
System.out.println("CHECKOUT USER = " + userId);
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

if (attendance == null) {

    ctx.response()
        .setStatusCode(404)
        .end("No Active Check-In Found");

    return;
}

String attendanceId =
    attendance.getString("_id");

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
    System.out.println(
    "DURATION = "
    + durationMinutes
);
if (durationMinutes < 0) {

    ctx.response()

        .putHeader(
            "content-type",
            "application/json"
        )

        .end(

            new JsonObject()

                .put(
                    "success",
                    false
                )

                .put(
                    "message",
                    "PLEASE WAIT BEFORE CHECKOUT"
                )

                .encode()

        );

    return;
}
                        boolean overdue =

                            durationMinutes > 60;

                      JsonObject query =
    new JsonObject()
        .put("_id", attendanceId);

                      JsonObject update =
    new JsonObject()
        .put("$set",
            new JsonObject()
                .put("checkOutTime", checkOutTime.getTime())
                .put("durationMinutes", durationMinutes)
                .put("status", "CHECKED_OUT")
                .put("overdueStatus", overdue)
                .put("updatedAt", checkOutTime.getTime())
        );
                               
                               

        

// ADD THESE HERE
System.out.println("QUERY = " + query);
System.out.println(
    "UPDATE = "
    + update.encodePrettily()
);


                        mongo.updateCollection(

                            "attendance",

                            query,

                            update,

                            updateResult -> {

                              if (updateResult.succeeded()) {

    System.out.println(
        "Matched = "
        + updateResult.result().getDocMatched()
    );

    System.out.println(
        "Modified = "
        + updateResult.result().getDocModified()
    );
                                    ctx.response()

                                        .putHeader(
                                            "content-type",
                                            "application/json"
                                        )

                                       .end(
    new JsonObject()
        .put("success", true)
        .put("message", "Check-Out Successful")
        .put("userId", userId)
        .put("name", attendance.getString("name"))
        .put("durationMinutes", durationMinutes)
        .put("overdueStatus", overdue)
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
  // =========================
// USER ATTENDANCE
// =========================

router.get("/user/attendance/:userId").handler(ctx -> {

    String userId =
        ctx.pathParam("userId");

    mongo.find(

        "attendance",

        new JsonObject()
            .put("userId", userId),

        result -> {

            if(result.succeeded()){

                List<JsonObject> records =
                    new ArrayList<>();

                SimpleDateFormat dateFormat =
                    new SimpleDateFormat(
                        "yyyy-MM-dd"
                    );

                SimpleDateFormat timeFormat =
                    new SimpleDateFormat(
                        "hh:mm a"
                    );

                for(JsonObject visit : result.result()){

                    Object checkInObj =
                        visit.getValue(
                            "checkInTime"
                        );

                    Object checkOutObj =
                        visit.getValue(
                            "checkOutTime"
                        );

                    Date checkInDate = null;
                    Date checkOutDate = null;

                    // CHECK-IN TIME

if(checkInObj instanceof Long){

    checkInDate =
        new Date((Long) checkInObj);

}
else if(checkInObj instanceof Integer){

    checkInDate =
        new Date(
            ((Integer)checkInObj)
                .longValue()
        );

}
else if(checkInObj instanceof JsonObject){

    JsonObject dateObj =
        (JsonObject) checkInObj;

    if(dateObj.containsKey("$date")){

        checkInDate =
            Date.from(
                java.time.Instant.parse(
                    dateObj.getString("$date")
                )
            );

    }

}


// CHECK-OUT TIME

if(checkOutObj instanceof Long){

    checkOutDate =
        new Date((Long) checkOutObj);

}
else if(checkOutObj instanceof Integer){

    checkOutDate =
        new Date(
            ((Integer)checkOutObj)
                .longValue()
        );

}
else if(checkOutObj instanceof JsonObject){

    JsonObject dateObj =
        (JsonObject) checkOutObj;

    if(dateObj.containsKey("$date")){

        checkOutDate =
            Date.from(
                java.time.Instant.parse(
                    dateObj.getString("$date")
                )
            );

    }

}
if(checkInDate == null){
    continue;
}

                    JsonObject record =
                        new JsonObject()

                            .put(
                                "date",
                                checkInDate != null
                                ? dateFormat.format(checkInDate)
                                : ""
                            )

                            .put(
                                "checkInTime",
                                checkInDate != null
                                ? timeFormat.format(checkInDate)
                                : ""
                            )

                            .put(
                                "checkOutTime",
                                checkOutDate != null
                                ? timeFormat.format(checkOutDate)
                                : ""
                            )

                            .put(
                                "durationMinutes",
                                visit.getLong(
                                    "durationMinutes",
                                    0L
                                )
                            );
System.out.println(
    "ATTENDANCE RECORD = "
    + record.encodePrettily()
);
                    records.add(record);

                }

                ctx.response()
                    .putHeader(
                        "content-type",
                        "application/json"
                    )
                    .end(
                        new JsonArray(records)
                            .encode()
                    );

            }

            else{

                ctx.response()
                    .setStatusCode(500)
                    .end("Failed");

            }

        }

    );

});
// =========================
// TODAY'S LIVE GYM ACTIVITY
// =========================

router.get("/attendance/today").handler(ctx -> {

    LocalDate today = LocalDate.now();

    JsonObject query = new JsonObject();

    mongo.find("attendance", query, result -> {

        if (result.succeeded()) {

            JsonArray todayAttendance = new JsonArray();

            for (JsonObject record : result.result()) {

                Object checkInObj = record.getValue("checkInTime");

                Date checkInDate = null;

                if (checkInObj instanceof Long) {

                    checkInDate = new Date((Long) checkInObj);

                } else if (checkInObj instanceof Integer) {

                    checkInDate = new Date(((Integer) checkInObj).longValue());

                } else if (checkInObj instanceof JsonObject) {

                    JsonObject dateObj = (JsonObject) checkInObj;

                    if (dateObj.containsKey("$date")) {

                        checkInDate = Date.from(
                                java.time.Instant.parse(
                                        dateObj.getString("$date")
                                )
                        );

                    }

                }

                if (checkInDate == null) {
                    continue;
                }

                LocalDate attendanceDate =
                        checkInDate.toInstant()
                                .atZone(java.time.ZoneId.systemDefault())
                                .toLocalDate();

                if (attendanceDate.equals(today)) {

                    todayAttendance.add(record);

                }

            }

            ctx.response()
                    .putHeader("content-type", "application/json")
                    .end(todayAttendance.encode());

        }

        else {

            ctx.response()
                    .setStatusCode(500)
                    .end("Failed");

        }

    });

});

}


}

