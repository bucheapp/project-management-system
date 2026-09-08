package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.time.Instant;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TimeResponse {
	Instant time;
	
	public TimeResponse(Instant time) {
		this.time = time;
	}
}
