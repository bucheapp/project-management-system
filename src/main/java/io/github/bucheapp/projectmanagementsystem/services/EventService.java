package io.github.bucheapp.projectmanagementsystem.services;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.dto.request.EventRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchEventRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateEventRequest;
import io.github.bucheapp.projectmanagementsystem.models.Event;

public interface EventService {
	public Event get(long userId,String projectDisplayId,String eventDisplayId);
	public Set<Event> getAll(long userId,String projectDisplayId,SearchEventRequest searchEventRequest);
	public Event create(long userId,String projectDisplayId,EventRequest eventRequest);
	public void update(long userId,String projectDisplayId,String eventDisplayId,UpdateEventRequest updateEventRequest);
	public void delete(long userId,String projectDisplayId,String eventDisplayId);
}
