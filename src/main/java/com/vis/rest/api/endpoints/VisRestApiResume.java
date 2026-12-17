package com.vis.rest.api.endpoints;

import com.vis.business.resume.VisBusinessSuggestTheClaims;
import com.vis.business.position.VisBusinessRegisterInterestInThePosition;
import com.vis.business.resume.VisBusinessCompareTheSkillsWithTheRankedResume;
import com.vis.business.resume.VisBusinessResumeRankings;
import com.vis.business.job.posting.VisBusinessJobPostingsOfTheDdd;
import com.vis.business.job.posting.VisBusinessJobPostingsOfTheResume;
import com.vis.business.job.posting.VisBusinessSaveTheJobPostingThroughTheApi;
import com.vis.business.position.VisBusinessPositionsOfTheResume;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ccp.decorators.CcpJsonRepresentation;
import com.jn.json.fields.validation.JnJsonCommonsFields;
import com.vis.business.resume.VisBusinessResumeViewersOfTheMonth;
import com.vis.rest.open.api.VisOpenApiResume;
import com.vis.services.VisServiceResume;
import com.vis.json.fields.validation.VisJsonFieldsRankedResumeKey;



/**
 * REST controller for resume operations in the VIS module at path {@code /resume/{email}}.
 * Allows saving, deleting, changing status, and retrieving the candidate's resume data by language.
 */
@RestController
@RequestMapping("/resume/{email}")
public class VisRestApiResume implements VisOpenApiResume{
	
	/**
	 * Save (create or update) a resume. Delegates to the matching service.
	 * @param sessionValues the request body
	 * @return the response body
	 */
	@PostMapping("/language/{language}")
	public Map<String, Object> save(@RequestBody Map<String, Object> sessionValues) {

		Map<String, Object> result = VisServiceResume.Save.executeFromTheEndpoint(sessionValues);

		return result;
	}
	
	/**
	 * Delete a resume for good, wherever it is. Delegates to the matching service.
	 * @param sessionValues the request body
	 * @return the response body
	 */
	@DeleteMapping("/language/{language}")
	public Map<String, Object> delete(@RequestBody Map<String, Object> sessionValues){
		
		Map<String, Object> result = VisServiceResume.Delete.executeFromTheEndpoint(sessionValues);

		return result;
	}

	/**
	 * Change resume status (deactivate or reactivate). Delegates to the matching service.
	 * @param sessionValues the request body
	 * @return the response body
	 */
	@DeleteMapping("/language/{language}/status")
	public Map<String, Object> changeStatus(@RequestBody Map<String, Object> sessionValues){
		
		Map<String, Object> result = VisServiceResume.ChangeStatus.executeFromTheEndpoint(sessionValues);

		return result;
	}
	

	/**
	 * Get resume data. Delegates to the matching service.
	 * @param sessionValues the request body
	 * @return the response body
	 */
	@GetMapping
	public Map<String, Object> getData(@RequestBody Map<String, Object> sessionValues, @RequestParam(value = "language", defaultValue = "portuguese") String language){

		CcpJsonRepresentation session = new CcpJsonRepresentation(sessionValues);
		// the language of the screen, for the warning of the LinkedIn address confirmed as invalid; Portuguese when absent
		CcpJsonRepresentation json = session.put(JnJsonCommonsFields.language, language);
		
		Map<String, Object> result = VisServiceResume.GetData.executeFromTheEndpoint(json.content);

		return result;
	}

	/**
	 * The domains of the recruiters who viewed the resume in a month. Delegates to the matching service; the month comes
	 * from the path, which the filters do not bring into the body.
	 * @param sessionValues the request body with the values of the session
	 * @param month the {@code month} path variable ({@code yyyyMM})
	 * @return the response body
	 */
	@GetMapping("/viewers/{month}")
	public Map<String, Object> getViewersOfTheMonth(@RequestBody String sessionValues, @PathVariable("month") String month) {
		CcpJsonRepresentation session = new CcpJsonRepresentation(sessionValues);
		CcpJsonRepresentation json = session.put(VisBusinessResumeViewersOfTheMonth.Fields.month, month);
		Map<String, Object> result = VisBusinessResumeViewersOfTheMonth.INSTANCE.executeFromTheEndpoint(json.content);
		return result;
	}

	/**
	 * The positions open to the candidates that the resume satisfies. Delegates to the matching service.
	 * @param sessionValues the request body with the values of the session
	 * @return the response body
	 */
	@GetMapping("/positions")
	public Map<String, Object> getPositions(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisBusinessPositionsOfTheResume.INSTANCE.executeFromTheEndpoint(sessionValues);
		return result;
	}

	/**
	 * The job postings of the current week whose search found the resume. Delegates to the matching service.
	 * @param sessionValues the request body with the values of the session
	 * @return the response body
	 */
	@GetMapping("/job-postings")
	public Map<String, Object> getJobPostings(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisBusinessJobPostingsOfTheResume.INSTANCE.executeFromTheEndpoint(sessionValues);
		return result;
	}

	/**
	 * The rankings of the resumes by views and by job postings, only for a logged-in user. Delegates to the matching
	 * service.
	 * @param sessionValues the request body with the values of the session
	 * @return the response body
	 */
	@GetMapping("/rankings")
	public Map<String, Object> getRankings(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisBusinessResumeRankings.INSTANCE.executeFromTheEndpoint(sessionValues);
		return result;
	}

