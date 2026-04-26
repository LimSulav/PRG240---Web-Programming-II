Feature: Food Review Submission
  As a logged-in NepFoods user
  I want to submit food reviews via the REST API
  So that other users can discover great food around Nepal

  Background:
    Given the food review API is available

  Scenario: Successfully submit a food review with valid data
    When I submit a food review with the following data:
      | foodName       | location           | rating | reviewText                        |
      | Chicken Momo   | Thamel, Kathmandu  | 5      | Best momos I have ever tasted!    |
    Then the review should be submitted successfully
    And the response should contain the food name "Chicken Momo"

  Scenario: Submit a food review with a rating of 1
    When I submit a food review with the following data:
      | foodName       | location     | rating | reviewText                  |
      | Dal Bhat       | Patan        | 1      | Not worth the price at all. |
    Then the review should be submitted successfully
    And the response should contain the food name "Dal Bhat"

  Scenario: Submit a food review with missing food name should fail
    When I submit a food review with the following data:
      | foodName | location     | rating | reviewText          |
      |          | Kathmandu    | 3      | Decent place        |
    Then the review submission should fail with validation errors
    And the error response should contain a message for field "foodName"

  Scenario: Submit a food review with invalid rating (0) should fail
    When I submit a food review with the following data:
      | foodName    | location  | rating | reviewText        |
      | Newari Food | Bhaktapur | 0      | Zero rating test  |
    Then the review submission should fail with validation errors
    And the error response should contain a message for field "rating"

  Scenario: Submit a food review without review text should fail
    When I submit a food review with the following data:
      | foodName     | location  | rating | reviewText |
      | Thukpa Bowl  | Boudha    | 4      |            |
    Then the review submission should fail with validation errors
    And the error response should contain a message for field "reviewText"
