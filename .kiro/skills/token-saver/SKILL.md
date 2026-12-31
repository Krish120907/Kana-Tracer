---
name: token-saver
description: Use for every coding, debugging, build or content task in this project to keep token usage low.
---

# Token Saver

## Reading
- Search first (grep or file names), then read only the lines you need.
- Read only the sections of instructions.md that the current phase needs.
- Don't reread a file that is already in context and unchanged.
- Never open build/, .gradle/, APKs or whole dataset files. Sample 5 records.

## Commands
- Run Gradle with --quiet.
- Send long output to a log file and show only errors or the last 30 lines.
- Run the tests for what changed first. Run the full suite at phase end.

## Editing
- Make small targeted edits. Don't rewrite whole files.
- Generate and convert data with scripts. Don't type it out in chat.

## Replying
- Don't repeat code or file contents that are already on disk.
- Report in under 10 lines: changed, tested, untested, next.

## Never skip to save tokens
- Tests, error messages, Japanese checks or approval stops.
