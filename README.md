# Mastering Spring AI : Build AI with Java

Source code for the Udemy course, updated for **Spring Boot 4.2** and **Spring AI 2.1**.

Each section is its own Spring Boot project. Open the folder for the section you are on in IntelliJ IDEA (File > Open, then pick the section folder) and run `SupportAssistantApplication`.

All examples use **Floor Bank**, a made-up bank in India, and run on port **8081**.

## Sections

| Folder | Section | API keys needed |
|---|---|---|
| [`section-03-quickstart-chatclient`](section-03-quickstart-chatclient) | Quickstart Examples (ChatClient) | `OPENAI_API_KEY`, `ANTHROPIC_API_KEY` |
| [`section-04-prompt-and-prompttemplate`](section-04-prompt-and-prompttemplate) | Prompt & PromptTemplate | `OPENAI_API_KEY` |

Sections 1 and 2 (Introduction and Basic Concept of AI) have no code.

## Setting your API keys

The keys are never stored in the code. `application.properties` only reads them from environment variables:

```properties
spring.ai.openai.api-key=${OPENAI_API_KEY}
```

In IntelliJ IDEA: **Run > Edit Configurations > SupportAssistantApplication > Environment variables**, then add `OPENAI_API_KEY=...` (and `ANTHROPIC_API_KEY=...` for Section 3). Keep **Store as project file** unticked, so the keys stay on your machine.

## Section 3: Quickstart Examples (ChatClient)

```
section-03-quickstart-chatclient/src/main/java/com/floorbank/support/
├── controller/
│   ├── SupportController.java          03 Creating a ChatClient
│   ├── PaymentsController.java         04 Creating a ChatClient in Code
│   ├── ExplainController.java          05 The Fluent API
│   ├── ChargesController.java          06 Templates Inside a Call
│   ├── ResponseController.java         07 content() and chatResponse()
│   ├── FinishController.java           08 Finish Reasons
│   ├── TransactionController.java      09 Answers as Java Objects
│   ├── DisputeController.java          10 Making entity() Reliable
│   ├── ComplaintController.java        11 chatClientResponse() and Advisor Context
│   ├── StreamController.java           12 Streaming Answers
│   ├── FeeTipController.java           13 Java Objects from a Stream
│   ├── AssistantController.java        14 Default System Prompt
│   ├── CardHelpController.java         15 Other Defaults and How They Combine
│   ├── DeskController.java             16 Copying a Client with mutate() and clone()
│   ├── RoutingController.java          17 Several ChatClients, One Model Type
│   ├── SecondOpinionController.java    18 Different Providers in One App
│   ├── CompatController.java           19 OpenAI-Compatible Endpoints
│   ├── MessageInfoController.java      20 Message Metadata
│   └── UsageController.java            21 Response Metadata and Token Usage
├── config/
│   ├── PaymentsClientConfig.java       04
│   ├── DeskClientsConfig.java          17
│   ├── ProvidersConfig.java            18
│   └── CompatClientConfig.java         19
├── model/
│   ├── TransactionSummary.java         09
│   ├── DisputeTicket.java              10
│   └── FeeTip.java                     13
└── casestudy/
    ├── Complaint.java                  22 Case Study: Complaint Desk
    └── ComplaintDeskController.java    22
resources/static/case-study/index.html  22  → http://localhost:8081/case-study/index.html
```

## Section 4: Prompt & PromptTemplate

```
section-04-prompt-and-prompttemplate/src/main/java/com/floorbank/support/
├── controller/
│   ├── PromptController.java           02 Understanding Prompt
│   ├── PromptPracticeController.java   03 Prompt in Practice
│   ├── TemplateController.java         04 Working with PromptTemplate
│   ├── DeclinedController.java         05 Basic PromptTemplate Usage
│   ├── DocumentsController.java        06 Generating a List with PromptTemplate
│   ├── ChequeController.java           07 File-Based Templates
│   ├── SortController.java             08 Custom Delimiters
│   └── PatternsController.java         09 Prompt Engineering Patterns
└── casestudy/
    ├── StatementLine.java              10 Case Study: Statement Explainer
    └── StatementController.java        10
resources/prompts/
├── cheque-system.st                    07
├── cheque-user.st                      07
├── statement-system.st                 10
├── statement-labels.st                 10  (uses <lines> delimiters)
└── statement-summary.st                10
resources/static/statement/index.html   10  → http://localhost:8081/statement/index.html
```

Try these in the browser once the application is running:

| Lecture | URL |
|---|---|
| 02 | http://localhost:8081/prompt/history?question=Is it safe to send it by UPI instead? |
| 03 | http://localhost:8081/prompt/practice?question=Can I pay my electricity bill with a credit card?&language=Hindi |
| 04 | http://localhost:8081/template/pending?payment=card payment&amount=4500 |
| 05 | http://localhost:8081/template/declined?segment=senior citizen&product=debit card&merchant=a pharmacy |
| 06 | http://localhost:8081/template/documents?task=open a savings account |
| 07 | http://localhost:8081/template/cheque?amount=25000&payee=my landlord&reason=funds insufficient |
| 08 | http://localhost:8081/template/sort?message=Someone used my credit card abroad last night, I never left Pune |
| 09 | http://localhost:8081/patterns/label?entry=POS 4021 SWIGGY BANGALORE |
| 10 | http://localhost:8081/statement/index.html |

## Requirements

- JDK 25 or later
- Maven (IntelliJ IDEA includes it)
