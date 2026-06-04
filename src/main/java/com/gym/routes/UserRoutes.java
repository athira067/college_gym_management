package com.gym.routes;

import com.gym.config.MongoConfig;

import io.vertx.core.json.JsonObject;
import io.vertx.ext.mongo.MongoClient;
import io.vertx.ext.web.Router;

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

    }

}