	/**
	 * Compares the skills of a resume of the rankings with the resume of the user. Delegates to the matching service.
	 * @param sessionValues the request body with the values of the session
	 * @param key the key of the row of the ranking
	 * @return the response body
	 */
	@GetMapping("/rankings/skills-difference")
	public Map<String, Object> getSkillsDifference(@RequestBody Map<String, Object> sessionValues, @RequestParam("key") String key) {
		CcpJsonRepresentation session = new CcpJsonRepresentation(sessionValues);
		CcpJsonRepresentation json = session.put(VisJsonFieldsRankedResumeKey.key, key);
		Map<String, Object> result = VisBusinessCompareTheSkillsWithTheRankedResume.INSTANCE.executeFromTheEndpoint(json.content);
		return result;
	}

	/**
	 * Shows the LinkedIn address of the resume in the rankings. Delegates to the matching service.
	 * @param sessionValues the request body with the values of the session
	 * @return the response body
	 */
	@PostMapping("/linkedin-viewing")
	public Map<String, Object> allowLinkedinViewing(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisServiceResume.AllowLinkedinViewing.executeFromTheEndpoint(sessionValues);
		return result;
	}

	/**
	 * Hides the LinkedIn address of the resume in the rankings. Delegates to the matching service.
	 * @param sessionValues the request body with the values of the session
	 * @return the response body
	 */
	@DeleteMapping("/linkedin-viewing")
	public Map<String, Object> disallowLinkedinViewing(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisServiceResume.DisallowLinkedinViewing.executeFromTheEndpoint(sessionValues);
		return result;
	}

	/**
	 * Registers the interest of the candidate in a position: the resume goes to the recruiter at the next full hour.
	 * Delegates to the matching service.
	 * @param sessionValues the request body with the values of the session and the id of the position
	 * @return the response body
	 */
	@PostMapping("/positions/interest")
	public Map<String, Object> registerInterestInThePosition(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisBusinessRegisterInterestInThePosition.INSTANCE.executeFromTheEndpoint(sessionValues);
		return result;
	}

	/**
	 * Suggests the CLT and PJ claims of the resume being filled. Delegates to the matching service.
	 * @param sessionValues the request body with the values of the session and the values of the resume
	 * @return the response body
	 */
	@PostMapping("/claim-suggestion")
	public Map<String, Object> suggestClaims(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisBusinessSuggestTheClaims.INSTANCE.executeFromTheEndpoint(sessionValues);
		return result;
	}

	/**
	 * Saves a job posting by the engine of /salvarVaga of the support bot, for the screen of the rankings and for a call by
	 * curl (since 2026-12-16 the only endpoint that saves a job posting; the screen had its own until then): calls the
	 * business directly (NDOS).
	 * @param sessionValues the request body with the values of the session and the text of the job posting
	 * @param seniority the seniorities of the job posting; none when it is for every seniority
	 * @param source where the job posting came from; none when it is {@code endpoint}
	 * @param ddd the regions of the job posting, 10 alone for the home office; none when not informed
	 * @return the response body
	 */
	@PostMapping("/job-postings")
	public Map<String, Object> saveJobPosting(@RequestBody Map<String, Object> sessionValues, @RequestParam(value = "seniority", defaultValue = "") List<String> seniority,
			@RequestParam(value = "source", defaultValue = "") String source, @RequestParam(value = "ddd", defaultValue = "") List<Integer> ddd) {
		CcpJsonRepresentation session = new CcpJsonRepresentation(sessionValues);
		// a parameter with no value comes as an empty text: only the seniorities typed go on
		List<String> seniorities = seniority.stream().filter(name -> false == name.isBlank()).collect(Collectors.toList());
		boolean forEverySeniority = seniorities.isEmpty();
		CcpJsonRepresentation withTheSeniorities = forEverySeniority ? session : session.put(VisBusinessSaveTheJobPostingThroughTheApi.Fields.seniority, seniorities);
		boolean noSource = source.isBlank();
		CcpJsonRepresentation withTheSource = noSource ? withTheSeniorities : withTheSeniorities.put(VisBusinessSaveTheJobPostingThroughTheApi.Fields.source, source);
		CcpJsonRepresentation json = withTheSource.put(VisBusinessSaveTheJobPostingThroughTheApi.Fields.ddd, ddd);
		Map<String, Object> result = VisBusinessSaveTheJobPostingThroughTheApi.INSTANCE.executeFromTheEndpoint(json.content);
		return result;
	}

	/**
	 * The job postings of a ddd (10 is the home office) saved in the last 24 hours, for the automation that exports them,
	 * by the API key of the job postings: calls the business directly (NDOS).
	 * @param sessionValues the request body with the values of the request
	 * @param ddd the region of the path
	 * @return the response body
	 */
	@GetMapping("/job-postings/ddd/{ddd}")
	public Map<String, Object> getJobPostingsOfTheDdd(@RequestBody Map<String, Object> sessionValues, @PathVariable("ddd") Integer ddd) {
		CcpJsonRepresentation session = new CcpJsonRepresentation(sessionValues);
		CcpJsonRepresentation json = session.put(VisBusinessJobPostingsOfTheDdd.Fields.ddd, ddd);
		Map<String, Object> result = VisBusinessJobPostingsOfTheDdd.INSTANCE.executeFromTheEndpoint(json.content);
		return result;
	}

	/**
	 * Reports a job posting as fake. Delegates to the matching service.
	 * @param sessionValues the request body with the values of the session, the job posting and why
	 * @return the response body
	 */
	@PostMapping("/job-postings/report")
	public Map<String, Object> reportJobPosting(@RequestBody Map<String, Object> sessionValues) {
		Map<String, Object> result = VisServiceResume.ReportJobPosting.executeFromTheEndpoint(sessionValues);
		return result;
	}
}
