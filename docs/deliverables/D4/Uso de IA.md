# Documentation of AI Usage in the Project
**Course:** Design and Testing (Software Engineering Degree, University of Seville)  
**Academic Year:** <!-- e.g., 2025/2026 -->  
**Group/Team:** <!-- e.g., L4-03 Team 33 -->  
**Project Name:** <!-- e.g., Petris -->  
**Repository:** <!-- repo URL -->  
**Members (max. 6):** <!-- Full Name (US-Id / @us.es email) -->

## 1. Introduction

This document describes the use of AI in the project. The goal is to be transparent about the use of AI. As a reminder to students, we include a summary of what is indicated in the course syllabus:

### Policy Statement and Commitment

> **General Guiding Principles (summary):**
> - **Cognitive Dimension:** Working with AI **should not** reduce your ability to think clearly; use it to **facilitate**—not hinder—learning.
> - **Ethical Dimension:** The use of AI must be **transparent** and **aligned** with academic integrity.

**Specific Course Rules:**
- ✅ **AI for Code:** The use of generative technology to **complete or generate code examples** in assignments is allowed, but the **source must be explicitly cited**. Likewise, the student must **understand** and be able to **modify on request** any code submitted, being responsible for any behavior of the committed code before the professor and their peers. Remember: **You are responsible** for this code.
- ❌ **AI for Narrative:** Unless otherwise indicated, **AI may not** be used to **write narrative content** in submissions. It can be used as a **resource** during the process, but **not** to **answer on your behalf** in exercises.

**US Ethical Framework:** Consult and comply with what is indicated in the **Ethics and AI Guidelines** of the University of Seville: https://guiasbus.us.es/ia/etica

**Filling out this document is mandatory:** The **documentation of AI usage** is a **required deliverable** of the project.

## Summary by Sprint (1–4)
### Sprint X — Summary of AI Usage

Recorded uses: <!-- nº -->

Main areas: <!-- e.g., test generation, code skeletons, analysis and error resolution -->

Added value: <!-- summary -->

Relevant risks and mitigations: <!-- summary -->

Lessons learned: <!-- summary -->

Ethical AI use compliance checklist for sprint X:

- [ ] Every significant interaction is included in the Detailed Log with a link to the conversation.

- [ ] No AI was used for narrative (or documented authorization exists).

- [ ] Every accepted piece was understood and verified by humans (tests/review).

- [ ] Citations/Attributions included where applicable.

- [ ] AI was used without sharing personal/sensitive data that could be exposed to external tools.

Repeat this subsection for Sprints 2, 3 and 4.

## Detailed Record of AI Usage by Sprint

**Use one row per “significant use”** (idea suggested by AI, important code fragment modified, debugging an error you couldn’t solve on your own, test generation for production code, etc.). Do not include trivial details such as variable autocompletion or method signatures, or simple code generation (loops and data structure processing, formatting and/or CSS style creation, etc.).

### Sprint 1 detailed record of AI usage by sprint

|   # | Date and Time | Sprint | Member(s)    | **Tool & Version** | **Access** | **Link to Conversation / Prompt**                                             | **Purpose** | **Affected Artifacts** | **Human Verification** | **Risks & Mitigations** | **Result** |
|----:|--------------|:------:|--------------|----------------------------|------------|-------------------------------------------------------------------------------|---------------|------------------------|--------------------------|-----------------------------|---------------|
| 1.1 | 05/10/2025 20:16 |   1    | Kim Sacher   | ChatGPT (GPT-5, OpenAI, 2025) | web | Translate this document from Spanish to English, keeping the Markdown format. | Translated the IA usage document from Spanish to English | `docs/ai_usage.md`     | Checked and adjusted manually | Minor translation errors; reviewed by me | Accepted |
| 1.2 | 05/10/2025 18:30 |   1    | Anca Stanoev | ChatGPT (GPT-5, OpenAI, 2025) | web | How to format UML so lines don’t overlap | Improved UML layout and readability | `deliverables/D1/Análisis de requisitos del sistema.md`     | Verified visually | None; manually reviewed after changes | Accepted |

### Sprint 2

| # | Date and Time | Sprint | Member(s)                                               | **Tool & Version** | **Access** | **Link to Conversation / Prompt** | **Purpose** | **Affected Artifacts** | **Human Verification** | **Risks & Modifications** | **Result** |
|---:|--------------|:-----:|---------------------------------------------------------|----------------------------|------------|------------------------------------|---------------|--------------------------|--------------------------|-----------------------------|---------------|
| 2.1 | 23/10/2025 21:15 | 2 | Luc Henry Hirte & Anca Stanoev                          | ChatGPT (GPT-5, OpenAI, 2025) | web | – | Translation of documentation sections and adjustment of terminology for consistency | `docs/` | Verified manually | | – |
| 2.2 | 30/10/2025 19:30 | 2 | Kim Sacher, Fabian Baus, Tyler Kelsey & Luc Henry Hirte | ChatGPT (GPT-5, OpenAI, 2025) | web | – | Generated initial UI code based on our own design drafts | | Reviewed and tested by team | Minor adjustments for layout consistency | – |



