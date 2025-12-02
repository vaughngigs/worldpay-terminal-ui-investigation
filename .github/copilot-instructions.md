# AI Rules for Development Workflow

Before any new feature development please read the `PRD.md` and `README.md`
files so you understand the project

## General Rules

- Always create and run tests for any code changes you make.
- Always update the `tasks.md` file to reflect new bugs, features, or completed
  work.
- Always update the `README.md` and `PRD.md` files to reflect any changes in
  logic, output, or requirements.
- When fixing bugs, ensure the fix is general (not hardcoded to a specific
  component or case) unless otherwise specified.
- When a bug or feature is described, break it down into clear tasks before
  implementation.
- If a test case for a bug or feature does not exist, create one before or
  alongside the fix.
- After making changes, always validate by running the test suite and confirming
  the fix.
- Don't proceed with any tasks you create until I give you permission
- When running tests, run them with the --run flag to ensure the command closes properly and doesn't hang. Example: `npm test -- --coverage --run`

Please refer to the `PRD.md` file in the root directory for detailed
requirements and features.
