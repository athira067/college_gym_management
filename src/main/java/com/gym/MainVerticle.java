package com.gym;

import com.gym.routes.AuthRoutes;

import com.gym.config.MongoConfig;
import com.gym.routes.UserRoutes;
import io.vertx.core.AbstractVerticle;

import io.vertx.core.Promise;

import io.vertx.ext.web.Router;

import io.vertx.ext.web.handler.BodyHandler;
import com.gym.routes.AttendanceRoutes;

import io.vertx.ext.web.handler.CorsHandler;

import io.vertx.core.http.HttpMethod;

import io.vertx.redis.client.Redis;

import io.vertx.redis.client.RedisAPI;

import io.vertx.redis.client.RedisOptions;

public class MainVerticle extends AbstractVerticle {

    // Redis API Object
    private RedisAPI redisAPI;

    @Override
    public void start(Promise<Void> promise) {

        // =========================
        // CREATE ROUTER
        // =========================

        Router router = Router.router(vertx);

        // =========================
        // ENABLE BODY HANDLER
        // =========================

        router.route().handler(

            BodyHandler.create()

        );

        // =========================
        // ENABLE CORS
        // =========================

        router.route().handler(

            CorsHandler.create("*")

                .allowedMethod(HttpMethod.GET)

                .allowedMethod(HttpMethod.POST)

                .allowedMethod(HttpMethod.PUT)

                .allowedMethod(HttpMethod.DELETE)

                .allowedHeader("Content-Type")

        );

        // =========================
        // CONNECT REDIS
        // =========================

        Redis redisClient = Redis.createClient(

            vertx,

            new RedisOptions()

                .setConnectionString(

                    "redis://localhost:6379"

                )

        );

        // Create Redis API
        redisAPI = RedisAPI.api(redisClient);

        System.out.println(

            "Redis Connected Successfully"

        );

        // =========================
        // CONNECT MONGODB
        // =========================

        MongoConfig.initialize(vertx);

        // =========================
        // REGISTER ROUTES
        // =========================

        AuthRoutes.configure(
vertx,
    router,

    redisAPI

);
        AttendanceRoutes.configure(
    router
);
UserRoutes.configure(
    router
);
        // =========================
        // TEST ROUTE
        // =========================

        router.get("/").handler(ctx -> {

            ctx.response()

                .putHeader(

                    "content-type",

                    "text/plain"

                )

                .end(

                    "Gym Management Backend Running"

                );

        });

        // =========================
        // START SERVER
        // =========================

        vertx.createHttpServer()

            .requestHandler(router)

            .listen(8080)

            .onSuccess(server -> {

                System.out.println(

                    "Server started on port 8080"

                );

                promise.complete();

            })

            .onFailure(error -> {

                System.out.println(

                    "Failed to start server"

                );

                error.printStackTrace();

                promise.fail(error);

            });

    }

}