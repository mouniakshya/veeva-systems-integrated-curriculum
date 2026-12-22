
Feature: Login functionality

  Scenario Outline: Login with different credentials

    Given user is on the login page
    When user enters username "<username>"
    And user enters password "<password>"
    And user clicks on login button
    Then login result should be "<result>"

  Examples:
    | username      | password     | result  |
    | standard_user | secret_sauce | success |
    | wrong_user    | wrong_pass   | failure |
    | locked_out_user | secret_sauce | failure |
    | problem_user  | secret_sauce | success |
