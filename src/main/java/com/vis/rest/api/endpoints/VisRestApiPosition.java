package com.vis.rest.api.endpoints;

import com.vis.business.position.VisBusinessInstantMessageGroupsOfThePosition;
import com.vis.business.position.VisBusinessResumesOfTheFilters;
import com.vis.business.position.VisBusinessRestorePosition;
import com.vis.business.position.VisBusinessReactivatePosition;
import com.vis.business.position.VisBusinessInactivatePosition;
import com.vis.business.position.VisBusinessDeletePosition;
import com.vis.business.position.VisBusinessEditPosition;
import com.vis.business.position.VisBusinessPositionTitleInUse;
import com.vis.business.position.VisBusinessCreatePosition;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.vis.rest.open.api.VisOpenApiPosition;

@RestController
public class VisRestApiPosition implements VisOpenApiPosition {

	@PostMapping("/recruiter/{email}/positions")
	public Map<String, Object> createPosition(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisBusinessCreatePosition.INSTANCE.executeFromTheEndpoint(sessionValues);
		return result;
	}

	@PostMapping("/recruiter/{email}/positions/title-in-use")
	public Map<String, Object> positionTitleInUse(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisBusinessPositionTitleInUse.INSTANCE.executeFromTheEndpoint(sessionValues);
		return result;
	}

	@PostMapping("/recruiter/{email}/positions/edit")
	public Map<String, Object> editPosition(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisBusinessEditPosition.INSTANCE.executeFromTheEndpoint(sessionValues);
		return result;
	}

	@PostMapping("/recruiter/{email}/positions/delete")
	public Map<String, Object> deletePosition(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisBusinessDeletePosition.INSTANCE.executeFromTheEndpoint(sessionValues);
		return result;
	}

	@PostMapping("/recruiter/{email}/positions/inactivate")
	public Map<String, Object> inactivatePosition(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisBusinessInactivatePosition.INSTANCE.executeFromTheEndpoint(sessionValues);
		return result;
	}

	@PostMapping("/recruiter/{email}/positions/reactivate")
	public Map<String, Object> reactivatePosition(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisBusinessReactivatePosition.INSTANCE.executeFromTheEndpoint(sessionValues);
		return result;
	}

	@PostMapping("/recruiter/{email}/positions/restore")
	public Map<String, Object> restorePosition(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisBusinessRestorePosition.INSTANCE.executeFromTheEndpoint(sessionValues);
		return result;
	}

	@PostMapping("/positions/resumes-of-the-filters")
	public Map<String, Object> getResumesOfTheFilters(@RequestBody Map<String, Object> filters) {
		Map<String, Object> result = VisBusinessResumesOfTheFilters.INSTANCE.executeFromTheEndpoint(filters);
		return result;
	}

	@PostMapping("/positions/instant-message-groups")
	public Map<String, Object> getInstantMessageGroups(@RequestBody Map<String, Object> position) {
		Map<String, Object> result = VisBusinessInstantMessageGroupsOfThePosition.INSTANCE.executeFromTheEndpoint(position);
		return result;
	}
}
