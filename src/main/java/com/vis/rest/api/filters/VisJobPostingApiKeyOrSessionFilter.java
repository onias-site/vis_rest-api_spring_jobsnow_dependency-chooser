package com.vis.rest.api.filters;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.ccp.decorators.CcpJsonFieldName;
import com.ccp.rest.api.spring.servlet.filters.CcpPutSessionValuesAndExecuteTaskFilter;
import com.jn.business.session.JnBusinessValidateSession;
import com.vis.business.job.posting.VisBusinessValidateTheJobPostingApiKey;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

/**
 * The validation of the routes of the vis API that need a user (since 2026-12-16): the session of a login
 * ({@link JnBusinessValidateSession}) for every request, except {@code POST /resume/{email}/job-postings} and, since
 * 2026-12-17, {@code GET /resume/{email}/job-postings/ddd/{ddd}} with the header {@code apiKey}, which are validated by the
 * API key instead ({@link VisBusinessValidateTheJobPostingApiKey}), as a robot that saves or exports job postings does,
 * without login. A key sent to any other route is ignored: the route asks for the session.
 * Either way the request goes through {@link CcpPutSessionValuesAndExecuteTaskFilter}, which puts the values of the
 * request in the body and answers the refusal of the validation.
 */
public class VisJobPostingApiKeyOrSessionFilter implements Filter {

	/** The texts of this class. */
	enum Constants implements CcpJsonFieldName {
		/** The header of the API key. */
		apiKey,
		/** The method and the path of a request, as the routes that accept the API key are written. */
		ROUTE { public String getValue() { return "%s %s"; } },
		/**
		 * The only routes that accept the API key: {@code POST /resume/{email}/job-postings} and
		 * {@code GET /resume/{email}/job-postings/ddd/{ddd}}.
		 */
		API_KEY_ROUTES { public String getValue() { return "^(POST /resume/[^/]+/job-postings|GET /resume/[^/]+/job-postings/ddd/[0-9]+)/?$"; } },
	}

	/** The only routes that accept the API key. */
	private static final Pattern API_KEY_ROUTES = Pattern.compile(Constants.API_KEY_ROUTES.getValue());

	/** The filter of the session of a login. */
	private static final CcpPutSessionValuesAndExecuteTaskFilter SESSION_FILTER = new CcpPutSessionValuesAndExecuteTaskFilter(JnBusinessValidateSession.INSTANCE);

	/** The single instance: the class keeps no state. */
	public static final VisJobPostingApiKeyOrSessionFilter INSTANCE = new VisJobPostingApiKeyOrSessionFilter();

	private VisJobPostingApiKeyOrSessionFilter() {}

	/**
	 * Validates the request by the API key or by the session.
	 * @param req the request
	 * @param res the response
	 * @param chain the filter chain
	 */
	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {
		HttpServletRequest request = (HttpServletRequest) req;
		String apiKeyHeader = Constants.apiKey.getValue();
		String apiKey = request.getHeader(apiKeyHeader);
		boolean noApiKey = apiKey == null || apiKey.isBlank();

		if(noApiKey) {
			SESSION_FILTER.doFilter(req, res, chain);
			return;
		}

		String method = request.getMethod();
		String path = request.getServletPath();
		String routeTemplate = Constants.ROUTE.getValue();
		String route = String.format(routeTemplate, method, path);
		Matcher routeMatcher = API_KEY_ROUTES.matcher(route);
		boolean notARouteOfTheApiKey = false == routeMatcher.matches();

		if(notARouteOfTheApiKey) {
			SESSION_FILTER.doFilter(req, res, chain);
			return;
		}

		String trimmedApiKey = apiKey.trim();
		VisBusinessValidateTheJobPostingApiKey validation = new VisBusinessValidateTheJobPostingApiKey(trimmedApiKey);
		CcpPutSessionValuesAndExecuteTaskFilter apiKeyFilter = new CcpPutSessionValuesAndExecuteTaskFilter(validation);
		apiKeyFilter.doFilter(req, res, chain);
	}
}
