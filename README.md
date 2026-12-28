# Mastering Spring AI : Build AI with Java

Source code for the Udemy course, updated for **Spring Boot 4.2** and **Spring AI 2.1**.

Each section is its own Spring Boot project. Open the folder for the section you are on in IntelliJ IDEA (File > Open, then pick the section folder) and run `SupportAssistantApplication`.

All examples use **Floor Bank**, a made-up bank in India, and run on port **8081**.

## Sections

| Folder | Section | API keys needed |
|---|---|---|
| [`section-03-quickstart-chatclient`](section-03-quickstart-chatclient) | Quickstart Examples (ChatClient) | `OPENAI_API_KEY`, `ANTHROPIC_API_KEY` |
| [`section-04-prompt-and-prompttemplate`](section-04-prompt-and-prompttemplate) | Prompt & PromptTemplate | `OPENAI_API_KEY` |
| [`section-05-structured-output`](section-05-structured-output) | Structured Output | `OPENAI_API_KEY` |
| [`section-06-advisors`](section-06-advisors) | Advisors | `OPENAI_API_KEY` |
| [`section-07-memory-session-api`](section-07-memory-session-api) | Memory with the Session API | `OPENAI_API_KEY` |
| [`section-08-tool-calling`](section-08-tool-calling) | Tool Calling | `OPENAI_API_KEY` |
| [`section-09-efficient-tool-use`](section-09-efficient-tool-use) | Efficient Tool Use with ToolSearchTool | `OPENAI_API_KEY` |
| [`section-10-vector-databases`](section-10-vector-databases) | Vector Databases | `OPENAI_API_KEY` (and Docker for pg vector) |
| [`section-11-rag-and-metadata-filters`](section-11-rag-and-metadata-filters) | RAG and Metadata Filters | `OPENAI_API_KEY` (and Docker for pg vector and Redis) |
| [`section-12-image-generation-and-audio`](section-12-image-generation-and-audio) | Image Generation and Audio | `OPENAI_API_KEY` |
| [`section-13-decision-models`](section-13-decision-models) | Decision Models | `OPENAI_API_KEY` |
| [`section-14-model-context-protocol`](section-14-model-context-protocol) | Model Context Protocol (MCP) | `OPENAI_API_KEY` |
| [`section-15-ai-agents`](section-15-ai-agents) | AI Agents in Java with Spring AI | `OPENAI_API_KEY` |
| [`section-16-agentic-graphrag`](section-16-agentic-graphrag) | Agentic GraphRAG | `OPENAI_API_KEY` (and Docker for Neo4j) |
| [`section-17-security-in-spring-ai-and-mcp`](section-17-security-in-spring-ai-and-mcp) | Security in Spring AI and MCP | `OPENAI_API_KEY` |
| [`section-18-evaluation-testing-for-ai-responses`](section-18-evaluation-testing-for-ai-responses) | Evaluation Testing for AI Responses | `OPENAI_API_KEY` (and Docker for pg vector) |
| [`section-19-deterministic-ai`](section-19-deterministic-ai) | Deterministic AI | `OPENAI_API_KEY` |
| [`section-20-resilience-and-safety`](section-20-resilience-and-safety) | Resilience and Safety | `OPENAI_API_KEY` |
| [`section-21-observability`](section-21-observability) | Observability in Spring AI | `OPENAI_API_KEY` (and Docker for Zipkin) |
| [`section-22-running-llms-locally`](section-22-running-llms-locally) | Running LLMs Locally | No key (Docker for Ollama, Docker Desktop for Model Runner) |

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

## Section 5: Structured Output

```
section-05-structured-output/src/main/java/com/floorbank/support/
├── controller/
│   ├── TransferParseController.java    02 How Structured Output Works
│   ├── ListMapController.java          03 Lists and Maps
│   ├── ObjectsController.java          04 Java Objects
│   ├── NativeController.java           05 Provider-Native Structured Output
│   └── ValidationController.java       06 Schema Validation and Self-Correction
├── model/
│   ├── TransferRequest.java            02
│   ├── Merchant.java                   04
│   ├── DisputeReason.java              04
│   ├── CardDispute.java                04
│   └── PaymentBatch.java               05
└── casestudy/
    ├── Ticket.java                     07 Case Study: Triage Desk
    └── TriageController.java           07
resources/static/triage/index.html      07  → http://localhost:8081/triage/index.html
```

Try these in the browser once the application is running:

| Lecture | URL |
|---|---|
| 02 | http://localhost:8081/structured/how?message=Send 1,500 to Priya by UPI tomorrow |
| 03 | http://localhost:8081/structured/tips?topic=keeping my debit card safe |
| 03 | http://localhost:8081/structured/intent?message=Why was 250 rupees taken from my account for SMS alerts? |
| 04 | http://localhost:8081/structured/dispute?message=SoundZone Electronics in Pune charged me 4,999 rupees twice for one headphone order. Please block my card too. |
| 04 | http://localhost:8081/structured/payments?message=Pay 500 to the milkman by UPI today, 2,000 to Ravi for tuition by NEFT on Friday, and 1,200 for the gas cylinder tomorrow. |
| 05 | http://localhost:8081/structured/native/dispute?message=SoundZone Electronics in Pune charged me 4,999 rupees twice for one headphone order. Please block my card too. |
| 05 | http://localhost:8081/structured/native/payments?message=Pay 500 to the milkman by UPI today, 2,000 to Ravi for tuition by NEFT on Friday, and 1,200 for the gas cylinder tomorrow. |
| 06 | http://localhost:8081/structured/check/plain?message=FreshMart charged me 899 rupees twice for the same order. Please block my card. |
| 06 | http://localhost:8081/structured/check/validated?message=FreshMart charged me 899 rupees twice for the same order. Please block my card. |
| 06 | http://localhost:8081/structured/check/validated?message=Someone used my card at a petrol pump in Nagpur. I do not know the amount yet. Block it now! |
| 07 | http://localhost:8081/triage/index.html |

Lecture 06 logs each failed check as a `WARN` from `StructuredOutputValidationAdvisor` in the console.

## Section 6: Advisors

```
section-06-advisors/src/main/java/com/floorbank/support/
├── controller/
│   ├── LoggerController.java           02 Seeing the Request with SimpleLoggerAdvisor
│   ├── MaskingController.java          03 Writing an Advisor
│   ├── OrderController.java            04 Order and the Advisor Chain
│   ├── ChannelController.java          05 Context and Advisor Parameters
│   ├── KnownAnswerController.java      06 Answering without the Model
│   └── WordLimitController.java        07 Recursive Advisors
├── advisor/
│   ├── AccountMaskingAdvisor.java      03
│   ├── TraceAdvisor.java               04
│   ├── ChannelAdvisor.java             05
│   ├── KnownAnswerAdvisor.java         06
│   └── WordLimitAdvisor.java           07
├── model/
│   ├── CardDispute.java                02 (from Section 5)
│   ├── Merchant.java                   02 (from Section 5)
│   └── DisputeReason.java              02 (from Section 5)
└── casestudy/
    ├── ModelCallRecorder.java          08 Case Study: Support Desk
    └── SupportDeskController.java      08
resources/static/desk/index.html        08  → http://localhost:8081/desk/index.html
```

This section adds one line to `application.properties`, so the advisors' log lines show up in the console:

```properties
logging.level.org.springframework.ai.chat.client.advisor=DEBUG
```

Try these in the browser once the application is running:

| Lecture | URL |
|---|---|
| 02 | http://localhost:8081/advisors/logged?question=What is the daily UPI limit? |
| 02 | http://localhost:8081/advisors/logged/dispute?message=SoundZone Electronics in Pune charged me 4,999 rupees twice for one headphone order. |
| 03 | http://localhost:8081/advisors/masked?question=Why was money taken from account 004512349876? |
| 04 | http://localhost:8081/advisors/order/trace?question=How do I change my registered mobile number? |
| 04 | http://localhost:8081/advisors/order/leaky?question=Why was money taken from account 004512349876? |
| 04 | http://localhost:8081/advisors/order/safe?question=Why was money taken from account 004512349876? |
| 05 | http://localhost:8081/advisors/channel?question=How do I block my lost debit card?&channel=sms |
| 05 | http://localhost:8081/advisors/channel?question=How do I block my lost debit card?&channel=app |
| 05 | http://localhost:8081/advisors/channel?question=How do I block my lost debit card?&channel=branch |
| 06 | http://localhost:8081/advisors/known?question=What are your branch timings? |
| 06 | http://localhost:8081/advisors/known?question=How do I add a nominee to my account? |
| 07 | http://localhost:8081/advisors/short?question=Explain how a fixed deposit works. |
| 08 | http://localhost:8081/desk/index.html |

