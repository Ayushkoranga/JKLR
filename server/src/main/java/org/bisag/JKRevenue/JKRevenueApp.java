package org.bisag.JKRevenue;

import org.bisag.JKRevenue.utils.Console;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@SpringBootApplication
public class JKRevenueApp extends SpringBootServletInitializer {

	@Autowired
	private Console console;

	@Autowired
	private RedisConnectionFactory redisConnectionFactory;

	public static void main(String[] args) {
		SpringApplication.run(JKRevenueApp.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void onReady() {
		console.log("[STARTED] JK-Revenue Server is running");
		// Redis status check
		try {
			String ping = redisConnectionFactory.getConnection().ping();
			if ("PONG".equalsIgnoreCase(ping)) {
				console.log("[STARTED] Redis Server is running");
			} else {
				console.log("[UNEXPECTED] Redis Server is having unexpected ping response");
			}
		} catch (Exception e) {
			console.log("[NOT STARTED] Redis Server is not running");
		}
	}

}
