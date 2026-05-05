package com.example.namma_shale.domain.model

enum class Category(val displayName: String) {
    SPORTS("Sports"),
    LAB("Laboratory"),
    TECHNOLOGY("Technology"),
    FURNITURE("Furniture"),
    OTHER("Other")
}

enum class Condition(val displayName: String) {
    WORKING("Working"),
    NEEDS_REPAIR("Needs Repair"),
    BROKEN("Broken/Lost")
}

enum class Source(val displayName: String) {
    GOVERNMENT("Government Grant"),
    SDMC("SDMC"),
    DONATION("Donation"),
    SCHOOL_FUND("School Fund")
}

enum class IssueType(val displayName: String) {
    LOST("Lost"),
    DAMAGED("Damaged"),
    STOLEN("Stolen"),
    MISPLACED("Misplaced"),
    WEAR_TEAR("Wear & Tear")
}

enum class IssueStatus(val displayName: String) {
    OPEN("Open"),
    UNDER_REVIEW("Under Review"),
    RESOLVED("Resolved")
}

enum class RepairPriority(val displayName: String) {
    HIGH("High"),
    MEDIUM("Medium")
}

enum class RepairStatus(val displayName: String) {
    PENDING("Pending SDMC"),
    IN_PROGRESS("In Progress"),
    REPAIRED("Repaired")
}
