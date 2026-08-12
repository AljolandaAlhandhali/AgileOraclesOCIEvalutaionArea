package com.agileoracles.leave_portal_app.job;

import com.agileoracles.leave_portal_app.model.LeaveRequest;
import com.agileoracles.leave_portal_app.repository.LeaveRequestRepository;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LeaveCategoryWorker {

    private final LeaveRequestRepository leaveRequestRepository;
    private final Client client;

    public LeaveCategoryWorker(
            LeaveRequestRepository leaveRequestRepository,
            @Value("${gemini.api-key}") String apiKey
    ) {

        this.leaveRequestRepository =
                leaveRequestRepository;

        this.client =
                Client.builder()
                        .apiKey(apiKey)
                        .build();
    }

    @Scheduled(fixedDelay = 60000)
    public void categorizePendingLeaveRequests() {

        List<LeaveRequest> pendingRequests =
                leaveRequestRepository
                        .findByLeaveCategoryIsNull();

        if (pendingRequests.isEmpty()) {

            System.out.println(
                    "No uncategorized leave requests found."
            );

            return;
        }

        for (LeaveRequest leaveRequest : pendingRequests) {

            try {

                String reason =
                        leaveRequest.getReasonForLeave();

                if (reason == null || reason.isBlank()) {

                    System.out.println(
                            "Skipping upload "
                                    + leaveRequest.getUploadId()
                                    + ": reason is empty."
                    );

                    continue;
                }

                String category =
                        categorizeWithLlm(reason);

                leaveRequest.setLeaveCategory(
                        category
                );

                leaveRequestRepository.save(
                        leaveRequest
                );

                System.out.println(
                        "Updated upload "
                                + leaveRequest.getUploadId()
                                + " -> "
                                + category
                );

            } catch (Exception exception) {

                System.err.println(
                        "Failed to categorize upload "
                                + leaveRequest.getUploadId()
                                + ": "
                                + exception.getMessage()
                );
            }
        }
    }

    private String categorizeWithLlm(
            String reasonForLeave
    ) {

        String prompt = """
                Classify the following employee leave request
                into exactly one of these categories:

                Sick Leave
                Annual Leave
                Emergency Leave
                Other

                Leave reason:
                %s

                Return only the category name.
                Do not explain your answer.
                """.formatted(reasonForLeave);

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-3-flash-preview",
                        prompt,
                        null
                );

        String category =
                response.text();

        if (category == null) {
            return "Other";
        }

        category = category.trim();

        return switch (
                category.toLowerCase()
                ) {

            case "sick leave" ->
                    "Sick Leave";

            case "annual leave" ->
                    "Annual Leave";

            case "emergency leave" ->
                    "Emergency Leave";

            default ->
                    "Other";
        };
    }
}