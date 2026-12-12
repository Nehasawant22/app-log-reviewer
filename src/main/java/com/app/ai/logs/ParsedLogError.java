package com.app.ai.logs;

public record ParsedLogError(
		String timeStamp,
		String serviceName,
		String errorType,
		Integer lineNumber,
		Integer occuranceCount,
		String logDetails) {

}
