package bkav.com.springboot.payload.util;

import lombok.Getter;

@Getter
public enum AppErrors {

	UNKNOWN("ESv1-UNKNOWN", "Unknown error", 500),
	RESOURCE_NOT_FOUND("ESv1-101", "This resource is not found", 404),
	
	DSTOCK_VOTING_NOT_AVAILABLE_TIME("ESv1-101", "Error: Not available time for vote", 400),
	DSTOCK_VOTING_USER_HAS_VOTED("ESv1-102", "Error: User has voted", 400),
	INVALID_VOTE_VALUE("ESv1-103", "Error: Vote must be 'up' or 'down'", 400),
//	DSTOCK_VOTING_NOT_AVAILABLE_TIME("FFv4in-101", "", 400),

    ;

    private String code;
    private String message;
    private int httpStatus;

    private AppErrors(String code, String message, int httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
