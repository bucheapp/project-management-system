package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.HashSet;
import java.util.Set;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DocumentResponses {
	Set<DocumentResponse> documentResponses = new HashSet<>();
	
	public DocumentResponses(Set<String> documentPaths) {
		for(String documentPath : documentPaths) {
			documentResponses.add(new DocumentResponse(documentPath));
		}
	}
}
