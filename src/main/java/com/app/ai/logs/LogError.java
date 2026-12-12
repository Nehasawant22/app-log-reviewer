package com.app.ai.logs;

import java.util.List;

public record LogError(
		String errorType,
		String severity,
		String rootCause,
		List<String> possibleReasons,
		String suggestedFix) {

}