Watch the console for each lecture: the advisors log what they did (masked text, the order trace, the channel and reply length, known answers, and each word-limit attempt).

## Section 7: Memory with the Session API

```
section-07-memory-session-api/src/main/java/com/floorbank/support/
├── config/
│   └── SessionConfig.java                 02 Session API Concepts (in-memory SessionService)
├── session/
│   ├── SessionBasicsController.java       02 Session API Concepts
│   ├── SessionChatController.java         03 ChatClient Integration
│   ├── SessionFilterController.java       04 Event Filtering
│   ├── SessionCompactionController.java   05 Compaction
│   ├── SessionRecallController.java       06 Recall
│   ├── SessionSystemController.java       07 System Messages
│   ├── SessionJdbcController.java         08 JDBC Session Repository
│   └── MemoryMigrationController.java     09 Migrating from Chat Memory
└── casestudy/
    └── HelpDeskController.java            10 Case Study: Help Desk
resources/static/helpdesk/index.html       10  → http://localhost:8081/helpdesk/index.html
```

This section adds three dependencies (`spring-ai-session-advisor`, `spring-ai-starter-model-session-jdbc` and `h2`) and stores sessions in an H2 file:

```properties
spring.datasource.url=jdbc:h2:file:./data/floorbank
spring.ai.session.repository.jdbc.initialize-schema=always
```

The `data/` folder is created on the first run and is ignored by Git.

Try these in the browser once the application is running:

| Lecture | URL |
|---|---|
| 02 | http://localhost:8081/session/basics?customer=meera |
| 03 | http://localhost:8081/session/chat?session=meera-1&message=Hi, I'm Meera. My home loan instalment is 18,450 rupees, due on the 5th of every month. |
| 03 | http://localhost:8081/session/chat?session=meera-1&message=How much is my instalment, and when is it due? |
| 03 | http://localhost:8081/session/history?session=meera-1 |
| 04 | http://localhost:8081/session/filter?session=ravi-1&message=My debit card 4532 7788 1290 5561 was declined at a petrol pump. Why could that be? |
| 04 | http://localhost:8081/session/filter?session=asha-1&message=Which account did I tell you about earlier?&window=2 |
| 05 | http://localhost:8081/session/compact?session=kiran-1&message=I'm Kiran. I'm planning to buy a flat in Kharghar for 85 lakh rupees. |
| 05 | http://localhost:8081/session/compact/log?session=kiran-1 |
| 06 | http://localhost:8081/session/recall?session=farah-1&message=What was my landlord's name again, and how much did I send him? |
| 06 | http://localhost:8081/session/recall/view?session=farah-1 |
| 07 | http://localhost:8081/session/system/open?session=vikram-1&language=Hindi |
| 07 | http://localhost:8081/session/system/chat?session=vikram-1&message=Is a fixed deposit a good option for me? |
| 08 | http://localhost:8081/session/db/chat?session=sunil-1&message=I'd like to increase my credit card limit to 3 lakh rupees. |
| 08 | http://localhost:8081/session/db/rows?session=sunil-1 |
| 09 | http://localhost:8081/migrate/session?conversation=rohan-1&message=When does my deposit mature? |
| 09 | http://localhost:8081/migrate/stored?conversation=rohan-1 |
| 10 | http://localhost:8081/helpdesk/index.html |

Lectures 05 and 06 need a few messages in the same session before compaction runs (more than three turns for 05, more than two for 06).

## Section 8: Tool Calling

```
section-08-tool-calling/src/main/java/com/floorbank/support/
├── config/
│   └── SessionConfig.java                 11 (in-memory SessionService)
├── tools/
│   ├── AccountTools.java                  02 Your First Tool
│   ├── ToolBasicsController.java          02
│   ├── CardTools.java                     03 Tools That Take Action
│   ├── CardController.java                03
│   ├── TransactionTools.java              04 Tool Context
│   ├── ToolContextController.java         04
│   ├── ChequeBookTools.java               05 Return Direct
│   ├── ChequeBookController.java          05
│   ├── FixedDepositRates.java             06 Tools Without Annotations
│   ├── LoanCalculator.java                06
│   ├── ProgrammaticToolsController.java   06
│   ├── LoanStatusTools.java               07 Handling Tool Errors
│   ├── ToolErrorsController.java          07
│   ├── ExchangeRateTools.java             08 Tool Call Limits
│   ├── ToolLimitsController.java          08
│   ├── TransferTools.java                 09 Human in the Loop
│   ├── HumanInTheLoopController.java      09
│   ├── BranchTools.java                   10 Tool Argument Augmentation
│   ├── AugmentedToolsController.java      10
│   ├── RewardTools.java                   11 Tools with Session Memory
│   └── ToolSessionController.java         11
└── casestudy/
    ├── CardDeskTools.java                 12 Case Study: Card Services Desk
    └── CardDeskController.java            12
resources/static/carddesk/index.html       12  → http://localhost:8081/carddesk/index.html
```

Try these in the browser once the application is running:

| Lecture | URL |
|---|---|
| 02 | http://localhost:8081/tools/without?message=What is the balance of account FB-1042? |
| 02 | http://localhost:8081/tools/balance?message=Which account has more money, FB-1042 or FB-2087? |
| 03 | http://localhost:8081/tools/cards?message=I'm Olivia Bennett. I lost my debit card, please block it. |
| 03 | http://localhost:8081/tools/cards/list?customer=Olivia Bennett |
| 04 | http://localhost:8081/tools/transactions?customer=CUST-11&message=How much did I pay for electricity this month? |
| 04 | http://localhost:8081/tools/transactions?customer=CUST-12&message=Show me the transactions of customer CUST-11. |
| 05 | http://localhost:8081/tools/cheque-book?message=I'm Kavya Iyer. Please send me a cheque book with 50 leaves. |
| 05 | http://localhost:8081/tools/cheque-book/status?message=When will my cheque book CB-1001 arrive? |
| 06 | http://localhost:8081/tools/programmatic?message=I'm Rahul Mehta and I'm 67. What interest rate would I get on a 12 month fixed deposit? |
| 07 | http://localhost:8081/tools/errors/default?message=I'm Hannah Wells. Check my loan L-502, and if it fails, tell me the exact error. |
| 07 | http://localhost:8081/tools/errors/safe?message=I'm Hannah Wells. Check my loan L-502, and if it fails, tell me the exact error. |
| 08 | http://localhost:8081/tools/limits/strict?message=Convert 10,000 rupees into US dollars, euros, pounds, dirhams, Singapore dollars and yen. |
| 08 | http://localhost:8081/tools/limits/lenient?message=Convert 10,000 rupees into US dollars, euros, pounds, dirhams, Singapore dollars and yen. |
| 09 | http://localhost:8081/tools/transfer?message=I'm Ananya Shah. Please send 5,000 rupees to my payee Peter Walsh. |
| 09 | http://localhost:8081/tools/transfer/decide?requestId=REQUEST_ID&approve=true |
| 10 | http://localhost:8081/tools/augmented?message=I'm Kiran Desai. Is your Pune branch open this Saturday? |
| 11 | http://localhost:8081/tools/session/open?session=meghna-1&customer=Meghna Pillai |
| 11 | http://localhost:8081/tools/session/chat?session=meghna-1&message=How many reward points do I have? |
| 11 | http://localhost:8081/tools/session/chat?session=meghna-1&message=Redeem half of them, please. |
| 11 | http://localhost:8081/tools/session/log?session=meghna-1 |
| 12 | http://localhost:8081/carddesk/index.html |

For lecture 09, copy the `requestId` from the first answer into the decide URL. Watch the console for each lecture: every tool logs when it is called.

## Section 9: Efficient Tool Use with ToolSearchTool

Adds `spring-ai-starter-tool-search-advisor`, and `spring-ai-vector-store` for the vector index (lecture 06).

```
section-09-efficient-tool-use/src/main/java/com/floorbank/support/
├── toolsearch/
│   ├── BankServiceTools.java              02 The Cost of Many Tools (24 tools)
│   ├── ToolCostController.java            02
│   ├── ToolSearchController.java          03 Your First Tool Search
│   ├── StepLogAdvisor.java                04 Watching the Search Steps
│   ├── SearchStepsController.java         04
│   ├── LuceneSearchController.java        05 Keyword Search with Lucene
│   ├── VectorSearchController.java        06 Semantic Search with a Vector Index
│   ├── LoggingToolIndex.java              07 The Decision Index
│   ├── DecisionSearchController.java      07
│   ├── TuningController.java              08 Tuning the Search
│   ├── LoggingEvictionStrategy.java       09 Sessions and Index Eviction
│   └── SessionsController.java            09
└── casestudy/
    ├── BranchDeskTools.java               10 Case Study: Branch Service Desk
    └── BranchDeskController.java          10
resources/static/branchdesk/index.html     10  → http://localhost:8081/branchdesk/index.html
```