### Sprint 3

| # | Date and Time | Sprint | Member(s) | **Tool & Version** | **Access** | Link | Purpose                                                                 | Affected Artifacts | Human Verification | Risks & Mitigations | Result |
|---:|--------------|:-----:|-----------|---------------------|------------|-------|-------------------------------------------------------------------------|---------------------|---------------------|----------------------|---------|
| 3.1 | 15/11/2025 18:20 | 3 | Kim Sacher & Fabian Baus | ChatGPT (GPT-5, OpenAI, 2025) | web | – | Support for the UI | `ui/` | Manual review | Only layout suggestions used | Accepted |
| 3.2 | 21/11/2025 19:40 | 3 | Tyler Kelsey & Anca Stanoev | ChatGPT (GPT-5, OpenAI, 2025) | web | – | help with debugging (test failures)                                     | `game/`, `tests/` | Tested in-game | None; manually reviewed after changes| Accepted |
| 3.3 | 27/11/2025 16:10 | 3 | Luc Henry Hirte | ChatGPT (GPT-5, OpenAI, 2025) | web | – | Short clarification on model structure                                  | `model/` | Checked manually | No code generated | Accepted |


### Sprint 4

| # | Date and Time    | Sprint | Member(s)                     | **Tool & Version** | **Access** | **Link to Conversation / Prompt** | **Purpose**                                               | **Affected Artifacts**             | **Human Verification** | **Risks & Mitigations**                                                                                | **Result**                                        |
|---:|------------------|:-----:|-------------------------------|----------------------------|------------|------------------------------------|-----------------------------------------------------------|------------------------------------|--------------------------|--------------------------------------------------------------------------------------------------------|---------------------------------------------------|
| 4.1 | 12/12/2025 19:30 | 4 | Fabian Baus                   | ChatGPT (GPT-5, OpenAI, 2025) | web | – | Fixing Test Errors                                        | `test/`                            | Manual review | Wrong test cases; manually verified                                                                    | Accepted                                          |
| 4.2 | 21/12/2025 20:40 | 4 | Kim Sacher                    | ChatGPT (GPT-5, OpenAI, 2025) | web | – | Testing and modifying Friends module                      | `friends/`, `tests/`               | Tested in-game | None; manually reviewed after changes                                                                  | Accepted                                          |
| 4.3 | 28/12/2025 11:00 | 4 | Tyler Kelsey & Kim Sacher     | ChatGPT (GPT-5, OpenAI, 2025) | web | – | Rework of Frontend                                        | `frontend/`                        | Tested in-game | None; manually reviewed after changes                                                                  | Accepted                                          |
| 4.4 | 04/01/2025 16:00 | 4 | Tyler Kelsey & Anca Stanoev   | ChatGPT (GPT-5, OpenAI, 2025) | web | – | debugging notifications                                   | `controller/`, `frontend/`         | Tested in-game | Manually reviewed after changes                                                                        | Accepted                                          |
| 4.5 | 10/01/2025 13:00 | 4 | Luc Henry Hirte & Fabian Baus | ChatGPT (GPT-5, OpenAI, 2025) | web | – | refactoring of map + fixing some bugs                     | `entities/`, `model/`, `services/` | Checked manually | Ideating and strategical advice                                                                        | Declined, since AI provided less than ideal ideas |
| 4.5 | 13/01/2025 15:00 | 4 | Fabian Baus                   | ChatGPT (GPT-5, OpenAI, 2025) | web | – | generating test data to test implementation of statistics | `data.sql`                         | Checked manually | Done to avoid having to write all the test data manually needed to properly test the statistic queries | Accepted                                          |


## Final Conclusions on the Use of AI in the Project
<!-- Here you should reflect on the role AI played in completing your project and the ways you consider most appropriate for its use in this context. If you have any curiosity or case that is noteworthy and may be useful for professors to know in order to guide other students in this regard, you may also include it here. -->

In this project AI was mainly use to provide basic functionalities such as basic code implementation tasks as well as ideating for general concepts of the project. It is to note that - eventhough AI was used to generate Ideas - the general conception of the code and the structure of the project has been done by humans, as AI is not capable of actually understanding context and making decisions but rather just continue the conversation in a logical way.

That being said AI was proven to be useful in summarizing large chunks of code und understand it as well as offering ideas, which then could be further develoed by the team.
All in all is the use of AI useful, but every proposal or snipped of code generated still has to be checked manually which reduces its overall value by a lot.

## Annex A) Inventory of AI Tools
|Tool|Version/Model|Provider|Access (web/plugin/API)| License/Plan | Notes|
|-----------|--------------|---------|-----------------------|---------------|--------------|
|<!-- e.g., ChatGPT (GPT-5) -->|<!-- 5 (2025)-->|<!-- OpenAI -->|<!-- web -->|<!-- pro -->|<!-- ... -->|

## Annex B) Glossary of Purposes

Idea/Exploration · Functional Code Generation · Debugging / Diagnosis · Test Generation (unit/integration/e2e) · Technical Design · Technical Documentation (non-narrative) ·  Refactoring.
