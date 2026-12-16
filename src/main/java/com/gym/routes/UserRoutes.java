package com.gym.routes;

import com.gym.config.MongoConfig;

import io.vertx.core.json.JsonObject;
import io.vertx.ext.mongo.MongoClient;
import io.vertx.ext.web.Router;
import io.vertx.core.json.JsonArray;
import java.util.HashMap;
import java.util.Map;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.time.LocalDate;
import java.time.ZoneId;
public class UserRoutes {

    public static void configure(
        Router router
    ) {


        MongoClient mongo =
            MongoConfig.getMongoClient();

        router.get(
            "/user/dashboard/:email"
        ).handler(ctx -> {

            String email =
                ctx.pathParam("email");

            mongo.findOne(

                "users",

                new JsonObject()
                    .put("email", email),

                null,

                result -> {

                    if (
                        result.succeeded()
                    ) {

                        JsonObject user =
                            result.result();
                            
                        if (
                            user == null
                        ) {

                            ctx.response()

                                .setStatusCode(404)

                                .end(
                                    "User Not Found"
                                );

                            return;

                        }
JsonObject activeSubscription =
                user.getJsonObject(
                    "activeSubscription"
                );
                        ctx.response()

                            .putHeader(
                                "content-type",
                                "application/json"
                            )

                            .end(

                                new JsonObject()

                                    .put(
                                        "name",
                                        user.getString(
                                            "name"
                                        )
                                    )

                                    .put(
                                        "activeSubscription",
                                        user.getJsonObject(
                                            "activeSubscription"
                                        )
                                    )

                                    .encode()

                            );

                    }

                    else {

                        result.cause()
                            .printStackTrace();

                        ctx.response()

                            .setStatusCode(500)

                            .end(
                                "Database Error"
                            );

                    }

                }

            );

        });
        router.get(
    "/trainer/member/:email"
).handler(ctx -> {

    String email =
        ctx.pathParam("email");

    mongo.findOne(

        "users",

        new JsonObject()
            .put("email", email),

        null,

        result -> {

            if (result.succeeded()) {

                JsonObject user =
                    result.result();

                if (user == null) {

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

                            .put(
                                "userId",
                                user.getString("userId")
                            )

                            .encode()

                    );

            }

            else {

                result.cause()
                    .printStackTrace();

                ctx.response()

                    .setStatusCode(500)

                    .end("Database Error");

            }

        }

    );

});
router.post("/trainer/cash-subscription").handler(ctx -> {
System.out.println(
    "CASH SUBSCRIPTION API HIT"
);
    JsonObject body =
        ctx.body().asJsonObject();

    String email =
        body.getString("email");

    String planName =
        body.getString("planName");
        System.out.println(
    "PLAN RECEIVED = [" + planName + "]"
);
if(planName.equals("Monthly Renewal")){

    mongo.findOne(

        "users",

        new JsonObject()
            .put("email", email),

        null,

        userResult -> {

            if(userResult.succeeded()){

                JsonObject user =
                    userResult.result();

                if(user == null){

                    ctx.response()
                        .setStatusCode(404)
                        .end("User Not Found");

                    return;
                }

                JsonObject activeSubscription =
                    user.getJsonObject(
                        "activeSubscription"
                    );

                if(activeSubscription == null){

                    ctx.response()
                        .setStatusCode(400)
                        .end(
                            "No Active Subscription"
                        );

                    return;
                }
                String subscriptionId =
    activeSubscription.getString(
        "subscriptionId"
    );

JsonObject installment =
    new JsonObject()

        .put(
            "userId",
            user.getString("userId")
        )

        .put(
            "subscriptionId",
            subscriptionId
        )

        .put(
            "installmentMonth",
            LocalDate.now().getMonthValue()
        )

        .put(
            "installmentYear",
            LocalDate.now().getYear()
        )

        .put(
            "amount",
            activeSubscription.getInteger(
                "subscriptionFee",
                600
            )
        )

        .put(
            "dueDate",
            Instant.now().toString()
        )

        .put(
            "installmentStatus",
            "PAID"
        )

        .put(
            "gymAccess",
            true
        )

        .put(
            "createdAt",
            Instant.now().toString()
        );
        

                mongo.insert(

    "installments",

    installment,

    insertResult -> {

        if(insertResult.succeeded()){

            ctx.response()

                .putHeader(
                    "content-type",
                    "application/json"
                )

                .end(

                    new JsonObject()

                        .put(
                            "message",
                            "Monthly Renewal Paid"
                        )

                        .encode()

                );

        }

        else{

            insertResult.cause()
                .printStackTrace();

            ctx.response()

                .setStatusCode(500)

                .end(
                    "Installment Save Failed"
                );

        }

    }

);

            }

        }

    );

    return;
}
    System.out.println(
        "EMAIL = " + email
    );

    System.out.println(
        "PLAN NAME = " + planName
    );
    System.out.println(
    "SEARCHING PLAN = " + planName
);

    mongo.findOne(

    "users",

    new JsonObject()
        .put("email", email),

    null,

    result -> {

        if(result.succeeded()){

            JsonObject user =
                result.result();

            if(user == null){

                ctx.response()

                    .setStatusCode(404)

                    .end("User Not Found");

                return;
            }
JsonObject activeSubscription =
    user.getJsonObject(
        "activeSubscription"
    );
    

/*
 * If user already has a subscription,
 * check whether it is still active.
 */
if(activeSubscription != null){
System.out.println(
    "ACTIVE SUB FOUND"
);
    String status =
        activeSubscription.getString(
            "subscriptionStatus",
            ""
        );

    String endDateString =
        activeSubscription.getString(
            "endDate",
            ""
        );
        System.out.println(
    "END DATE = "
    + endDateString
);

System.out.println(
    "STATUS = "
    + status
);

    System.out.println(
        "ACTIVE SUB = "
        + activeSubscription.encodePrettily()
    );

   try {

    Instant expiryDate =
        Instant.parse(endDateString);

    System.out.println(
        "EXPIRY DATE = "
        + expiryDate
    );

    System.out.println(
        "NOW = "
        + Instant.now()
    );

    String currentPlan =
    activeSubscription.getString(
        "planName",
        ""
    );

if (
    "ACTIVE".equalsIgnoreCase(status)
    &&
    expiryDate.isAfter(
        Instant.now()
    )
) {

    boolean yearlyMember =
        currentPlan.equals("1 Year Plan")
        ||
        currentPlan.equals("2 Year Plan")
        ||
        currentPlan.equals("3 Year Plan");

    boolean renewalSelected =
        planName.equals("Monthly Renewal");

    if (!(yearlyMember && renewalSelected)) {

        System.out.println(
            "BLOCKING USER - ACTIVE PLAN FOUND"
        );

        ctx.response()
            .setStatusCode(400)
            .end(
                "User already has an active subscription"
            );

        return;
    }

    System.out.println(
        "MONTHLY RENEWAL ALLOWED"
    );
}

}
catch(Exception e){

    System.out.println(
        "DATE PARSE FAILED"
    );

    e.printStackTrace();
}

}
System.out.println(
    "USER ALLOWED TO BUY PLAN"
);

           mongo.findOne(

    "subscription_plans",

    new JsonObject()
        .put("planName", planName),

    null,

    planResult -> {

        if(planResult.succeeded()){
System.out.println(
    "PLAN QUERY SUCCESS"
);
            JsonObject plan =
                planResult.result();
                System.out.println(
    "PLAN FROM DB = "
    + plan
);
System.out.println(
    "PLAN NAME RECEIVED = "
    + planName
);
System.out.println(
    "PLAN RESULT = " + plan
);
            if(plan == null){

                ctx.response()
                    .setStatusCode(404)
                    .end("Plan Not Found");

                return;
            }

            String subscriptionId =
                "SUB" + System.currentTimeMillis();
System.out.println(
    "CREATING SUBSCRIPTION"
);
            String startDate =
                Instant.now().toString();

           String endDate =
    LocalDate.now()

        .plusMonths(
            plan.getInteger(
                "durationMonths",
                1
            )
        )

        .atStartOfDay(
            ZoneId.systemDefault()
        )

        .toInstant()

        .toString();

           JsonObject newSubscription =
    new JsonObject()

        .put(
            "subscriptionId",
            subscriptionId
        )

        .put(
            "planName",
            plan.getString("planName")
        )

        .put(
            "registrationFee",
            plan.getInteger(
                "registrationFee",
                0
            )
        )

        .put(
            "subscriptionFee",
            plan.getInteger(
                "monthlyFee",
                0
            )
        )

        .put(
            "durationMonths",
            plan.getInteger(
                "durationMonths",
                0
            )
        )

        .put(
            "startDate",
            startDate
        )

        .put(
            "endDate",
            endDate
        )

        .put(
            "subscriptionStatus",
            "ACTIVE"
        );
System.out.println(
    "UPDATING USER RECORD"
);

System.out.println(
    newSubscription.encodePrettily()
);
boolean isMonthlyRenewal =
    planName.equals("Monthly Renewal");
    JsonObject updateFields =
    new JsonObject()

        .put(
            "status",
            "ACTIVE"
        )

        .put(
            "updatedAt",
            Instant.now().toString()
        );
        if (!isMonthlyRenewal) {

    updateFields.put(
        "activeSubscription",
        newSubscription
    );
if (
        user.getString("createdAt") == null
    ) {
    updateFields.put(
        "createdAt",
        Instant.now().toString()
    );
}
        }
            mongo.updateCollection(
                

                "users",

                new JsonObject()
                    .put(
                        "email",
                        email
                    ),

new JsonObject()
    .put(
        "$set",
        updateFields
    ),

                updateResult -> {

                    if(updateResult.succeeded()){

                        ctx.response()

                            .putHeader(
                                "content-type",
                                "application/json"
                            )

                            .end(

                                new JsonObject()

                                    .put(
                                        "message",
                                        "Subscription Updated"
                                    )

                                    .encode()

                            );

                    }

                    else{

                        updateResult.cause()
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

        else{

            planResult.cause()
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

        else{

            result.cause()
                .printStackTrace();

            ctx.response()

                .setStatusCode(500)

                .end("Database Error");

        }

    }

);

});
router.post("/subscription/add").handler(ctx -> {

    JsonObject body =
        ctx.body().asJsonObject();

    String userId =
        body.getString("userId");

    String planId =
        body.getString("planId");

    System.out.println(
        "ADD SUBSCRIPTION API HIT"
    );

    mongo.findOne(

        "subscription_plans",

        new JsonObject()
            .put("planId", planId),

        null,

        planResult -> {

            if(planResult.succeeded()){

                JsonObject plan =
                    planResult.result();

                if(plan == null){

                    ctx.response()
                        .setStatusCode(404)
                        .end("Plan Not Found");

                    return;
                }

                String subscriptionId =
                    "SUB" +
                    System.currentTimeMillis();

               String startDate =
    Instant.now().toString();

String endDate =
    LocalDate.now()

        .plusMonths(
            plan.getInteger(
                "durationMonths",
                1
            )
        )

        .atStartOfDay(
            ZoneId.systemDefault()
        )

        .toInstant()

        .toString();

                JsonObject activeSubscription =
                    new JsonObject()

                        .put(
                            "subscriptionId",
                            subscriptionId
                        )

                        .put(
                            "planName",
                            plan.getString(
                                "planName"
                            )
                        )

                        .put(
                            "startDate",
                            startDate
                        )

                        .put(
                            "endDate",
                            endDate
                        )

                        .put(
                            "subscriptionStatus",
                            "ACTIVE"
                        );
System.out.println(
    "FINAL SUBSCRIPTION = "
    + activeSubscription.encodePrettily()
);

                mongo.updateCollection(
                    

                    "users",

                    new JsonObject()
                        .put(
                            "userId",
                            userId
                        ),

                    new JsonObject()
                        .put(
                            "$set",
                            new JsonObject()
                                .put(
                                    "activeSubscription",
                                    activeSubscription
                                )
                        ),

                    updateResult -> {

                        if(updateResult.succeeded()){

                            ctx.response()

                                .putHeader(
                                    "content-type",
                                    "application/json"
                                )

                                .end(
                                    new JsonObject()

                                        .put(
                                            "message",
                                            "Subscription Added"
                                        )

                                        .encode()
                                );

                        }

                        else{

                            ctx.response()
                                .setStatusCode(500)
                                .end(
                                    "Database Error"
                                );

                        }

                    }

                );

            }

            else{

                ctx.response()
                    .setStatusCode(500)
                    .end(
                        "Database Error"
                    );

            }

        }

    );

});

router.get("/trainer/plans").handler(ctx -> {

    mongo.find(

        "subscription_plans",

        new JsonObject()

            .put(
                "status",
                "ACTIVE"
            ),

        result -> {

           if(result.succeeded()){

    mongo.find(

        "users",

        new JsonObject(),

        usersResult -> {

            if(usersResult.succeeded()){

                Map<String,Integer> planCount =
                    new HashMap<>();

                for(
                    JsonObject user :
                    usersResult.result()
                ){

                    JsonObject activeSub =
                        user.getJsonObject(
                            "activeSubscription"
                        );

                    if(activeSub != null){

                        String planName =
                            activeSub.getString(
                                "planName"
                            );

                        if(planName != null){

                            planCount.put(

                                planName,

                                planCount.getOrDefault(
                                    planName,
                                    0
                                ) + 1

                            );

                        }

                    }

                }

                String popularPlan = null;
                int maxCount = 0;

                for(
                    Map.Entry<String,Integer> entry :
                    planCount.entrySet()
                ){

                    if(
                        entry.getValue()
                        > maxCount
                    ){

                        maxCount =
                            entry.getValue();

                        popularPlan =
                            entry.getKey();

                    }

                }

                JsonArray plans =
                    new JsonArray();

                for(
                    JsonObject plan :
                    result.result()
                ){

                boolean isPopular =
    plan.getString("planName")
        .equals(popularPlan);

plan.put(
    "isPopular",
    isPopular
);

plans.add(plan);

/* ADD THIS BELOW */

if(
    plan.getString("planName").equals("1 Year Plan")
    ||
    plan.getString("planName").equals("2 Year Plan")
    ||
    plan.getString("planName").equals("3 Year Plan")
){

    JsonObject renewalPlan =
        new JsonObject()

            .put(
                "planName",
                "Monthly Renewal"
            )

            .put(
                "planCategory",
                "MONTHLY"
            )

            .put(
                "monthlyFee",
                plan.getInteger(
                    "monthlyFee"
                )
            )

            .put(
                "applicableFor",
                "SUBSCRIBER"
            );

    plans.add(
        renewalPlan
    );
}

                }

                ctx.response()

                    .putHeader(
                        "content-type",
                        "application/json"
                    )

                    .end(
                        plans.encode()
                    );

            }

            else{

                usersResult.cause()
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


            else{

                result.cause()
                    .printStackTrace();

                ctx.response()

                    .setStatusCode(500)

                    .end("Database Error");

            }

        }

    );

});

router.post("/subscription/review").handler(ctx -> {
    System.out.println(
    "SUBSCRIPTION REVIEW API HIT"
);

    JsonObject body =
        ctx.body().asJsonObject();

   String planName =
    body.getString("planName");



String userId =
    body.getString("userId");
     System.out.println(
        "PLAN NAME = " + planName
    );

    System.out.println(
        "USER ID = " + userId
    );
    if(
    "Monthly Renewal".equals(planName)
){

    mongo.findOne(

        "users",

        new JsonObject()
            .put("userId", userId),

        null,

        userResult -> {

            if(userResult.succeeded()){

                JsonObject user =
                    userResult.result();

                JsonObject activeSubscription =
                    user.getJsonObject(
                        "activeSubscription"
                    );

                int monthlyFee =
                    activeSubscription.getInteger(
                        "subscriptionFee",
                        0
                    );

                JsonObject response =
    new JsonObject()

        .put(
            "planName",
            "Monthly Renewal"
        )

        .put(
            "planCategory",
            "MONTHLY"
        )

        .put(
            "registrationFee",
            0
        )

        .put(
            "monthlyFee",
            monthlyFee
        )

        .put(
            "totalAmount",
            monthlyFee
        );
System.out.println(
    "REVIEW RESPONSE = "
    + response.encodePrettily()
);

                ctx.response()

                    .putHeader(
                        "content-type",
                        "application/json"
                    )

                    .end(
                        response.encode()
                    );

            }

            else{

                ctx.response()

                    .setStatusCode(500)

                    .end(
                        "Database Error"
                    );

            }

        }

    );

    return;
}

    mongo.findOne(

        "subscription_plans",

        new JsonObject()
            .put("planName", planName),

        null,

        result -> {

            if(result.succeeded()){

                JsonObject plan =
                    result.result();

                if(plan == null){

                    ctx.response()

                        .setStatusCode(404)

                        .end("Plan Not Found");

                    return;
                }

                int registrationFee =
                    plan.getInteger(
                        "registrationFee",
                        0
                    );

                int monthlyFee =
                    plan.getInteger(
                        "monthlyFee",
                        0
                    );

                int totalAmount;

                if(
                    "YEARLY".equals(
                        plan.getString(
                            "subscriptionType"
                        )
                    )
                ){

                    totalAmount =
                        registrationFee
                        +
                        monthlyFee;

                }

                else{

                    totalAmount =
                        monthlyFee;

                }

                JsonObject response =
                    new JsonObject()

                        .put(
                            "planName",
                            planName
                        )
                        .put(
    "planCategory",
    plan.getString("planCategory")
)

                        .put(
                            "registrationFee",
                            registrationFee
                        )

                        .put(
                            "monthlyFee",
                            monthlyFee
                        )
                        

                        .put(
                            "totalAmount",
                            totalAmount
                        );


                ctx.response()

                    .putHeader(
                        "content-type",
                        "application/json"
                    )

                    .end(
                        response.encode()
                    );

            }

            else{

                result.cause()
                    .printStackTrace();

                ctx.response()

                    .setStatusCode(500)

                    .end("Database Error");

            }

        }

    );

});
router.get("/admin/total-members").handler(ctx -> {

    mongo.count(

        "users",

        new JsonObject(),

        result -> {

            if(result.succeeded()){

                ctx.response()

                    .putHeader(
                        "content-type",
                        "application/json"
                    )

                    .end(

                        new JsonObject()

                            .put(
                                "totalMembers",
                                result.result()
                            )

                            .encode()

                    );

            }

            else{

                result.cause()
                    .printStackTrace();

                ctx.response()

                    .setStatusCode(500)

                    .end("Database Error");

            }

        }

    );

});
router.get("/admin/active-subscriptions").handler(ctx -> {

    mongo.count(

        "users",

        new JsonObject()
            .put(
                "activeSubscription.subscriptionStatus",
                "ACTIVE"
            ),

        result -> {

            if(result.succeeded()){

                ctx.response()

                    .putHeader(
                        "content-type",
                        "application/json"
                    )

                    .end(

                        new JsonObject()

                            .put(
                                "activeSubscriptions",
                                result.result()
                            )

                            .encode()

                    );

            }

            else{

                result.cause().printStackTrace();

                ctx.response()

                    .setStatusCode(500)

                    .end("Database Error");

            }

        }

    );

});

}
private static int getPlanAmount(
    String plan
){
    switch(plan){

        case "1 Year":
            return 700;

        case "2 Year":
            return 1000;

        case "3 Year":
            return 1500;

        default:
            return 700;
    }
}

private static int getDuration(
    String plan
){
    switch(plan){

        case "1 Year":
            return 12;

        case "2 Year":
            return 24;

        case "3 Year":
            return 36;

        default:
            return 12;
    }
    
}

}

