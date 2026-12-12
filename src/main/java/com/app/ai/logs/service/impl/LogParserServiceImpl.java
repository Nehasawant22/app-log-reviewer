package com.app.ai.logs.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.app.ai.logs.ParsedLogError;
import com.app.ai.logs.service.LogParserService;

@Service
public class LogParserServiceImpl implements LogParserService {

	private static final Pattern ERROR_PATTERN = Pattern.compile("(?m)^(\\S+\\s+\\S+)\\s+ERROR\\s+(\\S+).*");
	private static final Pattern EXCEPTION_PATTERN = Pattern.compile("([\\w.$]+Exception|[\\w.$]+Error)");
	private static final Pattern LINE_PATTERN = Pattern.compile("\\(([^():]+\\.java):(\\d+)\\)");

	/**
	 * Parses Application logs and extracts errors Identifies error log entries,
	 * exception types, timeStamps, service names and source codes line numbers
	 *
	 * @param logs complete application log contents
	 * @return list of parsed errors
	 */
	@Override
	public List<ParsedLogError> parseLogs(String logs) {
		// TODO Auto-generated method stub
		List<ParsedLogError> parsedErrors = new ArrayList<>();
		Matcher matcher = ERROR_PATTERN.matcher(logs);
		List<Integer> positions = new ArrayList<>();

		while (matcher.find()) {
			positions.add(matcher.start());
		}
		for (int i = 0; i < positions.size(); i++) {
			int start = positions.get(i);
			int end = (i + 1 < positions.size()) ? positions.get(i + 1) : logs.length();

			String block = logs.substring(start, end);

			Matcher header = ERROR_PATTERN.matcher(block);

			if (!header.find()) {
				continue;
			}
			String timestamp = header.group(1);
			String serviceName = header.group(2);

			String errorTyoe = extracterErrorType(block);
			Integer lineNumer = exctractLineNumber(block);

			parsedErrors.add(new ParsedLogError(timestamp, serviceName, errorTyoe, lineNumer, lineNumer, logs));
		}
		return parsedErrors;
	}

	private Integer exctractLineNumber(String block) {
		// TODO Auto-generated method stub
		Matcher matcher = LINE_PATTERN.matcher(block);

		return matcher.find() ? Integer.parseInt(matcher.group(2)) : null;
	}

	private String extracterErrorType(String block) {
		Matcher matcher = EXCEPTION_PATTERN.matcher(block);

		return matcher.find() ? matcher.group(1) : "UNKNOWN";
	}
	
	/**
	 * Groups repeated errors by service name, exception type
	 * and source line number
	 * @param lerror parsed application error
	 * @return grouped errors with occurrence counts
	 */
	@Override
	public List<ParsedLogError> groupRepeatedErrors(List<ParsedLogError> errors) {
		Map<String, List<ParsedLogError>> grouped= new LinkedHashMap<>();
		for(ParsedLogError error : errors) {
			String key= error.serviceName()+"|"+error.errorType()+"|"+error.lineNumber();
			grouped.computeIfAbsent(key, k-> new ArrayList<>()).add(error);
			
		}
		List<ParsedLogError> result= new ArrayList<>();

		for(List<ParsedLogError> group : grouped.values()) {
			ParsedLogError firError=group.get(0);
			result.add(new ParsedLogError(firError.timeStamp(), firError.serviceName(), firError.errorType(), firError.lineNumber(), group.size(), firError.logDetails()));
			
		}
		return result;
	}

}
