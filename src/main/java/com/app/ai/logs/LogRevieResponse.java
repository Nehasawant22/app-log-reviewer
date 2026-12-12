package com.app.ai.logs;

import java.util.List;

public record LogRevieResponse(int totalErrors,List<LogError> error) {

}
