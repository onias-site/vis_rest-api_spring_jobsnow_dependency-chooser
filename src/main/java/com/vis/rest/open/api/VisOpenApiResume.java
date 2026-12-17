package com.vis.rest.open.api;

import java.util.Map;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * OpenAPI contract for resume operations at path {@code /resume/{email}}.
 * Covers saving, deleting, status changes, and data retrieval for a candidate's resume, and the domains of the
 * recruiters who viewed it in a month ({@code /resume/{email}/viewers/{month}}) and the positions it satisfies
 * ({@code /resume/{email}/positions}).
 * All endpoints include a path variable <b>language</b> for operations that are language-specific.
 */
@RequestMapping("/resume/{email}")
@Tag(name = "Resume", description = "Operations for managing candidate resumes: save, delete, status change, and data retrieval.")
public interface VisOpenApiResume {

	/**
	 * Save (create or update) a resume.
	 * @param sessionValues the request body
	 * @return the response body
	 */
	@Operation(
		summary = "Save (create or update) a resume",
		description = "When does it occur? When the candidate creates or updates their resume in the system. "
			+ "What does it do? Persists the resume data, calculates skill hashes, and triggers sending the resume to matching recruiters."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. Candidate's email address. Valid email format, min 7, max 100 characters.</li>"
			+ "<li><b>language</b> – Required. Language of the resume content.</li>"
			+ "</ul>"
			+ "<b>Request body fields (JSON):</b><ul>"
			+ "<li><b>disponibility</b> – Required. Non-negative integer, max 30 (days available per month).</li>"
			+ "<li><b>ddd</b> – Required array. Brazilian area codes of interest. Min 1, max 67 items. "
			+ "Accepted values: 11, 12, 13, 14, 15, 16, 17, 18, 19, 21, 22, 24, 27, 28, 31–35, 37, 38, 41–49, "
			+ "51, 53–55, 61–69, 71, 73–75, 77, 79, 81–89, 91–99.</li>"
			+ "<li><b>desiredJob</b> – Required. String, min 2, max 50 characters.</li>"
			+ "<li><b>experience</b> – Required. Years of professional experience, non-negative integer, max 70 (0 for a first job); "
			+ "it is stored as the year the experience started (current year minus these years).</li>"
			+ "<li><b>linkedinAddress</b> – Required. Must be a valid LinkedIn profile URL "
			+ "(format: https://www.linkedin.com/in/username).</li>"
			+ "<li><b>resumeType</b> – Required. Non-negative integer. Accepted values: 1, 2, 3, 4.</li>"
			+ "<li><b>temporallyJobTime</b> – Required. Non-negative integer, max 12 (months available for temporary work).</li>"
			+ "<li><b>pj</b> or <b>clt</b> – At least one is required. Contract type salary expectations, between 1,000 and 100,000; "
			+ "a contract type the candidate does not accept is left out.</li>"
			+ "<li><b>btc</b> – Optional. BTC contract value, between 1,000 and 100,000.</li>"
			+ "<li><b>skill</b> – Optional array of skill objects. Each skill must contain:<ul>"
			+ "  <li><b>skill</b> – Required. Skill identifier. Min 2, max 50 characters.</li>"
			+ "  <li><b>word</b> – Required. Skill keyword as found in the text. Min 2, max 50 characters.</li>"
			+ "  <li><b>category</b> – Required. The list the skill belongs to: skillsFromText, excludedSkills, parent or discardedSkills.</li>"
			+ "  <li><b>type</b> – Required. skillsFromResume for the category skillsFromText, the same as the category for "
			+ "excludedSkills and parent, or, for discardedSkills, the reason of the discard: "
			+ "isPieceOfOtherWord, isPieceOfOtherSkill or skillAlreadyAdded.</li>"
			+ "  <li><b>parent</b> – Optional array. Parent skill identifiers. Min 2, max 50 characters each.</li>"
			+ "  <li><b>associated</b> – Optional. Associated skill name. Min 2, max 50 characters.</li>"
			+ "</ul></li>"
			+ "<li><b>spokenLanguage</b> – Optional array of language objects. Each must contain:<ul>"
			+ "  <li><b>name</b> – String, min 3, max 20 characters.</li>"
			+ "  <li><b>level</b> – Non-negative integer. Accepted values: 1 (intermediate), 2 (fluent).</li>"
			+ "  <li><b>id</b> – Ignored: it is dropped before the resume is stored.</li>"
			+ "</ul></li>"
			+ "<li><b>lastJob</b> – Optional. Last job title. Min 2, max 50 characters.</li>"
			+ "<li><b>notAllowedCompany</b> – Optional array. Domains of the companies to exclude (e.g. consultancy.com.br): letters, digits and hyphens separated by dots, ending in a top level domain of letters. Min 4, max 50 characters each; any other text refuses the resume.</li>"
			+ "<li><b>pcd</b> – Optional. Boolean. True if the candidate has a disability.</li>"
			+ "<li><b>negotiableClaim</b> – Optional. Boolean. True if salary is negotiable.</li>"
			+ "<li><b>travel</b> – Optional. Boolean. True if the candidate is available to travel.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = {
			@Content(schema = @Schema(example = "{}")) },
			responseCode = "200",
			description = "Resume saved successfully."),
		@ApiResponse(responseCode = "400",
			description = "Validation error — one or more required fields are missing or contain invalid values."),
		@ApiResponse(responseCode = "409",
			description = "The LinkedIn address is already used by the resume of another e-mail: a LinkedIn address belongs to a single resume. Nothing is saved."),
		@ApiResponse(responseCode = "429",
			description = "The candidate already updated the resume in the last 24 hours: one update a day (inserting a resume has no limit)."),
	})
	@PostMapping("/language/{language}")
	Map<String, Object> save(@RequestBody Map<String, Object> sessionValues);

	/**
	 * Delete a resume.
	 * @param sessionValues the request body
	 * @return the response body
	 */
	@Operation(
		summary = "Delete a resume",
		description = "When does it occur? When the candidate wants to permanently remove their resume. "
			+ "What does it do? Deletes every data of the resume for good, whether it is active or inactive, takes it out of "
			+ "the searches and e-mails the candidate."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. Candidate's email address.</li>"
			+ "<li><b>language</b> – Required. Language of the resume to delete.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = {
			@Content(schema = @Schema(example = "{}")) },
			responseCode = "200",
			description = "Resume deleted successfully."),
		@ApiResponse(responseCode = "429",
			description = "The candidate already deleted a resume in the last 24 hours: one deletion a day."),
	})
	@DeleteMapping("/language/{language}")
	Map<String, Object> delete(@RequestBody Map<String, Object> sessionValues);

	/**
	 * Change resume status (deactivate or reactivate).
	 * @param sessionValues the request body
	 * @return the response body
	 */
	@Operation(
		summary = "Change resume status (deactivate or reactivate)",
		description = "When does it occur? When the candidate wants to hide their resume for a while, or show it again. "
			+ "What does it do? Toggles the status: an active resume is deactivated (moved to the inactive entity and taken "
			+ "out of the searches) and an inactive one is reactivated (moved back and put in the searches again). The "
			+ "candidate is e-mailed either way."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. Candidate's email address.</li>"
			+ "<li><b>language</b> – Required. Language of the resume.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = {
			@Content(schema = @Schema(example = "{}")) },
			responseCode = "200",
			description = "Resume deactivated or reactivated successfully."),
		@ApiResponse(responseCode = "404",
			description = "The candidate has no resume, active or inactive."),
		@ApiResponse(responseCode = "429",
			description = "The candidate already ran this change (deactivation or reactivation) in the last 24 hours: one of each a day."),
	})
	@DeleteMapping("/language/{language}/status")
	Map<String, Object> changeStatus(@RequestBody Map<String, Object> sessionValues);

	/**
	 * Get resume data.
	 * @param sessionValues the request body
	 * @return the response body
	 */
	@Operation(
		summary = "Get resume data",
		description = "When does it occur? When the candidate or the system needs to retrieve the candidate's resume. "
			+ "What does it do? Returns the resume data from either the active or inactive entity, whichever has a record."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. Candidate's email address.</li>"
			+ "</ul>"
			+ "<b>Query parameters:</b><ul>"
			+ "<li><b>language</b> – Optional. portuguese (default) or english: the language of <b>invalidLinkedinAddressMessage</b>, the warning put in the "
			+ "record when the support confirmed that its LinkedIn address is invalid (since 2026-11-12).</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = {
			@Content(schema = @Schema(example = "{}")) },
			responseCode = "200",
			description = "Resume data returned successfully."),
		@ApiResponse(responseCode = "404",
			description = "No resume found for the given email."),
	})
	@GetMapping
	Map<String, Object> getData(@RequestBody Map<String, Object> sessionValues, @RequestParam(value = "language", defaultValue = "portuguese") String language);

	/**
	 * The domains of the recruiters who viewed the resume in a month.
	 * @param sessionValues the request body with the values of the session
	 * @param month the {@code month} path variable ({@code yyyyMM})
	 * @return the response body
	 */
	@Operation(
		summary = "The domains that viewed the resume in a month",
		description = "When does it occur? When the logged-in candidate opens the screen \"Quem me viu\" and chooses a month (the current one by default). "
			+ "What does it do? Answers, read by id with no query, the domain of the e-mail of each recruiter who viewed the resume for the "
			+ "first time in that month, with how many recruiters of the domain did it, from the most viewed to the least. Each recruiter "
			+ "counts once per resume, in the month of the first view. A month with no view answers an empty list."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. The logged-in candidate's e-mail.</li>"
			+ "<li><b>month</b> – Required. The month, as yyyyMM (for example, 202610).</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = {
			@Content(schema = @Schema(example = "{"
				+ "\"month\": \"202610\","
				+ "\"viewers\": [{\"domain\": \"empresa.com.br\", \"views\": 2}, {\"domain\": \"consultoria.com\", \"views\": 1}]"
				+ "}")) },
			responseCode = "200",
			description = "The domains that viewed the resume in the month."),
		@ApiResponse(responseCode = "401", description = "No valid login."),
		@ApiResponse(responseCode = "422", description = "Validation error — the month is not in the format yyyyMM."),
	})
	@GetMapping("/viewers/{month}")
	Map<String, Object> getViewersOfTheMonth(@RequestBody String sessionValues, @PathVariable("month") String month);

	/**
	 * The positions open to the candidates that the resume satisfies.
	 * @param sessionValues the request body with the values of the session
	 * @return the response body
	 */
	@Operation(
		summary = "The positions of the resume",
		description = "When does it occur? When the logged-in candidate opens the screen \"Minhas vagas\" (Meus dados). "
			+ "What does it do? Answers, read by id with no query, the positions whose recruiter chose that the candidates themselves send "
			+ "their resumes, still valid, that the resume satisfies: the positions of the groups of hashes of the resume (area, seniority, "
			+ "flags, languages and skills), then the claims, availability, temporary job time, regions and forbidden companies compared "
			+ "as in the e-mails of the positions. Each position brings only what the candidate may see: title, description, resumeType, "
			+ "seniority, ddd (10 = home office), clt and pj ({min, max}), expiration ({min, max} in milliseconds), contact (the ways to "
			+ "send the resume: whatsapp, email or link), disponibility, temporallyJobTime, spokenLanguage, skill, pcd and travel, plus "
			+ "id (sent back by \"send my resume\"), resumeSent (the resume already went to the position) and, when the candidate already "
			+ "asked to send it, sendingHour (yyyyMMddHH, the full hour of the sending). A position of a company the resume forbids "
			+ "(notAllowedCompany, against the domain of the recruiter who owns it and of the e-mail that receives the resumes) or of a "
			+ "recruiter who keeps the resume among the unwanted ones is not listed. A resume with the LinkedIn address confirmed invalid "
			+ "or with a restriction to correct sees no position: resumeWithPendingIssues is true."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. The logged-in candidate's e-mail.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "The positions of the resume, possibly none."),
		@ApiResponse(responseCode = "301", description = "The resume of the candidate is inactive."),
		@ApiResponse(responseCode = "401", description = "No valid login."),
		@ApiResponse(responseCode = "404", description = "The candidate has no active resume."),
	})
	@GetMapping("/positions")
	Map<String, Object> getPositions(@RequestBody Map<String, Object> sessionValues);

	/**
	 * The job postings of the current week whose search found the resume.
	 * @param sessionValues the request body with the values of the session
	 * @return the response body
	 */
	@Operation(
		summary = "List the job postings of the week that found the resume",
		description = "When does it occur? When the logged-in candidate opens the tab \"Vagas publicadas\" of the screen \"Minhas vagas\" "
			+ "(Meus dados, ?tab=posts). "
			+ "What does it do? Answers, read by id with no query, the job postings saved by the support team (/salvarVaga) in the current "
			+ "week (Sunday to Saturday, the Brazilian rule) whose search of resumes found the resume: the group of the resume in the week "
			+ "(vis_virtual_resume_job_posting_week). Answers year and week (the year of the week and its number) and jobPostings, the newest "
			+ "first, each one with description (the text of the job posting), timestamp (the moment of its saving, in milliseconds) and id."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. The logged-in candidate's e-mail.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "The job postings of the week, possibly none."),
		@ApiResponse(responseCode = "301", description = "The resume of the candidate is inactive."),
		@ApiResponse(responseCode = "401", description = "No valid login."),
		@ApiResponse(responseCode = "404", description = "The candidate has no active resume."),
	})
	@GetMapping("/job-postings")
	Map<String, Object> getJobPostings(@RequestBody Map<String, Object> sessionValues);

	/**
	 * The rankings of the resumes by views and by job postings.
	 * @param sessionValues the request body with the values of the session
	 * @return the response body
	 */
	@Operation(
		summary = "The rankings of the resumes by views and by job postings",
		description = "When does it occur? When the logged-in user opens the screen \"Rankings\" (Meus dados). "
			+ "What does it do? Reads by id, in a single round trip, the two single groups of totals of the active resumes: views, how many "
			+ "recruiters viewed each resume, and jobPostings, how many job postings of the support bot found each resume. Each row has the key "
			+ "(the readable LinkedIn address when its viewing is allowed, otherwise the id of the resume, which reveals nothing of its owner), "
			+ "the total and whether the key is a LinkedIn address, from the greatest total to the smallest. Inactive resumes are left out. "
			+ "Also answers mine: the LinkedIn address of the active resume of the user (linkedinAddress), whether it is shown in the rankings "
			+ "(linkedinAllowed), whether the user has an active resume (active) and, for each ranking, its position (from 1; 0 when it is not "
			+ "there) and total. Only for a logged-in user."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. The logged-in user's e-mail.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = {
			@Content(schema = @Schema(example = "{\"views\": [{\"key\": \"https://www.linkedin.com/in/someone\", \"total\": 12, \"linkedin\": true}, "
					+ "{\"key\": \"-1a2b3c\", \"total\": 5, \"linkedin\": false}], \"jobPostings\": [{\"key\": \"-1a2b3c\", \"total\": 40, \"linkedin\": false}]}")) },
			responseCode = "200",
			description = "The two rankings; a ranking with no resume is an empty list."),
		@ApiResponse(responseCode = "401", description = "No valid login."),
	})
	@GetMapping("/rankings")
	Map<String, Object> getRankings(@RequestBody Map<String, Object> sessionValues);

	/**
	 * Compares the skills of a resume of the rankings with the resume of the user.
	 * @param sessionValues the request body with the values of the session
	 * @param key the key of the row of the ranking
	 * @return the response body
	 */
	@Operation(
		summary = "Compare the skills of a resume of the rankings with mine",
		description = "When does it occur? When the logged-in user clicks \"Ver diferença para o meu cv\" in a row of the screen "
			+ "\"Rankings deste mês\" (Meus dados). "
			+ "What does it do? Reads, by id, the active resume of the row (its id in vis_resume or its LinkedIn address, while the address "
			+ "is in vis_allow_linkedin_viewing) and the active resume of the user, and answers three lists of skills, each one in alphabetical "
			+ "order: onlyInTheRankedResume, onlyInMyResume and inBothResumes."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. The logged-in user's e-mail.</li>"
			+ "</ul>"
			+ "<b>Query parameters:</b><ul>"
			+ "<li><b>key</b> – Required. The key of the row of the ranking.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = { @Content(schema = @Schema(example = "{\"onlyInTheRankedResume\": [\"KOTLIN\"], \"onlyInMyResume\": [\"PYTHON\"], \"inBothResumes\": [\"JAVA\"]}")) }, responseCode = "200", description = "The three lists of skills."),
		@ApiResponse(responseCode = "301", description = "The resume of the user is inactive."),
		@ApiResponse(responseCode = "401", description = "No valid login."),
		@ApiResponse(responseCode = "404", description = "The user has no resume, or the key is of no active resume (or of a LinkedIn address not allowed)."),
	})
	@GetMapping("/rankings/skills-difference")
	Map<String, Object> getSkillsDifference(@RequestBody Map<String, Object> sessionValues, @RequestParam("key") String key);

	/**
	 * Shows the LinkedIn address of the resume in the rankings.
	 * @param sessionValues the request body with the values of the session
	 * @return the response body
	 */
	@Operation(
		summary = "Show my LinkedIn address in the rankings",
		description = "When does it occur? When the logged-in user checks \"exibir meu endereço linkedin para quem for ver estes rankings\" "
			+ "on the screen \"Rankings\" (Meus dados). "
			+ "What does it do? Puts the LinkedIn address of the active resume of the user in vis_allow_linkedin_viewing, asynchronously: from "
			+ "then on the rankings show the address in place of the id of the resume, keeping its totals."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. The logged-in user's e-mail.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = { @Content(schema = @Schema(example = "{}")) }, responseCode = "200", description = "The address will be shown."),
		@ApiResponse(responseCode = "301", description = "The resume of the user is inactive."),
		@ApiResponse(responseCode = "401", description = "No valid login."),
		@ApiResponse(responseCode = "404", description = "The user has no resume."),
	})
	@PostMapping("/linkedin-viewing")
	Map<String, Object> allowLinkedinViewing(@RequestBody Map<String, Object> sessionValues);

	/**
	 * Hides the LinkedIn address of the resume in the rankings.
	 * @param sessionValues the request body with the values of the session
	 * @return the response body
	 */
	@Operation(
		summary = "Hide my LinkedIn address in the rankings",
		description = "When does it occur? When the logged-in user unchecks \"exibir meu endereço linkedin para quem for ver estes rankings\" "
			+ "on the screen \"Rankings\" (Meus dados). "
			+ "What does it do? Takes the LinkedIn address of the active resume of the user out of vis_allow_linkedin_viewing, asynchronously: "
			+ "from then on the rankings show the id of the resume, which reveals nothing of its owner, keeping its totals."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. The logged-in user's e-mail.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = { @Content(schema = @Schema(example = "{}")) }, responseCode = "200", description = "The address will be hidden."),
		@ApiResponse(responseCode = "301", description = "The resume of the user is inactive."),
		@ApiResponse(responseCode = "401", description = "No valid login."),
		@ApiResponse(responseCode = "404", description = "The user has no resume."),
	})
	@DeleteMapping("/linkedin-viewing")
	Map<String, Object> disallowLinkedinViewing(@RequestBody Map<String, Object> sessionValues);

	/**
	 * Registers the interest of the candidate in a position: their resume goes to the recruiter in the next full hour.
	 * @param sessionValues the request body with the values of the session and the id of the position
	 * @return the response body
	 */
	@Operation(
		summary = "Send the resume to a position",
		description = "When does it occur? When the logged-in candidate confirms \"Enviar meu currículo\" on a position of the "
			+ "screen \"Minhas vagas\" (Meus dados). "
			+ "What does it do? Registers the interest of the candidate in the position (vis_position_interest): the resume goes to "
			+ "the e-mail that receives the resumes of the position at the next full hour (an interest at 21:59 goes at 22:00, one at "
			+ "22:00 or 22:01 at 23:00), in the e-mail of the lists of resumes, with the resumes of the other candidates interested "
			+ "before that hour. Both sides are checked at the confirmation and again at the sending: the resume must be active, "
			+ "without a restriction to correct and without the LinkedIn address confirmed invalid; the position must exist in "
			+ "vis_position, be open to the candidates, not expired, satisfied by the resume, of no company the resume forbids and of no "
			+ "recruiter who keeps the resume among the unwanted ones. Answers sendingHour (yyyyMMddHH)."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. The logged-in candidate's e-mail.</li>"
			+ "</ul>"
			+ "<b>Body:</b><ul>"
			+ "<li><b>position</b> – Required. The id of the position, as GET /resume/{email}/positions answers it.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "The interest was registered; sendingHour tells when the resume goes."),
		@ApiResponse(responseCode = "301", description = "The resume of the candidate is inactive."),
		@ApiResponse(responseCode = "401", description = "No valid login."),
		@ApiResponse(responseCode = "404", description = "The candidate has no active resume, or the position does not exist or is not open to the resume."),
		@ApiResponse(responseCode = "409", description = "The resume was already sent to the position, or will be at the next full hour."),
		@ApiResponse(responseCode = "410", description = "The position is expired."),
		@ApiResponse(responseCode = "422", description = "The resume has something to correct first: the LinkedIn address confirmed invalid or a restriction."),
	})
	@PostMapping("/positions/interest")
	Map<String, Object> registerInterestInThePosition(@RequestBody Map<String, Object> sessionValues);

	/**
	 * Saves a job posting by the engine of /salvarVaga of the support bot, for the screen of the rankings and for a call by curl.
	 * @param sessionValues the request body with the values of the session and the text of the job posting
	 * @param seniority the seniorities of the job posting; none when it is for every seniority
	 * @param source where the job posting came from; none when it is endpoint
	 * @param ddd the regions of the job posting, 10 alone for the home office; none when not informed
	 * @return the response body
	 */
	@Operation(
		summary = "Post a job posting",
		description = "When does it occur? When the logged-in user confirms \"Salvar post de vaga\" in \"Como influenciar neste ranking?\" "
			+ "on the screen \"Rankings deste mês\" (Meus dados), or when a job posting is saved by a call (curl, for instance) instead of "
			+ "the command /salvarVaga of the support bot (since 2026-12-16 the only endpoint that saves a job posting). "
			+ "What does it do? Runs the engine of /salvarVaga: saves the text in vis_job_posting, asynchronously; its queue registers "
			+ "the recruiters of the e-mails of the text, tells whether it is of technology (more than one skill), finds its skills and the "
			+ "resumes that best answer it, e-mails those resumes to the recruiters and publishes the job posting in the groups. The text "
			+ "must have from 100 to 3400 characters and a way to contact who is responsible for it: a WhatsApp, a link of the site to apply "
			+ "or an e-mail; a job posting of the screen of the rankings must have the link, besides any other contact. The same text, or one "
			+ "with the same skills and the same contact, sent again updates the job posting. The job "
			+ "posting keeps the SHA-1 of the e-mail of the session: if a report against it is accepted by the support, the job posting is "
			+ "deleted and the user cannot post for the month (vis_job_posting_locked)."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. The logged-in user's e-mail.</li>"
			+ "</ul>"
			+ "<b>Query parameters:</b><ul>"
			+ "<li><b>seniority</b> – Optional, repeatable (seniority=estag&amp;seniority=junior) or separated by commas. The seniorities of "
			+ "the job posting: estag, junior, pleno, senior, especialista or unknown. Absent (the screen never sends it), the job posting is "
			+ "for pleno, senior and especialista; it goes to the groups of any of its seniorities.</li>"
			+ "<li><b>source</b> – Optional. Where the job posting comes from: rankingsScreen (sent by the screen), endpoint, bot, automation "
			+ "or none. Absent, endpoint.</li>"
			+ "<li><b>ddd</b> – Optional, repeatable or separated by commas. The regions of the job posting, the same values of the resume; "
			+ "10, always alone, is the home office and puts it in GET /resume/{email}/job-postings/ddd/10. Absent, an empty list.</li>"
			+ "</ul>"
			+ "<b>Body:</b><ul>"
			+ "<li><b>description</b> – Required. The text of the job posting, from 100 to 3400 characters, with its contact.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = { @Content(schema = @Schema(example = "{\"postId\": \"-1a2b3c4d5e6f\"}")) }, responseCode = "200", description = "The job posting was received and will be saved in a moment; its id."),
		@ApiResponse(responseCode = "400", description = "The text does not have from 100 to 3400 characters, or a seniority or the source is not valid."),
		@ApiResponse(responseCode = "401", description = "No valid login."),
		@ApiResponse(responseCode = "422", description = "A ddd is not valid (the ddd 10 goes alone); or the text has no way to contact who is responsible for the job posting; or, from the screen of the rankings (source=rankingsScreen), it has no link to apply (an e-mail or a WhatsApp alone is not enough: the support checks a report through the link)."),
		@ApiResponse(responseCode = "429", description = "A job posting of the user was found fake this month: they cannot post until the month ends."),
	})
	@PostMapping("/job-postings")
	Map<String, Object> saveJobPosting(@RequestBody Map<String, Object> sessionValues, @RequestParam(value = "seniority", defaultValue = "") List<String> seniority,
			@RequestParam(value = "source", defaultValue = "") String source, @RequestParam(value = "ddd", defaultValue = "") List<Integer> ddd);

	/**
	 * The job postings of a ddd (10 is the home office) saved in the last 24 hours.
	 * @param sessionValues the request body with the values of the request
	 * @param ddd the region of the path
	 * @return the response body
	 */
	@Operation(
		summary = "List the job postings of a region saved in the last 24 hours",
		description = "When does it occur? When an automation exports the home office job postings (ddd 10) to a group of WhatsApp. "
			+ "What does it do? Answers, read by id with no query, the job postings whose ddd has the one of the path saved in the last 24 "
			+ "hours: ddd, total and jobPostings, the newest first, each one with id, timestamp (the moment of its saving, in milliseconds) "
			+ "and description, the text ready to be sent: the links of the other groups as the header, the text of the job posting and the "
			+ "paragraphs to the recruiters and to the candidates as the footer, in plain text."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. The e-mail the API key was issued to, or the logged-in user's e-mail.</li>"
			+ "<li><b>ddd</b> – Required. The region, one of the values of the resume; 10 is the home office.</li>"
			+ "</ul>"
			+ "<b>Headers:</b><ul>"
			+ "<li><b>apiKey</b> – The API key of the job postings, the same one of POST /resume/{email}/job-postings, in place of the "
			+ "session of a login.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "The job postings of the last 24 hours, possibly none."),
		@ApiResponse(responseCode = "422", description = "Validation error: the ddd is not one of the accepted values."),
		@ApiResponse(responseCode = "401", description = "The API key is unknown, expired or of another e-mail, or there is neither key nor valid login."),
	})
	@GetMapping("/job-postings/ddd/{ddd}")
	Map<String, Object> getJobPostingsOfTheDdd(@RequestBody Map<String, Object> sessionValues, @PathVariable("ddd") Integer ddd);

	/**
	 * Reports a job posting as fake.
	 * @param sessionValues the request body with the values of the session, the job posting and why
	 * @return the response body
	 */
	@Operation(
		summary = "Report a job posting as fake",
		description = "When does it occur? When the logged-in user confirms \"Confirmar denuncia\" on a job posting of the tab "
			+ "\"Posts\" of the screen \"Minhas vagas\" (Meus dados). "
			+ "What does it do? Saves the report in vis_job_posting_report, which sends the support operator the ticket "
			+ "/verificarDenunciaDeVagaFalsa: the operator opens the link of the job posting and confirms the report (the job posting is "
			+ "deleted, with its children in jn_grouper and its counts in the rankings, and who posted it cannot post for the month), "
			+ "denies it (who reported cannot report for the month) or finds it inconclusive (nobody is restricted). Only a job posting "
			+ "whose contact is a link may be reported. Reporting the same job posting again changes nothing."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. The logged-in user's e-mail.</li>"
			+ "</ul>"
			+ "<b>Body:</b><ul>"
			+ "<li><b>postId</b> – Required. The postId of the job posting, as GET /resume/{email}/job-postings answers it.</li>"
			+ "<li><b>type</b> – Required. expiredJob (posted more than 24 hours after it was opened) or invalidLink.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = { @Content(schema = @Schema(example = "{}")) }, responseCode = "200", description = "The report was received."),
		@ApiResponse(responseCode = "400", description = "The postId or the type is not valid."),
		@ApiResponse(responseCode = "401", description = "No valid login."),
		@ApiResponse(responseCode = "404", description = "The job posting no longer exists."),
		@ApiResponse(responseCode = "422", description = "The contact of the job posting is not a link."),
		@ApiResponse(responseCode = "429", description = "A report of the user was found wrong this month: they cannot report until the month ends."),
	})
	@PostMapping("/job-postings/report")
	Map<String, Object> reportJobPosting(@RequestBody Map<String, Object> sessionValues);

	/**
	 * Suggests the CLT and PJ claims of the resume being filled.
	 * @param sessionValues the request body with the values of the session and the values of the resume
	 * @return the response body
	 */
	@Operation(
		summary = "Suggest the claims of the resume",
		description = "When does it occur? When the logged-in candidate clicks \"Sugerir pretensão CLT\" or \"Sugerir pretensão PJ\" in the "
			+ "form of the resume (screen meus-dados/sobre-mim). "
			+ "What does it do? Answers the average CLT and PJ claims of the profiles similar to the resume being filled, found by "
			+ "the search of POST /resume-filter (the groups of jn_grouper of each ddd and area read by id, filtered inside "
			+ "Elasticsearch), over these filters in the order of their priority: (1) the skills of the resume or the closest to "
			+ "them, the largest set of them that some resume has; (2) the seniority of the years of experience; (3) the ddds. The "
			+ "searches go from every filter to the skills alone, leaving out the ddds first and then the seniority, until each "
			+ "claim has an average. Skills that no resume has give no suggestion. The resume of the candidate never counts in its "
			+ "own averages. Each suggestion comes with how many resumes it averaged (cltResumes, pjResumes) and the filters it kept."
			+ "<br/><br/><b>Path variables:</b><ul>"
			+ "<li><b>email</b> – Required. The logged-in candidate's e-mail.</li>"
			+ "</ul>"
			+ "<b>Body:</b><ul>"
			+ "<li><b>resumeType</b> – Required. The area of the resume (1 information technology, 2 recruitment and selection, 3 other higher education professions, 4 operational professions).</li>"
			+ "<li><b>ddd</b> – 1 to 68 ddds of the resume.</li>"
			+ "<li><b>experience</b> – The years of experience, 0 to 70.</li>"
			+ "<li><b>skill</b> – The names of the skills of the resume.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = { @Content(schema = @Schema(example = "{\"cltSuggestion\": 8500, \"cltResumes\": 12, \"cltFilters\": [\"skill\", \"seniority\", \"ddd\"], "
			+ "\"pjSuggestion\": 12300, \"pjResumes\": 5, \"pjFilters\": [\"skill\", \"seniority\"]}")) }, responseCode = "200",
			description = "The suggestions, how many resumes each one averaged and the filters each one kept; a suggestion is absent when no other similar profile informed that claim."),
		@ApiResponse(responseCode = "401", description = "No valid login."),
		@ApiResponse(responseCode = "422", description = "Validation error: no area, an unknown area or ddd, experience out of 0 to 70."),
	})
	@PostMapping("/claim-suggestion")
	Map<String, Object> suggestClaims(@RequestBody Map<String, Object> sessionValues);
}