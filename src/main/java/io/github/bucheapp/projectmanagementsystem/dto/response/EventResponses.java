package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.HashSet;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Event;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class EventResponses {
	Set<EventResponse> events = new HashSet<>();
	
	public EventResponses(Set<Event> events) {
		for(Event event : events) {
			this.events.add(new EventResponse(event));
		}
	}
}