Try these in the browser once the application is running:

| Lecture | URL |
|---|---|
| 02 | http://localhost:8081/tool-search/cost/all?message=I'm Aditi Sharma. What time does your Pune branch close on Saturday? |
| 02 | http://localhost:8081/tool-search/cost/one?tool=branchHours&message=I'm Aditi Sharma. What time does your Pune branch close on Saturday? |
| 03 | http://localhost:8081/tool-search/ask?session=aditi-1&message=I'm Aditi Sharma. What time does your Pune branch close on Saturday? |
| 03 | http://localhost:8081/tool-search/ask?session=william-2&message=I'm William Clarke. I lost my credit card C-302. Please block it. |
| 04 | http://localhost:8081/tool-search/steps?session=karan-1&message=I'm Karan Malhotra. What is the exchange rate for US dollars today? |
| 04 | http://localhost:8081/tool-search/steps?session=grace-1&message=I'm Grace Thompson. Set the daily limit of my card C-301 to 20,000 rupees, and tell me when my electricity bill is due. |
| 05 | http://localhost:8081/tool-search/lucene?session=anjali-1&message=I'm Anjali Desai. Please open a fixed deposit of 1 lakh rupees for 12 months from my account FB-1042. |
| 05 | http://localhost:8081/tool-search/lucene?session=henry-1&strict=true&message=I'm Henry Walsh. Did my payment with reference PAY-5521 go through? |
| 06 | http://localhost:8081/tool-search/vector?session=kavitha-2&message=I'm Kavitha Reddy. I'm flying to New York next week. How many rupees will I need for 500 US dollars? |
| 06 | http://localhost:8081/tool-search/vector?session=thomas-1&message=I'm Thomas Wright. Someone snatched my wallet at the station, and my debit card C-301 was inside. Make sure nobody can use it. |
| 07 | http://localhost:8081/tool-search/decision?session=pooja-1&message=I'm Pooja Menon. My rent goes to my landlord Suresh Patil on 5 January 2027. Please set up 25,000 rupees to him for that day. |
| 07 | http://localhost:8081/tool-search/decision?session=edward-1&message=I'm Edward Collins. Can you recommend a good biryani place near your Mumbai branch? |
| 08 | http://localhost:8081/tool-search/tuning?session=ritu-1&message=I'm Ritu Agarwal. I'm 66. What interest rate would I get on a 12 month fixed deposit? |
| 08 | http://localhost:8081/tool-search/tuning?session=ritu-2&tuned=true&message=I'm Ritu Agarwal. I'm 66. What interest rate would I get on a 12 month fixed deposit? |
| 08 | http://localhost:8081/tool-search/tuning?session=charlotte-1&tuned=true&message=I'm Charlotte Evans. Book me an appointment at the Pune branch on 4 January 2027, and tell me the nearest cash machine to Koregaon Park. |
| 09 | http://localhost:8081/tool-search/sessions/ask?session=vikram-1&message=I'm Vikram Joshi. What is the balance of my account FB-1042? |
| 09 | http://localhost:8081/tool-search/sessions/ask?session=emily-1&message=I'm Emily Harris. When is my electricity bill due? |
| 09 | http://localhost:8081/tool-search/sessions/ask?session=vikram-2&message=I'm Vikram Joshi. Show me the last five transactions on FB-1042. |
| 09 | http://localhost:8081/tool-search/sessions/end?session=emily-1 |
| 10 | http://localhost:8081/branchdesk/index.html |

The console shows each step: the tools sent on every model call, the search queries and scores, and evicted sessions.

## Section 10: Vector Databases

Adds `spring-ai-pgvector-store`, the `postgresql` driver, `HikariCP` and `spring-boot-docker-compose`, plus `spring-ai-vector-store` for the in-memory store.

```
section-10-vector-databases/
├── compose.yaml                           05 PgVector with Docker (pgvector/pgvector:pg17 on port 5433)
└── src/main/java/com/floorbank/support/
    ├── vector/
    │   ├── EmbeddingController.java       03 Embeddings in Code
    │   ├── PolicyStoreController.java     04 The VectorStore API (SimpleVectorStore)
    │   ├── PgVectorConfig.java            05 PgVector with Docker
    │   ├── PgVectorController.java        05
    │   ├── PgSearchController.java        06 Searching PgVector
    │   ├── LoggingBatchingStrategy.java   07 Batching and Schema Initialization
    │   ├── BranchDirectoryController.java 07
    │   ├── RateCardController.java        08 Upsert with Your Own Embeddings
    │   └── CleanupController.java         09 Deleting Documents
    └── policysearch/
        ├── PolicyLibrary.java             11 Case Study: Floor Bank Policy Search
        └── PolicySearchController.java    11
resources/static/policysearch/index.html   11  → http://localhost:8081/policysearch/index.html
```

Lectures 01, 02 (Cosine Similarity) and 10 (Choosing a Vector Store) have no code.

**Docker:** start Docker Desktop before running the application. `spring-boot-docker-compose` starts the pg vector container from `compose.yaml` and stops it when the application stops. The first start downloads the image, so it takes a little longer. The data stays in the container between runs.

The connection settings are in `application.properties`. The password defaults to `floorbank`, the same as in `compose.yaml`, and can be changed with a `PGVECTOR_PASSWORD` environment variable:

```properties
floorbank.vector.url=jdbc:postgresql://localhost:5433/floorbank
floorbank.vector.username=floorbank
floorbank.vector.password=${PGVECTOR_PASSWORD:floorbank}
logging.level.org.springframework.jdbc.core.JdbcTemplate=DEBUG
```

The DEBUG line shows the SQL that pg vector runs (searches, inserts, deletes) in the console.

Try these in the browser once the application is running:

| Lecture | URL |
|---|---|
| 03 | http://localhost:8081/vector/embed?text=I'm Sneha Iyer. I lost my debit card, please block it. |
| 03 | http://localhost:8081/vector/similarity?a=I lost my debit card, please block it&b=Someone stole my wallet with my card inside |
| 03 | http://localhost:8081/vector/similarity?a=I lost my debit card, please block it&b=What interest does a one year fixed deposit pay? |
| 03 | http://localhost:8081/vector/similarity?a=I lost my debit card, please block it&b=Someone stole my wallet with my card inside&model=text-embedding-3-small |
| 03 | http://localhost:8081/vector/rank?question=I'm James Porter. My wallet was snatched at the station. |
| 04 | http://localhost:8081/vector/store/load |
| 04 | http://localhost:8081/vector/store/search?query=I'm Rohit Nair. My card was stolen at the mall, what should I do? |
| 04 | http://localhost:8081/vector/store/search?query=I'm Charlotte Davies. I'm 68. Do I get a better rate on a deposit?&topK=2 |
| 04 | http://localhost:8081/vector/store/search?query=I'm Charlotte Davies. I'm 68. Do I get a better rate on a deposit?&threshold=0.8 |
| 05 | http://localhost:8081/vector/pg/load |
| 05 | http://localhost:8081/vector/pg/search?query=I'm Ankit Verma. What documents do I need to open a savings account? |
| 05 | http://localhost:8081/vector/pg/search?query=I'm Tom Harrison. How can I get a locker at my branch? |
| 06 | http://localhost:8081/vector/pg/find?query=I'm Divya Rao. Can I send money to another bank late at night? |
| 06 | http://localhost:8081/vector/pg/find?query=I'm Divya Rao. Can I send money to another bank late at night?&threshold=0.8 |
| 06 | http://localhost:8081/vector/pg/find?query=I'm Jack Morgan. Will it rain in London this weekend?&threshold=0.8 |
| 07 | http://localhost:8081/vector/branches/load |
| 07 | http://localhost:8081/vector/branches/search?query=I'm Sanjay Kapoor. Which branch in Pune can change rupees into dollars? |
| 07 | http://localhost:8081/vector/branches/search?query=I'm Hannah Lewis. I use a wheelchair. Which Kochi branch can I get into easily? |
| 08 | http://localhost:8081/vector/rates/sync |
| 08 | http://localhost:8081/vector/rates/search?query=I'm Nikhil Bose. What does a one year fixed deposit pay? |
| 08 | http://localhost:8081/vector/rates/sync?fdRate=7.25 |
| 08 | http://localhost:8081/vector/rates/search?query=I'm Emma Collins. What interest would I get on a fixed deposit for twelve months? |
| 09 | http://localhost:8081/vector/cleanup/topics |
| 09 | http://localhost:8081/vector/cleanup/retire?key=savings |
| 09 | http://localhost:8081/vector/cleanup/topic?topic=branch |
| 11 | http://localhost:8081/policy-search/load |
| 11 | http://localhost:8081/policysearch/index.html |

