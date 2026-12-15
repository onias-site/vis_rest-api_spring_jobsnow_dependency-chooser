package com.vis.rest.api.endpoints;

import com.vis.business.recruiter.resumes.VisBusinessEditViewedResume;
import com.vis.business.recruiter.resumes.VisBusinessResumesOfThePositionFilters;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ccp.constants.CcpOtherConstants;
import com.ccp.decorators.CcpJsonRepresentation;
import com.jn.json.fields.validation.JnJsonCommonsFields;
import com.vis.business.recruiter.resumes.VisBusinessViewedResumeDetails;
import com.vis.business.recruiter.resumes.VisBusinessViewedResumesOfTheMonth;
import com.vis.business.recruiter.resumes.VisRecruiterResumesFields;
import com.vis.rest.open.api.VisOpenApiRecruiterResumes;
import com.vis.entities.VisEntityPositionResumes;
import com.vis.services.VisServiceRecruiterResumes;

@RestController
public class VisRestApiRecruiterResumes implements VisOpenApiRecruiterResumes {

	@PostMapping("/recruiter-email-link/view-resume")
	public Map<String, Object> viewResume(@RequestBody Map<String, Object> body) {
		Map<String, Object> result = VisServiceRecruiterResumes.ViewResumeFromEmail.executeFromTheEndpoint(body);
		return result;
	}

	@PostMapping("/recruiter-email-link/alias")
	public Map<String, Object> saveAlias(@RequestBody Map<String, Object> body) {
		Map<String, Object> result = VisServiceRecruiterResumes.SaveResumeAliasFromEmail.executeFromTheEndpoint(body);
		return result;
	}

	@PostMapping("/recruiter-email-link/report-invalid-linkedin")
	public Map<String, Object> reportInvalidLinkedin(@RequestBody Map<String, Object> body) {
		Map<String, Object> result = VisServiceRecruiterResumes.ReportInvalidLinkedinFromEmail.executeFromTheEndpoint(body);
		return result;
	}

	@PostMapping("/recruiter-email-link/unsubscribe")
	public Map<String, Object> unsubscribe(@RequestBody Map<String, Object> body) {
		Map<String, Object> result = VisServiceRecruiterResumes.UnsubscribeFromResumesEmail.executeFromTheEndpoint(body);
		return result;
	}

	@PostMapping("/recruiter-email-link/one-click-unsubscribe")
	public Map<String, Object> oneClickUnsubscribe(@RequestParam("email") String email, @RequestParam("token") String token) {
		CcpJsonRepresentation body = CcpOtherConstants.EMPTY_JSON
				.put(JnJsonCommonsFields.email, email)
				.put(VisRecruiterResumesFields.token, token);
		Map<String, Object> result = VisServiceRecruiterResumes.UnsubscribeFromResumesEmail.executeFromTheEndpoint(body.content);
		return result;
	}

	@GetMapping("/recruiter/{email}/resumes-of-the-week")
	public Map<String, Object> getResumesOfTheWeek(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisServiceRecruiterResumes.GetResumesOfTheWeek.executeFromTheEndpoint(sessionValues);
		return result;
	}

	@GetMapping("/recruiter/{email}/resumes-of-the-position")
	public Map<String, Object> getResumesOfThePosition(@RequestBody String sessionValues, @RequestParam("title") String title, @RequestParam("yearMonth") String yearMonth) {
		CcpJsonRepresentation session = new CcpJsonRepresentation(sessionValues);
		CcpJsonRepresentation json = session.put(VisEntityPositionResumes.Fields.title, title).put(VisEntityPositionResumes.Fields.yearMonth, yearMonth);
		Map<String, Object> result = VisServiceRecruiterResumes.GetResumesOfThePosition.executeFromTheEndpoint(json.content);
		return result;
	}

	@PostMapping("/recruiter/{email}/resumes-of-the-position-filters")
	public Map<String, Object> getResumesOfThePositionFilters(@RequestBody Map<String, Object> filtersAndSession) {
		Map<String, Object> result = VisBusinessResumesOfThePositionFilters.INSTANCE.executeFromTheEndpoint(filtersAndSession);
		return result;
	}

	@GetMapping("/recruiter/{email}/viewed-resumes/{month}")
	public Map<String, Object> getViewedResumesOfTheMonth(@RequestBody String sessionValues, @PathVariable("month") String month) {
		CcpJsonRepresentation session = new CcpJsonRepresentation(sessionValues);
		CcpJsonRepresentation json = session.put(VisBusinessViewedResumesOfTheMonth.Fields.month, month);
		Map<String, Object> result = VisBusinessViewedResumesOfTheMonth.INSTANCE.executeFromTheEndpoint(json.content);
		return result;
	}

	@PostMapping("/recruiter/{email}/viewed-resumes/{month}/details")
	public Map<String, Object> getViewedResumeDetails(@RequestBody String sessionValues, @PathVariable("month") String month) {
		CcpJsonRepresentation session = new CcpJsonRepresentation(sessionValues);
		CcpJsonRepresentation json = session.put(VisBusinessViewedResumeDetails.Fields.month, month);
		Map<String, Object> result = VisBusinessViewedResumeDetails.INSTANCE.executeFromTheEndpoint(json.content);
		return result;
	}

	@PostMapping("/recruiter/{email}/viewed-resumes/{month}/edit")
	public Map<String, Object> editViewedResume(@RequestBody String sessionValues, @PathVariable("month") String month) {
		CcpJsonRepresentation session = new CcpJsonRepresentation(sessionValues);
		CcpJsonRepresentation json = session.put(VisBusinessViewedResumesOfTheMonth.Fields.month, month);
		Map<String, Object> result = VisBusinessEditViewedResume.INSTANCE.executeFromTheEndpoint(json.content);
		return result;
	}

	@PostMapping("/recruiter/{email}/viewed-resumes/{month}/unwanted")
	public Map<String, Object> markViewedResumeAsUnwanted(@RequestBody String sessionValues, @PathVariable("month") String month) {
		CcpJsonRepresentation session = new CcpJsonRepresentation(sessionValues);
		CcpJsonRepresentation json = session.put(VisBusinessViewedResumesOfTheMonth.Fields.month, month);
		Map<String, Object> result = VisServiceRecruiterResumes.MarkViewedResumeAsUnwanted.executeFromTheEndpoint(json.content);
		return result;
	}

	@PostMapping("/recruiter/{email}/viewed-resumes/{month}/wanted")
	public Map<String, Object> markViewedResumeAsWanted(@RequestBody String sessionValues, @PathVariable("month") String month) {
		CcpJsonRepresentation session = new CcpJsonRepresentation(sessionValues);
		CcpJsonRepresentation json = session.put(VisBusinessViewedResumesOfTheMonth.Fields.month, month);
		Map<String, Object> result = VisServiceRecruiterResumes.MarkViewedResumeAsWanted.executeFromTheEndpoint(json.content);
		return result;
	}
}
