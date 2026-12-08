package dev.assessment;

import java.util.List;

public record State(int capacity, List<String> enrolled, List<String> waiting) {}
