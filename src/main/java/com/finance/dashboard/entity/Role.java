package com.finance.dashboard.entity;

public enum Role {
    VIEWER,   // Read-only dashboard access
    ANALYST,  // Read records + access summaries/insights
    ADMIN     // Full access: manage users and records
}
