package com.workora.dto;

import java.util.List;

public record MatchResponse(
    WorkerProfileResponse worker,
    int score,
    List<String> matching,
    List<String> missing
) {}