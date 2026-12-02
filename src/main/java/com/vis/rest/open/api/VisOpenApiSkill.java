package com.vis.rest.open.api;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * OpenAPI contract for skill operations at path {@code /skills}.
 * Covers extracting skills from free text.
 * Hierarchy corrections are documented in {@link VisOpenApiSkillFixHierarchy} and skill suggestions in
 * {@link VisOpenApiSkillSuggestion}.
 */
@RequestMapping("skills")
@Tag(name = "Skills", description = "Operations for managing professional skills: extraction from text and creation requests.")
public interface VisOpenApiSkill {

	/**
	 * Extract skills from free text.
	 * @param sessionValues the request body
	 * @return the response body
	 */
	@Operation(
		summary = "Extract skills from free text",
		description = "When does it occur? When the frontend needs to identify relevant skills from a block of text "
			+ "(e.g., a job description or resume summary). "
			+ "What does it do? Parses the text and returns a list of recognized skills along with discarded matches."
			+ "<br/><br/><b>Request body fields (JSON):</b><ul>"
			+ "<li><b>text</b> – Required. The text to extract skills from. Allows empty string. Max 5,000,000 characters.</li>"
			+ "<li><b>excludedSkill</b> – Optional array. Skills to exclude from the result. Each item must contain:<ul>"
			+ "  <li><b>skill</b> – Required. Skill identifier. Min 2, max 50 characters.</li>"
			+ "  <li><b>word</b> – Required. Word as found in text. Min 2, max 50 characters.</li>"
			+ "</ul></li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = {
			@Content(schema = @Schema(example = "{"
				+ "\"skill\": [{\"skill\": \"Java\", \"word\": \"Java\", \"label\": \"Java\", \"parent\": []}],"
				+ "\"discardedSkills\": {},"
				+ "\"excludedSkill\": [],"
				+ "\"broadSkill\": [{\"skill\": \"BACKEND\", \"children\": [\"DJANGO\", \"LARAVEL\", \"SPRING BOOT\"]}]"
				+ "}")) },
			responseCode = "200",
			description = "Skills extracted successfully. Returns matched skills, discarded matches, the excluded list and the broad skills: "
					+ "the skills of the text with skills below them in the hierarchy, none of those found in the text (a backend "
					+ "position that names no backend technology), each one with every skill below it."),
	})
	@PostMapping("/fromText")
	Map<String, Object> getSkillsFromText(@RequestBody Map<String, Object> sessionValues);

	/**
	 * Why the candidate sees a job posting: the skills of its text the resume has and the ones it lacks.
	 * @param sessionValues the request body
	 * @return the response body
	 */
	@Operation(
		summary = "Compare the skills of a job posting with the skills of a resume",
		description = "When does it occur? When the candidate clicks \"Porque vejo esta vaga\" on a job posting of the tab "
			+ "\"Vagas do linkedin\" of the screen \"Minhas vagas\". "
			+ "What does it do? Finds the skills of the text with the same search of /skills/fromText and crosses them with the "
			+ "skills of the resume sent by the screen: a skill of the text the resume has is in common, one it lacks is missing, "
			+ "unless the resume has one of its parents, which is then in common. Names are compared without the suffix 123, "
			+ "the case and the spaces of the ends. Reads no record, so it takes no session."
			+ "<br/><br/><b>Request body fields (JSON):</b><ul>"
			+ "<li><b>text</b> – Required. The text of the job posting. Allows empty string. Max 100,000 characters.</li>"
			+ "<li><b>resumeSkills</b> – Required array, at most 1,000 items. The names of the skills of the resume, its own "
			+ "and the implicit ones. Each one min 1, max 100 characters.</li>"
			+ "</ul>"
	)
	@ApiResponses({
		@ApiResponse(content = {
			@Content(schema = @Schema(example = "{"
				+ "\"commonSkills\": [\"JAVA\", \"SQL\"],"
				+ "\"missingSkills\": [\"KAFKA\"]"
				+ "}")) },
			responseCode = "200",
			description = "The skills of the job posting the resume has (commonSkills) and the ones it lacks (missingSkills), "
					+ "each list in the order the skills were found in the text."),
		@ApiResponse(responseCode = "422", description = "The text or the skills of the resume are missing or invalid."),
	})
	@PostMapping("/jobPostingComparison")
	Map<String, Object> compareTheJobPostingWithTheResume(@RequestBody Map<String, Object> sessionValues);
}
