package com.smartclaims.repository;

import com.smartclaims.model.Policy;
import java.util.*;

public class PolicyRepository {
    private final Map<String, Policy> policies = new LinkedHashMap<>();

    public void save(Policy p) { policies.put(p.getPolicyId(), p); }
    public Optional<Policy> findById(String id) { return Optional.ofNullable(policies.get(id)); }
    public Collection<Policy> findAll() { return policies.values(); }
}
