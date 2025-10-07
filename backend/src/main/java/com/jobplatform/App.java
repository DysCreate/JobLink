package com.jobplatform;

import com.jobplatform.controller.AuthController;
import com.jobplatform.controller.JobController;
import com.jobplatform.dto.ErrorResponse;
import com.jobplatform.util.HibernateUtil;
import com.jobplatform.util.JWTUtil;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.security.RouteRole;
import io.javalin.json.JavalinJackson;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.util.Set;

public class App {
    public static void main(String[] args) {
        // Initialize Hibernate
        HibernateUtil.getSessionFactory();

        AuthController authController = new AuthController();
        JobController jobController = new JobController();

        Javalin app = Javalin.create(config -> {
            // Configure Jackson to handle Java Time (LocalDateTime)
            ObjectMapper mapper = new ObjectMapper()
                    .registerModule(new JavaTimeModule())
                    .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            JavalinJackson javalinJackson = new JavalinJackson(mapper);
            config.jsonMapper(javalinJackson);
            // Enable CORS for all origins
            config.plugins.enableCors(cors -> {
                cors.add(it -> {
                    it.anyHost();
                });
            });

            // Configure access manager for JWT authentication
            config.accessManager((handler, ctx, routeRoles) -> {
                if (routeRoles.contains(Role.AUTHENTICATED)) {
                    String authHeader = ctx.header("Authorization");

                    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                        ctx.status(401).json(new ErrorResponse("UNAUTHORIZED", "Missing or invalid authorization token"));
                        return;
                    }

                    try {
                        String token = authHeader.substring(7);
                        Long userId = JWTUtil.getUserIdFromToken(token);
                        String role = JWTUtil.getRoleFromToken(token);

                        // Set user attributes in context
                        ctx.attribute("userId", userId);
                        ctx.attribute("role", role);

                        handler.handle(ctx);
                    } catch (Exception e) {
                        ctx.status(401).json(new ErrorResponse("UNAUTHORIZED", "Invalid or expired token"));
                    }
                } else {
                    handler.handle(ctx);
                }
            });
        }).start(7070);

        // Exception handlers
        app.exception(Exception.class, (e, ctx) -> {
            e.printStackTrace();
            ctx.status(500).json(new ErrorResponse("SERVER_ERROR", "An unexpected error occurred"));
        });

        // Health check endpoint
        app.get("/api/health", ctx -> ctx.result("OK"));

        // Auth routes (public)
        app.post("/api/auth/register", authController::register);
        app.post("/api/auth/login", authController::login);

        // Job routes
        app.get("/api/jobs", jobController::getAllJobs); // Public
        app.get("/api/jobs/", jobController::getAllJobs); // Public (trailing slash)
        app.get("/api/jobs/{id}", jobController::getJobById); // Public
        app.get("/api/jobs/{id}/", jobController::getJobById); // Public (trailing slash)
        app.post("/api/jobs", jobController::createJob, Role.AUTHENTICATED); // Protected
        app.put("/api/jobs/{id}/assign", jobController::assignJob, Role.AUTHENTICATED); // Protected
        app.get("/api/users/{id}/jobs", jobController::getUserJobs, Role.AUTHENTICATED); // Protected
        app.get("/api/jobs/{id}/applicants", jobController::getJobApplicants, Role.AUTHENTICATED); // Protected
        app.delete("/api/jobs/{id}", jobController::deleteJob, Role.AUTHENTICATED); // Protected
        app.delete("/api/jobs/{id}/", jobController::deleteJob, Role.AUTHENTICATED); // Protected (trailing slash)

        System.out.println("Server started on http://localhost:7070");

        // Shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            app.stop();
            HibernateUtil.shutdown();
            System.out.println("Server stopped");
        }));
    }

    enum Role implements RouteRole {
        AUTHENTICATED
    }
}
