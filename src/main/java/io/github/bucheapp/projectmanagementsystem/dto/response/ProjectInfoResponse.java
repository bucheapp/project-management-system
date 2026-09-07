package io.github.bucheapp.projectmanagementsystem.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProjectInfoResponse {
	int totalTaskCount;
	int completedTaskCount;
	int totalMemberCount;
}
