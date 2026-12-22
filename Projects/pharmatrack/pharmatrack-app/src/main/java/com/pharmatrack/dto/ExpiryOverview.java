package com.pharmatrack.dto;

import com.pharmatrack.model.Batch;
import java.util.List;

public class ExpiryOverview {
    private List<Batch> expiredBatches;
    private List<Batch> expiringSoonBatches;
    private int warningWindowDays;

    public ExpiryOverview(List<Batch> expiredBatches, List<Batch> expiringSoonBatches, int warningWindowDays) {
        this.expiredBatches = expiredBatches;
        this.expiringSoonBatches = expiringSoonBatches;
        this.warningWindowDays = warningWindowDays;
    }

    public List<Batch> getExpiredBatches() { return expiredBatches; }
    public List<Batch> getExpiringSoonBatches() { return expiringSoonBatches; }
    public int getWarningWindowDays() { return warningWindowDays; }
}
