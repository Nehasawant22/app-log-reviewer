package com.app.ai.logs.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.app.ai.logs.LogRevieResponse;
import com.app.ai.logs.service.impl.LogReviewServiceImpl;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/logs")
public class LogReviewController {
	@Autowired
	LogReviewServiceImpl logReviewService;
	
	
	/**
	 * Accepts a log file and return structured AI analysis
	 * reads the uploaded file, extracts error information,
	 * analyzes error using Ollama, and return JSON.
	 *  @param file uploaded application log file
	 *  @return HTTP response containing structured log analysis
	 *  @throws IOException if the uploaded file cannot be read
	 */
	@PostMapping(value="/upload", consumes= MediaType.MULTIPART_FORM_DATA_VALUE, 
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<LogRevieResponse> uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
		//TODO: process POST request
		
		if(file.isEmpty()) {
			return ResponseEntity.badRequest().build();
		}
		
		String logs= new String(file.getBytes(),StandardCharsets.UTF_8);
		
		if(logs.isBlank()) {
			return ResponseEntity.badRequest().build();
		}
		LogRevieResponse logRevieResponse= logReviewService.analyzeLogs(logs);
		return ResponseEntity.ok(logRevieResponse);
	}
	
	
	

}
