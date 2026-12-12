package com.app.ai.logs.service;

import org.springframework.stereotype.Service;

import com.app.ai.logs.LogRevieResponse;


public interface LogReviewService {
	public LogRevieResponse analyzeLogs(String logs);

}
