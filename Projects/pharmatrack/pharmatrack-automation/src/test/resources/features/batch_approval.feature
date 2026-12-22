Feature: Pharmaceutical Batch Approval
  As a quality operations team
  We want quality inspections to control batch approval and distribution
  So that only safe, approved batches reach distribution

  Scenario: Approve a batch after successful inspection
    Given the quality inspector is logged in
    When the inspector submits a successful inspection
    Then the batch status should be Approved

  Scenario: Prevent distribution of a rejected batch
    Given the quality inspector is logged in
    When the inspector submits a failed inspection
    Then the batch status should be Rejected
    And the rejected batch cannot be approved for distribution