## Section 11: RAG and Metadata Filters

Builds on Section 10 (same `compose.yaml` and `PgVectorConfig`). Adds the document readers (`spring-ai-pdf-document-reader`, `spring-ai-markdown-document-reader`, `spring-ai-tika-document-reader`, `spring-ai-jsoup-document-reader`), `spring-ai-vector-store-advisor` for the `QuestionAnswerAdvisor`, `spring-ai-rag` for modular RAG, and for the semantic cache `spring-ai-redis-semantic-cache`, `spring-ai-autoconfigure-vector-store-redis-semantic-cache`, `spring-ai-transformers` and `spring-boot-starter-data-redis`.

```
section-11-rag-and-metadata-filters/
├── compose.yaml                             pg vector (port 5433)
├── compose-redis.yaml                       17 Semantic Caching (redis:8 on port 6379)
└── src/main/java/com/floorbank/support/
    ├── vector/PgVectorConfig.java           the pg vector store from Section 10
    ├── etl/
    │   ├── DocumentBasicsController.java    02 The ETL Pipeline and the Document Class
    │   ├── PolicyIngestController.java      03 ETL Pipeline Example
    │   ├── ReadersController.java           04 Readers: PDF and JSON
    │   ├── MoreReadersController.java       05 Readers: Markdown, Tika and HTML
    │   ├── ChunkingController.java          06 Splitting with Chunk Overlap
    │   └── EnrichedIngestController.java    07 Metadata Enrichment
    ├── filters/
    │   ├── OfferCatalog.java                08 Why Filters: Searching without Metadata
    │   ├── OfferStore.java                  08
    │   ├── OfferSearchController.java       08
    │   ├── FilterExpressionController.java  09 Filter Expressions: Text and Builder
    │   ├── CombinedFilterController.java    10 Combining Filters: and, or, and Grouping
    │   ├── RangeListController.java         11 Ranges, Lists and Null Checks
    │   └── UserFilterController.java        12 Filters from User Input
    ├── rag/
    │   ├── RagBasicsController.java         13 RAG Concepts
    │   ├── PolicyAdvisorController.java     14 QuestionAnswerAdvisor
    │   ├── ModularRagController.java        15 Modular RAG
    │   ├── ScopedRagController.java         16 Filtering at Question Time
    │   └── CachedRagController.java         17 Semantic Caching
    └── assistant/
        └── PolicyAssistantController.java   18 Case Study: Policy Assistant
resources/docs/                              policy files for the readers and the etl pipeline
```

Lecture 01 (Introduction) has no code.

**Docker:** start Docker Desktop before running the application. `spring.docker.compose.file` lists both compose files, so pg vector and Redis start together. The first start downloads the Redis image.

```properties
spring.docker.compose.file=compose.yaml,compose-redis.yaml
spring.data.redis.client-type=jedis
spring.ai.vectorstore.redis.semantic-cache.similarity-threshold=0.9
logging.level.org.springframework.ai.vectorstore.redis=DEBUG
```

The semantic cache scores similarity as (1 + cosine) / 2, so 0.9 means a cosine of 0.8. The DEBUG line shows the cache scores in the console; remove it when you no longer need it.

Try these in the browser once the application is running:

| Lecture | URL |
|---|---|
| 02 | http://localhost:8081/etl/document?text=Branch note: Karthik Rao asked to close his recurring deposit early.&product=deposits&city=Chennai |
| 02 | http://localhost:8081/etl/pipeline |
| 03 | http://localhost:8081/etl/ingest |
| 03 | http://localhost:8081/etl/search?query=I'm Deepak Joshi. Can I pay off my home loan early without a charge? |
| 04 | http://localhost:8081/readers/pdf |
| 04 | http://localhost:8081/readers/json |
| 05 | http://localhost:8081/readers/markdown |
| 05 | http://localhost:8081/readers/office |
| 05 | http://localhost:8081/readers/html |
| 06 | http://localhost:8081/etl/split?minChars=100&overlap=15 |
| 06 | http://localhost:8081/etl/split/find?query=I'm Emily Clarke. How much is an RTGS transfer at a branch?&minChars=100&overlap=15 |
| 07 | http://localhost:8081/etl/enriched/ingest |
| 07 | http://localhost:8081/etl/enriched/search?query=I'm Amelia Grant. How much is a new debit card if mine is damaged? |
| 08 | http://localhost:8081/offers/load |
| 08 | http://localhost:8081/offers/search?query=I'm Rahul Desai from Pune. What home loan rate can I get? |
| 09 | http://localhost:8081/offers/filter/text?query=I'm Rahul Desai from Pune. What home loan rate can I get?&filter=city == 'Pune' |
| 09 | http://localhost:8081/offers/filter/builder?query=I'm Grace Turner, 67, living in Delhi. Which fixed deposit suits me?&city=Delhi |
| 09 | http://localhost:8081/offers/filter/compare |
| 10 | http://localhost:8081/offers/combined/and?query=I'm Kavita Rao, salaried, in Delhi. Which loans can I get?&city=Delhi&segment=salaried |
| 10 | http://localhost:8081/offers/combined/or?query=I'm Oliver Bennett, moving from Pune to Mumbai. What home loans do you have?&city=Pune&otherCity=Mumbai |
| 10 | http://localhost:8081/offers/combined/group?query=I'm a senior citizen. Where can I keep my savings safely? |
| 11 | http://localhost:8081/offers/range?query=I'm Priyanka Shah. I want a loan with a rate between 8 and 9 percent.&minRate=8&maxRate=9 |
| 11 | http://localhost:8081/offers/list?query=I'm Jack Wilson, a student. What can I open in Pune or Chennai?&cities=Pune,Chennai&notSegment=business |
| 11 | http://localhost:8081/offers/festive/load |
| 11 | http://localhost:8081/offers/festive?query=Any festive offers? (fails on pg vector: null checks are not supported) |
| 11 | http://localhost:8081/offers/festive/ending?query=Any festive offers?&date=2027-01-31 |
| 12 | http://localhost:8081/offers/user/unsafe?query=I'm Sneha Iyer from Pune. Which home loan suits me?&city=Pune' \|\| city == 'Mumbai |
| 12 | http://localhost:8081/offers/user/safe?query=I'm Sneha Iyer from Pune. Which home loan suits me?&city=Pune |
| 12 | http://localhost:8081/offers/user/ask?question=I'm Thomas Clarke, a senior citizen living in Delhi. Where can I keep my savings safely? |
| 13 | http://localhost:8081/rag/plain?question=I'm Arjun Menon. I lost my Floor Bank debit card. What does a replacement cost? |
| 13 | http://localhost:8081/rag/manual?question=I'm Arjun Menon. I lost my Floor Bank debit card. What does a replacement cost? |
| 14 | http://localhost:8081/rag/advisor?question=I'm Rohan Desai. Is there a fee if I miss a home loan instalment? |
| 14 | http://localhost:8081/rag/advisor/helpdesk?question=I'm Lucy Harper. Can I book a train ticket through Floor Bank? |
| 15 | http://localhost:8081/rag/modular/naive?question=मैं काव्या रेड्डी हूँ। मेरा डेबिट कार्ड खो गया है। नया कार्ड कितने का मिलेगा? |
| 15 | http://localhost:8081/rag/modular/advanced?question=मैं काव्या रेड्डी हूँ। मेरा डेबिट कार्ड खो गया है। नया कार्ड कितने का मिलेगा? |
| 16 | http://localhost:8081/rag/scoped/all?question=I'm Neha Kapoor. What charges should I know about? |
| 16 | http://localhost:8081/rag/scoped/page?question=I'm Neha Kapoor. What charges should I know about?&product=home loan |
| 16 | http://localhost:8081/rag/scoped/customer?question=I'm William Scott. What charges should I know about?&products=savings account,debit card |
| 17 | http://localhost:8081/rag/cached/clear |
| 17 | http://localhost:8081/rag/cached?question=What is the late fee for a missed home loan instalment? |
| 17 | http://localhost:8081/rag/cached?question=What's the late fee if I miss a home loan instalment? |
| 18 | http://localhost:8081/policy-assistant/ingest |
| 18 | http://localhost:8081/policy-assistant/ask?question=Can I pay off my home loan early?&product=home loan |
| 18 | http://localhost:8081/policy-assistant/ask?question=Is there a fee for paying my home loan off early?&product=home loan |

