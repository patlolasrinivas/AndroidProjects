# Review Android code

Run a read-only review with the `android-code-reviewer` subagent. Do not edit application source, Gradle, resources, or workflows.

1. Delegate the review to `android-code-reviewer`.
2. Review the current git diff when one exists. Otherwise review the Kotlin files the user named.
3. Ask the subagent to cover Kotlin, MVVM and Clean Architecture where the code has those layers, SOLID, Activity and Fragment lifecycle, memory leaks, coroutines and Flow, security, Retrofit error handling, dependency impact, API 24 compatibility, and missing unit tests.
4. Tell it to mark a topic N/A when this project has no such code.
5. Return the subagent report. Do not apply its suggestions unless the user asks for a fix.
