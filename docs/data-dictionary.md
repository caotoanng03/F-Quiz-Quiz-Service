# Data Dictionary

### 1. quizzes

Stores all quizzes created by hosts

| **Column Name**       | **Data Type**             | **Constraints / Default**           | **Description**                                   |
|------------------------|---------------------------|-------------------------------------|---------------------------------------------------|
| `quiz_id`              | `BIGINT` (PK)             | `IDENTITY(1,1)`                     | Internal quiz ID (primary key).                   |
| `quiz_uuid`            | `UNIQUEIDENTIFIER`        | `NOT NULL`, `DEFAULT NEWID()`       | Public quiz ID used externally.                   |
| `title`                | `NVARCHAR(255)`           | `NOT NULL`                          | Quiz title.                                       |
| `description`          | `NVARCHAR(MAX)`           | —                                   | Quiz description.                                 |
| `duration`             | `INT`                     | —                                   | Duration of the quiz in minutes.                  |
| `difficulty`           | `NVARCHAR(50)`            | —                                   | Difficulty level: *Easy*, *Medium*, or *Hard*.    |
| `max_attempts`         | `INT`                     | —                                   | Maximum number of attempts per participant.       |
| `quiz_type`            | `NVARCHAR(50)`            | `NOT NULL`                          | Type of quiz: *Gaming_station* or *Survey*.       |
| `show_correct_answers` | `BIT`                     | `DEFAULT 1`                         | Whether to show correct answers after submission. |
| `shuffle_questions`    | `BIT`                     | `DEFAULT 0`                         | Whether to randomize the order of questions.      |
| `shuffle_options`      | `BIT`                     | `DEFAULT 0`                         | Whether to randomize the order of options.        |
| `generate_fact`        | `BIT`                     | `DEFAULT 0`                         | Whether to auto-generate facts for results.       |
| `status`               | `NVARCHAR(50)`            | `DEFAULT 'draft'`                   | Quiz status: *Draft*, *Public*, or *Archived*.    |
| `created_by`           | `UNIQUEIDENTIFIER`        | —                                   | UUID of the quiz creator (host).                  |
| `created_at`           | `DATETIME2`               | `DEFAULT GETDATE()`                 | Creation timestamp.                               |
| `modified_at`          | `DATETIME2`               | —                                   | Last modification timestamp.                      |
| `modified_by`          | `UNIQUEIDENTIFIER`        | —                                   | UUID of the host who last modified the record.    |
| `deleted_by`           | `UNIQUEIDENTIFIER`        | —                                   | UUID of the host who deleted the quiz.            |
| `deleted_at`           | `DATETIME2`               | —                                   | Deletion timestamp.                               |


### 2. questions

Stores all quiz questions.

| **Column Name**   | **Data Type**        | **Constraints / Default**         | **Description**                                                        |
|--------------------|----------------------|-----------------------------------|------------------------------------------------------------------------|
| `question_id`      | `BIGINT` (PK)        | `IDENTITY(1,1)`                   | Internal question ID (primary key).                                    |
| `question_uuid`    | `UNIQUEIDENTIFIER`   | `DEFAULT NEWID()`                 | Public question ID used externally.                                    |
| `quiz_id`          | `BIGINT` (FK)        | —                                 | References the quiz’s primary key.                                     |
| `content`          | `NVARCHAR(MAX)`      | —                                 | Text of the question.                                                  |
| `type`             | `VARCHAR(30)`        | —                                 | Type of question: *MULTIPLE_CHOICE*, *TRUE_FALSE*, or *SINGLE_CHOICE*. |
| `order`            | `INT`                | —                                 | Display order of the question.                                         |
| `points`           | `INT`                | `DEFAULT 1`                       | Points awarded for the question (only for *GAMING_STATION* quizzes).   |
| `time_limit`       | `INT`                | `NULL = no limit`                 | Time limit to answer (in seconds).                                     |
| `status`           | `VARCHAR(30)`        | —                                 | *Active*, *Inactive*, or *Deleted*.                                    |
| `created_at`       | `DATETIME2`          | `DEFAULT GETDATE()`               | Creation timestamp.                                                    |
| `created_by`       | `UNIQUEIDENTIFIER`   | —                                 | UUID of the quiz host who created it.                                  |
| `updated_at`       | `DATETIME2`          | —                                 | Last modification timestamp.                                           |
| `updated_by`       | `UNIQUEIDENTIFIER`   | —                                 | UUID of the host who last updated the record.                          |
| `deleted_by`       | `UNIQUEIDENTIFIER`   | —                                 | UUID of the host who deleted the question.                             |
| `deleted_at`       | `DATETIME2`          | —                                 | Deletion timestamp.                                                    |