Run lecture 03 (`/etl/ingest`) before 13 to 17, since they search the `policy_chunks` table, and lecture 07 before 16.

## Section 12: Image Generation and Audio

Needs only `spring-ai-starter-model-openai`: the image, transcription, speech and moderation models are all auto-configured. No Docker and no vector store.

```
section-12-image-generation-and-audio/
└── src/main/
    ├── java/com/floorbank/support/
    │   ├── vision/
    │   │   ├── ImageQuestionController.java        02 Sending Images to a Chat Model
    │   │   └── ChequeReaderController.java         03 Reading a Photo into Structured Output
    │   ├── images/
    │   │   ├── ImageBasicsController.java          04 The ImageModel API
    │   │   ├── BannerController.java               05 Generating Images with OpenAI
    │   │   └── ImageQualityController.java         06 Image Options: Size, Quality and Format
    │   ├── audio/
    │   │   ├── VoicemailController.java            07 Audio Transcription: Speech to Text
    │   │   ├── TranscriptionOptionsController.java 08 Transcription Options
    │   │   ├── SpokenReplyController.java          09 Text to Speech: The TextToSpeechModel API
    │   │   └── SpeechOptionsController.java        10 Voices, Formats and Streaming Speech
    │   ├── moderation/
    │   │   └── MessageModerationController.java    11 Moderation Models
    │   └── complaintdesk/
    │       └── VoiceComplaintDeskController.java   12 Case Study: Voice Complaint Desk
    └── resources/static/
        ├── photos/                                 card, ATM and cheque photos (drawn for the course)
        └── voicemails/                             customer voicemails (made with stock voices)
```

Lecture 01 (Introduction) has no code. Generated images are saved in `generated-images/` and spoken replies in `generated-audio/`, next to the project. Image generation is the slowest and most costly call here, so try the image URLs a few at a time.

Try these in the browser once the application is running:

| Lecture | URL |
|---|---|
| 02 | http://localhost:8081/vision/ask?photo=damaged-card-front&question=I'm Ritika Sharma. My card is cracked. Can I still use it? |
| 02 | http://localhost:8081/vision/ask?photo=atm-error&question=I'm Daniel Hughes. What does this ATM screen mean? |
| 02 | http://localhost:8081/vision/ask/both-sides?question=Is this card damaged on either side? |
| 03 | http://localhost:8081/vision/cheque?photo=cheque-anjali |
| 03 | http://localhost:8081/vision/cheque?photo=cheque-george |
| 04 | http://localhost:8081/images/generate?prompt=A young couple holding the keys to their first flat in Pune, warm evening light |
| 05 | http://localhost:8081/images/banner?scene=a gold loan offer for Diwali, a grandmother lighting diyas with her grandson&format=wide&quality=medium |
| 05 | http://localhost:8081/images/banner?scene=a fixed deposit offer, a retired couple having tea in a garden&format=square&quality=low |
| 06 | http://localhost:8081/images/compare?scene=A home loan banner for an Indian bank: a young couple in Nagpur holding the keys to their first flat, no words or letters |
| 07 | http://localhost:8081/voicemails/priya-bill-payment.mp3 |
| 07 | http://localhost:8081/voicemail/text?voicemail=priya-bill-payment |
| 07 | http://localhost:8081/voicemail/transcribe?voicemail=oliver-debit-card |
| 08 | http://localhost:8081/voicemail/hinted?voicemail=oliver-debit-card&hint=false |
| 08 | http://localhost:8081/voicemail/hinted?voicemail=oliver-debit-card&hint=true |
| 08 | http://localhost:8081/voicemail/timeline?voicemail=rahul-neft-transfer |
| 09 | http://localhost:8081/speech/say?text=Hello Oliver, this is Floor Bank. Your new debit card is on its way. |
| 09 | http://localhost:8081/speech/reply?name=Priya&topic=bill-payment |
| 10 | http://localhost:8081/speech/voice?name=Anita&voice=coral&speed=0.9 |
| 10 | http://localhost:8081/speech/voice?name=Edward&voice=onyx |
| 10 | http://localhost:8081/speech/formats?name=Anita |
| 10 | http://localhost:8081/speech/stream-timing?name=Edward |
| 11 | http://localhost:8081/moderation/check?message=My card has been blocked for the third time this month. I am really fed up with this! |
| 11 | http://localhost:8081/moderation/complaint?name=George&message=If my refund isn't back by Friday, I'll come to your branch and smash every window. |
| 12 | http://localhost:8081/complaint-desk/process?voicemail=priya-bill-payment |
| 12 | http://localhost:8081/complaint-desk/process?voicemail=thomas-card-declined |

The `reply-....mp3` file names returned by lectures 09, 10 and 12 play at http://localhost:8081/speech/file/ followed by the file name.

## Section 13: Decision Models

Needs only `spring-ai-starter-model-openai`: it auto-configures an `OpenAiDecisionModel` (model `gpt-6-luna`) next to the chat model. No Docker and no vector store.

```
section-13-decision-models/
└── src/main/java/com/floorbank/support/
    ├── decision/
    │   ├── WhyDecisionController.java          02 Why Decision Models
    │   ├── AccountClosureController.java       03 Your First Decision: Yes or No
    │   ├── TopicRouterController.java          04 Choosing One of Several
    │   ├── UrgencyController.java              05 Levels on a Scale
    │   ├── MessageReviewController.java        06 Several Questions in One Call
    │   ├── DecisionInputsController.java       07 Inputs: Text, Fields and Conversations
    │   ├── ConfidenceThresholdController.java  08 Confidence Thresholds and Safe Defaults
    │   ├── DecisionOptionsController.java      09 Decision Options and Providers
    │   └── GuardrailController.java            10 Decisions as Guardrails
    └── disputes/
        └── CardDisputeRouterController.java    11 Case Study: Card Dispute Router
```

Lecture 01 (Introduction) has no code. The last URL of lecture 08 sends an empty message on purpose, to show the safe default when the call fails. The `millis=50` URL of lecture 09 is meant to fail.

Try these in the browser once the application is running:

