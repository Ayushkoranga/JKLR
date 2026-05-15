package org.bisag.JKRevenue;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.services.ElasticService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.event.EventListener;
import org.springframework.data.elasticsearch.aot.SpringDataElasticsearchRuntimeHints;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.scheduling.annotation.EnableAsync;

import co.elastic.clients.elasticsearch.ElasticsearchClient;

import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PreDestroy;

@EnableAsync
@Configuration
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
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

	@Autowired
	private ElasticsearchClient elasticsearchClient;

	@Autowired
	private ElasticService elasticService;

	private final long startTime = System.currentTimeMillis();

	public static void main(String[] args) {
		SpringApplication.run(JKRevenueApp.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void onReady() {
		logTomcatInfo();
		logServerInfo();
		logRedisInfo();
		logElasticSearchInfo();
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

	private void logElasticSearchInfo() {
		try {
			// 1️⃣ Ping (new Java client)
			var pingResponse = elasticsearchClient.ping();

			if (!pingResponse.value()) {
				System.out.println(YELLOW + "[UNEXPECTED] Elasticsearch ping returned false" + RESET);
				return;
			}

			// 2️⃣ Cluster info
			var info = elasticsearchClient.info();

			System.out.println(GREEN +
					"[STARTED] Elasticsearch Server is running\n" +
					"          Cluster   : " + info.clusterName() + "\n" +
					"          Node      : " + info.name() + "\n" +
					"          Version   : " + info.version().number() +
					" (" + info.version().buildType() + ")\n" +
					"          ClusterID : " + info.clusterUuid()
					+ RESET);

			// long total = elasticService.countDocuments("pg-view-khasra-with-totals");
			// System.out.println("Total docs in Elasticsearch: " + total);

			// // Search top 10 documents
			// List<Map> docs = elasticService.searchDocuments("pg-view-khasra-with-totals",
			// null, Map.class, 10);
			// docs.forEach(System.out::println);
			// System.out.println(elasticService.sampleSQL());

		} catch (Exception e) {
			System.out.println(RED + "[NOT STARTED] Elasticsearch Server is not running" + RESET);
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
