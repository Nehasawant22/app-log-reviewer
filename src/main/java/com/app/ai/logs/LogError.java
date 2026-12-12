package com.app.ai.logs;

import java.util.List;

public record LogError(
		String timestamp,
		String serviceName,
		String errorType,
		Integer lineNumeber,
		Integer occuranceCount,
		String severity,
		String confidence,
		String rootCause,
		List<String> possibleReasons,
		String suggestedFix) {

}