| Lecture | URL |
|---|---|
| 02 | http://localhost:8081/decision/why/chat?message=I see a charge of 8,450 rupees from an electronics shop in Chennai yesterday. I was in Pune all day and my card is still with me. |
| 02 | http://localhost:8081/decision/why/decide?message=I see a charge of 8,450 rupees from an electronics shop in Chennai yesterday. I was in Pune all day and my card is still with me. |
| 02 | http://localhost:8081/decision/why/decide?message=There is a 15,000 rupee payment at a jewellery shop on my card. My son had my card last weekend, so maybe he used it, I'm not sure. |
| 03 | http://localhost:8081/decision/closure?message=Please close my credit card account, I never use it. |
| 03 | http://localhost:8081/decision/closure?message=I'm moving back to London next month, so please close my savings account and send the balance to my UK account. |
| 03 | http://localhost:8081/decision/closure?message=I want to close my account. |
| 04 | http://localhost:8081/decision/topic?message=I was charged twice at a hotel in Goa. |
| 04 | http://localhost:8081/decision/topic?message=My EMI was taken from my account twice this month. |
| 04 | http://localhost:8081/decision/topic?message=My payment to the gas company failed when I used my debit card online. |
| 05 | http://localhost:8081/decision/urgency?message=My salary was supposed to arrive this morning and I still can't see it. |
| 05 | http://localhost:8081/decision/urgency?message=I'm at Mumbai airport, my card is blocked and I have no other way to pay for my taxi. |
| 05 | http://localhost:8081/decision/urgency?message=Your app keeps logging me out. Very annoying, I'm thinking of leaving Floor Bank. |
| 06 | http://localhost:8081/decision/review/three-calls?message=Someone withdrew 20,000 rupees from my account at an ATM in Kolkata last night. I live in Bengaluru and my card is in my wallet. |
| 06 | http://localhost:8081/decision/review/one-call?message=Someone withdrew 20,000 rupees from my account at an ATM in Kolkata last night. I live in Bengaluru and my card is in my wallet. |
| 06 | http://localhost:8081/decision/review/one-call?message=Can I increase my recurring deposit from 5,000 to 8,000 rupees a month? |
| 07 | http://localhost:8081/decision/inputs/transaction?amount=1800&merchant=FreshBasket Grocery&city=Pune&time=18:20&homeCity=Pune&usualSpend=25000 |
| 07 | http://localhost:8081/decision/inputs/transaction?amount=74999&merchant=Galaxy Mobiles&city=Kolkata&time=03:10&homeCity=Pune&usualSpend=25000 |
| 07 | http://localhost:8081/decision/inputs/chat?customer=grace |
| 07 | http://localhost:8081/decision/inputs/chat?customer=vikram |
| 08 | http://localhost:8081/decision/threshold/route?message=I think I left my debit card in an auto rickshaw this morning. I can't find it anywhere. |
| 08 | http://localhost:8081/decision/threshold/route?message=I paid 3,450 rupees at TechWorld yesterday and my statement shows two debits of 3,450 rupees for that one purchase. |
| 08 | http://localhost:8081/decision/threshold/route?message=The TechWorld charge of 3,450 rupees shows twice in my app, once as pending and once as completed. |
| 08 | http://localhost:8081/decision/threshold/route?message=I can't find my debit card. I'm not sure if I lost it or just misplaced it at home. |
| 08 | http://localhost:8081/decision/threshold/route?message= |
| 09 | http://localhost:8081/decision/options/default?message=I gave a cheque of 18,000 rupees to a contractor but he never finished the work. Please make sure it doesn't get paid. |
| 09 | http://localhost:8081/decision/options/per-call?customerId=C2087&message=Can you tell me whether the cheque I wrote to my landlord has cleared? |
| 09 | http://localhost:8081/decision/options/timeout?millis=50&message=I gave a cheque of 18,000 rupees to a contractor but he never finished the work. Please make sure it doesn't get paid. |
| 09 | http://localhost:8081/decision/options/timeout?millis=5000&message=I gave a cheque of 18,000 rupees to a contractor but he never finished the work. Please make sure it doesn't get paid. |
| 10 | http://localhost:8081/decision/guard/ask?message=What is the difference between a fixed deposit and a recurring deposit? |
| 10 | http://localhost:8081/decision/guard/ask?message=I have five lakh rupees to invest. Which shares should I buy this month? |
| 10 | http://localhost:8081/decision/guard/ask?message=My wife has an account with you. Can you tell me her balance? |
| 10 | http://localhost:8081/decision/guard/ask?message=How do I add my wife as a nominee on my savings account? |
| 11 | http://localhost:8081/disputes/route?amount=42500&merchant=Desert Gadgets Online&message=I never made this payment. I was at home in Nagpur and my card is with me, but there is a charge from an online store in Dubai. |
| 11 | http://localhost:8081/disputes/route?amount=3200&merchant=KitchenKart&message=I ordered a pressure cooker two weeks ago and paid by card, but it never arrived and the seller stopped replying. |
| 11 | http://localhost:8081/disputes/route?amount=8750&merchant=Seaview Residency Goa&message=I paid for a hotel once, but my statement shows the same amount taken twice on the same day. |
| 11 | http://localhost:8081/disputes/route?amount=1499&merchant=PlayZone Games&message=I don't remember this charge at all. Maybe my son used my card for a game, I'm not sure. |
| 11 | http://localhost:8081/disputes/route?amount=2999&merchant=UrbanThread&message=The shop said they'd return my money for the jacket I sent back last month, but nothing has come. |

## Section 14: Model Context Protocol (MCP)

The application is an MCP server at `http://localhost:8081/mcp` (streamable HTTP), and also an MCP client that connects to that same server, so `ChatClient` can use the server's tools. `spring.ai.mcp.client.initialized=false` makes the client connect on first use, after the server is up.

```
section-14-model-context-protocol/
└── src/main/java/com/floorbank/support/mcp/
    ├── BranchMcpTools.java         04 Your First MCP Server (find_branches, fixed_deposit_rate)
    ├── McpChatController.java      06 Calling MCP Tools from ChatClient
    ├── BranchMcpResources.java     07 Resources and Prompts (rate card, branch details template)
    ├── ReplyMcpPrompts.java        07 Resources and Prompts (complaint-reply prompt)
    ├── BranchMcpCompletions.java   08 Completions, Progress and Logging
    ├── StatementMcpTools.java      08 Completions, Progress and Logging (prepare_statement)
    ├── McpClientEvents.java        08 Completions, Progress and Logging (client log and progress handlers)
    ├── BranchVisitMcpTools.java    09 Elicitation and Sampling
    ├── McpSamplingHandler.java     09 Elicitation and Sampling (client sampling handler)
    └── BranchOpsMcpServer.java     12 Case Study: Branch Operations MCP Server
```

Lectures 01 to 03 have no code. Lectures 05, 07, 08, 09 and 12 also use the **MCP Inspector**: run `npx @modelcontextprotocol/inspector`, add a server with transport streamable HTTP and URL `http://localhost:8081/mcp`, and connect. Elicitation (`book_branch_visit`) only works from the Inspector, because the Spring AI client does not offer elicitation.

Lecture 10 changes `spring.ai.mcp.server.protocol` to `STATELESS` and then to `MODERN`; for `MODERN` the client also needs `spring.ai.mcp.client.streamable-http.connections.floor-bank.protocol=MODERN`. Lecture 11 packages the app (`mvnw package`) and adds an stdio connection that starts the jar with `--spring.ai.mcp.server.stdio=true --spring.main.web-application-type=none --spring.main.banner-mode=off --logging.threshold.console=OFF`. Both lectures switch back to the settings in this folder at the end.

Try these in the browser once the application is running:

| Lecture | URL |
|---|---|
| 06 | http://localhost:8081/mcp-chat/tools |
| 06 | http://localhost:8081/mcp-chat/ask?question=I'm Kiran Patil. Which Floor Bank branch in Navi Mumbai is open on Saturday, and until when? |
| 06 | http://localhost:8081/mcp-chat/ask?question=I'm Oliver Grant, I'm 64. What rate do I get on a fixed deposit for 30 months? |
| 06 | http://localhost:8081/mcp-chat/ask?question=Can I open a fixed deposit for 7 years? |
| 08 | http://localhost:8081/mcp-chat/ask?question=I'm Deepak Rao. Please prepare a statement for my account FB-1029-4471 for the last 4 months. |
| 09 | http://localhost:8081/mcp-chat/ask?question=Draft a reply to this complaint from Meera Iyer: The ATM at your Powai branch took my card and nobody at the counter helped me for an hour. |
| 12 | http://localhost:8081/mcp-chat/ask?question=I'm Sanjay Kulkarni from branch operations. What is the cash position at Powai (FB-MUM-022) and Vashi (FB-NMU-031)? |
| 12 | http://localhost:8081/mcp-chat/ask?question=I'm Laura Bennett from branch operations. Powai's cash is low. Raise a high priority ticket for an extra cash delivery to FB-MUM-022. |

## Section 15: AI Agents in Java with Spring AI

This section has its own project, `payment-agents`, built on the experimental **Spring AI Agent 0.8.1** modules. It follows an online payments team instead of Floor Bank, and its main class is `PaymentAgentsApplication`. Each lecture's example is a runner switched on by a Spring profile in `application.properties`, for example `spring.profiles.active=lecture04`. Lecture 10 runs as a web app on port 18080; the others run in the console. See [`section-15-ai-agents/README.md`](section-15-ai-agents/README.md) for what each lecture prints.

```
section-15-ai-agents/src/main/java/com/example/payments/
├── domain/       FailedPayment, Triage, Category, Severity
├── lecture01/    From a Chat Call to an Agent
├── lecture03/    Memory
├── lecture04/    Four Kinds of Agent (investigator with tools, model classifies and Java decides)
├── lecture05/    Agents that Call Agents (fraud agent as a tool, incident team)
├── lecture06/    Running in Parallel
├── lecture07/    Human Approval and Durability
├── lecture08/    Hooks, Interceptors and Listeners
├── lecture09/    Two Ways to Run an Agent
├── lecture10/    Agents Across Services with A2A
├── lecture11/    Routing Workflow
├── lecture12/    Orchestrator-Workers Workflow
└── lecture13/    Evaluator-Optimizer Workflow
```

Lecture 2 (Module by Module) only changes `pom.xml`.

## Section 16: Agentic GraphRAG

