package com.ssafy.fintech.domain.report.infrastructure;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.ssafy.fintech.domain.report.repository.ReportRedisRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReportQueueConsumer implements ApplicationRunner {

	private final ReportRedisRepository reportRedisRepository;
	private final ReportResultHandler reportResultHandler;

	private volatile boolean running = false;
	private Thread successThread;
	private Thread failedThread;

	@Override
	public void run(ApplicationArguments args) {
		running = true;

		successThread = new Thread(this::consumeSuccessQueue, "report-success-consumer");
		successThread.setDaemon(true);
		successThread.start();

		failedThread = new Thread(this::consumeFailedQueue, "report-failed-consumer");
		failedThread.setDaemon(true);
		failedThread.start();
	}

	@EventListener(ContextClosedEvent.class)
	public void onContextClosed() {
		running = false;
		if (successThread != null) {
			successThread.interrupt();
		}
		if (failedThread != null) {
			failedThread.interrupt();
		}
		log.info("[ReportQueueConsumer] 큐 컨슈머 스레드 종료");
	}

	private void consumeSuccessQueue() {
		while (running && !Thread.currentThread().isInterrupted()) {
			try {
				String message = reportRedisRepository.popFromSuccessQueue();
				if (message == null) {
					continue;
				}
				reportResultHandler.handleSuccess(message);
			} catch (Exception e) {
				if (!running) {
					break;
				}
				log.error("[ReportQueueConsumer] SUCCESS_QUEUE 처리 중 오류 발생", e);
			}
		}
	}

	private void consumeFailedQueue() {
		while (running && !Thread.currentThread().isInterrupted()) {
			try {
				String message = reportRedisRepository.popFromFailedQueue();
				if (message == null) {
					continue;
				}
				reportResultHandler.handleFailed(message);
			} catch (Exception e) {
				if (!running) {
					break;
				}
				log.error("[ReportQueueConsumer] FAILED_QUEUE 처리 중 오류 발생", e);
			}
		}
	}
}
