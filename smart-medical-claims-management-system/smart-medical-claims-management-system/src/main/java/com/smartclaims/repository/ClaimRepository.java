package com.smartclaims.repository;

import com.smartclaims.model.Claim;
import java.util.*;

public class ClaimRepository {
    private final Map<String, Claim> claims = new LinkedHashMap<>();

    public void save(Claim c) { claims.put(c.getClaimId(), c); }
    public Optional<Claim> findById(String id) { return Optional.ofNullable(claims.get(id)); }
    public List<Claim> findAll() { return new ArrayList<>(claims.values()); }
    public int count() { return claims.size(); }
}
