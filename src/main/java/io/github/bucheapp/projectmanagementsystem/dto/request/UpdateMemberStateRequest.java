package io.github.bucheapp.projectmanagementsystem.dto.request;

import io.github.bucheapp.projectmanagementsystem.models.MemberState;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateMemberStateRequest {
	MemberState state;
}