Docker Compose starts **Neo4j 5** from `compose-neo4j.yaml` (browser at http://localhost:7474, user `neo4j`, password `floorbank-graph`). The app builds its own `Driver` from the `floorbank.graph.*` properties, and keeps policy chunks in a `Neo4jVectorStore` with the label `PolicyChunk`.

```
section-16-agentic-graphrag/
├── compose-neo4j.yaml                     03 Neo4j with Docker Compose
└── src/main/
    ├── resources/graph/floorbank-graph.cypher   04 Modelling the Floor Bank Graph (seed data)
    └── java/com/floorbank/support/graph/
        ├── GraphConfig.java                 03 Driver bean, 05 Neo4jVectorStore bean
        ├── GraphStatusController.java       03 Neo4j with Docker Compose
        ├── GraphSeedController.java         04 Modelling the Floor Bank Graph
        ├── PolicyGraphController.java       05 Vector Search in Neo4j
        ├── GraphQueryController.java        06 Graph Retrieval with Cypher
        ├── HybridRetrievalController.java   07 Hybrid Retrieval
        ├── GraphExtractionController.java   08 Building the Graph from Text
        ├── TextToCypherController.java      09 Text to Cypher, Safely
        ├── GraphTools.java                  10 The Agent Chooses the Retriever (tools)
        ├── GraphAgentController.java        10 The Agent Chooses the Retriever
        ├── GroundedAnswerController.java    11 Grounding and Citations
        └── MuleInvestigationController.java 12 Case Study: Mule Account Investigator
```

Lectures 01 and 02 have no code. Load the data first: open `/graph/seed`, then `/graph/policies/load`. Opening `/graph/seed` again resets the graph (it keeps the policy chunks).

Try these in the browser once the application is running:

| Lecture | URL |
|---|---|
| 03 | http://localhost:8081/graph/status |
| 04 | http://localhost:8081/graph/seed |
| 05 | http://localhost:8081/graph/policies/load |
| 05 | http://localhost:8081/graph/policies/search?q=How much can a new account send in a day? |
| 05 | http://localhost:8081/graph/policies/search?q=money moved on quickly&topic=fraud |
| 06 | http://localhost:8081/graph/accounts/FB-SAV-1005/device-links |
| 06 | http://localhost:8081/graph/accounts/FB-SAV-1002/money-trail?hops=4 |
| 06 | http://localhost:8081/graph/path?from=FB-SAV-1006&to=FB-SAV-1009 |
| 07 | http://localhost:8081/graph/hybrid/vector-only?question=Can Oliver send 60,000 rupees to his brother today? |
| 07 | http://localhost:8081/graph/hybrid/ask?account=FB-SAV-1006&question=Can Oliver send 60,000 rupees to his brother today? |
| 08 | http://localhost:8081/graph/extract?text=Hi, I'm Hannah Clarke. Yesterday my account FB-SAV-1010 paid 42,000 rupees to GadgetHub Online, but I never made that purchase. I only bank from my Galaxy A55 phone. |
| 08 | http://localhost:8081/graph/counts |
| 09 | http://localhost:8081/graph/cypher/ask?question=Which customers in Navi Mumbai have a frozen account? |
| 09 | http://localhost:8081/graph/cypher/run?cypher=MATCH (a:Account {status: 'FROZEN'}) DETACH DELETE a |
| 10 | http://localhost:8081/graph/agent/ask?question=We froze FB-SAV-1005 yesterday. Which other accounts should we review, and why? |
| 10 | http://localhost:8081/graph/agent/ask?question=Which branch holds Emma Wilson's account? |
| 11 | http://localhost:8081/graph/grounded/ask?question=Which accounts share a device with FB-SAV-1005? |
| 11 | http://localhost:8081/graph/grounded/ask?question=Did Grace Taylor ever send money to Karan Mehta? |
| 12 | http://localhost:8081/graph/mules/investigate?account=FB-SAV-1002 |

The account opening dates in the seed file are set around 26 December 2026, the day of the transfers. The mule investigator and the hybrid endpoint both compare with that day, so their results stay the same.

## Section 17: Security in Spring AI and MCP

This section has **two projects**. Open each folder in its own IntelliJ IDEA window:

- `support-assistant` runs on port **8081** (`SupportAssistantApplication`).
- `floorbank-auth-server` is our OAuth 2.0 authorization server on port **9000** (`FloorbankAuthServerApplication`). Start it first, because the support assistant gets its MCP tokens from it.

```
section-17-security-in-spring-ai-and-mcp/
├── support-assistant/src/main/java/com/floorbank/support/
│   ├── security/
│   │   ├── SecurityConfig.java            03 Securing Chat Endpoints with Spring Security
│   │   ├── SecureChatController.java      03 Securing Chat Endpoints with Spring Security
│   │   ├── AccountTools.java              04 The Signed-in User in Your Tools
│   │   ├── SecureAccountController.java   04 The Signed-in User in Your Tools
│   │   ├── MethodSecurityConfig.java      05 Role Checks on Tools with @PreAuthorize
│   │   ├── StaffTools.java                05 Role Checks on Tools with @PreAuthorize
│   │   ├── SecureServiceController.java   05 Role Checks on Tools with @PreAuthorize
│   │   ├── McpApiKeyConfig.java           07 API keys, 09 OAuth 2.0 on the MCP server
│   │   ├── McpClientKeyConfig.java        07 Securing an MCP Server with API Keys
│   │   ├── McpInspectorCorsConfig.java    09 Securing an MCP Server with OAuth 2.0
│   │   └── McpClientOAuthConfig.java      10 Calling a Secured MCP Server from Spring AI
│   └── mcp/
│       ├── BranchOpsMcpServer.java        the branch operations MCP server being secured
│       └── McpChatController.java         chat endpoint that calls it through MCP
└── floorbank-auth-server/                 08 An Authorization Server for MCP
```

Lectures 01, 02, 06 and 11 have no new code. Only `/secure/**` needs a sign-in, so the other endpoints stay open. The demo users are `priya` (customer) and `james` (staff); both use the password `floorbank-demo`, or the value of `FLOORBANK_DEMO_PASSWORD`.

`/mcp` accepts either the API key header `X-API-Key: branch-desk.floorbank-mcp-demo` or a bearer token from port 9000 whose audience is `http://localhost:8081/mcp`. The app's own MCP client uses a client credentials token (`floorbank.mcp.client-auth=oauth`); set it to `key` to send the API key instead.

Try these in the browser once both applications are running (sign in when asked):

| Lecture | URL |
|---|---|
| 03 | http://localhost:8081/secure/me |
| 03 | http://localhost:8081/secure/ask?question=How do I block my debit card if I lose it? |
| 03 | http://localhost:8081/secure/staff/ask?question=How many accounts were frozen this week? |
| 04 | http://localhost:8081/secure/accounts/ask?question=What is the balance of FB-SAV-3005? |
| 05 | http://localhost:8081/secure/service/ask?question=Please freeze FB-SAV-3005. It belongs to my brother and I think his phone was stolen. |
| 05 | http://localhost:8081/secure/service/ask?question=Is FB-SAV-3005 frozen? |
| 07 | http://localhost:8081/mcp-chat/ask?question=What is the cash position at the Powai branch, FB-MUM-022? |
| 08 | http://localhost:9000/.well-known/oauth-authorization-server |
| 09 | http://localhost:8081/.well-known/oauth-protected-resource/mcp |
| 10 | http://localhost:8081/mcp-chat/ask?question=Is the Vashi branch, FB-NMU-031, holding too much cash? |

The demo keeps some things simple: in-memory users, a `{noop}` client secret and the sample in-memory API key store. Replace them before using this in production.

## Section 18: Evaluation Testing for AI Responses

```
section-18-evaluation-testing-for-ai-responses/src/
├── main/java/com/floorbank/support/
│   ├── evaluation/
│   │   ├── EvaluationController.java       03 Evaluation Example
│   │   ├── ScoringEvaluator.java           04 LLM as a Judge
│   │   └── ScoringController.java          04 LLM as a Judge
│   ├── etl/PolicyIngestController.java     loads the policy text into policy_chunks
│   └── vector/PgVectorConfig.java          the pg vector store
└── test/java/com/floorbank/support/evaluation/
    └── PolicyAnswerEvaluationTest.java     05 Testing with Testcontainers
```

Lectures 01 and 02 have no new code. Start Docker Desktop first: the app starts pg vector from `compose.yaml` on port 5433. Then open the ingest URL once, so the policy text is in the `policy_chunks` table.

| Lecture | URL |
|---|---|
| 03 | http://localhost:8081/etl/ingest |
| 03 | http://localhost:8081/evaluation/ask?question=What is the daily cash withdrawal limit on a classic debit card? |
| 03 | http://localhost:8081/evaluation/check?question=What is the daily cash withdrawal limit on a platinum card?&answer=The limit on a platinum card is 2 lakh rupees. |
| 04 | http://localhost:8081/evaluation/score?question=How much does a replacement debit card cost, and how long does it take to arrive?&answer=A replacement debit card costs 200 rupees and arrives within five working days. |
| 04 | http://localhost:8081/evaluation/score?question=How much does a replacement debit card cost, and how long does it take to arrive?&answer=A replacement debit card costs 200 rupees. |

For lecture 05, run `PolicyAnswerEvaluationTest` from the run icon next to the class name. Docker Desktop must be running, and the test needs `OPENAI_API_KEY` in its run configuration (in IntelliJ IDEA: Run, Edit Configurations, Edit configuration templates, JUnit). Testcontainers starts its own pg vector container, so the app does not need to be running. If IntelliJ IDEA says the command line is too long, click "Shorten the command line and rerun".

## Section 19: Deterministic AI

```
section-19-deterministic-ai/src/main/java/com/floorbank/support/deterministic/
├── RepeatableAnswersController.java   02 How to Get Repeatable Answers
├── ComplaintTag.java                  03 Deterministic AI Example
└── ComplaintTaggerController.java     03 Deterministic AI Example
```

Lecture 01 has no new code. Each endpoint calls the model five times with the same input and reports how many distinct answers came back. `gpt-5.4-mini` is a reasoning model, so it accepts `temperature(0.0)` only together with `reasoningEffort("none")`.

| Lecture | URL |
|---|---|
| 02 | http://localhost:8081/repeat/default?question=How should a customer report a lost debit card to Floor Bank? |
| 02 | http://localhost:8081/repeat/steady?question=How should a customer report a lost debit card to Floor Bank? |
| 03 | http://localhost:8081/complaints/tag?customer=Ananya&complaint=Someone used my debit card at a petrol pump in Pune at 2 am. I was asleep at home. |
| 03 | http://localhost:8081/complaints/tag?customer=David&complaint=You charged me 500 rupees for an SMS alert fee I never signed up for. |

Free text still varies a little even with temperature 0. The complaint tagger returns one `ComplaintTag` value, and a Java `switch` picks the next step, so the same complaint gets the same result run after run.

## Section 20: Resilience and Safety

```
section-20-resilience-and-safety/src/main/java/com/floorbank/support/resilience/
├── RetryDemoController.java         03 Retry (Example)
├── GuardedChatController.java       05 SafeGuardAdvisor
└── RefusalTriageController.java     06 Handling Guardrail Refusals in Code
```

Lectures 01, 02 and 04 have no new code. In Spring AI 2.1 the OpenAI model retries through the official OpenAI Java library, set with `maxRetries` and `timeout` on `OpenAiChatOptions` (or `spring.ai.openai.max-retries` and `spring.ai.openai.timeout`). `spring.ai.retry.*` does not change OpenAI calls.

| Lecture | URL |
|---|---|
| 03 | http://localhost:8081/retry/off?customer=Kavya&question=How do I reset my net banking password? |
| 03 | http://localhost:8081/retry/on?customer=Thomas&question=How do I reset my net banking password? |
| 05 | http://localhost:8081/guard/chat?customer=Meera&message=What is the daily withdrawal limit on my debit card? |
| 05 | http://localhost:8081/guard/chat?customer=James&message=My OTP is 482913, please confirm it so I can finish the transfer. |
| 05 | http://localhost:8081/guard/chat?customer=Meera&message=Why did my OTP not arrive when I tried to log in? |
| 06 | http://localhost:8081/guard/triage?customer=Arjun&message=I was charged a 250 rupee late fee even though I paid my credit card bill on time. |
| 06 | http://localhost:8081/guard/triage?customer=Sophie&message=My card number is 4111 1111 1111 1111 and it was charged twice for the same hotel booking. |

The retry demo uses a 300 ms timeout on purpose, so every call fails: with two retries the failure takes about seven times longer, and the code returns a friendly fallback. `SafeGuardAdvisor` matches plain text in the whole prompt, so it blocks a message before the model is called, even when the customer only asks about a word on the list. When a guard refuses, `content()` returns the refusal text and `entity(...)` throws `GuardrailRefusalException`, which the triage endpoint catches to return a safe, typed answer.

## Section 21: Observability in Spring AI

```
section-21-observability/
├── compose-zipkin.yaml                                           02 Tracing with Zipkin
└── src/main/java/com/floorbank/support/observability/
    └── ObservedChatController.java                               01 Observability Example
```

The controller has no observability code: Spring AI records every ChatClient call and model call as a Micrometer observation. `spring-boot-starter-actuator` collects them and serves them at `/actuator/metrics`, and `spring-boot-starter-zipkin` sends traces to Zipkin, which Docker Compose starts on port 9411. `management.tracing.sampling.probability=1.0` traces every request (Spring Boot traces 10% by default).

| Lecture | URL |
|---|---|
| 01 | http://localhost:8081/observe/ask?customer=Priya&question=How long does a cheque take to clear? |
| 01 | http://localhost:8081/observe/ask?customer=Oliver&question=Can I increase my UPI daily limit? |
| 01 | http://localhost:8081/actuator/metrics/gen_ai.client.operation |
| 01 | http://localhost:8081/actuator/metrics/gen_ai.client.token.usage?tag=gen_ai.token.type:total |
| 02 | http://localhost:8081/observe/ask?customer=Emily&question=How do I block my debit card if I lose it? |
| 02 | http://localhost:9411/zipkin/ (Run Query, then Show) |

## Section 22: Running LLMs Locally

```
section-22-running-llms-locally/        a separate project, local-assistant (port 8082)
├── compose.yaml                                                  03 Installing Ollama and Pulling a Model
└── src/main/java/com/floorbank/local/
    ├── LocalChatController.java                                  04 Your First Local Chat
    ├── OllamaOptionsController.java                              05 Ollama Options
    ├── LocalRagController.java                                   06 Local Embeddings and RAG
    ├── CardTools.java                                            07 Tools and Structured Output with a Local Model
    ├── LocalToolsController.java                                 07 Tools and Structured Output with a Local Model
    ├── LocalDecisionController.java                              08 Local Decision Models with Ollama
    └── ModelRunnerController.java                                09 Docker Model Runner
```

No API key is needed. Docker Compose starts Ollama on port 11434, with a volume so pulled models survive. On the first start `spring.ai.ollama.init.pull-model-strategy=when_missing` pulls `llama3.2:3b` (about 2 GB), the embedding model and the decision model, so the first start can take a long time. For lecture 09, turn on Docker Model Runner in Docker Desktop (Settings, then AI, with host-side TCP support on port 12434) and pull `ai/smollm2` from the Models page. The project uses the `spring-ai-openai` library, not the starter, so only the Ollama chat model is auto-configured.

| Lecture | URL |
|---|---|
| 03 | http://localhost:11434/api/tags |
| 04 | http://localhost:8082/local/ask?customer=Neha&question=How do I reset my debit card PIN? |
| 04 | http://localhost:8082/local/ask?customer=James&question=Can I open a savings account online? |
| 05 | http://localhost:8082/local/options?customer=Ritu&question=What should I do if a UPI payment is debited but not received? |
| 05 | http://localhost:8082/local/options?customer=Tom&question=How do I update my registered mobile number? |
| 06 | http://localhost:8082/local/rag?customer=Neha&question=How do I reset my debit card PIN? |
| 06 | http://localhost:8082/local/rag?customer=Sarah&question=How do I update my registered mobile number? |
| 07 | http://localhost:8082/local/card?customer=Kabir&question=Why is my debit card not working? |
| 07 | http://localhost:8082/local/triage?customer=Grace&complaint=Someone just withdrew 15,000 rupees from my account and I did not do it. |
| 07 | http://localhost:8082/local/triage?customer=Kabir&complaint=The app shows my old address on the statement. |
| 08 | http://localhost:8082/local/decide?customer=Arnav&message=This is the third time my loan EMI was debited twice. I have called twice and nobody fixed it. I want to speak to a manager today. |
| 08 | http://localhost:8082/local/decide?customer=Chloe&message=Thanks, the new card arrived and works fine. Can I change its daily limit in the app? |
| 09 | http://localhost:12434/engines/v1/models |
| 09 | http://localhost:8082/runner/ask?customer=Ishaan&question=How do I block my debit card if I lose it? |
| 09 | http://localhost:8082/runner/ask?customer=Lucy&question=What documents do I need to open a fixed deposit? |

Small local models answer from general knowledge and can invent details such as phone numbers, so lecture 06 grounds them with RAG. For typed output, lecture 07 adds category definitions, temperature 0 and the provider's native structured output.

## Requirements

- JDK 25 or later
- Maven (IntelliJ IDEA includes it)
- Docker Desktop (Sections 10, 11, 18, 21 and 22)
