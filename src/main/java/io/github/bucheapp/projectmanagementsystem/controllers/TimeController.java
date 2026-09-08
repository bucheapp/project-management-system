package io.github.bucheapp.projectmanagementsystem.controllers;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.bucheapp.projectmanagementsystem.dto.response.TimeResponse;

@RestController
@RequestMapping("api/time")
public class TimeController {
	@GetMapping("/current")
	public ResponseEntity<TimeResponse> getCurrent() {
		return ResponseEntity.ok(new TimeResponse(Instant.now()));
	}
}
