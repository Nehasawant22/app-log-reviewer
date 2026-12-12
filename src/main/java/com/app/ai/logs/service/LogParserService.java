package com.app.ai.logs.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.app.ai.logs.ParsedLogError;
@Service
public interface LogParserService {
	public List<ParsedLogError> parseLogs(String logs);
	public List<ParsedLogError> groupRepeatedErrors(List<ParsedLogError> errors);

}