### 3. answer_options

Stores answer choices for questions.

| **Column Name**      | **Data Type**      | **Constraints / Default**  | **Description**                                                      |
|----------------------|--------------------|-----------------------------|----------------------------------------------------------------------|
| `answer_option_id`   | `BIGINT` (PK)      | `IDENTITY(1,1)`             | Internal answer option ID (primary key).                             |
| `answer_option_uuid` | `UNIQUEIDENTIFIER` | `DEFAULT NEWID()`           | Public unique identifier for the answer option.                      |
| `question_id`        | `BIGINT` (FK)      | —                           | References the question’s primary key.                               |
| `content`            | `NVARCHAR(MAX)`    | —                           | Text of the answer option.                                           |
| `is_correct`         | `BIT`              | `DEFAULT 0`                 | Marks whether the option is correct (*GAMING_STATION* quizzes only). |
| `status`             | `VARCHAR(20)`      | —                           | *Active*, *Inactive*, or *Deleted* status.                           |
| `order`              | `INT`              | —                           | The display order of choices                                         |
| `created_at`         | `DATETIME2`        | `DEFAULT GETDATE()`         | Creation timestamp.                                                  |
| `created_by`         | `UNIQUEIDENTIFIER` | —                           | UUID of the creator.                                                 |
| `updated_at`         | `DATETIME2`        | —                           | Last update timestamp.                                               |
| `updated_by`         | `UNIQUEIDENTIFIER` | —                           | UUID of the last host who updated the record.                        |
| `deleted_by`         | `UNIQUEIDENTIFIER` | —                           | UUID of the host who deleted the record.                             |
| `deleted_at`         | `DATETIME2`        | —                           | Deletion timestamp.                                                  |


### 4. quiz_attempts

Represents each participant’s quiz attempt (anonymous participants).

| **Column Name**     | **Data Type**       | **Constraints / Default** | **Description**                                         |
|----------------------|---------------------|----------------------------|---------------------------------------------------------|
| `attempt_id`         | `BIGINT` (PK)       | `IDENTITY(1,1)`            | Internal attempt ID (primary key).                      |
| `attempt_uuid`       | `UNIQUEIDENTIFIER`  | `DEFAULT NEWID()`          | Public unique identifier for the attempt.               |
| `quiz_id`            | `BIGINT` (FK)       | —                          | References the quiz’s primary key.                      |
| `nickname`           | `NVARCHAR(255)`     | —                          | Anonymous participant’s nickname.                       |
| `status`             | `VARCHAR(20)`       | —                          | *In_progress*, *Completed*, *Abandoned*, or *Time_out*. |
| `score`              | `DECIMAL(5,2)`      | —                          | Final score (applicable for *GAMING_STATION* quizzes).  |
| `correct_answers`    | `INT`               | `DEFAULT 0`                | Number of correct answers.                              |
| `total_questions`    | `INT`               | —                          | Total number of answered questions.                     |
| `time_spent`         | `INT`               | —                          | Total time spent (in seconds).                          |
| `generated_fact`     | `NVARCHAR(MAX)`     | —                          | Generated fact for *SURVEY* quizzes.                    |
| `started_at`         | `DATETIME2`         | `DEFAULT GETDATE()`        | Attempt start timestamp.                                |
| `completed_at`       | `DATETIME2`         | —                          | Attempt completion timestamp.                           |
| `created_at`         | `DATETIME2`         | `DEFAULT GETDATE()`        | Record creation timestamp.                              |


### 5. quiz_responses

Stores individual answers from participants during the quiz.

| **Column Name**     | **Data Type**       | **Constraints / Default** | **Description** |
|----------------------|---------------------|----------------------------|-----------------|
| `response_id`        | `BIGINT` (PK)       | —                          | Unique ID for each response. |
| `attempt_id`         | `BIGINT` (FK)       | —                          | References the quiz attempt (`quiz_attempts`). |
| `question_id`        | `BIGINT` (FK)       | —                          | References the quiz question (`questions`). |
| `answer_option_id`   | `BIGINT` (FK, NULL) | —                          | References the selected answer option, NULL for open-ended questions. |
| `answer_text`        | `NVARCHAR(MAX)`     | —                          | Text answer for open-ended questions. |
| `is_correct`         | `BIT`               | —                          | Indicates whether the answer is correct (used in *GAMING_STATION* mode). |
| `points_earned`      | `DECIMAL(5,2)`      | —                          | Points earned for the question. |
| `time_spent`         | `INT`               | —                          | Time spent on this question (in seconds). |
| `created_at`         | `DATETIME2`         | `DEFAULT GETDATE()`        | Timestamp when the response was submitted. |
