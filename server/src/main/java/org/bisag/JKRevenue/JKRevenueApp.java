package org.bisag.JKRevenue;

import org.bisag.JKRevenue.utils.Console;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PreDestroy;

@EnableAsync
@Configuration
@SpringBootApplication
public class JKRevenueApp extends SpringBootServletInitializer {

	// ANSI Colors
	private static final String RESET = "\u001B[0m";
	private static final String GREEN = "\u001B[32m";
	private static final String RED = "\u001B[31m";
	private static final String YELLOW = "\u001B[33m";
	private static final String BLUE = "\u001B[34m";
	private static final String MAGENTA = "\u001B[35m";

	@Autowired
	private RedisConnectionFactory redisConnectionFactory;

	private final long startTime = System.currentTimeMillis();

	public static void main(String[] args) {
		SpringApplication.run(JKRevenueApp.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void onReady() {
		logTomcatInfo();
		logServerInfo();
		logRedisInfo();
		logServerMetaInfo();
	}

	private void logTomcatInfo() {
		try {
			var info = org.apache.catalina.util.ServerInfo.getServerInfo().replace("/", " : ");
			System.out.println(GREEN + "[TOMCAT] Runtime " + info + RESET);
		} catch (Throwable t) {
			System.out.println(RED + "[TOMCAT] Not running on Tomcat or unable to detect version" + RESET);
		}
	}

	private void logServerInfo() {
		System.out.println(GREEN + "[STARTED] JK-Revenue Server is running" + RESET);
	}

	private void logRedisInfo() {
		try (var connection = redisConnectionFactory.getConnection()) {
			var ping = connection.ping();
			var pingOutput = "PONG".equalsIgnoreCase(ping) ? (GREEN + "[STARTED] Redis Server is running" + RESET)
					: (YELLOW + "[UNEXPECTED] Redis Server is having unexpected ping response" + RESET);
			System.out.println(pingOutput);
		} catch (Exception e) {
			System.out.println(RED + "[NOT STARTED] Redis Server is not running" + RESET);
		}
	}

	private void logServerMetaInfo() {
		long duration = System.currentTimeMillis() - startTime;
		System.out.println(
				YELLOW + "[META] Server started in: " + duration + " ms" +
						" | Runtime OS: " + System.getProperty("os.name") + " " + System.getProperty("os.version")
						+ RESET);
	}

	@PreDestroy
	public void onShutdown() {
		System.out.println(MAGENTA + "[SHUTDOWN] JK-Revenue Server is shutting down..." + RESET);
	}
}
